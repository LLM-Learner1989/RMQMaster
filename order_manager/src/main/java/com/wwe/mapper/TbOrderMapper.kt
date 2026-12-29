package com.wwe.mapper

import org.apache.ibatis.annotations.Insert

interface TbOrderMapper {

    /**
     * 插入一条订单记录，order_state=1 表示「已支付成功」状态。
     */
    @Insert("insert into tb_order (order_state) values (1)")
    fun save()
}