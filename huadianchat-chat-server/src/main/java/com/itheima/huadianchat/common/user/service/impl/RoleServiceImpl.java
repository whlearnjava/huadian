package com.itheima.huadianchat.common.user.service.impl;

import com.itheima.huadianchat.common.user.domain.enums.RoleEnum;
import com.itheima.huadianchat.common.user.service.IRoleService;
import com.itheima.huadianchat.common.user.service.cache.UserCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;

/**
 * ClassName: RoleServiceImpl
 * Package: com.itheima.huadianchat.common.user.service.impl
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/2 17:11
 * @Version 1.0
 */
@Service
public class RoleServiceImpl implements IRoleService {
    @Autowired
    private UserCache userCache;
    @Override
    public boolean hasPower(Long uid, RoleEnum roleEnum) {
        Set<Long> roleSet = userCache.getRoleSet(uid);
        return isAdmin(roleSet)||roleSet.contains(roleEnum.getId());
    }
    private boolean isAdmin(Set<Long> roleSet){
        return Objects.requireNonNull(roleSet).contains(RoleEnum.ADMIN.getId());
    }
}
