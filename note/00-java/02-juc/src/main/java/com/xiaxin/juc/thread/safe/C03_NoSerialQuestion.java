package com.xiaxin.juc.thread.safe;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.C03_NoSerialQuestion
 * @Author : SiTi
 * @Time : 2025-12-17 23:11:42
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class C03_NoSerialQuestion {
    // 可能不会发生
    static class I01_InstructionReordering {
        static String serialName = null;
        static Boolean isInit = false;
        static AtomicInteger count = new AtomicInteger(0);

        public static void main(String[] args) throws InterruptedException {
            for (int i = 0; i < 100000; i++) {
                isInit = false;
                serialName = null;
                // Thread-1
                Thread thread1 = new Thread(() -> {
                   serialName = new String("serial1");  // 语句 1
                   isInit = true;   // 语句 2
                });
                Thread thread2 = new Thread(() -> {
                    if (isInit) {
                        doSomething();
                    }
                });
                thread1.start(); thread2.start();
                thread1.join(); thread2.join();
            }
            System.out.println("count:" + count.get());
        }
        static void doSomething() {
            if (serialName == null) {
                System.out.println("serialName:" + serialName);
                count.getAndIncrement();
                throw new RuntimeException("serial name is null");
            } else {
                // System.out.println("serialName:" + serialName);
            }
        }
    }

    static class I01_InstructionReorderingSynchorized {
        static String serialName = null;
        static Boolean isInit = false;
        static AtomicInteger count = new AtomicInteger(0);

        public static void main(String[] args) throws InterruptedException {
            for (int i = 0; i < 10000; i++) {
                isInit = false;
                serialName = null;
                // Thread-1
                Thread thread1 = new Thread(() -> {
                    synchronized (isInit) {
                        serialName = new String("serial1");  // 语句 1
                        isInit = true;   // 语句 2
                    }
                });
                Thread thread2 = new Thread(() -> {
                    synchronized (isInit) {
                        if (isInit) {
                            doSomething();
                        }
                    }
                });
                thread1.start();
                thread2.start();

                thread1.join();
                thread2.join();
            }
            System.out.println("count:" + count.get());
        }
        static void doSomething() {
            if (serialName == null) {
                System.out.println("serialName:" + serialName);
                count.getAndIncrement();
                throw new RuntimeException("serial name is null");
            } else {
                // System.out.println("serialName:" + serialName);
            }
        }
    }

    static class I01_InstructionReorderingVolatile{
        static String serialName = null;
        static volatile Boolean isInit = false;
        static AtomicInteger count = new AtomicInteger(0);

        public static void main(String[] args) throws InterruptedException {
            for (int i = 0; i < 100000; i++) {
                isInit = false;
                serialName = null;
                // Thread-1
                Thread thread1 = new Thread(() -> {
                    serialName = new String("serial1");  // 语句 1
                    isInit = true;   // 语句 2
                });
                Thread thread2 = new Thread(() -> {
                    if (isInit) {
                        doSomething();
                    }
                });
                thread1.start(); thread2.start();
                thread1.join(); thread2.join();
            }
            System.out.println("count:" + count.get());
        }
        static void doSomething() {
            if (serialName == null) {
                System.out.println("serialName:" + serialName);
                count.getAndIncrement();
                throw new RuntimeException("serial name is null");
            } else {
                // System.out.println("serialName:" + serialName);
            }
        }
    }

}

