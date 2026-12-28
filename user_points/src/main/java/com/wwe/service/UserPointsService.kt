package com.wwe.service

import org.springframework.amqp.core.Message

interface UserPointsService {
    fun consume(message: Message)
}