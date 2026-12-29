package com.wwe.controller

import com.wwe.service.TbOrderService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import kotlin.jvm.java

/**
 * @author punk
 * @description 订单管理控制器
 */
@RestController
class OrderManageController {

    @Autowired
    lateinit var service: TbOrderService

    @GetMapping("/create")
    fun create() {
        service.createOrder()
        log.info("订单创建成功！")
    }

    /**
     * 模拟用户支付。
     * example: 浏览器访问 http://localhost:82/pay?id=订单UUID
     * 支付后订单状态=已支付(1)，15s 后死信取消时会检测到已支付而跳过。
     */
    @GetMapping("/pay")
    fun pay(id: String) {
        service.payOrder(id)
        log.info("订单支付成功, id={}", id)
    }

    companion object {
        private val log = LoggerFactory.getLogger(OrderManageController::class.java)
    }
}