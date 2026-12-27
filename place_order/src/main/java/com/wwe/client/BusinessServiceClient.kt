package com.wwe.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping

@FeignClient(value = "business-service")
interface BusinessServiceClient {

    @GetMapping("/notify")
    @Throws(InterruptedException::class)
    fun notifyBusiness()
}