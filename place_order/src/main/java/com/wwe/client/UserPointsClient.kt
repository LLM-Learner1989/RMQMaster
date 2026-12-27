package com.wwe.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping

@FeignClient(value = "user-points")
interface UserPointsClient {

    @GetMapping("/up")
    @Throws(InterruptedException::class)
    fun up()
}