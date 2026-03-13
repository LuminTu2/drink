package com.xiaxin.juc.pool.use;

import lombok.extern.slf4j.Slf4j;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.pool.use.InterruptThread
 * @Author : SiTi
 * @Time : 2025-12-08 22:02:47
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class InterruptThread {
    public static void main(String[] args) {
        test();
    }

    private static void test() {
        Thread thread = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                // 每隔 1s 将时间片清除
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    // 出现 InterruptedException 会清除中断标记 flase
                    e.printStackTrace();
                    // 再次加上中断标记
                    Thread.currentThread().interrupt(); // true
                }
                // 如果中断的标记未 true
                // 获取 线程中断标记， 并且会清除标记
                log.info("flag: {}", Thread.currentThread().isInterrupted());
                if (Thread.interrupted()) {
                    log.info("flag: {}", Thread.currentThread().isInterrupted());
                    break;
                }
            }
        });
        thread.start();
        // 只是通知线程需要中断，线程不会立马中断，只是给线程做个标记，给线程打了个中断标记
        thread.interrupt();
        // thread.stop();
    }
}

