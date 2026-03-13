package com.xiaxin.jvm.diagnose;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.diagnose.D07StringTableOptimizeBuckets
 * @Author : SiTi
 * @Time : 2025-12-23 16:46:46
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

import java.util.UUID;

/**
 * -Xms400m -Xmx400m -XX:StringTableSize=20000 -XX:+PrintStringTableStatistics
 * 20000: 734 ms
 * 1009: 1019 ms
 */
public class D07StringTableOptimizeBuckets {
    public static void main(String[] args) {
        String token = null;
        long startTime = System.nanoTime();
        for (int i = 0; i < 40_0000; i++) {
            token = UUID.randomUUID().toString();
            token.intern();
        }
        System.out.println("cost: " + (System.nanoTime() - startTime) / 1_000_000 + " ms");
    }
}

