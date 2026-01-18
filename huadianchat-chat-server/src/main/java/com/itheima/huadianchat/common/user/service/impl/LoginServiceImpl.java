package com.itheima.huadianchat.common.user.service.impl;

import com.itheima.huadianchat.common.common.constant.RedisKey;
import com.itheima.huadianchat.common.common.utils.JwtUtils;
import com.itheima.huadianchat.common.common.utils.RedisUtils;
import com.itheima.huadianchat.common.user.service.LoginService;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * ClassName: LoginServiceImpl
 * Package: com.itheima.huadianchat.common.user.service.impl
 * Description:
 *
 * @Author 看到风
 * @Create 2025/2/17 21:41
 * @Version 1.0
 */
@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    private JwtUtils jwtUtils;
    //token过期时间
    private static final Integer TOKEN_EXPIRE_DAYS = 1;
    //token续期时间
    private static final Integer TOKEN_RENEWAL_DAYS = 2;




    @Override
    public boolean verify(String token) {
        Long uid = jwtUtils.getUidOrNull(token);
        if (Objects.isNull(uid)) {
            return false;
        }
        String key = RedisKey.getKey(RedisKey.USER_TOKEN_STRING, uid);
        String realToken = RedisUtils.getStr(key);
        return Objects.equals(token, realToken);//有可能token失效了，需要校验是不是和最新token一致
    }

    @Override
    //用到线程池
    @Async
    public void renewalTokenIfNecessary(String token) {
        Long validUid = getValidUid(token);
        String userTokenKey = getUserTokenKey(validUid);
        Long expire = RedisUtils.getExpire(userTokenKey, TimeUnit.DAYS);
        if(expire==-2){//key不存在
            return;
        }
        //续期
        if(expire<TOKEN_EXPIRE_DAYS){
            RedisUtils.expire(getUserTokenKey(validUid),TOKEN_EXPIRE_DAYS,TimeUnit.DAYS);
        }

    }

    @Override
    public String login(Long id) {

        String token = jwtUtils.createToken(id);
        RedisUtils.set(getUserTokenKey(id),token,3, TimeUnit.DAYS);
        return token;
    }


    //验证token的合法性
    @Override
    public Long getValidUid(String token) {
        Long uid = jwtUtils.getUidOrNull(token);
        if(Objects.isNull(uid)){
            return null;
        }
        String oldToken = RedisUtils.getStr(getUserTokenKey(uid));
        if(StringUtils.isBlank(oldToken)){
            return null;
        }
        //解决token权限更改后的问题 面试重点 老token和新token一致才返回
//        return uid;

        return Objects.equals(oldToken,token)?uid:null;
    }

    private String getUserTokenKey(Long id) {
        return RedisKey.getKey(RedisKey.USER_TOKEN_STRING,id);
    }

}
