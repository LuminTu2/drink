package com.xiaxin.juc.thread.create;

import lombok.extern.slf4j.Slf4j;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.create.S01CreateThread
 * @Author : SiTi
 * @Time : 2025-12-15 11:22:20
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class S01CreateThread {
    // 1. 实现 Runnable 接口，推荐使用（类可以实现多个接口）
    static class MyRunnable implements Runnable {
        @Override
        public void run() {
            log.info("1.线程Runnable");
        }
    }

    // 2. 继承 Thread 类 重写 run()方法
    static class MyThread extends Thread {
        @Override
        public void run() {
            // 线程执行的 任务 代码...
            log.info("2.线程Thread");
        }
    }

    // 3.
    public static void main(String[] args) throws InterruptedException {

        // 1. 通过继承 Thread 重新 run()方法
        MyThread myThread = new MyThread();
        myThread.start();   // 开启异步线程

        // 2. 实现 Runnable 接口
        Thread thread = new Thread(new MyRunnable());
        thread.start();

        // 3. new Runnable 匿名内部类 + Lambda 表达式（Runnable是一种函数式接口）
        new Thread(()->log.info("3.匿名内部类:new Ruuable..."))
                .start();

        // 4. new Thread 匿名内部类
        new Thread() {
            public void run() {
                log.info("4.匿名内部类:new Thread...");
            }
        }.start();

        log.info("主线程-启动线程...");
        log.info("异步执行....");
    }
}

