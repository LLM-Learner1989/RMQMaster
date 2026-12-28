package com.wwe.config

import com.wwe.constant.MQConstant
import org.springframework.amqp.core.*
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * RabbitMQ 的声明是「幂等」的,本质是向 Broker 发了一条命令："请确保这个东西存在"。
 * 1. 如果 Broker 上已经有这个交换机（同名、同类型、同参数）→ Broker 什么都不做，返回成功
 * 2. 如果没有 → Broker 创建它
 * 如果 user_points 自己有 RabbitMQConfig，启动时就会自动把 user_points_queue 建好，
 * Listener 就能正常工作——不需要 place_order 先启动。
 */
@Configuration
class RabbitMQConfig {

    /**
     * 由 Spring 容器在启动时自动向 Broker 注册。
     */
    @Bean
    fun placeOrderExchange(): Exchange {
        return ExchangeBuilder.fanoutExchange(MQConstant.PLACE_ORDER_EXCHANGE).build()
    }

    @Bean
    fun userPointsQueue(): Queue {
        return QueueBuilder.durable(MQConstant.USER_POINTS_QUEUE).build()
    }

    @Bean
    fun userPointsBinding(placeOrderExchange: Exchange, userPointsQueue: Queue): Binding {
        return BindingBuilder.bind(userPointsQueue).to(placeOrderExchange).with("").noargs()
    }
}