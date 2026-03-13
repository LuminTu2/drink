package com.xiaxin.jvm.use;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.use.U01StringIntern
 * @Author : SiTi
 * @Time : 2025-12-23 15:20:07
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


public class U01StringIntern {
    public static void main(String[] args) {
        // 串池 ["ab", "a", "b"]
        String x = "ab";
        String s = new String("a") + new String("b");

        // 堆 new String("a") , new String("b"), new String("ab")
        // 将这个字符串对象尝试放入串池，如果有则并不会放入，如果没有则放入串池，会把串池中的对象返回
        String s2 = s.intern();
        // String x = "ab";

        System.out.println(x == s2);
        System.out.println(x == s);
    }
}

