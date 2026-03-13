package com.xiaxin.jvm.diagnose;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.diagnose.D03HeapAnalyze
 * @Author : SiTi
 * @Time : 2025-12-23 10:26:51
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


public class D03HeapAnalyze {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("1....");
        Thread.sleep(30 * 1000);
        // 1M 堆内存空间
        byte[] array = new byte[1024 * 1024 * 10];
        System.out.println("2....");
        Thread.sleep(30 * 1000);
        array = null;
        System.out.println("3....");
        Thread.sleep(30 * 1000);
    }
}

