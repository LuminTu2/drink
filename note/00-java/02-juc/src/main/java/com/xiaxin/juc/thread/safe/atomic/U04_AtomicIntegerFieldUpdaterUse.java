package com.xiaxin.juc.thread.safe.atomic;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.atomic.U04_AtomicIntegerFieldUpdaterUse
 * @Author : SiTi
 * @Time : 2025-12-18 20:26:52
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class U04_AtomicIntegerFieldUpdaterUse {
    @Data
    @AllArgsConstructor
    static class User4 {
        private String name;
        public volatile int age; // 必须 public 公开 、volatile 可见的
    }

    public static void main(String[] args) {
        // 创建原子更新器，并设置需要更新的对象类和对象的属性
        AtomicIntegerFieldUpdater<User4> auser = AtomicIntegerFieldUpdater
                .newUpdater(User4.class, "age");

        // 设置 Alice 的年龄是 18 岁
        User4 alice = new User4("Alice", 18);
        // Alice 长一岁，但是仍然会输出旧的年龄
        System.out.println(auser.getAndDecrement(alice));

        // 输出 Alice 现在的年龄
        System.out.println(auser.getAndIncrement(alice));
    }
}

