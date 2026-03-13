package com.xiaxin.jvm.structure;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.structure.S01_FramesDemo
 * @Author : SiTi
 * @Time : 2025-12-23 08:25:31
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class S01_FramesDemo {
    public static void main(String[] args) {
        method1();
    }

    private static void method1() {
        method2();
    }

    private static void method2() {
        System.out.println("Hello World!");
    }
}

