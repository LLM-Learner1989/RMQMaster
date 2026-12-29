浏览器访问：

http://172.16.9.130:8848/nacos

默认账号密码通常是 nacos / nacos（如果开启鉴权）。

Entry Point: http://localhost/po

### 数据库表

- `resend`：待重发的消息表，记录所有待重发的消息
- `tb_order`：订单表，记录所有订单业务数据
- `user_points_idempotent`：用户积分服务幂等表 Mapper，用于消费端避免重复消费

### DDL

```
CREATE TABLE `resend` (
  `id` varchar(255) NOT NULL,
  `message` varchar(255) NOT NULL,
  `exchange` varchar(255) NOT NULL,
  `routing_key` varchar(255) NOT NULL,
  `send_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `send_count` int(11) NOT NULL DEFAULT '0' COMMENT '最多重新发送3次',
  `is_send` int(11) NOT NULL DEFAULT '0' COMMENT '0-发送失败，1-发送成功',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

```
CREATE TABLE `tb_order` (
  `id` varchar(255) NOT NULL,
  `money` decimal(10,2) DEFAULT 66.66,
  `order_state` int(11) DEFAULT '0' COMMENT '订单状态 0-待支付，1-已支付，2-待发货，3-已发货，-1-已取消',
  `createtime` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

```
CREATE TABLE `user_points_idempotent` (
  `id` varchar(255) NOT NULL,
  `createtime` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```