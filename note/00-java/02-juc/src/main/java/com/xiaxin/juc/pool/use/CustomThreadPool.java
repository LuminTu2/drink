package com.xiaxin.juc.pool.use;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.pool.use.CustomThreadPool
 * @Author : SiTi
 * @Time : 2025-12-08 16:30:03
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class CustomThreadPool {
    public static void main(String[] args) {
        test();
        new Thread(()->log.info(Thread.currentThread().getName()))
                .start();
    }

    /**
     * @author  LuminKu
     * @slogan  致敬大师，致敬未来的你
     */
    private static void test() {
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
                10,
                20,
                0L,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(10),
                Executors.defaultThreadFactory(),
                new ThreadPoolExecutor.AbortPolicy()
        );
        threadPoolExecutor.execute(() -> {
            log.info("执行...{}", Thread.currentThread().getName());
        });

        threadPoolExecutor.shutdown();
    }

    /**
     * @author  LuminKu
     * @slogan  致敬大师，致敬未来的你
     */
    // 异常处理
    private static void test2() {
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
                10,
                20,
                0L,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(10),
                r -> {
                    Thread thread = new Thread(r);
                    thread.setUncaughtExceptionHandler((t, e) -> {
                        log.error("出错了: " + e.getMessage(), e);
                        log.info("处理未捕获异常,进行兜底...保证线程出错后若没有捕获则自动中断当前线程(这一默认机制)");
                    });
                    return thread;
                },
                new ThreadPoolExecutor.AbortPolicy()
        );
        threadPoolExecutor.execute(() -> {
            log.info("执行...{}", Thread.currentThread().getName());
            try {
                int i = 1/0;
            } catch (Exception e) {
                log.error("自行捕获异常: " + e.getMessage(), e);
            }
            throw new RuntimeException("未捕获异常...");
        });

        threadPoolExecutor.shutdown();
    }

    // 线程池关闭
    private static void test3() {
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
                10,
                20,
                0L,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(10),
                Executors.defaultThreadFactory(),
                new ThreadPoolExecutor.AbortPolicy()
        );
        try {
            threadPoolExecutor.execute(() -> {
                while(true) {
                    if(Thread.interrupted()) {
                        break;
                    } else {
                        log.info("执行...{}", Thread.currentThread().getName());
                        try {
                            int i = 1/0;
                        } catch (Exception e) {
                            log.error("自行捕获异常: " + e.getMessage(), e);
                        }
                    }
                }
            });
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        } finally {
            // 完成 阻塞队列
            threadPoolExecutor.shutdown();
            // 忽略 阻塞队列
            threadPoolExecutor.shutdownNow();
        }
    }

}

