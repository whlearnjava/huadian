package com.itheima.huadianchat.common;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 模拟“只有 cancel(true)”与“全局状态位 + cancel(true)”在长任务下的差异。
 *
 * 业务类比：批量评测任务中，某个 case 失败后希望整批尽快停止，避免继续压测下游模型服务。
 */
public class TaskCancelStateFlagTest {

    @Test
    public void cancelOnly_mayNotStopRunningTaskImmediately() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(4);
        AtomicInteger running = new AtomicInteger(0);
        List<Future<?>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < 6; i++) {
                futures.add(executor.submit(() -> runWithoutStateFlag(running, 2000)));
            }

            // 模拟“任务失败后尝试全部取消”
            Thread.sleep(100);
            futures.forEach(f -> f.cancel(true));

            // 给一点时间观察：由于子任务不检查中断，仍可能继续执行
            Thread.sleep(300);
            Assert.assertTrue("仅 cancel(true) 时，执行中任务可能仍在运行", running.get() > 0);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    public void stateFlag_plusCancel_canStopBatchQuickly() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(4);
        AtomicBoolean canceled = new AtomicBoolean(false);
        AtomicInteger running = new AtomicInteger(0);
        List<Future<?>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < 6; i++) {
                futures.add(executor.submit(() -> runWithStateFlag(canceled, running, 2000)));
            }

            // 模拟“一个 case 失败，触发全局停止协议”
            Thread.sleep(100);
            canceled.set(true);
            futures.forEach(f -> f.cancel(true));

            // 有状态位后，任务会在检查点主动退出
            Thread.sleep(300);
            Assert.assertEquals("状态位 + cancel 后，任务应快速收敛退出", 0, running.get());
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * 不检查中断、不检查状态位：cancel(true) 后也可能继续运行到自然结束。
     */
    private void runWithoutStateFlag(AtomicInteger running, long maxRunMillis) {
        running.incrementAndGet();
        long end = System.currentTimeMillis() + maxRunMillis;
        try {
            while (System.currentTimeMillis() < end) {
                // 模拟 CPU 计算，不响应中断
                Math.sqrt(ThreadLocalRandom.current().nextDouble());
            }
        } finally {
            running.decrementAndGet();
        }
    }

    /**
     * 检查“全局取消位 + 线程中断位”：发现任一停止信号就主动退出。
     */
    private void runWithStateFlag(AtomicBoolean canceled, AtomicInteger running, long maxRunMillis) {
        running.incrementAndGet();
        long end = System.currentTimeMillis() + maxRunMillis;
        try {
            while (System.currentTimeMillis() < end) {
                if (canceled.get() || Thread.currentThread().isInterrupted()) {
                    return;
                }
                // 模拟分段处理（例如：请求模型、解析结果、落库）
                try {
                    TimeUnit.MILLISECONDS.sleep(5);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        } finally {
            running.decrementAndGet();
        }
    }
}
