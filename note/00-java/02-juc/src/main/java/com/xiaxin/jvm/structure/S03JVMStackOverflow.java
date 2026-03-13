package com.xiaxin.jvm.structure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

import java.util.Arrays;
import java.util.List;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.jvm.structure.S03JVMStackOver
 * @Author : SiTi
 * @Time : 2025-12-23 08:58:44
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe : java.lang.StackOverflowError
 * 默认: 33352次
 * -Xss256k: 3436次
 * ========================================================
 */

public class S03JVMStackOverflow {
    static class N01InfiniteRecursion {
        private static int counter = 0;

        public static void main(String[] args) {
            try {
                method1();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                System.out.println(counter);
            }
        }
        private static void method1() {
            counter++;
            method1();
        }
    }

    static class N01CircularRefernece {
        @Data
        static class  Employee {
            private String name;
            @JsonIgnore // 断开循环依赖 的某个节点，忽略掉该字段的 序列化
            private Department department;
        }
        @Data
        static class Department {
            private String name;
            private List<Employee> employees;
        }

        public static void main(String[] args) throws JsonProcessingException {
            Department d = new Department();
            d.setName("采购部");

            Employee e1 = new Employee();
            e1.setName("张三"); e1.setDepartment(d);

            Employee e2 = new Employee();
            e2.setName("李四"); e2.setDepartment(d);

            d.setEmployees(Arrays.asList(e1, e2));


            // {name: "采购部", employees: [name: "张三", "department": {name: "", employees: [....]}]}
            ObjectMapper mapper = new ObjectMapper();
            System.out.println(mapper.writeValueAsString(d));
        }
    }
}

