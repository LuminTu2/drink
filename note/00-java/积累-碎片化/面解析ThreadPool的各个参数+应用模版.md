

## 1📋面解析ThreadPoolExecutor的各个参数



```java
public ThreadPoolExecutor(int corePoolSize,
                          int maximumPoolSize,
                          long keepAliveTime,
                          TimeUnit unit,
                          BlockingQueue<Runnable> workQueue,
                          ThreadFactory threadFactory,
                          RejectedExecutionHandler handler){  }
```

```mermaid
classDiagram
direction BT
class AbstractExecutorService
class Executor {
<<Interface>>

}
class ExecutorService {
<<Interface>>

}
class ThreadPoolExecutor

AbstractExecutorService  ..>  ExecutorService 
ExecutorService  -->  Executor 
ThreadPoolExecutor  -->  AbstractExecutorService 

```



```java
Since: 1.5
Author: Doug Lea
public interface Executor {}
public interface ExecutorService extends Executor {}
public abstract class AbstractExecutorService implements ExecutorService {}
public class ThreadPoolExecutor extends AbstractExecutorService {}
```



### 1️⃣ corePoolSize（核心线程数）

> - **含义**：线程池中保持的最小线程数，即使这些线程是空闲的，也不会被销毁，除非设置了`allowCoreThreadTimeOut`为true。
> - **原则**：根据系统的常驻任务量来设置。例如，一个Web服务器，在平时没有请求时，可能也需要一些线程待命以快速响应。
> - **举例**：假设一个在线商城，平时每秒处理10个订单，每个订单处理需要0.1秒，那么大约需要1个线程（10*0.1=1）。但为了应对突发流量，可以设置corePoolSize为5。

---

### 2️⃣ maximumPoolSize（最大线程数）

> - **含义**：线程池中允许存在的最大线程数。
> - **原则**：这个参数是为了应对突发流量。当任务数量突然增加，核心线程忙不过来，且工作队列已满时，线程池会创建新线程，直到达到maximumPoolSize。
> - **举例**：在电商秒杀场景，瞬间并发可能很高，可以设置较大的maximumPoolSize，比如100，但要注意线程太多会导致系统资源耗尽。

---

### 3️⃣ keepAliveTime（线程存活时间）

> - **含义**：当线程数超过`corePoolSize`时，多余的空闲线程在等待新任务的最长时间，超过这个时间还没有新任务，则这些线程会被终止。
> - **原则**：根据任务到来的频率设置。如果任务到来不均匀，有时突发，有时空闲，可以设置一个合理的keepAliveTime，比如1分钟，避免频繁创建和销毁线程。
> - **单位**：由`TimeUnit`参数指定，可以是秒、毫秒等。

---

### 4️⃣ unit（时间单位）

> - **含义**：`keepAliveTime`的时间单位，如`TimeUnit.SECONDS`、`TimeUnit.MILLISECONDS`等。

---

### 5️⃣workQueue（工作队列）

> - **含义**：用于保存等待执行的任务的阻塞队列。
> - **常用队列**：
>   - **ArrayBlockingQueue**：有界队列，必须指定大小。
>   - **LinkedBlockingQueue**：无界队列（默认Integer.MAX_VALUE），如果任务提交速度持续大于处理速度，可能导致内存耗尽。
>   - **SynchronousQueue**：不存储元素的队列，每个插入操作必须等待另一个线程的移除操作，否则一直阻塞。
>   - **PriorityBlockingQueue**：具有优先级的无界队列。
> - **原则**：根据任务的特性和资源情况选择。有界队列可以防止资源耗尽，但可能触发拒绝策略。无界队列可能导致内存溢出，但可以保证任务都被接收。

---

### 6️⃣threadFactory（线程工厂）

> - **含义**：用于创建新线程的工厂，可以设置线程的名称、优先级、是否守护线程等。
> - **原则**：通常用于自定义线程名称，便于监控和排查问题。

---

### 7️⃣handler（拒绝策略）

> - **含义**：当线程池和工作队列都满了，无法处理新任务时，采取的拒绝策略。
> - **内置策略**：
>   - **AbortPolicy**（默认）：抛出RejectedExecutionException异常。
>   - **CallerRunsPolicy**：由调用线程（提交任务的线程）执行该任务。
>   - **DiscardPolicy**：直接丢弃任务。
>   - **DiscardOldestPolicy**：丢弃队列中最旧的任务，然后尝试提交新任务。
> - **原则**：根据业务的重要性选择。例如，日志记录任务可以被丢弃，而支付订单任务则不能丢弃，可能需要持久化后重试。

---

---

## 2🎞️场景配置模板

### 1️⃣电商秒杀场景

> 特点：瞬时并发高，任务执行时间短，要求快速响应。

```java
ThreadPoolExecutor executor = new ThreadPoolExecutor(
    10, // corePoolSize: 平时核心线程数，根据平时流量设置
    100, // maximumPoolSize: 秒杀时最大线程数，根据压测结果设置
    60L, // keepAliveTime: 秒杀过后，空闲线程存活时间
    TimeUnit.SECONDS,
    new ArrayBlockingQueue<>(1000), // 有界队列，防止内存耗尽
    new ThreadFactory() {
        private AtomicInteger count = new AtomicInteger(0);
        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r);
            thread.setName("SeckillThread-" + count.incrementAndGet());
            return thread;
        }
    },
    new ThreadPoolExecutor.CallerRunsPolicy() // 由调用线程执行，保证不丢失任务
);
```

---

2️⃣大数据处理场景

> 特点：数据量大，任务执行时间长，CPU密集型。

```java
ThreadPoolExecutor executor = new ThreadPoolExecutor(
    Runtime.getRuntime().availableProcessors(), // corePoolSize: CPU核数，充分利用CPU
    Runtime.getRuntime().availableProcessors() * 2, // maximumPoolSize: 不超过CPU核数2倍，避免过多线程竞争
    60L, 
    TimeUnit.SECONDS,
    new LinkedBlockingQueue<>(), // 无界队列，因为任务量可能很大，且不希望丢弃任务
    new ThreadFactory() {
        private AtomicInteger count = new AtomicInteger(0);
        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r);
            thread.setName("DataProcessThread-" + count.incrementAndGet());
            return thread;
        }
    },
    new ThreadPoolExecutor.AbortPolicy() // 抛出异常，由调用方处理
);
```

---

### 3️⃣定时任务场景

> 特点：任务量固定，任务执行时间短，需要定时执行。



4️⃣5️⃣6️⃣



# 2



```java
public interface ScheduledExecutorService extends ExecutorService {}
public class ScheduledThreadPoolExecutor extends ThreadPoolExecutor implements ScheduledExecutorService {}
```







