package com.wwe.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class UserPointsController {

    @GetMapping("/up")
    @Throws(InterruptedException::class)
    fun up() {
        Thread.sleep(400)
        println("用户积分扣除成功！")
    }
}