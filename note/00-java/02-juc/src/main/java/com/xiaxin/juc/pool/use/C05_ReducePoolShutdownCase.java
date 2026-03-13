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
public class C05_ReducePoolShutdownCase {
    static class I01_ShutdownHandle {
        public static void main(String[] args) {
            ExecutorService threadPool = Executors.newSingleThreadExecutor();
            threadPool.execute(() -> {
                log.info("任务出现异常啦....");
                int i = 1 / 0;
                log.info("后续处理.....");
            });
            threadPool.shutdown();  // 中断线程

        }
    }
    static class I01_ShutdownNowHandle {
        public static void main(String[] args) {
            ExecutorService threadPool = Executors.newSingleThreadExecutor();
            threadPool.execute(() -> {
                log.info("任务出现异常啦....");
                int i = 1 / 0;
                log.info("后续处理.....");
            });
            threadPool.shutdownNow();  // 中断线程

        }
    }
}

