package com.wwe.constant

object MQConstant {
    // 下单服务的交换机
    const val PLACE_ORDER_EXCHANGE = "place_order_exchange"

    // 三个服务的Queue
    const val COUPON_QUEUE = "coupon_queue"
    const val USER_POINTS_QUEUE = "user_points_queue"
    const val BUSINESS_QUEUE = "business_queue"

    const val MESSAGE_KEY = "spring_returned_message_correlation"
}