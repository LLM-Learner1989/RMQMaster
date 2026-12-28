package com.wwe.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping

/**
 * 这不是一个对外暴露的网页端点，而是一个「远程调用的声明」。
 * 向 Nacos（172.16.9.130:8848）问："coupon-card 这个服务的实例在哪？"
 * Nacos 返回："在 172.16.9.130 的 83 端口"
 * 真实发出 HTTP 请求：
 * GET http://172.16.9.130:83/coupon
 */
@FeignClient(value = "coupon-card")
interface CouponCardClient {

    @GetMapping("/coupon")
    @Throws(InterruptedException::class)
    fun coupon()
}