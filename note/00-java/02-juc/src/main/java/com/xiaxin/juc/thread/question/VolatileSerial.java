package com.xiaxin.juc.thread.question;

import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.Set;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.question.VolatileSerial
 * @Author : SiTi
 * @Time : 2025-12-09 17:38:41
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class VolatileSerial {
    static int x, y, a, b;
    public static void main(String[] args) throws InterruptedException {
        Set<String> resSet = new HashSet<>();
        for (int i = 0; i < 10_000; i++) {
            x = y = a = b = 0;
            Thread one = new Thread(() -> {
                a = y;  // 3.
                x = 1;  // 1.
            });
            Thread two = new Thread(() -> {
                b = x;  // 4.
                y = 1;  // 2.
            });
            one.start();
            two.start();
            one.join();
            two.join();

            String vals = "a = " + a + ", b = " + b;
            resSet.add(vals);
            System.out.println(vals);
        }
    }

}

