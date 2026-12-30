package com.wwe.listener

import com.rabbitmq.client.Channel
import com.wwe.constant.MQConstant
import com.wwe.service.TbOrderService
import org.slf4j.LoggerFactory
import org.springframework.amqp.core.Message
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

/**
 * 消费者
 */
@Component
class DelayMessageListener {

    @Autowired
    lateinit var service: TbOrderService

    @RabbitListener(queues = [MQConstant.DEAD_QUEUE])
    fun consume(id: String, channel: Channel, message: Message) {
        val tag = message.messageProperties.deliveryTag
        // 异常抛出由 RetryTemplate 原地重试（已验证：同线程、间隔1s、最多3次）；
        // 重试耗尽后容器按 default-requeue-rejected=false 安全丢弃。
        service.cancelOrder(id)
        channel.basicAck(tag, false)
    }

    companion object {
        private val log = LoggerFactory.getLogger(DelayMessageListener::class.java)
    }
}