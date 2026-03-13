package com.xiaxin.jvm.use;

import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.List;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.use.U02SoftReference
 * @Author : SiTi
 * @Time : 2025-12-23 22:12:57
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

/**
 * 演示 软引用
 * -Xmx20m -XX:+PrintGCDetails -verbose:gc
 */
public class U02SoftReference {
    private static final int PIC_4MB = 1024 * 1024 * 4;

    static class N01StrongReference {
        public static void main(String[] args) {
            List<byte[]> list = new ArrayList<byte[]>();
            for (int i = 0; i < 10; i++) {
                list.add(new byte[PIC_4MB]);
            }
        }
    }

    static class N02SoftReference {
        public static void main(String[] args) {
            // list --> SoftReference --> byte[]
            List<SoftReference<byte[]>> list = new ArrayList();

            for (int i = 0; i < 5; i++) {
                SoftReference<byte[]> ref = new SoftReference<>(new byte[PIC_4MB]);
                list.add(ref);
                System.out.println(ref.get());
                System.out.println("list size: " + list.size());
            }
            System.out.println("循环结束: " + list.size());
            for (SoftReference<byte[]> ref : list) {
                System.out.println(ref.get());
            }
        }
    }

    static class N03SoftReferenceQueue {
        public static void main(String[] args) {
            List<SoftReference<byte[]>> list = new ArrayList();

            // 引用队列
            ReferenceQueue<byte[]> queue = new ReferenceQueue<>();

            for (int i = 0; i < 5; i++) {
                // 关联了引用队列，当软引用所关联的 byte[] 被回收时，软引用 会加入到 queue 中
                SoftReference<byte[]> ref = new SoftReference<>(new byte[PIC_4MB], queue);
                list.add(ref);
                System.out.println("i: " + i + ", list size: " + list.size());
            }
            // 从队列中获取无用的 软引用对象，并移除
            Reference<? extends byte[]> poll = queue.poll();
            while (poll != null) {
                list.remove(poll);
                poll = queue.poll();
            }
            System.out.println("最终结果: " + list.size());
            for (SoftReference<byte[]> ref : list) {
                System.out.println(ref.get());
            }
        }
    }
}

