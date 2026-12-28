package com.wwe.controller

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import kotlin.jvm.java

@RestController
class BusinessServiceController {

    @GetMapping("/notify")
    @Throws(InterruptedException::class)
    fun notifyMerchant() {
        log.info("business-service is alive!")
    }

    companion object {
        private val log = LoggerFactory.getLogger(BusinessServiceController::class.java)
    }
}