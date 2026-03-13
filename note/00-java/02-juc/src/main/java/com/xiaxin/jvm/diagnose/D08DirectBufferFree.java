package com.xiaxin.jvm.diagnose;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.diagnose.D08DirectBufferFree
 * @Author : SiTi
 * @Time : 2025-12-23 19:57:02
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

/**
 * -XX:+DisableExplicitGC 下面这个方法无效,禁用这个方法
 * System.gc(); full gc显示垃圾回收
 */

/**
public class D08DirectBufferFree {
    static int _1GB = 1024 * 1024 * 1024;
    public static void main(String[] args) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocateDirect(_1GB);
        System.out.println("分配完毕...");
        System.in.read();
        System.out.println("开始释放....");
        buffer = null;
        System.gc();
        System.in.read();
    }

    static class N01UnsafeFree {
        public static void main(String[] args) throws IOException {
            Unsafe unsafe = getUnsafe();
            // 申请内存 返回开始 地址
            long base = unsafe.allocateMemory(_1GB);
            unsafe.setMemory(base, _1GB, (byte) 0);

            System.in.read();

            // 释放内存
            unsafe.freeMemory(base);
            System.in.read();
        }
        public static Unsafe getUnsafe() {
            try {
                Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                theUnsafe.setAccessible(true);
                Unsafe unsafe = (Unsafe) theUnsafe.get(null);
                return unsafe;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
*/