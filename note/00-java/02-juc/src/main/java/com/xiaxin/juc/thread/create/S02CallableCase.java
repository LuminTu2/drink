package com.xiaxin.juc.thread.create;

import lombok.extern.slf4j.Slf4j;

import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.create.S02CallableCase
 * @Author : SiTi
 * @Time : 2025-12-15 23:00:58
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


@Slf4j
public class S02CallableCase {
    public static void main(String[] args) {
        // 第一步：创建 Callable 实现类的实例，并实现 cal 方法
        class Task implements Callable<Integer> {
            @Override
            public Integer call() throws Exception {
                return new Random().nextInt();
            }
        }
        // 第二步：创建 Callable 实现类的实例
        Task task = new Task();

        // 第三步：使用 FutureTask 类来包装 Callable对象，可以换件匿名对象
        FutureTask<Integer> futureTask = new FutureTask<>(() -> {
            log.info("子线程运行中....");
            TimeUnit.SECONDS.sleep(2);
            return 5;
        });
        // 第四步：使用 FutureTask 对象作为 Thread 对象的 target 创建、并启动新线程
        new Thread(futureTask).start();
        log.info("启动成功...");
        try {
            // FutureTask 的 get()哥哥会自动阻塞，直到 得到 任务执行执行结果为止
            // 第五步：调用 futureTask 对象的get()方法获取子线程执行结束后的返回值
            Integer result = futureTask.get();
            log.info("主线程 获取 子线程 执行完后的 返回值: {}", result);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}

