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

        /**
         * 为什么要发消息？
         * 这条消息不是为支付服务的，是为「不支付」服务的——它是电商里兜底僵尸订单的标准武器。
         */

        // MQ 发送移到事务提交后执行：
        // 若在事务内直接发送，一旦本地事务回滚（后续代码抛异常），订单没建成但消息已进 MQ，
        // 30 秒后延迟取消会对着一条不存在的订单执行 update——语义错乱。
        // afterCommit 保证：只有订单真正落库成功，才发延迟消息。
        TransactionSynchronizationManager.registerSynchronization(object : TransactionSynchronization {
            override fun afterCommit() {
                // 这段代码只有在「数据库事务真正提交成功之后」才会执行，它保证了时序
                // 核心保证：消息发送和订单落库，变成了「先有订单，后有消息」的严格先后关系，
                // 绝不会出现「消息发了但订单没了」的错乱。
                rabbitTemplate.convertAndSend(MQConstant.ORDER_EXCHANGE, "", id) { message ->
                    // 消息级 TTL：单位是毫秒。调试用 30 秒，生产可改 15 分钟（900000ms）。
                    // expiration 属性本身要的是字符串，这里把数值常量转成字符串
                    message.messageProperties.expiration = ORDER_TTL_MS.toString()
                    message
                }
                log.info("订单 {} 创建成功，延迟取消消息已发送（{}秒未支付将自动取消）", id, ORDER_TTL_MS / 1000)
            }
        })
    }

    @Transactional
    override fun cancelOrder(id: String) {
        /**
         * orderState：0-待支付，1-已支付，2-待发货，3-已发货，-1-已取消
         */
        val orderState = mapper.getOrderStateById(id) ?: return
        if (orderState != 0) {
            log.info("订单 {} 状态={}，非待支付，跳过取消", id, orderState)
            return
        }

        log.info("订单 {} 未支付，修改订单状态为已取消", id)
        mapper.updateOrderStateById(-1, id)

        // 真实生产里还会有：
        //    stockService.release(order.itemId, order.count)      // 释放占用的库存
        //    couponService.unlock(order.couponId)                 // 解锁被占用的优惠券
        //    pointsService.rollback(order.userId, order.points)   // 回滚抵扣的积分
        //    // 甚至还要发 MQ 通知其他下游服务「这单取消了」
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

        /**
         * 订单延迟取消的 TTL（毫秒）。
         * - 调试阶段：30_000 = 30 秒（快速验证保护分支）
         * - 生产阶段：900_000 = 15 分钟（贴近真实电商超时时长）
         * 注意：RabbitMQ expiration 单位是毫秒，不是秒；expiration 属性本身要的是字符串。
         */
        private const val ORDER_TTL_MS = 30_000
    }
}