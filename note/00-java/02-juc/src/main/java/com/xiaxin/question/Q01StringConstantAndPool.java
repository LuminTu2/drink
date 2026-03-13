package com.xiaxin.question;

/**
 * ========================================================
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.question.Q01StringConstantAndPool
 * @Author : SiTi
 * @Time : 2025-12-23 14:18:08
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class Q01StringConstantAndPool {
    public static void main(String[] args) {
        String s1 = "a";
        String s2 = "b";
        String s3 = "a" + "b";  // "ab"
        String s4 = s1 + s2;    // new String("ab")
        String s5 = "ab";
        String s6 = s4.intern();

        // 问
        System.out.println(s3 == s4); // false
        System.out.println(s3 == s5); // true
        System.out.println(s3 == s6); // true

        String x2 = new String("c") + new String("d");
        String x1 = "cd";   // "cd"
        x2.intern();

        // 问，如果调换了【最后两行代码】的位置呢(true)，如果是jdk1.6呢(false)
        System.out.println(x1 == x2);   // false
    }
}

