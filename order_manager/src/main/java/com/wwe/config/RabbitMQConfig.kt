package com.wwe.config

import com.wwe.constant.MQConstant
import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.Exchange
import org.springframework.amqp.core.ExchangeBuilder
import org.springframework.amqp.core.Queue
import org.springframework.amqp.core.QueueBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitMQConfig {

    @Bean
    fun orderExchange(): Exchange {
        return ExchangeBuilder.fanoutExchange(MQConstant.ORDER_EXCHANGE).build()
    }

    @Bean
    fun orderQueue(): Queue {
        return QueueBuilder.durable(MQConstant.ORDER_QUEUE)
            .deadLetterExchange(MQConstant.DEAD_EXCHANGE)
            //.withArgument("x-message-ttl", 15000) # 如果所有订单消息都是 15 秒，更简洁的做法是在这里设置 TTL（队列级）
            .withArgument("x-queue-mode", "lazy") // LazyQueue：消息直接落磁盘，防海量堆积爆内存
            .build()
    }

    @Bean
    fun deadExchange(): Exchange {
        return ExchangeBuilder.fanoutExchange(MQConstant.DEAD_EXCHANGE).build()
    }

    @Bean
    fun deadQueue(): Queue {
        return QueueBuilder.durable(MQConstant.DEAD_QUEUE).build()
    }

    @Bean
    fun orderBinding(orderExchange: Exchange, orderQueue: Queue): Binding {
        return BindingBuilder.bind(orderQueue).to(orderExchange).with("").noargs()
    }

    @Bean
    fun deadBinding(deadQueue: Queue, deadExchange: Exchange): Binding {
        return BindingBuilder.bind(deadQueue).to(deadExchange).with("").noargs()
    }
}