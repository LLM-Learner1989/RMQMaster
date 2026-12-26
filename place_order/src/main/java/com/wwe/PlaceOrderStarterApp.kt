package com.wwe

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient

/**
 * @author punk
 * @description 下单服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
class PlaceOrderStarterApp

fun main(args: Array<String>) {
    runApplication<PlaceOrderStarterApp>(*args)
}