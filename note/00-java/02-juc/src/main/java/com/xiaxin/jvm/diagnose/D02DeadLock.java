package com.xiaxin.jvm.diagnose;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.diagnose.D02DeadLock
 * @Author : SiTi
 * @Time : 2025-12-23 09:52:35
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


public class D02DeadLock {
    static Object A = new Object();
    static Object B = new Object();
    public static void main(String[] args) throws InterruptedException {
        new Thread(() -> {
            synchronized (A) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                synchronized (B) {
                    System.out.println("获得了 a 和 b资源...");
                }
            }
        }).start();

        Thread.sleep(1000);
        new Thread(() -> {
            synchronized (B) {
                synchronized (A) {
                    System.out.println("获得了 b 和 a资源...");
                }
            }
        }).start();
    }
}

