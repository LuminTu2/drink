package com.xiaxin.jvm.diagnose;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.diagnose.D10GCDemo
 * @Author : SiTi
 * @Time : 2025-12-24 10:17:19
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

import java.util.ArrayList;

/**
 * -Xms20m -Xmx20M -Xmn10M -XX:+UseSerialGC -XX:+PrintGCDetails -verbose:gc
 */
public class D10GCDemo {
    public static final int _512KB = 512 * 1024;
    private static final int _1MB = 1024 * 1024;
    public static final int _6MB = 6 * _1MB;
    public static final int _7MB = 7 * _1MB;
    public static final int _8MB = 8 * _1MB;

    public static void main(String[] args) throws InterruptedException {
        new Thread(() -> {
            ArrayList<byte[]> list = new ArrayList<>();
            list.add(new byte[_8MB]);
            list.add(new byte[_8MB]);
        }, "Thread-1").start();

        System.out.println("主线程 sleep....");
        Thread.sleep(1000);
        System.out.println("主线程 end....");
    }
}

