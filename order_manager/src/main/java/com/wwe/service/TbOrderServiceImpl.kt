package com.wwe.service

import com.wwe.constant.MQConstant
import com.wwe.mapper.TbOrderMapper
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class TbOrderServiceImpl : TbOrderService {

    @Autowired
    lateinit var mapper: TbOrderMapper

    @Autowired
    lateinit var rabbitTemplate: RabbitTemplate

    @Transactional
    override fun save() {
        val id = UUID.randomUUID().toString()
        mapper.save(id)

        // 订单创建成功后，发送消息到 MQ, 监听支付结果
        // 消息 15 秒内未被消费（即用户未支付）会过期，过期后作为死信转入死信队列，触发订单取消
        rabbitTemplate.convertAndSend(MQConstant.ORDER_EXCHANGE, "", id) { message ->
            // 设置消息的生存时间为15s
            // 如果将来不同订单需要不同的超时时间（比如普通订单 15 分钟、秒杀订单 30 秒），就这么干
            message.messageProperties.expiration = "15000" // 消息级 TTL
            message
        }
    }

    @Transactional
    override fun delayCancel(id: String) {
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

    companion object {
        private val log = LoggerFactory.getLogger(TbOrderServiceImpl::class.java)
    }
}