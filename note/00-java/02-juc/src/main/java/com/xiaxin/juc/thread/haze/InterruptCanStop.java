package com.xiaxin.juc.thread.haze;

import lombok.extern.slf4j.Slf4j;

import java.util.Date;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.haze.InterruptCanStop
 * @Author : SiTi
 * @Time : 2025-12-15 16:53:56
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


@Slf4j
public class InterruptCanStop {
    public static void main(String[] args) {
        Thread task = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                // 每隔 1s 将时间片清除，与计算机组成原理所讲的“中断方式调度任务指令” 设计理念 一致
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    // 当出现 InterruptedException 时，会将中断标记清除及置为 false
                    // (相当于将休眠的线程立马激活->以异常的方式激活:同理可以理解 Thread.interrupted() 不会出现异常，提前将中断标记置为false)
                    log.error(e.getMessage());
                    // 再次加上 中断标记 置为 true
                    Thread.currentThread().interrupt();
                }

                // 如果中断的标记为 true
                // 仅仅获取 获取线程 中断标记
                log.info("thread interrupted: {}", Thread.currentThread().isInterrupted());
                // 获取线程 中断标记，并会清理标记，重新设置为 false
                if (Thread.interrupted()) {
                    log.info("thread interrupted: {}", Thread.currentThread().isInterrupted());
                    break; // return ; 慎用
                }
                // 定时监控 系统性能指标
                log.info("定时监控: {}", i);
            }
        });
        task.start();
        // 只是通知线程需要中断，线程不会立马中断，指示给该线程做个标记 true
        task.interrupt();
        log.info("executed interrupt...");
    }
}

