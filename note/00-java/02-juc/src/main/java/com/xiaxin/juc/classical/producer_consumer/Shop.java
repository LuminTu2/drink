package com.xiaxin.juc.classical.producer_consumer;

import java.util.Queue;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.classical.producer_consumer.Shop
 * @Author : SiTi
 * @Time : 2025-12-19 15:44:14
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


public class Shop {
    public static void main(String[] args) {
        // 库房
        SharedQueue house = new SharedQueue();
        // 货物
        Queue<Goods> buffer = house.getBuffer();

        // 生产者
        for (int i = 0; i < 15; i++) {
            // 15 个生产者，生产 15 个商品
            Producer producer = new Producer(buffer);
            producer.start();
        }

        // 消费者
        Consumer consumer = new Consumer(buffer);
        consumer.start();

        Producer.useTime(10*1000);
        consumer.interrupt();
        System.out.println("关店打烊了....");
        System.out.println("整个生产-消费，可以看出线程 的先来先服务，后续阻塞在循环队列中.....");
    }
}

