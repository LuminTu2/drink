package com.xiaxin.juc.lock;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.lock.C04_Synchorized_ReLock
 * @Author : SiTi
 * @Time : 2025-12-19 20:43:29
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class C04_Synchorized_ReLock {
    private static int counter;
    public static final Object objectLockA = new Object();

    public static void main(String[] args) {
        new Thread(() -> {
            relock();
        }, "AAA").start();
    }

    private static void relock() {
        synchronized (objectLockA) {
            if (counter == 3) {
                return ;
            } else {
                counter++;
                System.out.println("上锁 " + counter + "次");
                relock();
            }
        }
    }
}

