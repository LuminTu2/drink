package com.xiaxin.juc.pool.explore;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ArrayBlockingQueue;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.pool.explore.C02_CoreThreadFlowCase
 * @Author : SiTi
 * @Time : 2025-12-16 17:59:39
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class C02_CoreThreadFlowCase {
    static class CoreAliveStrategy {
        public static void main(String[] args) {
            ArrayBlockingQueue<Runnable> queue = new ArrayBlockingQueue<>(10);
            for (int i = 0; i < 10; i++) {
                final int finalI = i;
                queue.add(()->log.info("任务{}正在处理", finalI));
            }

            new Thread(() -> {
                Runnable task = null;
                while ((task = queue.poll()) != null) {
                    task.run();
                }
            }).start();
        }
    }
}

