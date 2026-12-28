package com.wwe.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 不写业务逻辑，只用来探活。
 */
@RestController
class UserPointsController {

    @GetMapping("/up")
    fun up(): String {
        return "user-points service is alive"
    }
}