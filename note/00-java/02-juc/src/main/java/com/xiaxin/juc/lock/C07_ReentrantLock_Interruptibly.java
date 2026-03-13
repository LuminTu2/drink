package com.xiaxin.juc.lock;

import lombok.extern.slf4j.Slf4j;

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

@Slf4j
@SuppressWarnings("all")
public class C07_ReentrantLock_Interruptibly {
    private static ReentrantLock lock = new ReentrantLock(false);

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new Thread(() -> {
           try {
               lock.lock();
               log.info("Thread1 获取锁");
               TimeUnit.SECONDS.sleep(5);
           } catch (InterruptedException e) {
               e.printStackTrace();
           } finally {
               if (lock.isHeldByCurrentThread()) {
                   lock.unlock();
               }
           }
        });
        Thread t2 = new Thread(() -> {
            try {
                lock.lockInterruptibly();
                log.info("Thread2 获得锁");
            } catch (InterruptedException e) {
                log.error("Thread2 在等待获取锁时，被打断....");
                log.info("Thread2 中断标志: {}", Thread.currentThread().interrupted());
                e.printStackTrace();
            } finally {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        });
        t1.start();
        Thread.sleep(1000);
        t2.start();
        t2.interrupt(); //
    }
}

