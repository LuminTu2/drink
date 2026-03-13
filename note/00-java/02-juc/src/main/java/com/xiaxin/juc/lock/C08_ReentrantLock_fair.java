package com.xiaxin.juc.lock;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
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
public class C08_ReentrantLock_fair {
    // 默认 false，非公平锁
    private static ReentrantLock unfairorfairlock = new ReentrantLock(true);
    private static int counter = 0;
    static class T extends Thread {
        public T(String name) { super(name); }
        public void run() {
            for (int i = 0; i < 4; i++) {
                unfairorfairlock.lock();
                try {
                    log.info(this.getName() + "获得锁!");
                } finally {
                    if (unfairorfairlock.isHeldByCurrentThread()) {
                        unfairorfairlock.unlock();
                    }
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        T t1 = new T("thread-1");
        T t2 = new T("thread-2");
        T t3 = new T("thread-3");
        t1.start(); t2.start(); t3.start();
        t1.join(); t2.join(); t3.join();
    }
}

