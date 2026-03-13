package com.xiaxin.juc.thread.use;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

/**
 * ========================================================
 *
 * @Project: 00-java
 * @Version: 1.0.0
 * @class : com.xiaxin.juc.thread.use.S01CommonCase
 * @Author : SiTi
 * @Time : 2025-12-15 14:52:06
 * @IDE: IntelliJ IDEA 2024.1 - Interpreter: JDK 1.8
 * @Describe :
 * ========================================================
 */


@Slf4j
public class S01CommonCase {
    static class SleepCase {
        public static void main(String[] args) {
            log.info("1. start...");
            Thread thread = new Thread(() -> {
                try {
                    log.info("2. wait-sleep: 10,000ms...");
                    Thread.sleep(10000);
                    String threadName = Thread.currentThread().getName();
                    log.info("3. continue...");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
            thread.start();
            thread.setName("LuminKu");
            log.info("4. finished...");
        }
    }

    static class InterruptCase {
        public static void main(String[] args) {
            log.info("1. start...");
            Thread thread = new Thread(() -> {
                try {
                    log.info("2. wait-sleep: 10,000ms...");
                    // Thread.sleep(10000);
                    TimeUnit.SECONDS.sleep(10);
                    log.info("3. continue...");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
            thread.start();
            thread.interrupt();
            log.info("4. finished...");
        }
    }

    static class YieldCase {
        public static void main(String[] args) {
            final int num = 1000;
            Thread taskA = new Thread(() -> {
                for (int i = 0; i < num; i++) {
                    log.info("A: {}", i);
                }
            });

            Thread taskB = new Thread(() -> {
                for (int i = 0; i < num; i++) {
                    if (num % 100 == 0) {
                        Thread.yield();
                    }
                    log.info("B: {}", i);
                }
            });

            taskA.start();
            taskB.start();
        }
    }

    static class PriorityCase {
        public static void main(String[] args) {
            final int num = 1000;
            Thread taskA = new Thread(() -> {
                for (int i = 0; i < num; i++) {
                    log.info("A: {}", i);
                }
            });

            Thread taskB = new Thread(() -> {
                for (int i = 0; i < num; i++) {
                    log.info("B: {}", i);
                }
            });

            // 设置优先级
            taskA.setPriority(Thread.MIN_PRIORITY);
            taskA.start();
            taskB.setPriority(Thread.MAX_PRIORITY);
            taskB.start();
        }
    }

    static class InterruptedCase {
        public static void main(String[] args) {
            Thread thread = new Thread(() -> {
                try {
                    // 会清除打断标记 -> 撤销打断
                    log.info("interrupted:{}", Thread.interrupted());
                    TimeUnit.SECONDS.sleep(10);
                    log.info("continue...");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
            thread.start();
            thread.interrupt();
        }
    }

    static class IsInterruptedCase {
        public static void main(String[] args) {
            Thread thread = new Thread(() -> {
                try {
                    TimeUnit.SECONDS.sleep(10);
                    log.info("continue...");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
            thread.start();
            log.info("isInterrupted:{}", thread.isInterrupted());
            thread.interrupt(); // 线程中断指令
            // 不会清除打断标记 -> 不能撤销打断
            log.info("isInterrupted:{}", thread.isInterrupted());
        }
    }

    static class JoinCase {
        static int value = 1;
        public static void main(String[] args) throws InterruptedException {
            Thread task = new Thread(() -> {
                // todo .. 业务
                try {
                    TimeUnit.SECONDS.sleep(2);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                value = 10;
                log.info("task线程 value = " + value);
            });
            task.start(); // 异步
            task.join();    // 等待task线程执行完后，再进行后续主线程代码的执行
            log.info("主线程 value: {}", value);
        }
    }

    static class IsAliveCase {
        static int value = 1;
        public static void main(String[] args) throws InterruptedException {
            Thread task = new Thread(() -> {
                // todo .. 业务
                try {
                    TimeUnit.SECONDS.sleep(2);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                value = 10;
                log.info("task线程 value = " + value);
            });
            task.start(); // 异步
            log.info("task isAlive: {}", task.isAlive());
            task.join();    // 等待task线程执行完后，再进行后续主线程代码的执行
            log.info("task isAlive: {}", task.isAlive());
            log.info("主线程 value: {}", value);
        }
    }

    static class DaemonCase {
        public static void main(String[] args) throws InterruptedException {
            // 创建线程(默认前台线程)
            Thread guard = new Thread(() -> {
                for (int i = 1; i <= 10; i++) {
                    try {
                        Thread.sleep(1000);
                        log.info("counter: {}", i);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            });
            // 设置线程为 守护线程
            guard.setDaemon(true); // 主线程结束变 guard 线程会跟随结束
            guard.start();

            TimeUnit.SECONDS.sleep(5);
            log.info("主线程结束");
        }
    }

    static class ThreadStateCase {
        public void NEW_State() {
            Thread thread = new Thread(() -> {
                log.info("1.thread created");
            });
            log.info("1.thread state: {}", thread.getState());
        }

        public void TERMINATED_State() throws InterruptedException {
            Thread thread = new Thread(() -> {
                log.info("2.thread started");
                log.info("2.thread finished");
            });
            thread.start();
            Thread.sleep(100);
            log.info("2.thread state: {}", thread.getState());
        }

        public void RUNNABLE_State() throws InterruptedException {
            Thread thread = new Thread(() -> {
                log.info("3.thread running");
            });
            thread.start();
            log.info("2.thread state: {}", thread.getState());
            Thread.sleep(100);
        }

        public void BLOCKED_State() throws InterruptedException {
            class Table {
                // 排它锁
                public synchronized void use() {
                    log.info("4.{}开始使用桌子", Thread.currentThread().getName());
                    try {
                        TimeUnit.SECONDS.sleep(2);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    log.info("4.{}用餐结束", Thread.currentThread().getName());
                }
            }
            log.info("4.{}", Thread.currentThread().getName());
            Table table = new Table();

            Thread customer1 = new Thread(() -> {
                table.use();
            }, "customer-1");
            Thread customer2 = new Thread(() -> {
                table.use();
            }, "customer-2");

            customer1.start();
            TimeUnit.SECONDS.sleep(1);
            customer2.start();
            log.info("4.customer-1 state:{}", customer1.getState());
            log.info("4.customer-2 state:{}", customer2.getState());
        }

        public void WAITING__TIMED_WAITING_State() throws InterruptedException {
            class Table {
                public synchronized void use() throws InterruptedException {
                    log.info("5.{} 使用桌子用餐", Thread.currentThread().getName());
                    // 忘记点餐了
                    log.info("5.{} 忘记点餐了", Thread.currentThread().getName());
                    wait();
                    log.info("5.{} 就餐结束", Thread.currentThread().getName());
                }
            }
            log.info("4.{}", Thread.currentThread().getName());
            Table table = new Table();

            Thread customer1 = new Thread(() -> {
                try {
                    table.use();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }, "customer-1");

            customer1.start();
            TimeUnit.SECONDS.sleep(1);
            log.info("5.customer-1 state:{}", customer1.getState());
        }

        public static void main(String[] args) throws InterruptedException {
            ThreadStateCase threadStateCase = new ThreadStateCase();
            // threadStateCase.NEW_State();
            // threadStateCase.TERMINATED_State();
            // threadStateCase.RUNNABLE_State();
            // threadStateCase.BLOCKED_State();
            threadStateCase.WAITING__TIMED_WAITING_State();
        }
    }

}

