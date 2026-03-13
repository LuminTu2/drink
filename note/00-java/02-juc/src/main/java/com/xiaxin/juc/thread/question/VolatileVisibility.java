package com.xiaxin.juc.thread.question;

import lombok.extern.slf4j.Slf4j;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.question.VolatileVisibility
 * @Author : SiTi
 * @Time : 2025-12-08 23:04:17
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class VolatileVisibility {
    public static boolean initFlag = false;
    public static void main(String[] args) throws InterruptedException {
        new Thread(() -> {
            log.info("waitting data...");
            while (!initFlag) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            log.info("handle data...");
        }).start();
        Thread.sleep(2000);

        new Thread(() -> {prepareData();}).start();
    }

    public static void prepareData() {
        log.info("preparing data...");
        initFlag = true;
        log.info("preparing data finished...");
    }
}

