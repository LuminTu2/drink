package com.xiaxin.juc.thread.compare;

import lombok.extern.slf4j.Slf4j;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.compare.S01StartAndRun
 * @Author : SiTi
 * @Time : 2025-12-15 11:56:07
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


@Slf4j
public class S01StartAndRun {
    public static void main(String[] args) {
        log.info("1.start...");
        Thread thread = new Thread(() -> {
            log.info("2.执行" + Thread.currentThread().getName());
        });
        thread
            // .run(); // 同步执行
            .start(); // 异步执行
        thread.setName("Luminku");

        log.info("3.finish...");
    }
}

