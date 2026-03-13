package com.xiaxin.juc.pool.use;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.*;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.pool.use.C03_CustomPoolCase
 * @Author : SiTi
 * @Time : 2025-12-16 16:46:01
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class C03_CustomPoolCase {
    public static void main(String[] args) {
        ThreadPoolExecutor poolExecutor = new ThreadPoolExecutor(
                10, 20, 0L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<Runnable>(10),
                Executors.defaultThreadFactory(),
                (r, executor) -> log.error("rejected.......") // 类似于 ThreadPoolExecutor.DiscardPolicy()
        );

        class WorkerTask implements Runnable {
            int i = 0;
            public WorkerTask(int i) { this.i = i; }
            public void run() {
                log.info("{}程序员做第{}个项目", Thread.currentThread().getName(), i);
                try { // 业务耗时 模拟
                    TimeUnit.SECONDS.sleep(3);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        // 一共有 50 个工作任务等待处理
        try {
            for (int i = 1; i <= 50; i++) {
                poolExecutor.execute(new WorkerTask(i));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            poolExecutor.shutdown();
        }
        log.info("任务提交完成....");
    }
}

