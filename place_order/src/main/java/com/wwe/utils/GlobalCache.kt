package com.wwe.utils

import java.util.concurrent.ConcurrentHashMap

/**
 * @author punk
 * @description GlobalCache 存在的唯一目的，就是"confirm 失败时兜底"。
 * 一旦 confirm 成功，这份缓存就没有存在的意义了——留着就是内存泄漏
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