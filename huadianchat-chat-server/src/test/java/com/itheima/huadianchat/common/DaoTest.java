package com.itheima.huadianchat.common;

import com.itheima.huadianchat.common.common.config.RedissonConfig;
import com.itheima.huadianchat.common.common.utils.JwtUtils;
import com.itheima.huadianchat.common.user.service.LoginService;
import com.itheima.huadianchat.common.user.service.UserService;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.result.WxMpQrCodeTicket;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * ClassName: DaoTest
 * Package: com.itheima.huadianchat.common
 * Description:
 *
 * @Author 看到风
 * @Create 2025/2/13 20:54
 * @Version 1.0
 *
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class DaoTest {
    @Autowired
   private WxMpService wxMpService;
    @Autowired
    private  JwtUtils jwtUtils;
    @Test
    /**
     * 生成二维码
     */
    public void test2 () throws WxErrorException {
        WxMpQrCodeTicket wxMpQrCodeTicket = wxMpService.getQrcodeService().qrCodeCreateTmpTicket(1,1000);
        String url = wxMpQrCodeTicket.getUrl();
        System.out.println(url);

    }
    @Test
    public void jwt (){
        System.out.println(jwtUtils.createToken(1L));
        System.out.println(jwtUtils.createToken(1L));
    }
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    LoginService loginService;
    @Test
    public void redis (){
     String s = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJ1aWQiOjIwMDAzLCJjcmVhdGVUaW1lIjoxNzM5ODY1NDQ3fQ.m8AbhfAAdmiI--E8_hHoCC9QY5C5QH17b70dPk3A3cA";
        Long validUid = loginService.getValidUid(s);
        System.out.println(validUid);
    }
    @Autowired
    private RedissonClient redissonClient;
    @Test
    public void redisson (){
        RLock lock = redissonClient.getLock("123");
        lock.lock();
        System.out.println(123);
        lock.unlock();

    }






}
