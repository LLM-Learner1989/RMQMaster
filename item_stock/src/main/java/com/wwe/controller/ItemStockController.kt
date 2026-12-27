package com.wwe.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * @author punk
 * @description 库存服务控制器
 */
@RestController
class ItemStockController {

    @GetMapping("/decr")
    @Throws(InterruptedException::class)
    fun decr() {
        Thread.sleep(400)
        stock--
        if (stock < 0) {
            throw RuntimeException("商品库存不足！")
        }
        println("扣减库存成功，当前库存：$stock")
    }

    private companion object {
        @JvmStatic
        private var stock = 10
    }
}