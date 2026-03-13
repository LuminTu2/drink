package com.xiaxin.juc.lock;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.lock.C01_OptimismAndPessimismUse
 * @Author : SiTi
 * @Time : 2025-12-18 22:00:58
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class C01_OptimismAndPessimismUse {
    // 1. ======== 乐观锁的调用方式
    // 保证多个线程使用的 是同一个 AtomicInteger
    void optimism() {
        AtomicInteger atomicInteger = new AtomicInteger();
        atomicInteger.getAndIncrement();
    }

    // 2. ======= 悲观锁的调用方式
    public synchronized void task() {
        // 加锁后的业务逻辑....
    }
    // 保证多个线程使用的是同一个 lock 对象的前提下
    ReentrantLock lock = new ReentrantLock();
    public void pessimism() {
        lock.lock();
        try {
            // 操作同步资源
        } finally {
            lock.unlock();
        }
    }

    static class T3 {
        volatile int number = 0;
        // 读取
        public int getNumber() {
            return number;
        }
        // 写入加入锁保证原子性
        public synchronized void setNumber(int number) {
            this.number = number;
        }

        // 2. ===
        AtomicInteger atomicInteger = new AtomicInteger();
        public int getAtomicInteger() {
            return atomicInteger.get();
        }
        public void setAtomicInteger(int atomicInteger) {
            this.atomicInteger.set(atomicInteger);
        }
    }

    static class T4 {
        public static void main(String[] args) {
            AtomicInteger atomicInteger = new AtomicInteger(5);
            System.out.println(atomicInteger
                    .compareAndSet(5, 2020) + "\t" + atomicInteger.get());
            System.out.println(atomicInteger
                    .compareAndSet(5, 1024) + "\t" + atomicInteger.get());
            atomicInteger.getAndIncrement();
        }
    }

}

