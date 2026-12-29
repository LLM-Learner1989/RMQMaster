package com.wwe.listener

import com.rabbitmq.client.Channel
import com.wwe.constant.MQConstant
import com.wwe.service.UserPointsService
import org.slf4j.LoggerFactory
import org.springframework.amqp.core.Message
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
class UserPointsListener {

    @Autowired
    lateinit var service: UserPointsService

    /**
     * 监听 boot-queue 队列。
     *
     * 三个参数分别是：
     * - String msg：消息体（Spring 自动反序列化）
     * - Channel channel：当前 AMQP 通道，用于手动 ACK
     * - Message message：原始消息对象，可拿到 messageProperties
     */
    @RabbitListener(queues = [MQConstant.USER_POINTS_QUEUE])
    fun consume(msg: String, channel: Channel, message: Message) {
        val tag = message.messageProperties.deliveryTag
        try {
            // 幂等判断 + 扣积分（带事务）
            service.consume(message)
            // 业务成功：ACK
            channel.basicAck(tag, false)
        } catch (e: Exception) {
            // 业务异常：Nack 且不 requeue，避免毒丸消息无限循环
            log.error("积分消费失败，msg={}，消息不重新入队", msg, e)
            channel.basicNack(tag, false, false)
        }
    }

    companion object {
        private val log = LoggerFactory.getLogger(UserPointsListener::class.java)
    }
}