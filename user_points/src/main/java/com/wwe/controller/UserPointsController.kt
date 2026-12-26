package com.wwe.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class UserPointsController {

    @GetMapping("/decrPoints")
    fun decrPoints() {
        points -= 10
        if (points < 0) {
            throw RuntimeException("积分不足！")
        }
    }

    private companion object {
        private var points = 100
    }
}