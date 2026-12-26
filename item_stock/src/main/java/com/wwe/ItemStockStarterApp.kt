package com.wwe

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient

/**
 * @author punk
 * @description 库存服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
class ItemStockStarterApp

fun main(args: Array<String>) {
    runApplication<ItemStockStarterApp>(*args)
}