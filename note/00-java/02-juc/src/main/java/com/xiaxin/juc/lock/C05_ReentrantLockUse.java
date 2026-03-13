package com.xiaxin.juc.lock;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.lock.C05_ReentrantLockUse
 * @Author : SiTi
 * @Time : 2025-12-19 20:53:21
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe : 3 步骤使用 ReentrantLock : new、lock、unlock 使用顺序，否则报错
 * ReentrantLock 更加灵活，手动显示地 加锁和释放锁     Java实现， 锁粒度更细
 *  必须要手动 释放锁，最好在解锁前 lock.isHeldByCurrentThread()，适用于动态 释放锁场景
 * synchorized 使用简单，隐式 加锁和释放锁           jvm实现 C++
 * ========================================================
 */

@SuppressWarnings("all")
public class C05_ReentrantLockUse {
    private static Integer stock = 10000;
    // 1. 创建 ReentrantLock 对象
    private static ReentrantLock lock = new ReentrantLock();

    static class StockRunnable implements Runnable {
        @Override
        public /* synchronized */ void run() {
            try {
                lock.lock(); // 加锁
                stock--;
            } finally {
                // 当前线程是否 持有锁(是否 lock())
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();  // 释放锁
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ExecutorService threadPool = Executors.newCachedThreadPool();
        StockRunnable seller = new StockRunnable();
        try {
            for (int i = 0; i < 10000; i++) {
                threadPool.execute(seller);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            threadPool.shutdown();
        }
        threadPool.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("剩余库存 stock = " + stock);
    }
}

