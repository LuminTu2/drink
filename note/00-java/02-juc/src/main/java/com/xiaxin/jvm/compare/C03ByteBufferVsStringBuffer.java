package com.xiaxin.jvm.compare;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.compare.C03ByteBufferVsStringBuffer
 * @Author : SiTi
 * @Time : 2025-12-23 18:29:09
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

/**
 * 视频: 88 M
 * 演示 ByteBuffer的高性能
 */
public class C03ByteBufferVsStringBuffer {
    static final String FROM = "C:\\Users\\Lenovo\\Videos\\Video\\全民解析网-全民在线解析-全网解析-免费解析.ts";
    static final String TO = "C:\\Users\\Lenovo\\Videos\\Video\\new.ts";
    static final int SIZE_1M = 1024 * 1024;

    public static void main(String[] args) {
        // 耗时: 93ms
        io();
        // 耗时: 53ms
        directBuffer();
    }

    private static void directBuffer() {
        long start = System.currentTimeMillis();
        try(FileChannel from = new FileInputStream(FROM).getChannel();
            FileChannel to = new FileOutputStream(TO).getChannel()) {
            ByteBuffer buffer = ByteBuffer.allocateDirect(SIZE_1M);
            while(true) {
                int len = from.read(buffer);
                if (len == -1) { break; }
                buffer.flip();
                to.write(buffer);
                buffer.clear();
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            long end = System.currentTimeMillis();
            System.out.println("nio 耗时: " + (end - start) + "ms");
        }
    }

    private static void io() {
        long start = System.currentTimeMillis();
        try(FileInputStream from = new FileInputStream(FROM);
            FileOutputStream to = new FileOutputStream(TO);) {
            byte[] buffer = new byte[SIZE_1M];
            while(true) {
                int len = from.read(buffer);
                if (len == -1) { break; }
                to.write(buffer, 0, len);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            long end = System.currentTimeMillis();
            System.out.println("io 耗时: " + (end - start) + "ms");
        }
    }
}

