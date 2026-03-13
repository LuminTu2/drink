package com.xiaxin.jvm.compare;

import java.util.ArrayList;
import java.util.List;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.compare.C03StringVsStringTable
 * @Author : SiTi
 * @Time : 2025-12-23 18:04:37
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

/**
 * 演示 大量重复字符串，入池还是入堆 选择
 * -XX:StringTableSize=200000 -XX:+PrintStringTableStatistics
 * -Xss500m -Xmx500m -XX:+PrintStringTableStatistics -XX:StringTableSize=200000
 */
public class C03StringVsStringTable {
    static class StringStore {
        public static void main(String[] args) {
            List<String> list = new ArrayList<String>();
            for (int i = 0; i < 10; i++) {
                long start = System.nanoTime();
                String token = null;
                for (int j = 0; j < 40_0000; j++) {
                    token = String.valueOf(j);
                    list.add(token);
                }
                System.out.println("cost: " + (System.nanoTime() - start) / 1_000_000 + " ms");
            }
        }
    }
    static class StringTableStore {
        public static void main(String[] args) {
            List<String> list = new ArrayList<String>();
            for (int i = 0; i < 10; i++) {
                long start = System.nanoTime();
                String token = null;
                for (int j = 0; j < 40_0000; j++) {
                    token = String.valueOf(j);
                    list.add(token.intern()); // 入池
                }
                System.out.println("cost: " + (System.nanoTime() - start) / 1_000_000 + " ms");
            }
        }
    }
}

