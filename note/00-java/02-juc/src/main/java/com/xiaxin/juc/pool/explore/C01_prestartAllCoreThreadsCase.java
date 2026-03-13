package com.xiaxin.juc.pool.explore;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.*;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.pool.explore.C01_prestartAllCoreThreadsCase
 * @Author : SiTi
 * @Time : 2025-12-16 17:28:50
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class C01_prestartAllCoreThreadsCase {
    public static void main(String[] args) throws InterruptedException {
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(10, 200, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(100));
        threadPoolExecutor.prestartAllCoreThreads();

        threadPoolExecutor.execute(() -> {
            log.info("提前生成核心线程.....");
        });

        log.info("线程池是否关闭:{}" , threadPoolExecutor.isShutdown());
        TimeUnit.SECONDS.sleep(5);
        threadPoolExecutor.execute(() -> {
            log.info("测试是否可以关闭线程池......false");
        });

        threadPoolExecutor.shutdown();
        TimeUnit.SECONDS.sleep(5);
        log.info("线程池是否关闭:{}" , threadPoolExecutor.isShutdown());
    }
}

