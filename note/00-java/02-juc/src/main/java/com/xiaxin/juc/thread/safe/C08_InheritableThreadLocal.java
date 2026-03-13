package com.xiaxin.juc.thread.safe;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.C08_InheritableThreadLocal
 * @Author : SiTi
 * @Time : 2025-12-18 15:46:52
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class C08_InheritableThreadLocal {
    static class I01_NoInheritableThreadLocal {
        public static void main(String[] args) throws InterruptedException {
            ThreadLocal<String> sharedInfo = new ThreadLocal<>();
            sharedInfo.set("锚定效应");
            Thread thread = new Thread(() -> {
                System.out.println("thread1 读取 sharedInfo: " + sharedInfo.get());
            });
            thread.start();
            thread.join();
        }
    }
    static class I02_InheritableThreadLocal {
        public static void main(String[] args) throws InterruptedException {
            InheritableThreadLocal<String> sharedInfo = new InheritableThreadLocal<>();
            sharedInfo.set("锚定效应");
            Thread thread = new Thread(() -> {
                System.out.println("thread1 读取 sharedInfo: " + sharedInfo.get());
                sharedInfo.set(null);
            });
            thread.start();
            thread.join();
            System.out.println("是否改变: " + sharedInfo.get());
            sharedInfo.remove();
        }
    }

    static class I02_ChangeInheritableThreadLocal {
        public static void main(String[] args) throws InterruptedException {
            InheritableThreadLocal<String> sharedInfo = new InheritableThreadLocal<>();
            sharedInfo.set("锚定效应");

            ExecutorService threadPool = Executors.newFixedThreadPool(10);
            for (int i = 0; i < 10; i++) {
                // 第 6 个任务 开始设置新的值
                if (i == 5) {
                    sharedInfo.set(null);
                }
                threadPool.execute(() -> {
                    System.out.println(Thread.currentThread().getName() + "获取 sharedInfo: " + sharedInfo.get());
                });
                TimeUnit.MILLISECONDS.sleep(400);
            }

            threadPool.shutdown();
            TimeUnit.SECONDS.sleep(1);
            System.out.println("是否改变: " + sharedInfo.get());
            sharedInfo.remove();
        }
    }
}

