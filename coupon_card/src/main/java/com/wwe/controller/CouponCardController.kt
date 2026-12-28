package com.wwe.controller

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import kotlin.jvm.java

@RestController
class CouponCardController {

    @GetMapping("/coupon")
    fun coupon() {
        log.info("coupon-card service is alive!")
    }

    companion object {
        private val log = LoggerFactory.getLogger(CouponCardController::class.java)
    }
}