package com.wwe

import org.mybatis.spring.annotation.MapperScan
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient
import org.springframework.cloud.openfeign.EnableFeignClients

/**
 * @author punk
 * @description 下单服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@MapperScan(basePackages = ["com.wwe.mapper"])
class PlaceOrderStarterApp

fun main(args: Array<String>) {
    runApplication<PlaceOrderStarterApp>(*args)
}