package com.wwe.mapper

import org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select
import org.apache.ibatis.annotations.Update

interface ResendMapper {

    /**
     * 将待重发的消息持久化到 resend 表。
     * 参数 map 需包含 id / message / exchange / routingKey / sendTime 五个键，与 SQL 中的 #{} 占位符一一对应。
     */
    @Insert("insert into resend (id, message, exchange, routing_key, send_time) values (#{id}, #{message}, #{exchange}, #{routingKey}, #{sendTime})")
    fun save(map: Map<String, Any>)

    /**
     * 扫描待重发消息：is_send=0（未成功）且 send_count<3（未超限），按时间升序，最多 100 条。
     */
    @Select("select id, message, exchange, routing_key, send_time from resend where is_send = 0 and send_count < 3 order by send_time asc limit 100")
    fun findRetryList(): List<Map<String, Any>>

    /**
     * 标记发送成功：confirm 回调 ack=true 后调用（幂等，对不在表中的消息 update 0 行，无副作用）。
     */
    @Update("update resend set is_send = 1 where id = #{id}")
    fun markSuccess(@Param("id") id: String)

    /**
     * 递增发送次数：重发失败时调用，达到 3 次后不再被 findRetryList 扫描（避免无限重发）。
     */
    @Update("update resend set send_count = send_count + 1 where id = #{id}")
    fun incrementSendCount(@Param("id") id: String)
}

// is_send 和 send_count 字段，
// 它们是「运行过程中才需要维护」的状态，而不是「首次落库时需要写的业务数据」。

// 为什么不放进 insert？ 因为：
// 1. is_send 首次必然是 0，让数据库默认值保证，不会漏
// 2. send_count 首次必然是 0，让数据库默认值保证，不会漏
// 3. 如果塞进 map，每次调用 save 都要记得塞，
// 漏了就报 Column 'xxx' cannot be null（你上次 send_time 就是这么炸的）