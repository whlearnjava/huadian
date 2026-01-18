package com.itheima.huadianchat.common.user.service;

import com.itheima.huadianchat.common.user.domain.enums.RoleEnum;

/**
 * ClassName: IRoleService
 * Package: com.itheima.huadianchat.common.user.service
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/2 17:10
 * @Version 1.0
 */
public interface IRoleService {
    /**
     * 是否有某个权限，临时做法
     *
     * @return
     */
    boolean hasPower(Long uid, RoleEnum roleEnum);
}
