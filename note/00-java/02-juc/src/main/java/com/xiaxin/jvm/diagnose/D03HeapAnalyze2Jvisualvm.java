package com.xiaxin.jvm.diagnose;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.diagnose.D03HeapAnalyze
 * @Author : SiTi
 * @Time : 2025-12-23 10:26:51
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


public class D03HeapAnalyze2Jvisualvm {
    public static void main(String[] args) throws InterruptedException {
        List<Student> students = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            students.add(new Student());
        }
        TimeUnit.MINUTES.sleep(10);
    }
    static class Student {
        public byte[] big = new byte[1024 * 1024];
    }
}

