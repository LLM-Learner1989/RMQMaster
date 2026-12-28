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

    /**
     * 声明队列
     * durable（持久化）：Broker 重启后队列还在。
     * 如果不加，RabbitMQ 重启队列就消失，里面的消息也全丢。这是生产环境必须的。
     */
    @Bean
    fun businessQueue(): Queue {
        return QueueBuilder.durable(MQConstant.BUSINESS_QUEUE).build()
    }

    @Bean
    fun couponQueue(): Queue {
        return QueueBuilder.durable(MQConstant.COUPON_QUEUE).build()
    }

    @Bean
    fun userPointsQueue(): Queue {
        return QueueBuilder.durable(MQConstant.USER_POINTS_QUEUE).build()
    }

    /**
     * 把队列绑定到交换机，参数会按 Bean 名称自动注入上面两个 Bean。
     */
    @Bean
    fun couponBinding(placeOrderExchange: Exchange, couponQueue: Queue): Binding {
        return BindingBuilder.bind(couponQueue).to(placeOrderExchange).with("").noargs()
    }

    @Bean
    fun businessBinding(placeOrderExchange: Exchange, businessQueue: Queue): Binding {
        return BindingBuilder.bind(businessQueue).to(placeOrderExchange).with("").noargs()
    }

    @Bean
    fun userPointsBinding(placeOrderExchange: Exchange, userPointsQueue: Queue): Binding {
        return BindingBuilder.bind(userPointsQueue).to(placeOrderExchange).with("").noargs()
    }
}