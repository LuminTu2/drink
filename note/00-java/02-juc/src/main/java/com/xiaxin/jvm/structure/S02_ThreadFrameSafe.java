package com.xiaxin.jvm.structure;


import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.structure.S02_ThreadFrameSafe
 * @Author : SiTi
 * @Time : 2025-12-23 08:40:21
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class S02_ThreadFrameSafe {
    public static void main(String[] args) throws InterruptedException {
        safe();
        unsafe();
        returnObj();
    }

    private static StringBuilder returnObj() {
        StringBuilder sb = new StringBuilder();
        sb.append(1);
        sb.append(2);
        sb.append(3);
        return sb;
    }

    private static void unsafe() throws InterruptedException {
        StringBuilder sb = new StringBuilder();
        append1(sb);
        new Thread(() -> {
            append1(sb);
        }).start();
        System.out.println(sb.toString());
    }

    private static void append1(StringBuilder sb) {
        sb.append(1);
        sb.append(2);
        sb.append(3);
    }

    private static void safe() {
        StringBuilder sb = new StringBuilder();
        append1(sb);
        System.out.println(sb.toString());
    }
}

