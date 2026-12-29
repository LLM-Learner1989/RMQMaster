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

    /**
     * 创建订单。
     * example: 浏览器访问 http://localhost:82/create
     */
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
    fun pay(id: String): String {
        val success = service.payOrder(id)
        return if (success) {
            log.info("订单支付成功, id={}", id)
            "支付成功, id=$id"
        } else {
            // 之前的 Bug：这里无脑打印「支付成功」，实际订单可能已被超时取消。
            log.warn("订单支付被拒绝（不存在或状态非法）, id={}", id)
            "支付失败：订单不存在或当前状态不可支付, id=$id"
        }
    }

    companion object {
        private val log = LoggerFactory.getLogger(OrderManageController::class.java)
    }
}