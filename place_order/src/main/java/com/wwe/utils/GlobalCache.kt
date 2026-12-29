package com.wwe.utils

import java.util.concurrent.ConcurrentHashMap

/**
 * @author punk
 * @description 全局内存缓存工具类，基于静态 Map 实现，常用于在 confirm/return 回调中暂存消息关联数据
 */
object GlobalCache {

    // ConcurrentHashMap：confirm 回调在 RabbitMQ 线程池执行，与主请求线程并发操作，必须线程安全
    private val map: MutableMap<String, Any> = ConcurrentHashMap()

    /**
     * 存入缓存
     */
    fun set(key: String, value: Any) {
        map[key] = value
    }

    /**
     * 取出缓存，key 不存在时返回 null
     */
    fun get(key: String): Any? {
        return map[key]
    }

    /**
     * 移除缓存
     */
    fun remove(key: String) {
        map.remove(key)
    }
}