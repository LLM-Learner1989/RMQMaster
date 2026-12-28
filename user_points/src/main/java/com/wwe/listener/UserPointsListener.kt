package com.wwe.listener

import com.rabbitmq.client.Channel
import com.wwe.constant.MQConstant
import com.wwe.service.UserPointsService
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
    @Throws(InterruptedException::class)
    fun consume(msg: String, channel: Channel, message: Message) {
        // 幂等判断 + 扣积分（带事务）
        service.consume(message)

        // 无论业务是否跳过，都要 ACK 消息，否则会重复消费
        // 手动 ACK：处理完成后告诉 RabbitMQ 可以删除这条消息了
        // 这行代码的作用就是 "这条消息我已经处理完了，RabbitMQ 你可以删掉了"。
        channel.basicAck(message.messageProperties.deliveryTag, false)
    }
}