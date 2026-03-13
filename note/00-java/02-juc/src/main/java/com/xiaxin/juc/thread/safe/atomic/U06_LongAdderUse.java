package com.xiaxin.juc.thread.safe.atomic;

import java.util.concurrent.atomic.LongAccumulator;
import java.util.concurrent.atomic.LongAdder;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.atomic.U06_LongAdderUse
 * @Author : SiTi
 * @Time : 2025-12-18 20:36:43
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class U06_LongAdderUse {
    public static void main(String[] args) throws InterruptedException {
        la();
        case01();
        System.out.println("finishly calculated....");
    }

    private static void la() {
        // 默认无参 构造函数，默认 从 0 开始
        LongAdder adder = new LongAdder(); // adder.add(10);

        adder.increment();
        System.out.println("adder.longValue() = " + adder.longValue());

        // 初始值 0，(y, x) = (上一次结果, 当前所运算的 x)
        LongAccumulator accumulator = new LongAccumulator((y, x) -> (x + y) * (x - y), 0);

        accumulator.accumulate(1); // 1 * 1 = 1
        accumulator.accumulate(2); // 3 * 1 = 3
        accumulator.accumulate(4); // 7 * 1 = 7

        System.out.println("accumulator.longValue() = " + accumulator.get());
        System.out.println("accumulator.longValue() = " + accumulator.longValue());
    }

    private static void case01() throws InterruptedException {
        LongAccumulator acc = new LongAccumulator(Long::sum, 0L);
        Thread class01 = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                acc.accumulate(i);
            }
        });
        Thread class02 = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                acc.accumulate(i);
            }
        });
        class01.start(); class02.start();
        class01.join(); class02.join();
        System.out.println("accumulate total: " + acc.longValue());
        System.out.println("calculate total: " + (99 + 0) * 100);
    }
}

