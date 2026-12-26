package com.wwe.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * @author zjw
 * @description
 */
@RestController
class OrderManageController {

    @GetMapping("create")
    fun create() {
        println("创建订单成功！")
    }
}