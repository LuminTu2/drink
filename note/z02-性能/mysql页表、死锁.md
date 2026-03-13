2025-12-20

# 1. mysql中如何通过sql或其他mysql提供的工具查看索引页分布的情况



> 这是一个关于MySQL数据库管理和优化的技术问题。
>
> 我需要提供几种方法来查看索引页的分布情况，包括：
>
> 1. **INFORMATION_SCHEMA系统表**：提供表和索引的元数据信息
> 2. **SHOW TABLE STATUS**：显示表的基本信息
> 3. **Performance Schema**：提供性能相关的详细信息
> 4. **MySQL系统变量和状态变量**：查看索引相关统计
> 5. **第三方工具**：如Percona Toolkit
> 6. **InnoDB系统表**：如INNODB_TABLESPACES、INNODB_INDEXES等
>
> 对于InnoDB引擎，索引页的分布主要通过以下方式查看：
>
> - `INFORMATION_SCHEMA.INNODB_TABLESPACES`：查看表空间信息
> - `INNODB_TABLESPACES_BRIEF`：简化的表空间信息
> - `INFORMATION_SCHEMA.INNODB_INDEXES`：查看索引元数据
> - `INFORMATION_SCHEMA.INNODB_TABLESTATS`：查看表统计信息
> - `SHOW TABLE STATUS LIKE 'table_name'`：查看表状态，包含数据页和索引页数量
>
> 对于更详细的页分布，可以使用：
>
> - **mysqlindexcheck** (Percona Toolkit)
> - **pt-index-usage** (Percona Toolkit)
> - **innodb_space** 工具（需要安装）
>
> 此外，在MySQL 8.0+中，还可以使用：
>
> - `INFORMATION_SCHEMA.INNODB_BUFFER_PAGE`：查看缓冲池中的页信息
> - `INFORMATION_SCHEMA.INNODB_BUFFER_PAGE_LRU`：查看LRU列表中的页
>
> 我应该提供具体的SQL示例和命令，并解释每列的含义。

在MySQL中查看索引页分布情况，可以通过以下几种方式实现：

## 1. 使用 INFORMATION_SCHEMA 系统表

### 查看表和索引的页数统计
```sql
-- 查看InnoDB表的索引页分布（MySQL 8.0+）
SELECT 
    NAME,
    TABLE_ROWS,
    DATA_LENGTH,
    INDEX_LENGTH,
    DATA_FREE,
    TABLESPACE_NAME
FROM INFORMATION_SCHEMA.INNODB_TABLESPACES_BRIEF
WHERE NAME LIKE 'your_database/%';

-- 查看具体表的索引信息
SELECT 
    TABLE_NAME,
    INDEX_NAME,
    SEQ_IN_INDEX,
    COLUMN_NAME,
    CARDINALITY
FROM INFORMATION_SCHEMA.STATISTICS
WHERE TABLE_SCHEMA = 'your_database' 
  AND TABLE_NAME = 'your_table';
```

### 查看InnoDB缓冲池中的索引页
```sql
-- 查看缓冲池中索引页的分布情况（需PROCESS权限）
SELECT 
    TABLE_NAME,
    INDEX_NAME,
    COUNT(*) AS pages,
    SUM(COMPRESSED_SIZE) AS compressed_size,
    SUM(DATA_SIZE) AS data_size
FROM INFORMATION_SCHEMA.INNODB_BUFFER_PAGE
WHERE TABLE_NAME = '`your_database`.`your_table`'
GROUP BY TABLE_NAME, INDEX_NAME;
```

## 2. 使用 SHOW TABLE STATUS
```sql
-- 查看表的数据和索引大小
SHOW TABLE STATUS LIKE 'your_table'\G

-- 输出示例：
*************************** 1. row ***************************
           Name: your_table
         Engine: InnoDB
        Version: 10
     Row_format: Dynamic
           Rows: 10000
 Avg_row_length: 234
Data_length: 2345678    -- 数据页总大小（字节）
Max_data_length: 0
Index_length: 1234567   -- 索引页总大小（字节）
Data_free: 0
...
```

## 3. 使用 InnoDB 系统表（MySQL 5.7+）

```sql
-- 查看索引的页数和深度
SELECT 
    a.NAME AS table_name,
    b.NAME AS index_name,
    b.N_PAGES AS index_pages,
    b.PAGE_NO AS root_page_no,
    b.LEVEL AS index_level
FROM INFORMATION_SCHEMA.INNODB_TABLESPACES a
JOIN INFORMATION_SCHEMA.INNODB_INDEXES b 
    ON a.SPACE = b.SPACE
WHERE a.NAME LIKE 'your_database/%';
```

## 4. 使用 Performance Schema

```sql
-- 查看索引IO统计（需开启相关instrument）
SELECT 
    OBJECT_SCHEMA,
    OBJECT_NAME,
    INDEX_NAME,
    COUNT_FETCH,
    SUM_TIMER_FETCH,
    COUNT_INSERT,
    SUM_TIMER_INSERT
FROM performance_schema.table_io_waits_summary_by_index_usage
WHERE OBJECT_SCHEMA = 'your_database'
ORDER BY SUM_TIMER_WAIT DESC;
```

## 5. 使用 Percona Toolkit 工具

### 安装 Percona Toolkit
```bash
# Ubuntu/Debian
sudo apt-get install percona-toolkit

# CentOS/RHEL
sudo yum install percona-toolkit
```

### 使用 pt-index-usage 分析索引使用情况
```bash
# 分析慢查询日志中的索引使用情况
pt-index-usage /path/to/slow.log --host=localhost --user=root --password=pass

# 直接分析数据库
pt-index-usage --host=localhost --user=root --password=pass --database=your_database
```

### 使用 pt-mysql-summary 查看索引统计
```bash
pt-mysql-summary --user=root --password=pass | grep -A 20 "Index Summary"
```

## 6. 使用 MySQL Shell 的实用工具

```bash
# 进入MySQL Shell
mysqlsh --uri root@localhost

# 使用util模块检查索引
util.checkForServerUpgrade()
```

## 7. 使用 InnoDB 页分析工具

### 安装 innodb_ruby 工具
```bash
gem install innodb_ruby
```

### 查看表空间的页分布
```bash
# 查看表空间概要
innodb_space -s /var/lib/mysql/ibdata1 -T your_database/your_table space-indexes

# 查看特定索引的页分布
innodb_space -s /var/lib/mysql/ibdata1 -T your_database/your_table -p 3 index-recurse
```

## 关键指标解释

- **Index_length**: 索引占用的总字节数
- **N_PAGES**: 索引占用的页数
- **PAGE_NO**: 索引根页号
- **LEVEL**: 索引层级（0表示叶子节点）
- **COUNT_FETCH**: 索引被读取次数
- **Data_free**: 表空间碎片大小

**注意**：部分查询需要 `PROCESS` 权限或开启 Performance Schema 相关功能。对于生产环境，建议在低峰期执行资源消耗较大的查询。





# 2、MySQL死锁检测

> 帮我写一个mysql中发生死锁的实验，具体步骤，表创建，具体执行的SQL，死锁发生后有什么特殊现象（另一个事务进行增删改查操作1001、1003不同id）有什么影响，如何查看死锁信息，如何处理死锁（kill），另一个事务回滚还是重做等等实验
> -- 事务1：用户从A转100到B
> BEGIN;
> UPDATE account SET balance=balance-100 WHERE user_id=1001; -- 锁A
> UPDATE account SET balance=balance+100 WHERE user_id=1002; -- 锁B
> COMMIT;
>
> -- 事务2：用户从B转200到A（几乎同时）
> BEGIN;
> UPDATE account SET balance=balance-200 WHERE user_id=1002; -- 锁B（与事务1锁B冲突）
> UPDATE account SET balance=balance+200 WHERE user_id=1001; -- 锁A（与事务1锁A冲突）
> -- 死锁发生！

> 用户要求创建一个MySQL死锁实验。具体需求包括：
>
> 1. 具体实验步骤
> 2. 表创建SQL
> 3. 具体执行的SQL（事务1和事务2的场景）
> 4. 死锁发生后的特殊现象
> 5. 另一个事务进行增删改查操作（不同id如1001、1003）的影响
> 6. 如何查看死锁信息
> 7. 如何处理死锁（kill）
> 8. 另一个事务应该回滚还是重做
>
> 用户已经提供了一个转账场景的基本SQL框架。我需要扩展成一个完整的实验方案。
>
> 让我设计一个完整的实验方案：
>
> **实验设计思路：**
>
> 1. 创建账户表和初始化数据
> 2. 准备两个事务（转账操作）来制造死锁
> 3. 准备第三个事务操作不同账户，观察影响
> 4. 演示如何检测和解决死锁
> 5. 分析死锁日志
>
> **具体步骤：**
>
> 1. **环境准备**
>    - 创建数据库和账户表
>    - 插入测试数据（1001, 1002, 1003, 1004）
> 2. **死锁场景模拟**
>    - 事务1：1001转100到1002（先锁1001，再锁1002）
>    - 事务2：1002转200到1001（先锁1002，再锁1001）
>    - 两个事务交错执行，形成循环等待
> 3. **观察死锁现象**
>    - 死锁发生后，MySQL会自动选择一个事务回滚
>    - 另一个事务继续执行
>    - 查看错误信息：Deadlock found when trying to get lock
> 4. **第三个事务的影响**
>    - 在死锁发生时，让事务3操作1003账户（更新、查询等）
>    - 观察事务3是否会被阻塞（不会，因为操作的是不同行）
> 5. **查看死锁信息**
>    - `SHOW ENGINE INNODB STATUS;`
>    - 错误日志
>    - performance_schema
> 6. **处理死锁**
>    - 手动KILL事务（如果需要）
>    - 分析死锁日志
>    - 讨论重试策略
> 7. **事务回滚还是重做**
>    - 被回滚的事务需要重试
>    - 成功的事务正常提交
>    - 讨论重试机制
>
> 让我整理成详细的实验步骤。



# MySQL死锁实验完整方案

## 一、实验环境准备

### 1. 创建测试数据库和表
```sql
-- 创建测试数据库
CREATE DATABASE IF NOT EXISTS deadlock_test DEFAULT CHARSET utf8mb4;
USE deadlock_test;

-- 创建账户表
DROP TABLE IF EXISTS account;
CREATE TABLE account (
    user_id INT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    balance DECIMAL(10, 2) NOT NULL,
    INDEX idx_balance (balance)
) ENGINE=InnoDB;

-- 插入测试数据
INSERT INTO account VALUES 
(1001, '用户A', 1000.00),
(1002, '用户B', 2000.00),
(1003, '用户C', 3000.00),
(1004, '用户D', 4000.00);
```

### 2. 查看初始数据
```sql
SELECT * FROM account;
```

---

## 二、死锁场景模拟

### 准备两个MySQL会话（模拟两个并发转账操作）

**会话1（终端/工具1）：**
```sql
-- 事务1：用户A转100到用户B
BEGIN;

-- 第1步：锁定用户A账户
UPDATE account SET balance = balance - 100 WHERE user_id = 1001;

-- 在此处暂停5秒，让事务2先锁定用户B
SELECT SLEEP(5);

-- 第2步：尝试锁定用户B账户（此处将发生死锁）
UPDATE account SET balance = balance + 100 WHERE user_id = 1002;

COMMIT;
```

**会话2（终端/工具2，几乎同时执行）：**
```sql
-- 事务2：用户B转200到用户A
BEGIN;

-- 第1步：锁定用户B账户（与事务1第2步冲突）
UPDATE account SET balance = balance - 200 WHERE user_id = 1002;

-- 第2步：尝试锁定用户A账户（与事务1第1步冲突，形成循环等待）
-- 此处将触发死锁检测
UPDATE account SET balance = balance + 200 WHERE user_id = 1001;

COMMIT;
```

---

## 三、第三个事务的影响测试

**会话3（终端/工具3，在死锁发生期间执行）：**

### 1. 查询不同ID（1003）- **不受影响**
```sql
-- 事务3：查询用户C（不同ID，不受死锁影响）
BEGIN;
SELECT * FROM account WHERE user_id = 1003 FOR UPDATE;
-- 立即返回结果，不会被阻塞
UPDATE account SET balance = balance + 50 WHERE user_id = 1003;
COMMIT;
```

### 2. 查询相同ID（1001）- **会被阻塞**
```sql
-- 事务3：尝试查询用户A（正在被锁定）
BEGIN;
SELECT * FROM account WHERE user_id = 1001 FOR UPDATE;
-- 此处会被阻塞，直到死锁解决
```

---

## 四、死锁发生后的特殊现象

### 1. 错误提示
**事务2（或事务1）会收到错误：**
```
ERROR 1213 (40001): Deadlock found when trying to get lock; 
try restarting transaction
```

### 2. MySQL自动处理机制
- **自动回滚**：MySQL会**自动选择一个代价较小的事务进行回滚**
- **自动提交**：另一个事务会自动继续执行并完成
- **无需手动干预**：死锁已自动解决

### 3. 验证结果
```sql
-- 在两个事务执行后查询最终结果
SELECT * FROM account WHERE user_id IN (1001, 1002);
```

---

## 五、查看死锁信息

### 方法1：查看InnoDB状态（推荐）
```sql
-- 在任意会话中执行
SHOW ENGINE INNODB STATUS\G
```

**关键信息区域：**
```
------------------------
LATEST DETECTED DEADLOCK
------------------------
2024-01-20 10:30:15 0x7f8b9c001700
*** (1) TRANSACTION:
TRANSACTION 123456, ACTIVE 7 sec starting index read
mysql tables in use 1, locked 1
LOCK WAIT 3 lock struct(s), heap size 1136, 2 row lock(s)
MySQL thread id 234, OS thread handle 123145567, query id 789 localhost root updating
UPDATE account SET balance = balance + 100 WHERE user_id = 1002

*** (1) WAITING FOR THIS LOCK TO BE GRANTED:
RECORD LOCKS space id 123 page no 4 n bits 80 index PRIMARY of table `deadlock_test`.`account`
trx id 123456 lock_mode X locks rec but not gap waiting

*** (2) TRANSACTION:
TRANSACTION 123457, ACTIVE 5 sec starting index read
mysql tables in use 1, locked 1
3 lock struct(s), heap size 1136, 2 row lock(s)
MySQL thread id 235, OS thread handle 123146789, query id 790 localhost root updating
UPDATE account SET balance = balance + 200 WHERE user_id = 1001

*** (2) HOLDS THE LOCK(S):
RECORD LOCKS space id 123 page no 4 n bits 80 index PRIMARY of table `deadlock_test`.`account`
trx id 123457 lock_mode X locks rec but not gap

*** (2) WAITING FOR THIS LOCK TO BE GRANTED:
RECORD LOCKS space id 123 page no 4 n bits 80 index PRIMARY of table `deadlock_test`.`account`
trx id 123457 lock_mode X locks rec but not gap waiting

*** WE ROLL BACK TRANSACTION (1)  <-- 这里显示回滚了哪个事务
```

### 方法2：查看错误日志
```bash
# 查看MySQL错误日志（路径根据实际配置）
tail -f /var/log/mysql/error.log | grep "deadlock"
```

### 方法3：Performance Schema（MySQL 5.7+）
```sql
-- 查看死锁事件（需开启相关监控）
SELECT 
    THREAD_ID,
    EVENT_ID,
    OBJECT_SCHEMA,
    OBJECT_NAME,
    INDEX_NAME,
    LOCK_TYPE,
    LOCK_MODE,
    LOCK_STATUS
FROM performance_schema.data_locks 
WHERE OBJECT_SCHEMA = 'deadlock_test';

-- 查看死锁等待关系
SELECT 
    ENGINE_TRANSACTION_ID,
    OBJECT_SCHEMA,
    OBJECT_NAME,
    LOCK_TYPE,
    REQUESTING_ENGINE_LOCK_ID,
    BLOCKING_ENGINE_LOCK_ID
FROM performance_schema.data_lock_waits;
```

---

## 六、手动处理死锁（KILL）

### 1. 查看当前线程
```sql
SHOW PROCESSLIST;
```

**输出示例：**
```
+----+------+-----------+------------------+---------+------+----------+----------------------------------+
| Id | User | Host      | db               | Command | Time | State    | Info                             |
+----+------+-----------+------------------+---------+------+----------+----------------------------------+
| 10 | root | localhost | deadlock_test    | Query   | 5    | updating | UPDATE account SET balance...    |
| 11 | root | localhost | deadlock_test    | Sleep   | 3    |          | NULL                             |
+----+------+-----------+------------------+---------+------+----------+----------------------------------+
```

### 2. 手动KILL事务（如果MySQL未自动处理）
```sql
-- 杀死指定线程（通常不需要，因为MySQL已自动处理）
KILL 10;  -- 10是事务1或事务2的线程ID
```

---

## 七、事务回滚还是重做？

### 1. **被回滚的事务**
```sql
-- 事务2收到死锁错误后，应该：
-- a. 检查错误
-- b. 重试事务
-- c. 实现重试机制（应用层代码示例）

-- 重试策略（伪代码）：
-- int retry = 3;
-- while (retry > 0) {
--     try {
--         BEGIN;
--         UPDATE ...;
--         COMMIT;
--         break;
--     } catch (DeadlockException e) {
--         retry--;
--         if (retry == 0) throw e;
--         Thread.sleep(100); // 等待后重试
--     }
-- }
```

### 2. **成功的事务**
```sql
-- 事务1会自动继续执行并提交
-- 验证：
SELECT * FROM account WHERE user_id = 1001; -- 余额应为900
```

### 3. **最佳实践：死锁重试机制**
```python
# Python示例代码
import pymysql
import time

def transfer_with_retry(from_id, to_id, amount, max_attempts=3):
    conn = pymysql.connect(host='localhost', user='root', 
                          password='password', db='deadlock_test')
    
    for attempt in range(max_attempts):
        try:
            with conn.cursor() as cursor:
                conn.begin()
                
                # 按固定顺序获取锁，避免死锁
                first_id, second_id = sorted([from_id, to_id])
                
                cursor.execute(
                    "UPDATE account SET balance = balance - %s WHERE user_id = %s", 
                    (amount, from_id) if from_id == first_id else (amount, second_id)
                )
                
                cursor.execute(
                    "UPDATE account SET balance = balance + %s WHERE user_id = %s", 
                    (amount, to_id) if to_id == second_id else (amount, first_id)
                )
                
                conn.commit()
                print(f"转账成功！尝试次数：{attempt + 1}")
                return True
                
        except pymysql.err.OperationalError as e:
            if e.args[0] == 1213:  # 死锁错误码
                print(f"死锁发生，正在重试... (第{attempt + 1}次)")
                conn.rollback()
                time.sleep(0.1 * (attempt + 1))  # 指数退避
            else:
                raise
        except Exception as e:
            conn.rollback()
            raise
    return False

# 调用
transfer_with_retry(1001, 1002, 100)
```

---

## 八、避免死锁的最佳实践

### 1. **固定锁顺序**
```sql
-- 总是先锁定user_id小的账户
BEGIN;
SELECT * FROM account WHERE user_id IN (1001, 1002) ORDER BY user_id FOR UPDATE;
UPDATE account SET balance = balance - 100 WHERE user_id = 1001;
UPDATE account SET balance = balance + 100 WHERE user_id = 1002;
COMMIT;
```

### 2. **减少锁持有时间**
- 将非关键操作移出事务
- 尽快提交事务

### 3. **使用低隔离级别**
```sql
SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
```

### 4. **添加索引**
- 确保WHERE条件使用索引，避免全表扫描导致更多锁

---

## 九、实验总结表

| 观察项目               | 现象                        |
| ---------------------- | --------------------------- |
| **死锁错误码**         | ERROR 1213 (40001)          |
| **自动处理**           | MySQL自动回滚一个事务       |
| **查看工具**           | `SHOW ENGINE INNODB STATUS` |
| **第三个事务(不同ID)** | 不受影响，正常执行          |
| **第三个事务(相同ID)** | 被阻塞，直到死锁解决        |
| **处理方式**           | 应用层实现重试机制          |
| **事务状态**           | 一个成功提交，一个回滚重做  |
| **核心原则**           | 固定锁顺序 + 重试机制       |

---

## 十、清理实验数据
```sql
-- 删除测试数据库
DROP DATABASE IF EXISTS deadlock_test;
```

**实验完成！** 通过以上步骤，您可以完整观察到MySQL死锁的产生、检测、自动处理和恢复全过程。

