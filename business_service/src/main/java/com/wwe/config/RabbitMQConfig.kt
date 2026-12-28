package com.wwe.config

import com.wwe.constant.MQConstant
import org.springframework.amqp.core.*
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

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
    fun businessQueue(): Queue {
        return QueueBuilder.durable(MQConstant.BUSINESS_QUEUE).build()
    }

    @Bean
    fun businessBinding(placeOrderExchange: Exchange, businessQueue: Queue): Binding {
        return BindingBuilder.bind(businessQueue).to(placeOrderExchange).with("").noargs()
    }
}