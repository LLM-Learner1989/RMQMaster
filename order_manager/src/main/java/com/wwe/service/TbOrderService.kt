package com.wwe.service

interface TbOrderService {
    fun createOrder()
    fun cancelOrder(id: String)

    /**
     * 生产代码里有个经验法则：只要方法的执行结果会影响调用方的决策，就不要返回 void 类型
     * @return true=支付成功（状态 0→1）；false=被拒绝（订单不存在或非待支付状态）
     */
    fun payOrder(id: String): Boolean
}