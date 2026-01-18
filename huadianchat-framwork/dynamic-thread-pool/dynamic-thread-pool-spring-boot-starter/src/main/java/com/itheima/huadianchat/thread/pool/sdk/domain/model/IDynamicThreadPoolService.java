package com.itheima.huadianchat.thread.pool.sdk.domain.model;

import com.itheima.huadianchat.thread.pool.sdk.domain.model.entity.ThreadPoolConfigEntity;

import java.util.List;

/**
 * ClassName: IDynamicThreadPoolService
 * Package: com.itheima.huadianchat.thread.pool.sdk.domain.model
 * Description:动态线程池服务
 *
 * @Author 看到风
 * @Create 2025/8/11 15:36
 * @Version 1.0
 */
public interface IDynamicThreadPoolService {
    List<ThreadPoolConfigEntity> queryThreadPoolList();

    ThreadPoolConfigEntity queryThreadPoolConfigByName(String threadPoolName);

    void updateThreadPoolConfig(ThreadPoolConfigEntity threadPoolConfigEntity);
}
