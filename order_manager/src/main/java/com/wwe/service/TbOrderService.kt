package com.wwe.service

interface TbOrderService {
    fun createOrder()
    fun cancelOrder(id: String)
    fun payOrder(id: String)
}