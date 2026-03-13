package com.xiaxin.juc.thread.safe.atomic;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.atomic.N01_AtomicIntegerCase
 * @Author : SiTi
 * @Time : 2025-12-18 19:56:00
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */
public class U01_AtomicIntegerUse {

    public static void main(String[] args) {
        commonSkills();
    }

    // AtomicInteger
    private static void commonSkills() {
        AtomicInteger ai = new AtomicInteger(1);

        // 获取值
        System.out.println("ai.get()= " + ai.get());

        // 增加 指定的值
        System.out.println("ai.addAndGet(5)= " + ai.addAndGet(5));
        System.out.println("ai.get()= " + ai.get());

        // 比较 并且 设置, (比较值,新值): 当前值与比较值进行比较，若相同就会设置为新值，返回值：是否设置成功
        System.out.println("ai.compareAndSet(5, 5)= " + ai.compareAndSet(ai.get(), 5));
        System.out.println("ai.get()= " + ai.get());

        // 获取 并且 递增 1，先获取原值 再递增
        System.out.println("ai.getAndIncrement()= " + ai.getAndIncrement()); // ai.getAndDecrement();
        System.out.println("ai.get()= " + ai.get());
        // 递增 并且 获取 1. 先递增 再获取新值
        System.out.println("ai.incrementAndGet()= " + ai.getAndIncrement());
        System.out.println("ai.get()= " + ai.get());

        // 懒设置 1. 没 volatile 没有内存屏障, 无法保证可见性
        ai.lazySet(8);
        // 有 volatile 关键字，包装类可见性
        // ai.set(8);
        System.out.println("ai.lazySet(8)");
        System.out.println("ai.get()= " + ai.get());
    }
}

