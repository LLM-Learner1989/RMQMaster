package com.wwe.listener

import com.alibaba.nacos.api.cmdb.pojo.PreservedEntityTypes
import com.rabbitmq.client.Channel
import com.wwe.constant.MQConstant
import com.wwe.service.TbOrderService
import org.springframework.amqp.core.Message
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
class DelayMessageListener {

    @Autowired
    lateinit var service: TbOrderService

    @RabbitListener(queues = [MQConstant.DEAD_QUEUE])
    fun consume(id: String, channel: Channel, message: Message) {
        service.delayCancel(id)

        // 无论业务是否跳过，都要 ACK 消息，否则会重复消费
        // 手动 ACK：处理完成后告诉 RabbitMQ 可以删除这条消息了
        // 这行代码的作用就是 "这条消息我已经处理完了，RabbitMQ 你可以删掉了"。
        channel.basicAck(message.messageProperties.deliveryTag, false)
    }
}