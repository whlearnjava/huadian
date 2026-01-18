package com.itheima.huadianchat.common.common.event.listener;

import com.itheima.huadianchat.common.common.event.ItemReceiveEvent;
import com.itheima.huadianchat.common.user.dao.UserDao;
import com.itheima.huadianchat.common.user.domain.entity.ItemConfig;
import com.itheima.huadianchat.common.user.domain.entity.User;
import com.itheima.huadianchat.common.user.domain.entity.UserBackpack;
import com.itheima.huadianchat.common.user.domain.enums.ItemTypeEnum;
import com.itheima.huadianchat.common.user.service.cache.ItemCache;
import com.itheima.huadianchat.common.user.service.cache.UserCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * ClassName: ItemReceiveListener
 * Package: com.itheima.huadianchat.common.common.event.listener
 * Description:
 *
 * @Author 看到风
 * @Create 2025/5/27 22:46
 * @Version 1.0
 */
@Slf4j
@Component
public class ItemReceiveListener {
    @Autowired
    private UserDao userDao;
    @Autowired
    private ItemCache itemCache;
    @Autowired
    private UserCache userCache;

    /**
     * 徽章类型，帮忙默认佩戴
     *
     * @param event
     */
    @Async
    @EventListener(classes = ItemReceiveEvent.class)
    public void wear(ItemReceiveEvent event) {
        UserBackpack userBackpack = event.getUserBackpack();
        ItemConfig itemConfig = itemCache.getById(userBackpack.getItemId());
        if (ItemTypeEnum.BADGE.getType().equals(itemConfig.getType())) {
            User user = userDao.getById(userBackpack.getUid());
            if (Objects.isNull(user.getItemId())) {
                userDao.wearingBadge(userBackpack.getUid(), userBackpack.getItemId());
                userCache.userInfoChange(userBackpack.getUid());
            }
        }
    }

}

