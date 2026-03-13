package com.xiaxin.juc.classical.producer_consumer;

import java.util.Queue;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.classical.producer_consumer.Consumer
 * @Author : SiTi
 * @Time : 2025-12-19 15:07:24
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

public class Consumer extends Thread {
    private Queue<Goods> queue;
    public Consumer(Queue<Goods> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        // 消费者需要 持续的 购买商品
        while (true) {

            // 保证整个消费的过程 是线程安全的
            synchronized (queue) {
                // 如果队列为空，消费者随眠，可以通知通知消费者继续生成
                if (queue.isEmpty()) {
                    System.out.println("当前队列为空...通知生产者生成商品...");
                    try {
                        queue.wait();
                    } catch (InterruptedException e) {
                        // 出现异常需要唤醒(生产者、消费者)
                        queue.notify();
                        throw new RuntimeException(e);
                    } finally {
                    }
                } else {
                    // 队列不为空，消费 需要进行消费
                    // 消费用时 模拟
                    Producer.useTime(200);
                    Goods goods = queue.poll();
                    System.out.println("消费者购买商品: " + goods + " --> 库存: "+ queue.size());
                    // 通知生产者生产，可以继续生产了
                    queue.notify();
                }
            }
            if (Thread.interrupted()) {
                // 消费通道已关闭，先通知 顾客不用 再 等了，打烊啦
                queue.notify();
                break;
            }
        }
    }
}

