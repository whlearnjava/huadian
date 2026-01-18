package com.itheima.huadianchat.thread.pool.sdk.registry;

import com.itheima.huadianchat.thread.pool.sdk.domain.model.entity.ThreadPoolConfigEntity;

import java.util.List;

/**
 * ClassName: IRegistry
 * Package: com.itheima.huadianchat.thread.pool.sdk.registry
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/11 15:40
 * @Version 1.0
 */
public interface IRegistry {
    void reportThreadPool(List<ThreadPoolConfigEntity> threadPoolEntities);

    void reportThreadPoolConfigParameter(ThreadPoolConfigEntity threadPoolConfigEntity);
}
