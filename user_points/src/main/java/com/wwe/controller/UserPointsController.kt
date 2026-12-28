package com.wwe.controller

import com.wwe.service.UserPointsServiceImpl
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 不写业务逻辑，只用来探活。
 */
@RestController
class UserPointsController {

    @GetMapping("/up")
    fun up() {
        log.info("user-points service is alive!")
    }

    companion object {
        private val log = LoggerFactory.getLogger(UserPointsServiceImpl::class.java)
    }
}