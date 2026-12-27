package com.wwe.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping

@FeignClient(value = "item-stock")
interface ItemStockClient {

    @GetMapping("/decr")
    @Throws(InterruptedException::class)
    fun decr()
}