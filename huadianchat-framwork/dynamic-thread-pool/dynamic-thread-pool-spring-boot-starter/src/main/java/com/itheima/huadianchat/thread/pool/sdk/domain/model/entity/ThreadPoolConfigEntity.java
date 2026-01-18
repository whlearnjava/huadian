package com.itheima.huadianchat.thread.pool.sdk.domain.model.entity;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: ThreadPoolConfigEntity
 * Package: com.itheima.huadianchat.thread.pool.sdk.domain.model.entity
 * Description: 线程池配置实体对象
 *
 * @Author 看到风
 * @Create 2025/8/11 15:26
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
public class ThreadPoolConfigEntity implements Serializable {
    /**
     * 应用名称
     */
    private String appName;

    /**
     * 线程池名称
     */
    private String threadPoolName;

    /**
     * 核心线程数
     */
    private int corePoolSize;

    /**
     * 最大线程数
     */
    private int maximumPoolSize;

    /**
     * 当前活跃线程数
     */
    private int activeCount;

    /**
     * 当前池中线程数
     */
    private int poolSize;

    /**
     * 队列类型
     */
    private String queueType;

    /**
     * 当前队列任务数
     */
    private int queueSize;

    /**
     * 队列剩余任务数
     */
    private int remainingCapacity;

    public ThreadPoolConfigEntity() {
    }

    public ThreadPoolConfigEntity(String appName, String threadPoolName) {
        this.appName = appName;
        this.threadPoolName = threadPoolName;
    }


}
