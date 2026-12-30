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

    /***
     * x-queue-mode: lazy 让 order_queue 从"内存优先"变成"磁盘优先"。
     * 你的 order_queue 是延迟队列，消息要在里面躺几十秒甚至几分钟，高峰会堆积几百万条——普通模式会把内存吃光，
     * Lazy 模式让它们安全躺在磁盘上，TTL 过期照样转死信，互不影响。
     */
    @Bean
    fun orderQueue(): Queue {
        return QueueBuilder.durable(MQConstant.ORDER_QUEUE)
            .deadLetterExchange(MQConstant.DEAD_EXCHANGE)
            //.withArgument("x-message-ttl", 15000) # 如果所有订单消息都是 15 秒，更简洁的做法是在这里设置 TTL（队列级）
            .withArgument(MQConstant.QUEUE_MODEL_KEY, "lazy") // LazyQueue：消息直接落磁盘，防海量堆积爆内存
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