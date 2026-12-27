package com.wwe.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class CouponCardController {

    @GetMapping("/coupon")
    @Throws(InterruptedException::class)
    fun coupon() {
        Thread.sleep(400)
        println("优惠券扣除成功！")
    }
}