package com.xiaxin.juc.pool.use;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.*;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.pool.use.C04_ReducePoolCase
 * @Author : SiTi
 * @Time : 2025-12-16 23:12:51
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class C04_ReducePoolCase {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ExecutorService threadPool = new ThreadPoolExecutor(
                1,1,0L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1)
        );

        Future<Integer> future = threadPool.submit(() -> {
            log.info("线程池中的 任务 被调用的入口点...Debug..");
            return -1;
        });

        Integer res = future.get();
        log.info("res: {}", res);

        threadPool.execute(() -> {
            log.info("线程池中的 任务 被循环调用的入口点...Debug2..");
        });

        threadPool.execute(() -> {
            log.info("线程池中的 任务 被循环调用的入口点...Debug3..");
        });

        int i = 1;

        threadPool.shutdown();

        int j = 2;

    }
}

