package com.xiaxin.juc.thread.safe;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@SuppressWarnings("all")
public class C01_ThreadNoSafe {
    public static Integer stock = 10000;
    static class SellGoods implements Runnable {
        @Override
        public void run() {
            if (stock > 0) {
                // 购买货物 stock = stock - 1
                stock--;
            }
        }
    }
    public static void main(String[] args) {
        ExecutorService threadPool = Executors.newCachedThreadPool();
        threadPool.execute(new SellGoods());

        SellGoods goods = new SellGoods();
        // 1000 个顾客购买商品 连续购买 10 次
        try {
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 1000; j++) {
                    threadPool.execute(goods);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            threadPool.shutdown();
        }
        log.info("剩余库存 stock = {}", stock);
    }
}
