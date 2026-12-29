package com.wwe.mapper

import org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Param

interface TbOrderMapper {

    /**
     * 插入一条订单记录，id 由参数传入（通常为消息的 correlationId / 订单业务 id）。
     */
    @Insert("insert into tb_order (id) values (#{id})")
    fun save(@Param("id") id: String)
}