package com.xiaxin.juc.thread.safe;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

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


public class C03_NoVisibilityQuestion {
   static Boolean always = true;
   static Boolean o = true;
   public static void main(String[] args) throws InterruptedException {
       // 线程 1
       Thread thread = new Thread(() -> {
           while (always) {
               // 注意 不能输出 System.out.println("执行....");
               if (Thread.currentThread().isInterrupted()) {
                   System.out.println("子线程中断....");
                   break;
               }
           }
       }); thread.start();
       TimeUnit.SECONDS.sleep(2);

       // 线程 2
       always = false;
       System.out.println("always is false");

       TimeUnit.SECONDS.sleep(2);
       thread.interrupt();
       TimeUnit.SECONDS.sleep(2);
       System.out.println("thread interrupted: " + thread.isInterrupted());
       System.out.println("主线程结束....");
   }
}

class S02_NoVisibilityQuestionSynchorized {
    static Boolean always = true;
    static Boolean o = true;
    public static void main(String[] args) throws InterruptedException {
        // 线程 1
        Thread thread = new Thread(() -> {
            while (always) {
                 synchronized (always) {
                     if (Thread.currentThread().isInterrupted()) {
                         System.out.println("子线程中断....");
                     }
                 }
            }
        }); thread.start();
        TimeUnit.SECONDS.sleep(2);

        // 线程 2
        always = false;
        System.out.println("always is false");

        TimeUnit.SECONDS.sleep(2);
        System.out.println("thread interrupted: " + thread.isInterrupted());
        System.out.println("主线程结束....");
    }
}

class S03_NoVisibilityQuestionOutPrint {
    static Boolean always = true;
    static Boolean o = true;
    public static void main(String[] args) throws InterruptedException {
        // 线程 1
        Thread thread = new Thread(() -> {
            while (always) {
                try {
                    Thread.sleep(500);
                    System.out.println("子线程执行中.... out.println 中的 synchronized(this), always: " + always);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }); thread.start();
        TimeUnit.SECONDS.sleep(2);

        // 线程 2
        always = false;
        System.out.println("always is false");

        TimeUnit.SECONDS.sleep(2);
        System.out.println("thread interrupted: " + thread.isInterrupted());
        System.out.println("主线程结束....");
    }
}

class S03_NoVisibilityQuestionVolatitle {
    static volatile Boolean always = true;
    static Boolean o = true;
    public static void main(String[] args) throws InterruptedException {
        // 线程 1
        Thread thread = new Thread(() -> {
            while (always) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }); thread.start();
        TimeUnit.SECONDS.sleep(2);

        // 线程 2
        always = false;
        System.out.println("always is false");

        TimeUnit.SECONDS.sleep(2);
        System.out.println("thread interrupted: " + thread.isInterrupted());
        System.out.println("主线程结束....");
    }
}




