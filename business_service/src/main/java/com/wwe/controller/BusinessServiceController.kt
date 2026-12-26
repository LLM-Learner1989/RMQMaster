package com.wwe.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class BusinessServiceController {

    @GetMapping("/notify")
    fun notify() {
        println("已通知商家：用户下单成功！")
    }
}