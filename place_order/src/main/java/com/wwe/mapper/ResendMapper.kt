package com.wwe.mapper

import org.apache.ibatis.annotations.Insert

interface ResendMapper {

    /**
     * 将待重发的消息持久化到 resend 表。
     * 参数 map 需包含 id / message / exchange / routingKey / sendTime 五个键，与 SQL 中的 #{} 占位符一一对应。
     */
    @Insert("insert into resend (id, message, exchange, routing_key, send_time) values (#{id}, #{message}, #{exchange}, #{routingKey}, #{sendTime})")
    fun save(map: Map<String, Any>)
}