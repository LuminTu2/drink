package com.xiaxin.juc.thread.compare;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.compare.S01WaitAndSleep
 * @Author : SiTi
 * @Time : 2025-12-19 10:46:55
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


public class S01WaitAndSleep {
    static class C01Synchronized {
        public static final Object monitor = new Object();
        public static void main(String[] args) throws InterruptedException {
            System.out.println("开始");
            Thread.sleep(1000);
            System.out.println("先睡眠 1s");

            synchronized (monitor) {
                monitor.wait(2000);
            }

            System.out.println("等待 2s");
        }
    }

    static class C01ReleaseLock {
        public static final Object monitor = new Object();
        public static void main(String[] args) throws InterruptedException {
            new Thread(() -> {
                synchronized (monitor) {
                    System.out.println("子线程开始执行...");
                    try {
                        // Thread.sleep(5000);
                        monitor.wait(5000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }).start();

            Thread.sleep(1000);
            synchronized (monitor) {
                System.out.println("主线程开始执行......");
            }

        }
    }

    static class C03Notify {
        public static final Object monitor = new Object();
        public static void main(String[] args) throws InterruptedException {
            new Thread(() -> {
                synchronized (monitor) {
                    System.out.println("子线程1开始执行...");
                    try {
                        monitor.wait();
                        System.out.println("被唤醒...");
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }).start();

            new Thread(() -> {
                synchronized (monitor) {
                    System.out.println("子线程2开始执行...");
                    try {
                        monitor.wait(20*1000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }).start();

            Thread.sleep(1000);
            synchronized (monitor) {
                System.out.println("主线程开始执行......");
                // monitor.notify();
                monitor.notifyAll();
            }
        }
    }

    static class C04Notify {
        public static final Object monitor = new Object();
        public static void main(String[] args) throws InterruptedException {
            Thread mainThread = Thread.currentThread();

            new Thread(() -> {
                System.out.println("maidThread state: " + mainThread.getState());
            }).start();

            synchronized (monitor) {
                 // monitor.wait(10*1000);
            }
            // Thread.sleep(10 * 1000);  // TIMED_WAITING
            mainThread.join(2 * 1000); // TIMED_WAITING
        }
    }
}

