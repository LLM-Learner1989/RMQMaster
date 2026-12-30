package com.wwe.mapper

import org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select
import org.apache.ibatis.annotations.Update

/**
 * 「查状态→判断→改状态」跨了两条 SQL，而支付和延迟取消正好会在同一时刻撞上同一行；
 * for update 配合 @Transactional 把这个三步操作锁成原子，是教科书式的悲观锁用法。
 */
interface TbOrderMapper {

    /**
     * 插入一条订单记录，id 由参数传入（通常为消息的 correlationId / 订单业务 id）。
     */
    @Insert("insert into tb_order (id) values (#{id})")
    fun save(@Param("id") id: String)

    /**
     * 带行锁查询订单状态。
     * for update：在事务内给该行加排他锁，防止「查状态」和「改状态」之间被并发支付插队。
     */
    @Select("select order_state from tb_order where id = #{id} for update")
    fun getOrderStateById(@Param("id") id: String): Int?

    /**
     * UPDATE 天生就自带排他锁，根本不需要也不应该再加，并且这把锁会一直持有到事务提交才释放。
     * 更新订单状态 ->> orderState：-1-已取消，0-待支付，1-已支付，2-待发货，3-已发货
     */
    @Update("update tb_order set order_state = #{orderState} where id = #{id}")
    fun updateOrderStateById(@Param("orderState") orderState: Int, @Param("id") id: String)
}