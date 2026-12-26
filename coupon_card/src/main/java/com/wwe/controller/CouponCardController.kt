package com.wwe.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class CouponCardController {

    @GetMapping("/decrCoupon")
    fun decrCoupon() {
        coupon--
        if (coupon < 0) {
            throw RuntimeException("优惠券不足！")
        }
    }

    private companion object {
        private var coupon = 5
    }
}