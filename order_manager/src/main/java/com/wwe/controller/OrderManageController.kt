package com.wwe.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * @author zjw
 * @description
 */
@RestController
class OrderManageController {

    @GetMapping("/create")
    @Throws(InterruptedException::class)
    fun create() {
        Thread.sleep(400)
        println("创建订单成功！")
    }
}