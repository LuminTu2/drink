package com.xiaxin.juc.classical.producer_consumer;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.classical.producer_consumer.AutoIncrement
 * @Author : SiTi
 * @Time : 2025-12-19 15:23:10
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


public class AutoIncrement {
    private static Integer id;
    private synchronized static Integer getId() {
        return ++id;
    }
}

