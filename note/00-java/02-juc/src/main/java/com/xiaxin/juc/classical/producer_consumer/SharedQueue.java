package com.xiaxin.juc.classical.producer_consumer;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.classical.producer_consumer.SharedQueue
 * @Author : SiTi
 * @Time : 2025-12-19 15:01:29
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe : 生产者与消费者问题的英文全称为Producer-consumer problem，其常见的英文简称是PC problem。‌
 * 该问题也常被称为 bounded-buffer problem，但PC problem是更广泛使用的缩写形式。
 * ========================================================
 */

@RequiredArgsConstructor
public class SharedQueue {
    // 声明队列 最大长度
    public final static int MAX_SIZE = 10;
    // private Queue<Goods> buffer = new LinkedBlockingQueue<>(MAX_SIZE);
    private Queue<Goods> buffer = new LinkedList<>();

    public Queue<Goods> getBuffer() {
        return buffer;
    }
}

