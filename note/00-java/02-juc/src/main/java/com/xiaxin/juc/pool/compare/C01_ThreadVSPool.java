package com.xiaxin.juc.pool.compare;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.pool.compare.C01_ThreadVSPool
 * @Author : SiTi
 * @Time : 2025-12-15 23:39:28
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * @Slogan: 致敬大师，致敬未来的你
 * ========================================================
 */

@Slf4j
public class C01_ThreadVSPool {
    public static void main(String[] args) throws InterruptedException {
        threadCase();
        threadPool();
        noThread();
    }
    // 线程的方式
    static void threadCase() throws InterruptedException {
        Long start = System.currentTimeMillis();
        Random random = new Random();
        List<Integer> list = new ArrayList<Integer>();
        for (int i = 0; i < 100000; i++) {
            Thread thread = new Thread(() -> {
               list.add(random.nextInt(100));
            });
            thread.start();
            thread.join();
        }
        log.info("耗时: {}ms" , System.currentTimeMillis() - start);
        log.info("大小: {}", list.size());
    }
    // 2.线程池方式
    static void threadPool() throws InterruptedException {
        Long start = System.currentTimeMillis();
        Random random = new Random();
        List<Integer> list = new ArrayList<>();
        ExecutorService service = Executors.newSingleThreadExecutor();
        for (int i = 0; i < 100000; i++) {
            service.execute(() -> {
                list.add(random.nextInt(100));
            });
        }
        service.shutdown();
        service.awaitTermination(1, TimeUnit.HOURS);
        log.info("耗时: {}ms" , System.currentTimeMillis() - start);
        log.info("大小: {}", list.size());
    }

    // 3.不创建新线程的情况
    static void noThread() throws InterruptedException {
        Long start = System.currentTimeMillis();
        Random random = new Random();
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 100000; i++) {
            list.add(random.nextInt(100));
        }
        log.info("耗时: {}ms" , System.currentTimeMillis() - start);
        log.info("大小: {}", list.size());
    }

}

