package com.wwe

import org.mybatis.spring.annotation.MapperScan
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan(basePackages = ["com.wwe.mapper"])
class UserPointsStarterApp

fun main(args: Array<String>) {
    runApplication<UserPointsStarterApp>(*args)
}