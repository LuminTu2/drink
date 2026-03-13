package com.xiaxin.juc.check;

import org.openjdk.jol.info.ClassLayout;

import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.check.C01_SyncLevelStateCheck
 * @Author : SiTi
 * @Time : 2025-12-19 17:22:48
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class C01_SyncLevelStateCheck {
    static class T {
        Integer age = 0xFFFFFF; // 16,777,215
    }

    // 无锁
    static void noLock() {
        T t = new T();
        System.out.println(ClassLayout.parseInstance(t).toPrintable());
    }

    // 偏向锁
    static void biasedLock() throws InterruptedException {
        Thread.sleep(5000); // 否则为 轻量锁
        T t = new T();
        synchronized (t) {
            System.out.println(ClassLayout.parseInstance(t).toPrintable());
        }
    }
    static void biasedDoubleLock() throws InterruptedException {
        Thread.sleep(5000); // 否则为 轻量级锁
        T t = new T();
        synchronized (t) {
            System.out.println(ClassLayout.parseInstance(t).toPrintable());
        }
        synchronized (t) {
            System.out.println(ClassLayout.parseInstance(t).toPrintable());
        }
    }

    // 轻量级锁
    static void lightweightLock() throws InterruptedException {
        // Thread.sleep(5000);
        T t = new T();
        synchronized (t) {
            System.out.println("Main = " + ClassLayout.parseInstance(t).toPrintable());
        }

        Thread t1 = new Thread(() -> {
            synchronized (t) {
                System.out.println("Thread = " + ClassLayout.parseInstance(t).toPrintable());
            }
        });
        t1.start();
        t1.join();
        System.out.println("End = " + ClassLayout.parseInstance(t).toPrintable());
    }

    // 重量级锁
    static void weightLock() throws InterruptedException {
        T t = new T();
        Thread t1 = new Thread(() -> {
            synchronized (t) {
                System.out.println("Thread1 = " + ClassLayout.parseInstance(t).toPrintable());
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        Thread t2 = new Thread(() -> {
            synchronized (t) {
                System.out.println("Thread2 = " + ClassLayout.parseInstance(t).toPrintable());
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        t1.start(); t2.start();
        t1.join(); t2.join();
        // 升级为 重量级 的锁, 之后没办法进行锁降级，会一直使用重量级锁
        TimeUnit.SECONDS.sleep(2);
        System.out.println("End = " + ClassLayout.parseInstance(t).toPrintable());
    }


    public static void main(String[] args) throws InterruptedException {
        // noLock();
        biasedLock();
        // biasedDoubleLock();
        // lightweightLock();
        // weightLock();
    }
}

