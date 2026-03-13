package com.xiaxin.jvm.diagnose;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.diagnose.D09GcRoots
 * @Author : SiTi
 * @Time : 2025-12-23 21:08:39
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 演示 GcRoots
 */
public class D09GcRoots {
    public static void main(String[] args) throws IOException {
        List<Object> list = new ArrayList<Object>();
        list.add("a");
        list.add("b");
        System.out.println(1);
        System.in.read();

        list = null;
        System.out.println(2);
        System.in.read();
        System.out.println("end...");
    }
}

