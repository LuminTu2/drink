package com.xiaxin.juc.classical.producer_consumer;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.classical.producer_consumer.Producer
 * @Author : SiTi
 * @Time : 2025-12-19 15:15:00
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe : 临界资源 queue
 * ========================================================
 */


public class Producer extends Thread {
    private Queue<Goods> queue;

    private static AtomicInteger generateID = new AtomicInteger(0);
    private static synchronized Integer generateID() {
        return generateID.addAndGet(1);
    }

    public Producer(Queue<Goods> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        // 保证生产者在整个 过程中是线程安全的
        synchronized (queue) {
            // 1. 判断当前队列长度 是否小于最大长度 注: 必须是小于，如果等于 就相当于满了
            if (queue.size() < SharedQueue.MAX_SIZE) {
                // 2. 小于，生产者 可以继续生产 商品了
                // 2.1 生产商品 再 放入 队列 中
                Goods goods = new Goods(generateID().toString(),
                        new Random().nextDouble() * 100, LocalDateTime.now());
                queue.add(goods);
                // 生产商品 耗时 模拟
                useTime(300);
                System.out.println("生产者生产了商品: " + goods.getName() + " --> 当前队列长度: " + queue.size());
                // 通知消费者，商品有货了
                queue.notify();
            } else {
                System.out.println("当前队列为已满...通知消费者产者 购买商品...");
                try {
                    queue.wait();
                } catch (InterruptedException e) {
                    // 通知消费者消费，同时如果出现异常尝试唤醒生产者
                    queue.notify();
                    throw new RuntimeException(e);
                } finally {
                }
            }
        }
    }

    public static void useTime(long spendTime)  {
        try {
            TimeUnit.MILLISECONDS.sleep(spendTime);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}

