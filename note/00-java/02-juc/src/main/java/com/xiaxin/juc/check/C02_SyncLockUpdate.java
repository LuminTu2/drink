package com.xiaxin.juc.check;

import ch.qos.logback.core.Layout;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.layouters.Layouter;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.check.C02_SyncLockUpdate
 * @Author : SiTi
 * @Time : 2025-12-20 14:54:39
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe : 使用 jdk 1.8 运行
 * ========================================================
 */

@SuppressWarnings("all")
public class C02_SyncLockUpdate {
    static class User {
        private String name = "LuminKu";
        private int age = 22;
    }
    private static void lockUpdateFlow() throws InterruptedException {

        User user_ = new User();
        System.out.println("1.无状态(001): -->" + ClassLayout.parseInstance(user_).toPrintable());

        /**
         * jvm 默认延时 4 秒 自动开启偏向锁，可通过 -XX:BiasedLockStartupDelay=0.取消延时
         * 如果不使用偏向锁，可通过 -XX:-UseBiasedLocking=false
         */

        Thread.sleep(5000);

        User user = new User();
        System.out.println("2. 启用偏向锁(101): -->" + ClassLayout.parseInstance(user).toPrintable());

        synchronized (user) {
            System.out.println("偏向锁(101): -->" + ClassLayout.parseInstance(user).toPrintable());
        }
        System.out.println("释放偏向锁(101): -->" + ClassLayout.parseInstance(user).toPrintable());

        new Thread(() -> {
            synchronized (user) {
                System.out.println("轻量级锁(00): -->" + ClassLayout.parseInstance(user).toPrintable());
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            System.out.println("释放轻量级锁(10): -->" + ClassLayout.parseInstance(user).toPrintable());
        }).start();
        Thread.sleep(500);
        new Thread(() -> {
            synchronized (user) {
                System.out.println("重量级锁(10): -->" + ClassLayout.parseInstance(user).toPrintable());
            }
            System.out.println("释放重量级锁(01): -->" + ClassLayout.parseInstance(user).toPrintable());
        }).start();

        Thread.sleep(1000);

        System.out.println("现在锁的状态(01): -->" + ClassLayout.parseInstance(user).toPrintable());

        Thread.sleep(1000);
        synchronized (user) {
            System.out.println("轻量级锁(00): -->" + ClassLayout.parseInstance(user).toPrintable());
        }
    }


    private static void noLockState() throws InterruptedException {
        User user_ = new User();
        System.out.println(ClassLayout.parseInstance(user_).toPrintable());

        Thread.sleep(5000);

        // 启用偏向锁 运行后(4s后)， 新创建的对象自动升级为 偏向锁，那怕么有 加 synchorized
        User user = new User();
        System.out.println(ClassLayout.parseInstance(user).toPrintable());
    }

    public static void main(String[] args) throws InterruptedException {
        // noLockState();
        lockUpdateFlow();
    }
}

