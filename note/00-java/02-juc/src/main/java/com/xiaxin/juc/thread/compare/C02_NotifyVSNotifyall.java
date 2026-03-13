package com.xiaxin.juc.thread.compare;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class C02_NotifyVSNotifyall {
    static String lock = "notice";
    volatile static Boolean isLocked = false;
    public static void main(String[] args) throws InterruptedException {
        new Thread(() -> {
            synchronized (lock) {
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                System.out.println("Thread1-awake");
            }
        }).start();
        new Thread(() -> {
            synchronized (lock) {
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                System.out.println("Thread2-awake");
            }
        }).start();
        Thread.sleep(1000);
        System.out.println("开始唤醒 第一次");
        synchronized (lock) {
            // lock.wait(); 使用 lock.notify() 通知被 锁住的线程不确定
            lock.notify(); // 唤醒任意一个 线程 (lock锁住的线程)
            // lock.notifyAll(); // 同时唤醒所有 线程 (lock锁住的线程)
        }

        Thread.sleep(5000);
        System.out.println("开始唤醒 第二次");
        synchronized (lock) {
            lock.notify();
        }
    }
}