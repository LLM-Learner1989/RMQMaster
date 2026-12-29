package com.wwe

import org.mybatis.spring.annotation.MapperScan
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient

/**
 * @author punk
 * @description 订单服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan(basePackages = ["com.wwe.mapper"])
class OrderManagerStarterApp

fun main(args: Array<String>) {
    runApplication<OrderManagerStarterApp>(*args)
}