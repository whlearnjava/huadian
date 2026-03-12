package com.itheima.huadianchat.common;

import com.itheima.huadianchat.common.chat.domain.vo.response.SignResultVO;
import com.itheima.huadianchat.common.chat.service.ISignRecordService;
import com.itheima.huadianchat.common.common.domain.dto.dto.RequestInfo;
import com.itheima.huadianchat.common.common.intecepter.RequestHolder;
import com.itheima.huadianchat.common.common.utils.JwtUtils;
import com.itheima.huadianchat.common.user.service.LoginService;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.result.WxMpQrCodeTicket;
import org.junit.Assert;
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
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class DaoTest {

    @Autowired
    private WxMpService wxMpService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisTemplate<?, ?> redisTemplate;

    @Autowired
    private LoginService loginService;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private ISignRecordService signRecordService;

    /**
     * 生成二维码
     */
    @Test
    public void test2() throws WxErrorException {
        WxMpQrCodeTicket wxMpQrCodeTicket = wxMpService.getQrcodeService().qrCodeCreateTmpTicket(1, 1000);
        String url = wxMpQrCodeTicket.getUrl();
        System.out.println(url);
    }

    @Test
    public void jwt() {
        System.out.println(jwtUtils.createToken(1L));
        System.out.println(jwtUtils.createToken(1L));
    }

    @Test
    public void redis() {
        String s = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJ1aWQiOjIwMDAzLCJjcmVhdGVUaW1lIjoxNzM5ODY1NDQ3fQ.m8AbhfAAdmiI--E8_hHoCC9QY5C5QH17b70dPk3A3cA";
        Long validUid = loginService.getValidUid(s);
        System.out.println(validUid);
    }

    @Test
    public void redisson() {
        RLock lock = redissonClient.getLock("123");
        lock.lock();
        try {
            System.out.println(123);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 积分签到测试用例：模拟用户签到并校验当天签到标记
     */
    @Test
    public void signRecordPointsCase() {
        long testUid = System.currentTimeMillis();
        RequestInfo requestInfo = new RequestInfo();
        requestInfo.setUid(testUid);

        RequestHolder.set(requestInfo);
        try {
            SignResultVO signResultVO = signRecordService.addSignRecord();
            Assert.assertNotNull("签到结果不应为空", signResultVO);
            Assert.assertNotNull("连续签到天数不应为空", signResultVO.getSignDays());
            Assert.assertTrue("签到基础积分应大于0", signResultVO.getSignPoints() > 0);

            Byte[] records = signRecordService.querySignRecords();
            Assert.assertNotNull("签到记录不应为空", records);
            Assert.assertTrue("签到记录长度应大于0", records.length > 0);
            Assert.assertEquals("今日应已签到", Byte.valueOf((byte) 1), records[records.length - 1]);
        } finally {
            RequestHolder.remove();
        }
    }
}
