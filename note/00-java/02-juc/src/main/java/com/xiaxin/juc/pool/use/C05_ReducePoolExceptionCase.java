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
public class C05_ReducePoolExceptionCase {
    // 默认情况下，会抛直接出异常，两个阶段 第一阶段(task.run()抛出异常)，第二阶段(thread中默认没有异常捕获，而是直接抛出导致子线程结束)
    // 第二阶段捕获，类似于主线程中从一开始到代码结束都在 try{}中， main { try{ 所有代码 } catch { 处理 } }
    static class I01_ExceptionDefaultHandle {
        public static void main(String[] args) {
            ExecutorService threadPool = Executors.newSingleThreadExecutor();
            threadPool.execute(() -> {
                log.info("任务出现异常啦....");
                int i = 1 / 0;
                log.info("后续处理.....");
            });
            threadPool.shutdown();
        }
    }
    // 线程池中运行的线程 出现错误，定义一个统一的异常捕获处理策略，但发现异常的线程 仍然会被销毁，再重现创建一个
    static class I02_ExceptionCustomHandle {
        public static void main(String[] args) throws InterruptedException, ExecutionException {
            ExecutorService threadPool = new ThreadPoolExecutor(
                    1, 1, 0L, TimeUnit.SECONDS,
                    new ArrayBlockingQueue<>(1),
                    new ThreadFactory() {
                        @Override
                        public Thread newThread(Runnable r) {
                            Thread thread = new Thread(r);
                            thread.setUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                                @Override
                                public void uncaughtException(Thread t, Throwable e) {
                                    log.error("捕获到异常: {}", e.getStackTrace().toString());
                                    log.info("处理未捕获异常,进行兜底...保证线程出错后若没有捕获则自动中断当前线程(这一默认机制)");
                                }
                            });
                            return thread;
                        }
                    }
            );

            threadPool.execute(() -> {
                log.info("任务出现异常啦....");
                int i = 1 / 0;
                log.info("后续处理.....");
            });
            threadPool.shutdown();
        }
    }
}

