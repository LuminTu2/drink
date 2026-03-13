package com.xiaxin.juc.classical.producer_consumer;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.classical.producer_consumer.Goods
 * @Author : SiTi
 * @Time : 2025-12-19 15:04:04
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Data
@AllArgsConstructor
public class Goods {
    private String name;
    private Double price;
    private LocalDateTime createTime;

}

