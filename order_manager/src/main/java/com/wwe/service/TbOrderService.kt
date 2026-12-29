package com.wwe.service

interface TbOrderService {
    fun save()
    fun delayCancel(id: String)
}