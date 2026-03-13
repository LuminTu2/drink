package com.xiaxin.jvm.diagnose;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.diagnose.D05MethodAreaOverflow
 * @Author : SiTi
 * @Time : 2025-12-23 11:59:14
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe : jdk 1.8
 * ========================================================
 */


//import jdk.internal.org.objectweb.asm.ClassWriter;
//import jdk.internal.org.objectweb.asm.Opcodes;

/**
 * 类加载器，自定义加载 类的二进制字节码 (编译，加载)
 * 演示 元空间内存溢出
 * -XX:MaxMetaspaceSize=8m
 */
//public class D05MethodAreaOverflow extends ClassLoader {
//
//    public static void main(String[] args) {
//        int j = 0;
//        try {
//            D05MethodAreaOverflow d = new D05MethodAreaOverflow();
//            for (int i = 0; i < 10000; i++) {
//                // 生成类的 二进制字节码
//                ClassWriter cw = new ClassWriter(0);
//                // 类的版本号, public, 类名, 包名, 父类, 实现接口名称
//                cw.visit(Opcodes.V1_8, Opcodes.ACC_PRIVATE, "Class" + i,
//                        null, "java/lang/Object", null);
//                // 生成类 的二进制字节码
//                byte[] classCode = cw.toByteArray();
//                // 触发类的的加载
//                d.defineClass("Class" + i, classCode, 0, classCode.length);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    /**
//     * jdk 1.6
//     * 演示 永久代 内存溢出
//     * -XX:MaxPermGenSize=8m
//     */
//    static class PermOverflow extends ClassLoader {
//        public static void main(String[] args) {
//            int j = 0;
//            try {
//                PermOverflow d = new PermOverflow();
//                for (int i = 0; i < 10000; i++) {
//                    // 生成类的 二进制字节码
//                    ClassWriter cw = new ClassWriter(0);
//                    // 类的版本号, public, 类名, 包名, 父类, 实现接口名称
//                    cw.visit(Opcodes.V1_6, Opcodes.ACC_PRIVATE, "Class" + i,
//                            null, "java/lang/Object", null);
//                    // 生成类 的二进制字节码
//                    byte[] classCode = cw.toByteArray();
//                    // 触发类的的加载
//                    d.defineClass("Class" + i, classCode, 0, classCode.length);
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//}

