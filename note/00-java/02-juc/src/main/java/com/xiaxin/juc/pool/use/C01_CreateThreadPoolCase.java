package com.xiaxin.juc.pool.use;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.pool.use.C01_CreateThreadPoolCase
 * @Author : SiTi
 * @Time : 2025-12-16 10:44:30
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class C01_CreateThreadPoolCase {

    public static void main(String[] args)  {
        useExecutors();
    }
    static void useExecutors() {
        class Task implements Runnable {
            int cid;
            Task(int cid) {this.cid = cid;}
            @Override
            public void run() {
                log.info("{}办理第{}桌业务", cid, Thread.currentThread().getName());
            }
        }

        // 1. 固定大小的线程池
        ExecutorService threadPool = Executors.newFixedThreadPool(5); // 一个饭店，5张桌子
        // 2. 单个线程 的 线程池
        ExecutorService threadPool2 = Executors.newSingleThreadExecutor();  // 一个饭店，1张桌子
        // 3. 动态创建线程 的线程池
        ExecutorService threadPool3 = Executors.newCachedThreadPool();   // 一个饭店，可以动态加桌子

        // 10 用户请求
        for (int i = 0; i < 10; i++) {
            int finalI = i;
            threadPool.execute(new Task(finalI));
        }

        // 4. 延迟 5s 后执行, 相当于 设置所有任务的同一 开始执行时间
         ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
        // scheduledExecutorService.schedule(new Task(finalI), 5, TimeUnit.SECONDS);

        // 关闭线程池，问题：线程池中的线程一直存在（造成资源泄露）
        // 问题：线程池中线程一直占用系统资源，造成内存泄漏，主线程不会 退出，主线程会等待线程池关闭后才正常结束
        threadPool.shutdownNow();
        log.info("主线程退出...");
    }
}

