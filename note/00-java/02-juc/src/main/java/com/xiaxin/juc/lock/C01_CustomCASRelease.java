package com.xiaxin.juc.lock;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.lock.C01_CustomCASRelease
 * @Author : SiTi
 * @Time : 2025-12-18 21:40:39
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class C01_CustomCASRelease {
    // Atomic 原子操作的 底层实现
    static AtomicInteger stock = new AtomicInteger(10000);
    static class StockSeller implements Runnable {
        @Override
        public void run() { // synchotized 阻塞
            int oldValue;
            int newValue;
            do {  // 自旋锁
                oldValue = stock.get();
                newValue = oldValue - 1;
                // stock.set(newValue);
            } while (!stock.compareAndSet(oldValue, newValue)); // CAS
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ExecutorService threadPool = Executors.newCachedThreadPool();
        StockSeller seller = new StockSeller();
        try {
            for (int i = 0; i < 10000; i++) {
                threadPool.execute(seller);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            threadPool.awaitTermination(2, TimeUnit.SECONDS);
            threadPool.shutdown();
        }
        System.out.println("剩余量 stock: " + stock.get());
    }
}

