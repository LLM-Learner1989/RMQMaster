package com.wwe.service

import com.wwe.mapper.UserPointsIdempotentMapper
import org.slf4j.LoggerFactory
import org.springframework.amqp.core.Message
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserPointsServiceImpl : UserPointsService {

    @Autowired
    lateinit var mapper: UserPointsIdempotentMapper

    @Transactional
    override fun consume(message: Message) {
        // 真正到了消费者手里，你在 messageProperties.correlationId 取到的是 null
        //val id = message.messageProperties.correlationId

        val id = message.messageProperties.headers[ID_NAME] as String?
        log.info("消息 id: $id")

        //1、查询幂等表是否存在当前消息标识
        val count = mapper.findById(id.orEmpty())

        //2、如果存在，直接 return 结束
        if (count == 1) {
            log.info("消息已经被消费！！！无需重复消费！！！")
            return
        }

        //3、如果不存在，插入消息标识到幂等表
        mapper.save(id.orEmpty())

        //4、执行消费逻辑
        // 预扣除用户积分
        try {
            Thread.sleep(400)
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
        log.info("扣除用户积分成功！！！")
    }

    companion object {
        private val log = LoggerFactory.getLogger(UserPointsServiceImpl::class.java)
        private const val ID_NAME = "spring_returned_message_correlation"
    }
}