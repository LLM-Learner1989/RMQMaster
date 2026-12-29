package com.wwe.config

import com.wwe.mapper.ResendMapper
import com.wwe.utils.GlobalCache
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * @description 自定义 RabbitTemplate，设置 confirm 与 return 回调，
 * 保证生产者消息投递的可靠性
 */
@Configuration
class RabbitTemplateConfig {

    @Autowired
    lateinit var resendMapper: ResendMapper

    /**
     * 覆盖 Spring Boot 自动装配的 RabbitTemplate。
     * 配合 application.yml 中的 publisher-confirm-type: correlated 与 publisher-returns: true 使用。
     */
    @Bean
    fun rabbitTemplate(connectionFactory: ConnectionFactory): RabbitTemplate {
        //1、new出RabbitTemplate对象
        val rabbitTemplate = RabbitTemplate()

        //2、将connectionFactory设置到RabbitTemplate对象中
        rabbitTemplate.setConnectionFactory(connectionFactory)

        //3、设置confirm回调：Broker 收到（确认）消息后回调，ack=true 表示消息已成功到达交换机
        rabbitTemplate.setConfirmCallback { correlationData, ack, cause ->
            val id = correlationData?.id.orEmpty()
            if (ack) {
                log.info("confirm 回调：消息成功到达交换机, id=$id")
                // 首次发送场景：清内存缓存
                GlobalCache.remove(id)

                // 重发场景：标记 resend 表为成功（幂等，对不在表中的消息 update 0 行，无副作用）
                // 没落 resend 表，对数据库 update 0 行，无副作用，runCatching 就是兜底这个的
                runCatching { resendMapper.markSuccess(id) }
                    .onFailure { log.error("标记 resend 成功失败, id=$id", it) }
            } else {
                log.error("confirm 回调：消息未到达交换机, cause=$cause, id=$id")
                // 首次发送失败：从缓存取消息体落库，等待定时任务重发
                val map = GlobalCache.get(id) as? MutableMap<String, Any>
                    ?: return@setConfirmCallback
                resendMapper.save(map)
            }
        }

        //4、设置return回调：消息无法路由到任何队列时被 Broker 退回给生产者
        //   mandatory=true ->>> 告诉 Broker："这条消息如果路由不到任何队列，请把它退回来给我，而不是悄悄丢掉。"
        rabbitTemplate.setMandatory(true)
        rabbitTemplate.setReturnsCallback { returned ->
            log.error(
                "return 回调：消息被退回, 未路由到队列，exchange=${returned.exchange}, routingKey=${returned.routingKey}, " +
                        "replyCode=${returned.replyCode}, replyText=${returned.replyText}, message=${returned.message}"
            )
        }

        //5、返回RabbitTemplate对象
        return rabbitTemplate
    }

    companion object {
        private val log = LoggerFactory.getLogger(RabbitTemplateConfig::class.java)
    }
}