package com.itheima.huadianchat.common;

import org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.redisson.spring.starter.RedissonAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * ClassName: HuaDianChatApplication
 * Package: com.itheima.huadianchat.common
 * Description:
 *
 * @Author 看到风
 * @Create 2025/2/12 21:05
 * @Version 1.0
 */

@SpringBootApplication(scanBasePackages = {"com.itheima.huadianchat"},exclude = {RedissonAutoConfiguration.class})
@ComponentScan(basePackages = "com.itheima.huadianchat") // 确保配置类路径被扫描到
@ServletComponentScan
@Import(RocketMQAutoConfiguration.class)
@MapperScan({"com.itheima.huadianchat.**.mapper", "com.itheima.huadianchat.**.dao"})
//@EnableAutoConfiguration
public class HuaDianChatApplication {
    public static void main(String[] args) {

            SpringApplication.run(HuaDianChatApplication.class,args);

    }
}
