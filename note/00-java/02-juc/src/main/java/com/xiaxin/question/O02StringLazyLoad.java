package com.xiaxin.question;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.question.O02StringLazyLoad
 * @Author : SiTi
 * @Time : 2025-12-23 15:04:40
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


public class O02StringLazyLoad {
    public static void main(String[] args) {
        int x = args.length;    // x: 0 args: {}
        System.out.println(x);  // 字符串个数

        System.out.println("1");
        System.out.println("2");
        System.out.println("3");
        System.out.println("4");
        System.out.println("5");
        System.out.println("6");
        System.out.println("7");
        System.out.println("8");
        System.out.println("9");

        System.out.println(x); // 字符串个数
        System.out.println("0");
        System.out.println("1");
        System.out.println("2");
        System.out.println("3");
        System.out.println("4");
        System.out.println("5");
        System.out.println("6");
        System.out.println("7");
        System.out.println("8");
        System.out.println("9");
        System.out.println("0");
        System.out.println(x); // 字符串个数
    }
}

