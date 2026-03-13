package com.xiaxin.juc.lock;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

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
public class C09_ReentrantLock_ReadWrite {
    private static ReentrantReadWriteLock readWriteLock = new ReentrantReadWriteLock(true);
    // 读取
    private static ReentrantReadWriteLock.ReadLock readLock = readWriteLock.readLock();
    // 写锁
    private static ReentrantReadWriteLock.WriteLock writeLock = readWriteLock.writeLock();

    private static void read() {
        readLock.lock();
        try {
            log.info("readLock, 正在读取内容....");
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            log.info("释放读锁...");
            readLock.unlock();
        }
    }
    private static void write() {
        writeLock.lock();
        try {
            log.info("writeLock, 正在写内容....");
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            log.info("释放写锁...");
            writeLock.unlock();
        }
    }

    public static void main(String[] args) {
        new Thread(() -> {
            read();
        }, "Thread-1").start();
        new Thread(() -> {
            read();
        }, "Thread-2").start();
        new Thread(() -> {
            write();
        }, "Thread-3").start();
        new Thread(() -> {
            read();
        }, "Thread-4").start();
    }
}

