package com.xiaxin.jvm.compare;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.compare.C01StringTableLocation
 * @Author : SiTi
 * @Time : 2025-12-23 16:14:58
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

import java.util.ArrayList;
import java.util.List;

/**
 * 演示 StringTable 位置
 * jdk8 设置: -Xmx10m -XX:-UseGCOverheadLimit
 * jdk6 设置: -XX:MaxPermSize=10m
 */
public class C01StringTableLocation {
    public static void main(String[] args) {
        List<String> list = new ArrayList<String>();
        int i = 0;
        try {
            for (int j = 0; j < 260000; j++) {
                list.add(String.valueOf(j).intern());
                i++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            System.out.println(i);
        }
    }
}

