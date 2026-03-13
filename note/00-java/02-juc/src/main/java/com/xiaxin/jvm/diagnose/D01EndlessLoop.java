package com.xiaxin.jvm.diagnose;

import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.diagnose.DndlessLoop
 * @Author : SiTi
 * @Time : 2025-12-23 09:41:54
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


public class D01EndlessLoop {
    public static void main(String[] args) {
        new Thread(() -> {
            System.out.println("Thread-1");
            while(true){
            }
        }, "Thread").start();

        new Thread(() -> {
            System.out.println("Thread-2");
            try {
                TimeUnit.DAYS.sleep(1);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, "Thread-2").start();
        StringBuilder sb = new StringBuilder();
        new Thread(() -> {
            System.out.println("Thread-3");
            try {
                synchronized (sb) {
                    sb.wait();
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

    }
}

