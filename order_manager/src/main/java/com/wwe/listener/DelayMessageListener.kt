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
        // 【临时观察窗】同一个 id 若出现 2~3 次且间隔约 1s，就证明 retry 生效了
        log.info(">>> 消费尝试 id={}, thread={}", id, Thread.currentThread().name)
        service.cancelOrder(id)
        channel.basicAck(tag, false)
    }

    companion object {
        private val log = LoggerFactory.getLogger(DelayMessageListener::class.java)
    }
}