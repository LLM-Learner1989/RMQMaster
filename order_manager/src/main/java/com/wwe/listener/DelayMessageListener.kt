package com.wwe.listener

import com.rabbitmq.client.Channel
import com.wwe.constant.MQConstant
import com.wwe.service.TbOrderService
import org.slf4j.LoggerFactory
import org.springframework.amqp.core.Message
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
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

        // 【临时测试】同一个 id 前 2 次故意抛异常，第 3 次才真正执行业务
        // 目的：用日志直观看到 retry 触发次数、间隔、线程
        val attempt = ATTEMPTS.getOrPut(id) { AtomicInteger(0) }.incrementAndGet()
        log.info(">>> 第{}次消费 id={}, thread={}", attempt, id, Thread.currentThread().name)
        if (attempt < 3) {
            throw RuntimeException("【模拟DB抖动】第 $attempt 次故意失败")
        }

        service.cancelOrder(id)
        channel.basicAck(tag, false)
    }

    companion object {
        private val log = LoggerFactory.getLogger(DelayMessageListener::class.java)
        // 【临时测试】记录每个 id 已尝试次数
        private val ATTEMPTS = ConcurrentHashMap<String, AtomicInteger>()
    }
}