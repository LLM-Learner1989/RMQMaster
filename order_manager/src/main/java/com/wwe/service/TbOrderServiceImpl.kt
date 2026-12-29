package com.wwe.service

import com.wwe.mapper.TbOrderMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TbOrderServiceImpl : TbOrderService {

    @Autowired
    lateinit var mapper: TbOrderMapper

    override fun save() {
        val id = UUID.randomUUID().toString()
        mapper.save(id)
    }
}