package com.wwe.listener

import com.rabbitmq.client.Channel
import com.wwe.constant.MQConstant
import com.wwe.service.TbOrderService
import org.slf4j.LoggerFactory
import org.springframework.amqp.core.Message
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
class DelayMessageListener {

    @Autowired
    lateinit var service: TbOrderService

    @RabbitListener(queues = [MQConstant.DEAD_QUEUE])
    fun consume(id: String, channel: Channel, message: Message) {
        val tag = message.messageProperties.deliveryTag
        try {
            service.cancelOrder(id)
            // 业务成功：ACK，RabbitMQ 删除消息
            channel.basicAck(tag, false)
        } catch (e: Exception) {
            // 业务异常：Nack 且不 requeue。
            // 若 requeue=true，同一条消息会反复投递给同一 consumer、反复抛异常，形成毒丸死循环
            log.error("死信消费失败，订单 id={}，消息不重新入队", id, e)
            channel.basicNack(tag, false, false)
        }
    }

    companion object {
        private val log = LoggerFactory.getLogger(DelayMessageListener::class.java)
    }
}