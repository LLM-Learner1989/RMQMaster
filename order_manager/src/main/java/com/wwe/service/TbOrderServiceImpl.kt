package com.wwe.service

import com.wwe.mapper.TbOrderMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class TbOrderServiceImpl : TbOrderService {

    @Autowired
    lateinit var mapper: TbOrderMapper

    override fun save() {
        mapper.save()
    }
}