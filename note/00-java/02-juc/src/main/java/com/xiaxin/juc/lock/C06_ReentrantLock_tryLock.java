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
public class C06_ReentrantLock_tryLock {
    private static ReentrantLock lock = new ReentrantLock(false);

    static class T extends Thread {
        public T(String name) { super(name); }
        @Override
        public void run() {
            try {
                log.info("尝试获取锁");
                if (lock.tryLock(4, TimeUnit.SECONDS)) { // tryLock() 尝试获取锁，如果锁被占用，返回 false，没有占用返回 true，指定获取锁的等待时间
                    log.info("获得锁");
                    // 获取到锁后，休眠 2 秒
                    TimeUnit.SECONDS.sleep(2);
                } else {
                    log.warn("获取锁失败");
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            } finally {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        T t1 = new T("t1");
        T t2 = new T("t2");
        T t3 = new T("t3");
        t1.start(); t2.start(); t3.start();
    }
}

