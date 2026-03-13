package com.xiaxin.juc.thread.safe.atomic;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.concurrent.atomic.AtomicReference;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.safe.atomic.U03_AtomicReferenceUse
 * @Author : SiTi
 * @Time : 2025-12-18 20:17:25
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */

@SuppressWarnings("all")
public class U03_AtomicReferenceUse {
    public static void main(String[] args) {
        User user = new User("Tom", 23);
        AtomicReference<User> atomicUserRef = new AtomicReference<User>(user);
        // atomicUserRef.set(user);

        System.out.println("atomicUserRef.get() = " + atomicUserRef.get());

        User updateUser = new User("Jerry", 22);
        atomicUserRef.compareAndSet(user, updateUser); // new User("Tom", 23)
        System.out.println("atomicUserRef.compareAndSet(new User(\"Tome\", 23), updateUser);");

        System.out.println("atomicUserRef.get() = " + atomicUserRef.get());
    }

    @Data
    @AllArgsConstructor
    static class User {
        private String name;
        private int age;
    }
}

