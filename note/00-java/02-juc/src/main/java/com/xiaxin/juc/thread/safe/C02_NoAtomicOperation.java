package com.xiaxin.juc.thread.safe;

import java.util.Arrays;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.C02_NoAtomicOperation
 * @Author : SiTi
 * @Time : 2025-12-17 16:29:45
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


public class C02_NoAtomicOperation {
    private int i = 0;

    public void add() {
        i++;
    }

    public static void main(String[] args) {
        for (int t = 0; t < 10; t++) {
            C02_NoAtomicOperation test = new C02_NoAtomicOperation();
            Thread[] threads = new Thread[10];
            for (int i = 0; i < 10; i++) {
                threads[i] = new Thread(() -> {
                    for (int k = 0; k < 1000; k++) {
                        test.add();
                    }
                });
                threads[i].start();
            }
            Arrays.stream(threads).forEach(th -> {
                try {
                    th.join();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            });

            System.out.println("第" + (t + 1) + "次执行结果:" + test.i);
        }
    }
}

