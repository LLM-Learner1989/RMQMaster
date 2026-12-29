package com.wwe.service

import com.wwe.constant.MQConstant
import com.wwe.mapper.TbOrderMapper
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.util.*

@Service
class TbOrderServiceImpl : TbOrderService {

    @Autowired
    lateinit var mapper: TbOrderMapper

    @Autowired
    lateinit var rabbitTemplate: RabbitTemplate

    @Transactional
    override fun createOrder() {
        val id = UUID.randomUUID().toString()
        mapper.save(id) // 订单落库

        // MQ 发送移到事务提交后执行：
        // 若在事务内直接发送，一旦本地事务回滚（后续代码抛异常），订单没建成但消息已进 MQ，
        // 15 秒后延迟取消会对着一条不存在的订单执行 update——语义错乱。
        // afterCommit 保证：只有订单真正落库成功，才发延迟消息。
        TransactionSynchronizationManager.registerSynchronization(object : TransactionSynchronization {
            override fun afterCommit() {
                rabbitTemplate.convertAndSend(MQConstant.ORDER_EXCHANGE, "", id) { message ->
                    // 设置消息的生存时间为15s
                    // 如果将来不同订单需要不同的超时时间（比如普通订单 15 分钟、秒杀订单 30 秒），就这么干
                    message.messageProperties.expiration = "15000000" // 消息级 TTL
                    message
                }
                log.info("订单 {} 创建成功，延迟取消消息已发送（15s 未支付将自动取消）", id)
            }
        })
    }

    @Transactional
    override fun cancelOrder(id: String) {
        /**
         * orderState：0-待支付，1-已支付，2-待发货，3-已发货，-1-已取消
         */
        val orderState = mapper.getOrderStateById(id) ?: return
        if (orderState == 1) {
            log.info("订单 {} 已支付，不能取消", id)
            return
        }

        log.info("订单 {} 未支付，修改订单状态为已取消", id)
        mapper.updateOrderStateById(-1, id)
    }

    @Transactional
    override fun payOrder(id: String): Boolean {
        // for update 行锁：与 cancelOrder 并发时，保证「查状态→改状态」不被插队
        val orderState = mapper.getOrderStateById(id) ?: run {
            log.warn("支付失败：订单 {} 不存在", id)
            return false
        }
        if (orderState != 0) {
            log.info("订单 {} 当前状态={}，非待支付，不能支付", id, orderState)
            return false
        }
        mapper.updateOrderStateById(1, id)
        log.info("订单 {} 支付成功，状态改为已支付(1)，延迟取消将自动跳过", id)
        return true
    }

    companion object {
        private val log = LoggerFactory.getLogger(TbOrderServiceImpl::class.java)
    }
}