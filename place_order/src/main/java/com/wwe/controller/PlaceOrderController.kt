package com.wwe.controller

import com.wwe.client.ItemStockClient
import com.wwe.client.OrderManagerClient
import com.wwe.constant.MQConstant
import com.wwe.utils.GlobalCache
import org.springframework.amqp.rabbit.connection.CorrelationData
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import com.fasterxml.jackson.databind.ObjectMapper
import java.util.*

/**
 * 因为下单功能，核心就在于扣除库存成功，以及创建订单成功。
 * 只要这两个操作没有问题，直接就可以让后续的优惠券，用户积分，通知商家等等操作实现一个异步的效果。
 * 而且基于 RabbitMQ 做异步之后，还可以让下单服务与其他服务做到解耦。
 */
@RestController
class PlaceOrderController {

    @Autowired
    lateinit var itemStockClient: ItemStockClient

    @Autowired
    lateinit var orderManageClient: OrderManagerClient

    @Autowired
    lateinit var rabbitTemplate: RabbitTemplate

    /**
     * 模拟用户下单操作
     * example: 浏览器访问 http://localhost/po
     * @return
     */
    @GetMapping("/po")
    fun po(): String {
        val start = System.currentTimeMillis()

        // 1、调用库存服务扣除商品库存
        itemStockClient.decr()

        // 2、调用订单服务，创建订单
        orderManageClient.create()

        // ===============下面这三个服务不是必须的，上面的才是核心业务=======================
        //=================所以没必要同步响应，考虑异步，引入 MQ================================

//        // 3、调用优惠券服务，预扣除使用的优惠券
//        couponClient.coupon()
//
//        // 4、调用用户积分服务，预扣除用户使用的积分
//        userPointsClient.up()
//
//        // 5、调用商家服务，通知商家用户已下单
//        businessClient.notifyBusiness()

        // 将之前的同步方式注释
        /*...*/

        // 消息体升级为结构化 JSON（生产标准）：消费者可解析业务字段，不再是无意义的裸字符串
        val id = UUID.randomUUID().toString()
        val payload = ObjectMapper().writeValueAsString(
            mapOf(
                "orderId" to id,
                "userId" to 1001,
                "content" to "用户下单成功通知"
            )
        )

        // 封装消息的全部信息（resend 落库用）
        val map = mutableMapOf<String, Any>()

        // resend 表中的字段：id, message, exchange, routing_key, send_time
        // map 的 key 必须和 SQL 占位符 #{} 一致（都是驼峰）
        map["id"] = id
        map["message"] = payload
        map["exchange"] = MQConstant.PLACE_ORDER_EXCHANGE
        map["routingKey"] = ""
        map["sendTime"] = Date(System.currentTimeMillis())

        // 存一份：万一等下失败了，我得知道该重发什么消息
        GlobalCache.set(id, map)

        // 基于 RabbitMQ 的异步方式，发送消息到绑定的服务队列中
        // 这里的 "" 不是"路由键有意义"，而是API 的位置参数占位符。fanout 忽略它，但你不能省略它——省略会导致消息被误投到 RabbitMQ 的默认交换机，静默丢失。
        rabbitTemplate.convertAndSend(MQConstant.PLACE_ORDER_EXCHANGE, "", payload, CorrelationData(id))

        println("place order cost time: ${System.currentTimeMillis() - start}")

        return "place order is ok!"
    }
}