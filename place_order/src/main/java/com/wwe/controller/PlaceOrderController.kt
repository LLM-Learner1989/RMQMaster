package com.wwe.controller

import com.wwe.client.BusinessServiceClient
import com.wwe.client.CouponCardClient
import com.wwe.client.ItemStockClient
import com.wwe.client.OrderManagerClient
import com.wwe.client.UserPointsClient
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * @author zjw
 * @description
 */
@RestController
class PlaceOrderController {

    @Autowired
    lateinit var itemStockClient: ItemStockClient

    @Autowired
    lateinit var orderManageClient: OrderManagerClient

    @Autowired
    lateinit var couponClient: CouponCardClient

    @Autowired
    lateinit var userPointsClient: UserPointsClient

    @Autowired
    lateinit var businessClient: BusinessServiceClient

    /**
     * 模拟用户下单操作
     * example: 浏览器访问 http://localhost/po
     * @return
     */
    @GetMapping("/po")
    fun po(): String {
        val start = System.currentTimeMillis()

        // 1、调用库存服务扣除商品库存
        itemStockClient.decr()

        // 2、调用订单服务，创建订单
        orderManageClient.create()

        // 3、调用优惠券服务，预扣除使用的优惠券
        couponClient.coupon()

        // 4、调用用户积分服务，预扣除用户使用的积分
        userPointsClient.up()

        // 5、调用商家服务，通知商家用户已下单
        businessClient.notifyBusiness()

        println("place order cost time: ${System.currentTimeMillis() - start}")

        return "place order is ok!"
    }
}