package com.xiaxin.juc.thread.safe;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.C05_FinalSolve
 * @Author : SiTi
 * @Time : 2025-12-18 14:47:32
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class C06_LocalVariableSolve {
    // 只可读 变量
    static final Integer GAO_KAO_SCORE = 750;
    public static void main(String[] args) throws InterruptedException {
        Thread LiHua = new Thread(() -> {
            Integer score = 650;
            System.out.println("LiHua 分数: " + score);
        });
        Thread Tom = new Thread(() -> {
            Integer score = 660;
            System.out.println("Tom 分数: " + score);
        });
        LiHua.start();
        Tom.start();
        Tom.join();
        LiHua.join();
    }
}

