package com.xiaxin.juc.thread.safe;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.C07_ThreadLocalSolve
 * @Author : SiTi
 * @Time : 2025-12-18 15:02:07
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class C07_ThreadLocalSolve {
    static ThreadLocal<User> user = new ThreadLocal<User>();

    public static void main(String[] args) throws InterruptedException {
        Thread LiHua = new Thread(() -> {
            user.set(new User("LiHua", 23));
            User liHua = user.get();
            System.out.println(liHua);
        });
        Thread Tom = new Thread(() -> {
            user.set(new User("Tom", 22));
            User tom = user.get();
            System.out.println(tom);
        });
        LiHua.start();
        Tom.start();
        Tom.join();
        LiHua.join();
    }

}

class I2_ThreadLocalOOM {
    // vm options: -Xms25m -Xmx25m
    static ThreadLocal<Info1M> user = new ThreadLocal<Info1M>();
    public static void main(String[] args) throws InterruptedException {
        ExecutorService threadPool = Executors.newFixedThreadPool(30);
        for (int i = 0; i < 30; i++) {
            threadPool.execute(() -> {
                // new Info1M(); // 垃圾回收机制 -> 可以自动回收
                user.set(new Info1M());
                user.remove();
            });
            TimeUnit.SECONDS.sleep(1);
        }
        threadPool.shutdown();
    }
}
class Info1M {
    public int id = 0;
    public byte[] desc = new byte[1024 * 1024];
}

@Data
@AllArgsConstructor
class User {
    private String name;
    private int age;
}
