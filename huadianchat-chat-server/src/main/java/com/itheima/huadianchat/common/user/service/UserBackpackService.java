package com.itheima.huadianchat.common.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.huadianchat.common.common.enums.IdempotentEnum;
import com.itheima.huadianchat.common.user.domain.entity.UserBackpack;

/**
 * <p>
 * 用户背包表 服务类
 * </p>
 *
 * @author 魏贺
 * @since 2025-04-27
 */
public interface UserBackpackService extends IService<UserBackpack> {

    /**
     *      获取一个物品
     * @param uid 用户uid
     * @param itemId 商品id
     * @param idempotentEnum 幂等类型
     * @param business 上层业务发送的唯一标识
     */
    void acquireItem(Long uid, Long itemId, IdempotentEnum idempotentEnum,String business);

}
