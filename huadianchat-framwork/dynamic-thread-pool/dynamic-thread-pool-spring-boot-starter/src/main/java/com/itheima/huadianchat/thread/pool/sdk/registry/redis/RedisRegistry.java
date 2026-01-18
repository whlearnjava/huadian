package com.itheima.huadianchat.thread.pool.sdk.registry.redis;

import com.itheima.huadianchat.thread.pool.sdk.domain.model.entity.ThreadPoolConfigEntity;
import com.itheima.huadianchat.thread.pool.sdk.domain.model.valobj.RegistryEnumVO;
import com.itheima.huadianchat.thread.pool.sdk.registry.IRegistry;
import org.redisson.api.RBucket;
import org.redisson.api.RList;
import org.redisson.api.RedissonClient;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * ClassName: RedisRegistry
 * Package: com.itheima.huadianchat.thread.pool.sdk.registry.redis
 * Description: 注册中心
 *
 * @Author 看到风
 * @Create 2025/8/11 15:41
 * @Version 1.0
 */
public class RedisRegistry implements IRegistry {
    private final RedissonClient redissonClient;

    public RedisRegistry(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }
    @Override
    public void reportThreadPool(List<ThreadPoolConfigEntity> threadPoolEntities) {
        RList<ThreadPoolConfigEntity> list = redissonClient.getList(RegistryEnumVO.THREAD_POOL_CONFIG_LIST_KEY.getKey());
        list.delete();
        list.addAll(threadPoolEntities);
    }

    @Override
    public void reportThreadPoolConfigParameter(ThreadPoolConfigEntity threadPoolConfigEntity) {
        String cacheKey = RegistryEnumVO.THREAD_POOL_CONFIG_PARAMETER_LIST_KEY.getKey() + "_" + threadPoolConfigEntity.getAppName() + "_" + threadPoolConfigEntity.getThreadPoolName();
        RBucket<ThreadPoolConfigEntity> bucket = redissonClient.getBucket(cacheKey);
        bucket.set(threadPoolConfigEntity, 30,TimeUnit.DAYS);
    }
}
