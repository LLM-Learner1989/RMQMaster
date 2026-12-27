package com.wwe.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping

@FeignClient(value = "coupon-card")
interface CouponCardClient {

    @GetMapping("/coupon")
    @Throws(InterruptedException::class)
    fun coupon()
}