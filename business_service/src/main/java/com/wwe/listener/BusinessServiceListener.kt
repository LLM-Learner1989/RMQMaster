package com.wwe.listener

import com.rabbitmq.client.Channel
import com.wwe.constant.MQConstant
import org.springframework.amqp.core.Message
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

@Component
class BusinessServiceListener {

    // 内存幂等表：防止进程内重复消费。生产环境应替换为 DB 幂等表（重启不丢）。
    private val processedIds = ConcurrentHashMap.newKeySet<String>()

    @RabbitListener(queues = [MQConstant.BUSINESS_QUEUE])
    fun consume(msg: String, channel: Channel, message: Message) {
        val tag = message.messageProperties.deliveryTag
        // correlationId 在消费端取不到，要从 header 的 spring_returned_message_correlation 取
        val id = message.messageProperties.headers[MQConstant.MESSAGE_KEY] as String?
        try {
            // 幂等判断：已处理过则直接 ACK 跳过
            if (id != null && !processedIds.add(id)) {
                println("商家通知消息已消费，跳过: $id")
                channel.basicAck(tag, false)
                return
            }

            Thread.sleep(400)
            println("监听到通知商家成功：$msg, 唯一标识=$id")
            channel.basicAck(tag, false)
        } catch (e: Exception) {
            // 失败：回滚幂等标记，允许下次重试
            if (id != null) processedIds.remove(id)
            println("商家通知消费失败: ${e.message}，消息不重新入队")
            channel.basicNack(tag, false, false)
        }
    }
}