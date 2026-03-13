package com.xiaxin.jvm.structure;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.structure.S05DirectMemoryOverflow
 * @Author : SiTi
 * @Time : 2025-12-23 19:27:27
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * 演示 直接内存 溢出
 */
public class S05DirectMemoryOverflow {
    static final int SIZE_100M = 1024 * 1024 * 100;

    public static void main(String[] args) {
        List<ByteBuffer> buffers = new ArrayList<ByteBuffer>();
        int i = 0;
        try {
            while (true) {
                ByteBuffer buffer = ByteBuffer.allocateDirect(SIZE_100M);
                buffers.add(buffer);
                i++;
            }
        } catch (Exception e) {
            System.out.println(i);
            e.printStackTrace();
        }
        /**
         * 方法区是 JVM 规范:
         * 1) jdk6 对方法区的实现称为 永久代
         * 2) jdk8 对方法区的实现称为 元空间
         */
    }
}

