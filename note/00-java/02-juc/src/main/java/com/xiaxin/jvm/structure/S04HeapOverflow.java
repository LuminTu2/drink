package com.xiaxin.jvm.structure;

import java.util.ArrayList;
import java.util.List;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.structure.S04HeapOverflow
 * @Author : SiTi
 * @Time : 2025-12-23 10:15:24
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe : java.lang.OutOfMemoryError
 * 默认：532254060 loop(5亿) 4Gb
 * -Xmx8m: 540217 loop(10万)
 * ========================================================
 */


public class S04HeapOverflow {
    public static void main(String[] args) {
        int i = 0;
        try {
            List<String> list = new ArrayList();
            String content = "hello";
            while (true) {
                list.add(content);
                i++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            System.out.println("i: " + i);
        }
    }
}

