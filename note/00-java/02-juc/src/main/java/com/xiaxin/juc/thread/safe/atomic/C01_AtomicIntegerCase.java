package com.xiaxin.juc.thread.safe.atomic;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.atomic.C01_AtomicIntegerCase
 * @Author : SiTi
 * @Time : 2025-12-18 16:47:57
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class C01_AtomicIntegerCase {
    // 库存
    static AtomicInteger stock = new AtomicInteger(10000);
    static class StockRunnable implements Runnable {
        @Override
        public void run() {
            if (stock.get() > 0 ) {
                // 购买 stock = stock - 1;
                stock.decrementAndGet();
            }
        }
    }
    public static void main(String[] args) throws InterruptedException {
        ExecutorService threadPool = Executors.newCachedThreadPool();
        StockRunnable sell = new StockRunnable();
        try {
            for (int i = 0; i < 10000; i++) {
                threadPool.execute(sell);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            threadPool.shutdown();
        }
        threadPool.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("剩余库存 stock: " + stock.get());
    }
}

