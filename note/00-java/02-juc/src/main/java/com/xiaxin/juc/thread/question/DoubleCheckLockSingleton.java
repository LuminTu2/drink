package com.xiaxin.juc.thread.question;

import lombok.extern.slf4j.Slf4j;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.question.DoubleCheckLockSingleton
 * @Author : SiTi
 * @Time : 2025-12-09 21:11:19
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@Slf4j
@SuppressWarnings("all")
public class DoubleCheckLockSingleton {
    private static volatile DoubleCheckLockSingleton instance;
    private DoubleCheckLockSingleton() {}

    // DCL，双重检测锁
    public static DoubleCheckLockSingleton getInstance() {
        /**
         *     MONITORENTER
         *    L0
         *     LINENUMBER 28 L0
         *     GETSTATIC com/xiaxin/juc/question/DoubleCheckLockSingleton.instance : Lcom/xiaxin/juc/question/DoubleCheckLockSingleton;
         *     IFNONNULL L7
         *    L8
         *     LINENUMBER 29 L8
         *     NEW com/xiaxin/juc/question/DoubleCheckLockSingleton
         *     DUP
         *     INVOKESPECIAL com/xiaxin/juc/question/DoubleCheckLockSingleton.<init> ()V
         *     PUTSTATIC com/xiaxin/juc/question/DoubleCheckLockSingleton.instance : Lcom/xiaxin/juc/question/DoubleCheckLockSingleton;
         *    L7
         *     LINENUMBER 31 L7
         *    FRAME APPEND [java/lang/Object]
         *     ALOAD 0
         *     MONITOREXIT
         */
        if (instance == null) {
            synchronized (DoubleCheckLockSingleton.class) {
                if (instance == null) {
                    instance = new DoubleCheckLockSingleton();
                }
            }
        }
        return instance;
    }

    public static void main(String[] args) {
        DoubleCheckLockSingleton singleton = DoubleCheckLockSingleton.getInstance();
    }
}

