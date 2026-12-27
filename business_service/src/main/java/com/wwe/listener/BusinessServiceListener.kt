package com.wwe.listener

import com.rabbitmq.client.Channel
import com.wwe.constant.MQConstant
import org.springframework.amqp.core.Message
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component

@Component
class BusinessServiceListener {

    /**
     * 监听 boot-queue 队列。
     *
     * 三个参数分别是：
     * - String msg：消息体（Spring 自动反序列化）
     * - Channel channel：当前 AMQP 通道，用于手动 ACK
     * - Message message：原始消息对象，可拿到 messageProperties
     */
    @RabbitListener(queues = [MQConstant.BUSINESS_QUEUE])
    @Throws(InterruptedException::class)
    fun consume(msg: String, channel: Channel, message: Message) {
        Thread.sleep(400)
        println("监听到通知商家成功：$msg")
        val correlationId = message.messageProperties.correlationId
        println("监听到唯一标识为：$correlationId")

        // 手动 ACK：处理完成后告诉 RabbitMQ 可以删除这条消息了
        // deliveryTag 来自原始消息的 deliveryTag（Spring 已封装到 properties）
        // 这行代码的作用就是 "这条消息我已经处理完了，RabbitMQ 你可以删掉了"。
        channel.basicAck(message.messageProperties.deliveryTag, false)
    }
}