package com.wwe.mapper

import org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

/**
 * @author zjw
 * @description 用户积分服务幂等表 Mapper，用于消费端避免重复消费
 */
interface UserPointsIdempotentMapper {

    @Select("select count(1) from user_points_idempotent where id = #{id}")
    fun findById(@Param("id") id: String): Int

    @Insert("insert into user_points_idempotent (id) values (#{id})")
    fun save(@Param("id") id: String)
}