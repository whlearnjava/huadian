package com.itheima.huadianchat.common;

import com.itheima.huadianchat.common.common.utils.RedisUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * ClassName: RocketMQ
 * Package: com.abin.mallchat.common
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/19 23:44
 * @Version 1.0
 */
@SpringBootTest
public class RocketMQ {
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    public void testSendMessage() {
        rocketMQTemplate.convertAndSend("test-topic", "Hello RocketMQ!");
        System.out.println("消息发送成功！");
    }



}
