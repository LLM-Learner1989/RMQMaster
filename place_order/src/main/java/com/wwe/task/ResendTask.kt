package com.wwe.task

import com.wwe.mapper.ResendMapper
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.connection.CorrelationData
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

/**
 * 定时重发任务：扫描 resend 表中「未成功发送（is_send=0）且未超限（send_count<3）」的消息，重新投递。
 *
 * 这是生产端可靠投递的最后一块拼图：
 *   confirm 失败 → 消息落 resend 表（RabbitTemplateConfig 已实现）
 *   本任务周期性捞取 → 重新 convertAndSend
 *   重发成功 → confirm 回调 ack=true → markSuccess 标记 is_send=1
 *   重发失败 → incrementSendCount，达到 3 次后不再扫描（人工介入）
 */
@Component
class ResendTask {

    @Autowired
    lateinit var resendMapper: ResendMapper

    @Autowired
    lateinit var rabbitTemplate: RabbitTemplate

    /**
     * 每 30 秒扫描一次。
     * fixedDelay = 上一次执行结束后 30 秒再开始，避免任务堆积；
     * 若用 fixedRate 会在上次未结束时又起一轮，并发操作同一张表。
     */
    @Scheduled(fixedDelay = 30_000)
    fun resend() {
        val list = resendMapper.findRetryList()
        if (list.isEmpty()) return
        log.info("扫描到 {} 条待重发消息", list.size)

        for (item in list) {
            val id = item["id"] as String
            try {
                val message = item["message"] as String
                val exchange = item["exchange"] as String

                // 存的时候对齐的是占位符，取的时候对齐的是列名——它们本就不该相同，现在这样写恰恰是正确的
                val routingKey = item["routing_key"] as String

                // 重发时带上 CorrelationData(id)，confirm 回调会据此 markSuccess
                rabbitTemplate.convertAndSend(exchange, routingKey, message, CorrelationData(id))
                log.info("消息 {} 重发已投递，等待 confirm 确认", id)
            } catch (e: Exception) {
                // 投递阶段就抛异常（如连不上 Broker）：递增计数
                resendMapper.incrementSendCount(id)
                log.error("消息 {} 重发投递失败，已递增发送次数", id, e)
            }
        }
    }

    companion object {
        private val log = LoggerFactory.getLogger(ResendTask::class.java)
    }
}
