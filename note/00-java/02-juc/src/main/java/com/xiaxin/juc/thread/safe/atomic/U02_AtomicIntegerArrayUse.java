package com.xiaxin.juc.thread.safe.atomic;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.atomic.C01_AtomicIntegerCase
 * @Author : SiTi
 * @Time : 2025-12-18 16:47:57
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class U02_AtomicIntegerArrayUse {
    public static void main(String[] args) {
        aia();
    }

    private static void aia() {
        int arr[] = new int[] {0,1,2,3,4};
        AtomicIntegerArray aia = new AtomicIntegerArray(arr);

        System.out.println("aia.getAndSet(0, 3)");
        aia.getAndSet(0, 1);
        // 经过拷贝了
        System.out.println("aia.get(0) = " + aia.get(0));
        System.out.println("arr[0] = " + arr[0] );

        System.out.println("aia.compareAndSet(1, 1, 2)");
        aia.compareAndSet(1, 1, 2);
        System.out.println("aia.get(1) = " + aia.get(1));
    }
}

