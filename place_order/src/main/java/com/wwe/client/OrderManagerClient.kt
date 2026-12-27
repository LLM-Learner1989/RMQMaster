package com.wwe.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping

@FeignClient(value = "order-manager")
interface OrderManagerClient {

    @GetMapping("/create")
    @Throws(InterruptedException::class)
    fun create()
}
