package com.xiaxin.juc.thread.question;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.*;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.pool.question.C3_ExecuteVSSubmit
 * @Author : SiTi
 * @Time : 2025-12-16 14:19:04
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("All")
public class C3_ExecuteVSSubmit {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        ExecutorService threadPool = Executors.newFixedThreadPool(5);

        // 一、参数、返回值
        // 1. execute 方法：Executor: void execute(Runnable command);
        threadPool.execute(() -> log.info("execute 执行线程....."));

        // 2 submit 方法：ExecutorService:
        // 2.1 Future<?> submit(Runnable task);
        threadPool.submit(() -> log.info("submit 执行线程....."));

        // 2.2 <T> Future<T> submit(Callable<T> task);
        Future<String> future = threadPool.submit(() -> {
            log.info("submit 执行线程.....");
            return "callback";
        });
        String res = future.get();
        log.info("执行结果: {}", res);

        // 2.3 <T> Future<T> submit(Runnable task, T result);
        Integer value = -1;
        Future<Integer> future2 = threadPool.submit(()->{
            log.info("提前指定返回值，在子线程中无法处理 返回值");
        }, value);
        Integer res2 = future2.get();
        log.info("res2: {}", res2);

        // 3. 为什么 execute 也可以执行带返回值的线程
        FutureTask<Integer> futureTask = new FutureTask<>(() -> {
            log.info("也可以执行带返回值的线程");
            return 5;
        });
        threadPool.submit(futureTask);
        Integer result = futureTask.get();
        log.info("execute返回值: {}", result);

        // 二、异常
        // 1. execute 会在子线程中抛出异常，在主线程捕捉不到
        try {
            threadPool.execute(()->{
                int a = 1 / 0;
            });
        } catch (Exception e) {
            log.info("exeute() 抛出异常 捕捉成功....");
            e.printStackTrace();
        }
        // 2. submit 不会在子线程中抛出异常，而是将异常占时保存，等调用 Future.get()方法时才会抛出，可以在主线程中捕获到，处理异常更统一
        try {
            Future<Integer> submit = threadPool.submit(() -> {
                int a = 1 / 0;
                return 1;
            });
            // 延迟 抛出异常 submit.get();
        } catch (Exception e) {
            log.info("submit() 抛出异常 捕捉成功....");
            e.printStackTrace();
        }

        threadPool.shutdown();
    }
}

