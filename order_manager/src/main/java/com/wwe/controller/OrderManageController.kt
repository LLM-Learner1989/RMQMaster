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

    companion object {
        private val log = LoggerFactory.getLogger(OrderManageController::class.java)
    }
}