package com.wwe.mapper

import org.apache.ibatis.annotations.Insert

interface TbOrderMapper {

    /**
     * 插入一条订单记录，order_state=0 表示「待支付」状态。
     */
    @Insert("insert into tb_order (order_state) values (0)")
    fun save()
}