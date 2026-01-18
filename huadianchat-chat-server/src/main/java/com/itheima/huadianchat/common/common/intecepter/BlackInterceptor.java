package com.itheima.huadianchat.common.common.intecepter;

import cn.hutool.core.collection.CollectionUtil;
import com.itheima.huadianchat.common.common.domain.dto.dto.RequestInfo;
import com.itheima.huadianchat.common.common.exception.HttpErrorEnum;
import com.itheima.huadianchat.common.user.domain.enums.BlackTypeEnum;
import com.itheima.huadianchat.common.user.service.cache.UserCache;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * ClassName: BlackInterceptor
 * Package: com.itheima.huadianchat.common.common.intecepter
 * Description: 黑名单拦截器
 *
 * @Author 看到风
 * @Create 2025/6/2 19:30
 * @Version 1.0
 */
@Order(2)
@Slf4j
@Component
public class BlackInterceptor implements HandlerInterceptor {
    @Autowired
    private UserCache userCache;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Map<Integer, Set<String>> blackMap = userCache.getBlackMap();
        RequestInfo requestInfo = RequestHolder.get();
        if(inBlackList(requestInfo.getUid(), blackMap.get(BlackTypeEnum.UID.getType()))){
            HttpErrorEnum.ACCESS_DENIED.sendHttpError(response);
            return false;
        }
        if(inBlackList(requestInfo.getUid(), blackMap.get(BlackTypeEnum.IP.getType()))){
            HttpErrorEnum.ACCESS_DENIED.sendHttpError(response);
            return false;
        }
        return true;
    }
    private boolean inBlackList(Object target,Set<String> blackSet){
        if(Objects.isNull(target)|| CollectionUtil.isEmpty(blackSet)){
            return false;
        }
        return blackSet.contains(target.toString());
    }
}
