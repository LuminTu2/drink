package com.xiaxin.juc.pool.use;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.pool.use.C02_ShutDownPoolCase
 * @Author : SiTi
 * @Time : 2025-12-16 11:36:18
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("All")
public class C02_ShutDownPoolCase {

    static class ShutdownCase {
        public static void main(String[] args) throws InterruptedException {
            class Task implements Runnable {
                int cid;
                Task(int cid) {this.cid = cid;}
                @Override
                public void run() {
                    log.info("{}办理第{}桌业务", cid, Thread.currentThread().getName());
                }
            }

            // 1. 固定大小的线程池
            ExecutorService threadPool = Executors.newFixedThreadPool(5);

            // 10 用户请求
            try {
                for (int i = 0; i < 10; i++) {
                    int finalI = i;
                    threadPool.execute(new Task(finalI));
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                // 关闭线程池：之后不会接受任务，新来的会触发拒绝策略
                // 不会立刻终止已经接受的任务（正在执行+阻塞队列），会等待所有任务执行完毕后 才会正常关闭
                threadPool.shutdown();
                // threadPool.execute(() -> log.info("新来一位顾客:"));

                // 等待线程关闭，阻塞后续当前线程 代码
                threadPool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
                log.info("主线程等待线程池执行任务结束....");
            }

            // 判断线程池 是否 真正"终止"了，并且代表线程已经 执行完毕
            log.info("threadPool:" + threadPool.isTerminated());

            log.info("主线程退出...");
        }
    }

    static class ShutdownNowCase {
        public static void main(String[] args) throws InterruptedException {
            class Task implements Runnable {
                int cid;
                Task(int cid) {this.cid = cid;}
                @Override
                public void run() {
                    log.info("{}办理第{}桌业务", cid, Thread.currentThread().getName());
                }
            }

            // 1. 固定大小的线程池
            ExecutorService threadPool = Executors.newFixedThreadPool(5);

            // 10 用户请求
            try {
                for (int i = 0; i < 10; i++) {
                    int finalI = i;
                    threadPool.execute(new Task(finalI));
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                // 关闭线程池：之后不会接受任务，新来的会触发拒绝策略
                // 不会立刻终止正在被线程执行的任务（正在线程被线程处理的任务），会等待 正在执行任务的线程 执行完毕后 才会正常关闭（彻底关闭）
                threadPool.shutdownNow();
                // threadPool.execute(() -> log.info("新来一位顾客:"));

                // 等待线程关闭，阻塞后续当前线程 代码
                threadPool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
                log.info("主线程等待线程池执行任务结束....");
            }

            // 判断线程池 是否 真正"终止"了，并且代表线程已经 执行完毕
            log.info("threadPool:" + threadPool.isTerminated());

            log.info("主线程退出...");
        }
    }
}

