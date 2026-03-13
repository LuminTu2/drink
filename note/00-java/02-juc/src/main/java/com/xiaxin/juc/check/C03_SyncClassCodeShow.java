package com.xiaxin.juc.check;

import java.util.concurrent.atomic.LongAdder;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.check.C03_SyncClassCodeShow
 * @Author : SiTi
 * @Time : 2025-12-20 15:34:44
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class C03_SyncClassCodeShow {
    private Integer counter = 10;
    public Integer incrementAndGet() {
        synchronized (this) {
            return ++counter;
        }
    }
    public static void main(String[] args) {
    }
}





