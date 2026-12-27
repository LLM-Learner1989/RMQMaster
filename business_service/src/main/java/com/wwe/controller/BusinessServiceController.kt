package com.wwe.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class BusinessServiceController {

    @GetMapping("/notify")
    @Throws(InterruptedException::class)
    fun notifyMerchant() {
        Thread.sleep(400)
        println("通知商家成功！")
    }
}