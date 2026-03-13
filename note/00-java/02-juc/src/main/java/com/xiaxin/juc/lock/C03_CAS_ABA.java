package com.xiaxin.juc.lock;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicStampedReference;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.lock.C03_CAS_ABA
 * @Author : SiTi
 * @Time : 2025-12-18 23:24:00
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe : 版本号 法
 * ========================================================
 */

@SuppressWarnings("all")
public class C03_CAS_ABA {
    public static void main(String[] args) {
        // 张三金额
        AtomicInteger balance = new AtomicInteger(1000);
        System.out.println("(A) 张三余额: " + balance.get());

        // 财富发 3000 工资
        Integer newValue = balance.addAndGet(3000);
        balance.compareAndSet(balance.get(), newValue);
        System.out.println("(B) 财务发300工资: " + balance.get());

        // 妻子取 3000 工资
        newValue = balance.addAndGet(-3000);
        balance.compareAndSet(balance.get(), newValue);
        System.out.println("(A) 妻子取3000工资: " + balance.get());

        // 张三查工资
        if (balance.get() > 3000) {
            newValue = balance.addAndGet(-3000);
            System.out.println("张三美滋滋: " + balance.get());
        } else {
            System.out.println("张三找财务麻烦: " + balance.get());
        }
    }
}

@SuppressWarnings("all")
class C03_CAS_ABA_Release {
    public static void main(String[] args) {
        // 张三金额
        AtomicStampedReference<Double> balance = new AtomicStampedReference<Double>(100.0, 0);

        System.out.println("(A) 张三余额: " + balance.getReference());

        // 财富发 3000 工资
        Double newValue = balance.getReference() + 3000.0;
        balance.compareAndSet(balance.getReference(), newValue, balance.getStamp(), balance.getStamp() + 1);
        System.out.println("(B) 财务发300工资: " + balance.getReference());

        // 妻子取 3000 工资
        newValue = balance.getReference() - 3000.0;
        balance.compareAndSet(balance.getReference(), newValue, balance.getStamp(), balance.getStamp() + 1);
        System.out.println("(A) 妻子取3000工资: " + balance.getReference());

        // 张三查工资
        if (balance.getReference() > 3000) {
            System.out.println("张三美滋滋: " + balance.getReference());
        } else {
            if (balance.getStamp() == 1) {
                System.out.println("张三找财务麻烦...");
            } else {
                System.out.println("张三找妻子麻烦...");
            }
        }
    }
}

