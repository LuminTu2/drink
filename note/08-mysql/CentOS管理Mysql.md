# 壹、安装MySQL方式

## 1.安装MySQL的方式

> **软件安装通用方式**：RPM包离线安装、YUM在线安装、二进制包解压安装，还有源码编译(不过源码编译可能不太常见，因为耗时且复杂)。

### 1.安装方式概览

在 CentOS 7 上安装 MySQL 8.0.26，主要有以下三种主流方式：

>1. **离线安装（RPM Package 安装）**：手动下载 RPM 格式安装包(浏览器、文件传输、`wget`)，通过 `rpm` 或 `yum localinstall` 命令安装。
>2. **在线安装（YUM Repository 安装）**：添加 MySQL 官方的 YUM 源，通过 `yum` 或 `dnf` 命令从网络直接安装和更新。
>3. **二进制包安装（Generic Binaries）**：下载解压即可用的二进制压缩包，进行手动配置和初始化。
>4. **源码编译安装**：因过程极其复杂且对性能提升有限，一般不用于生产环境，故不在此详细讨论。



### 2.各安装方式详解与对比

下面我们将从多个维度对这三种安装方式进行说明和对比。

#### 1.离线安装 (RPM Package)

**方式说明**：

此方式需要先从 MySQL 官网下载页面手动下载特定版本的 RPM 捆绑包（通常是一个 `mysql-8.0.26-1.el7.x86_64.rpm-bundle.tar` 文件）。这个压缩包包含了安装 MySQL 所需的所有核心 RPM 包（如 server, client, common, libs 等）。解压后，通过 `rpm -ivh` 命令或 `yum localinstall *.rpm` 命令依次安装。

**主要步骤**：

1. 卸载现有 MariaDB 或 MySQL：`sudo yum remove mariadb-libs`
2. 下载 RPM 版本捆绑包。
3. 解压：`tar -xvf mysql-8.0.26-1.el7.x86_64.rpm-bundle.tar`
4. 安装：`sudo rpm -ivh mysql-community-{server,client,common,libs}-*.rpm` (有依赖顺序) 或 `sudo yum localinstall mysql-community-*.rpm` (自动处理依赖，推荐)。
5. 启动服务并初始化：`systemctl start mysqld`

---

#### 2. 在线安装 (YUM Repository)

**方式说明**：

<span style="display: inline-block; text-indent:2em;">这是最推荐、最便捷的方式。通过配置 MySQL 官方的 YUM 源，您可以直接使用 `yum install` 命令安装，并且可以非常方便地进行后续的版本升级。系统会自动处理所有依赖关系。</span>

**主要步骤**：

1. 卸载现有 MariaDB 或 MySQL。
2. 从 MySQL 官网下载 `mysql80-community-release-el7-*.rpm` 源安装包。
3. 安装源：`sudo rpm -ivh mysql80-community-release-el7-*.rpm`
4. 检查源是否启用：`yum repolist enabled | grep "mysql.*-community.*"`
5. 安装 MySQL：`sudo yum install mysql-community-server`
6. 启动服务并初始化：`systemctl start mysqld`

#### 3. 二进制包安装 (Generic Binaries)

**方式说明**：

<span style="display: inline-block; text-indent:2em;">此方式下载的是预编译好的二进制压缩包，只需解压到目标目录即可。所有的配置、数据文件、日志文件都集中在这个目录下，具有极高的灵活性。非常适合需要自定义安装路径、运行多个 MySQL 实例或进行快速测试的场景。</span>

**主要步骤**：

1. 创建 `mysql` 用户和组。
2. 下载并解压二进制包至目标目录（如 `/usr/local/mysql`）。
3. 创建配置文件 `my.cnf`，并指定 basedir, datadir 等路径。
4. 初始化数据库：`bin/mysqld --initialize --user=mysql`
5. 设置环境变量（可选）。
6. 启动 MySQL（通常使用 `mysqld_safe` 或配置为系统服务）。

### 3.多维度对比分析表

| 维度               | 离线安装 (RPM)                                               | 在线安装 (YUM)                                               | 二进制包安装 (Generic)                                       |
| :----------------- | :----------------------------------------------------------- | :----------------------------------------------------------- | :----------------------------------------------------------- |
| **安装便捷性**     | **中等** 需手动下载包，手动解决依赖（用`yum localinstall`可缓解）。 | **极高** 一条命令完成下载、依赖解决和安装。                  | **较低** 完全手动：需创建用户、配置、初始化，步骤繁琐。      |
| **版本控制**       | **好** 明确指定下载的 RPM 版本，安装版本固定。               | **很好** 通过YUM源默认安装最新版8.0.x，也可通过`yum install mysql-community-server-8.0.26`安装特定小版本。 | **极好** 完全自主，下载哪个版本就是哪个版本。                |
| **多版本共存**     | **不支持** RPM方式全局安装，会覆盖或冲突。                   | **不支持** 同RPM方式，系统只能存在一个`mysql-community-server`。 | **完美支持** **最大优势**。只需解压到不同目录，配置不同端口、数据目录即可轻松实现多实例共存。 |
| **管理便捷性**     | **高** 与系统集成度高，使用标准的 `systemctl` 命令管理服务。 | **最高** 同RPM，且后续升级只需`yum update`即可。             | **低** 需自行编写启动脚本或注册为系统服务，管理相对麻烦。    |
| **扩展性与灵活性** | **低** 安装路径、数据目录等遵循RPM规范，修改需谨慎。         | **低** 同RPM，遵循系统标准布局。                             | **极高** **最大优势**。可任意规划目录结构，方便迁移、备份和测试。整个MySQL可放在单一目录下。 |

### 4.总结与建议

- **追求极致简单和后期维护（绝大多数情况）**：请选择 **在线安装 (YUM)**。这是官方推荐的方式，能让你像管理其他系统软件一样轻松地管理MySQL。

- **服务器无法访问互联网**：请选择 **离线安装 (RPM)**。它是YUM方式在内网的延伸，保持了较好的集成性。

- **需要高度灵活性和控制力**：

  - 需要在同一台机器上**安装多个MySQL实例或版本**（例如，8.0.26和5.7同时运行）。
  - 需要**自定义所有路径**（安装目录、数据目录、日志目录等）。
  - 希望实现**绿色解压即用**，或快速进行测试和开发。

  请选择 **二进制包安装**。这是DBA和资深开发人员的首选方案。

**重要提示**：

1. **移除旧版本**：在安装任何版本的 MySQL 之前，务必使用 `sudo yum remove mariadb-libs` 等命令彻底移除 CentOS 7 默认安装的 MariaDB 兼容包，否则会引起冲突。
2. **获取初始密码**：MySQL 8.0 安装初始化后，会在日志文件（`/var/log/mysqld.log` 对于RPM/YUM安装）中生成一个**临时随机 root 密码**，必须用它首次登录并立即修改。
3. **防火墙**：记得开放 MySQL 的默认端口（3306）或您自定义的端口。

---

## 2.采用rpm离线安装MySQL 5.7.26

<span style="display: inline-block; text-indent:2em;">将严格使用 `rpm` 命令进行离线安装，仅使用 `yum` 或 `rpm` 来卸载旧版本。以下是针对 **MySQL 5.7.26** 在 **CentOS 7** 上进行的纯粹 RPM 离线安装的完整、详细指南。</span>

### 🗂️ 第一部分：准备工作 - 下载正确的 RPM 捆绑包

1. **访问 MySQL 开发者专区下载页面**
   - 打开浏览器，访问：<https://dev.mysql.com/downloads/mysql/5.7.html>
   - 这是我们获取历史版本的正确入口。
   
2. **选择操作系统和版本**
   - 在 **"Select Operating System:"** 下拉菜单中，选择 **"Red Hat Enterprise Linux / Oracle Linux"**。
   - 在 **"Select OS Version:"** 下拉菜单中，选择 **"Red Hat Enterprise Linux 7 / Oracle Linux 7 (x86, 64-bit)"**。
   - 在下方出现的 RPM Bundle 列表中，找到 **"RPM Bundle"** 并点击其右侧的 **"Download"** 按钮。
   
3. **直接下载 RPM Bundle 包**
   - 您将进入下载页面。页面会提示您登录或注册，请直接点击 **"No thanks, just start my download."** 链接。
   - 复制得到的链接地址。它将直接指向一个名为 `mysql-5.7.26-1.el7.x86_64.rpm-bundle.tar` 的压缩包（版本号可能略有微调）。
   - 在**有网络的机器**上，使用 `wget` 下载它：
     ```bash
     wget https://dev.mysql.com/get/Downloads/MySQL-5.7/mysql-5.7.26-1.el7.x86_64.rpm-bundle.tar
     ```
     - **wget**：一个非交互式的网络下载器，用于从 web 上下载文件。
   - 将这个 `*.tar` 包传输到您的离线 CentOS 7 服务器上。



### ⛈️ 第二部分：彻底卸载冲突的 MariaDB 和旧版 MySQL

<span style="display: inline-block; text-indent:2em;">在目标离线服务器上，我们需要一个干净的环境。我们将使用 `rpm` 和 `yum` 来卸载旧包。`yum remove` 在这里是允许的，因为它能更好地处理依赖关系的清除。</span>



#### 1. 查找并移除 MariaDB（CentOS 7 默认自带）

```bash
# 检查已安装的mariadb包
rpm -qa | grep -i mariadb

# 使用yum移除它及其依赖项（推荐，更干净）
sudo yum remove mariadb-libs
```

>- `rpm -qa | grep -i mariadb`：`rpm -qa` 列出所有已安装的 RPM 包，通过管道 `|` 将结果传递给 `grep -i mariadb` 来过滤出所有包含 "mariadb"（不区分大小写）的包。
>- `sudo yum remove mariadb-libs`：`yum remove` 会移除指定的包以及所有依赖于它的包，确保清理彻底。



#### 2.查找并移除任何旧版的 MySQL

```bash
# 检查已安装的mysql包
rpm -qa | grep -i mysql

# 如果上一步列出了任何包（如 mysql57-community-release， mysql-libs等），使用rpm -e --nodeps强制卸载
# 假设找到的包名为：旧版mysql-libs-5.1.xx
sudo rpm -e --nodeps mysql-libs-5.1.xx
```

>`sudo rpm -e --nodeps [package-name]`：`rpm -e` 是卸载（erase）命令。`--nodeps` 选项表示**忽略依赖关系直接强制卸载**。在清理旧版本时至关重要，否则会因依赖错误而失败。





### 📦 第三部分：安装 MySQL 5.7.26 RPM 包

####  1.解压 RPM Bundle 包

```bash
# 进入存放tar包的目录
cd /path/to/your/download/dir

# 解压tar包
tar -xvf mysql-5.7.26-1.el7.x86_64.rpm-bundle.tar
```

> - **tar -xvf**：`-x` 表示解压，`-v` 显示详细文件列表，`-f` 指定要操作的文件。解压后会得到多个 `.rpm` 文件。



#### 2.理解 RPM 包及其依赖顺序

- 解压出的 RPM 包必须按**特定顺序安装**，因为后面的包依赖于前面的包。基本顺序是：
  `common -> libs -> clients -> server`
- 您可以使用 `ls` 命令查看所有文件，主要需要安装的有：
  - `mysql-community-common-5.7.26-1.el7.x86_64.rpm`
  - `mysql-community-libs-5.7.26-1.el7.x86_64.rpm`
  - `mysql-community-client-5.7.26-1.el7.x86_64.rpm`
  - `mysql-community-server-5.7.26-1.el7.x86_64.rpm`

#### 3.使用 rpm -ivh 命令依次安装

```bash
# 1. 安装common包
sudo rpm -ivh mysql-community-common-5.7.26-1.el7.x86_64.rpm

# 2. 安装libs包
sudo rpm -ivh mysql-community-libs-5.7.26-1.el7.x86_64.rpm

# 3. 安装client包
sudo rpm -ivh mysql-community-client-5.7.26-1.el7.x86_64.rpm

# 4. 安装server包。此步骤会需要一些时间，因为它会执行数据库的初始化。
sudo rpm -ivh mysql-community-server-5.7.26-1.el7.x86_64.rpm
```



> - `sudo rpm -ivh`：`-i` 表示安装（install），`-v` 显示详细信息，`-h` 显示安装进度条（以 `#` 号显示）。这是最核心的 RPM 安装命令。

---

### ⚙️ 第四部分：初始化、启动服务及修改密码

#### 1.启动 MySQL 服务

```bash
sudo systemctl start mysqld
```

> - `systemctl`：控制系统 `systemd` 服务的核心命令。
> - `start mysqld`：启动名为 `mysqld` 的服务。**注意：在 RPM 安装后第一次启动服务时，会自动完成数据库的初始化过程**。

#### 2.检查服务状态并获取临时 root 密码

```bash
# 检查服务是否正常运行
sudo systemctl status mysqld

# 从日志中获取初次安装时生成的随机root密码
sudo grep 'temporary password' /var/log/mysqld.log
```

> - `systemctl status mysqld`：查看 `mysqld` 服务的详细状态，确认其处于 `active (running)`。
> - `sudo grep 'temporary password' /var/log/mysqld.log`：在 MySQL 日志文件 `/var/log/mysqld.log` 中搜索包含 "temporary password" 的行。输出结果中的密码需要记录下来用于首次登录。**这是关键一步！**



#### 3.运行安全脚本并修改 root 密码

```bash
sudo mysql_secure_installation
```

- 这是一个交互式的安全配置脚本。
- **流程如下**：
  1. 提示输入临时密码：**粘贴或输入刚才查到的临时密码**。
  2. 提示是否更改 root 密码？**输入 y**。
  3. 为 root 用户设置新密码：**输入一个强密码（包含大小写、数字、特殊字符，至少8位）**。
  4. 是否移除匿名用户？**输入 y**。
  5. 是否禁止 root 远程登录？**根据需求输入 y (禁止) 或 n (允许)**。
  6. 是否移除测试数据库 `test`？**输入 y**。
  7. 是否立即重新加载权限表？**输入 y**。
- 至此，MySQL 的安全配置已完成。

---

### 🔍 第五部分：登录并查看数据库



1. 使用新密码登录 MySQL

```bash
mysql -u root -p
```

- `mysql`：MySQL 客户端命令行工具。
- `-u root`：指定使用 `root` 用户登录。
- `-p`：表示需要输入密码。执行命令后，终端会提示你输入密码，输入你刚刚设置的强密码即可。



2. 查看已有数据库

```sql
SHOW DATABASES;
```

- 成功登录后，你会进入 MySQL 的命令行界面。输入上述 SQL 命令并回车执行。
- 你将看到 MySQL 初始化后自带的系统数据库列表：

```text
+--------------------+
| Database           |
+--------------------+
| information_schema | 📁 信息数据库，存储元数据
| mysql              | ⚙️  核心系统数据库，存储用户权限等
| performance_schema | 📊 性能监控数据库
| sys                | 📈 简化performance_schema查询的系统数据库
+--------------------+
4 rows in set (0.00 sec)
```



3. 退出 MySQL

```sql
exit;
```

- 输入 `exit;` 或 `quit;` 即可退出 MySQL 命令行客户端，返回 Linux Shell。

---

### 📁 RPM 安装后的文件系统结构图

通过 RPM 方式安装，所有文件都严格按照 Linux 的 Filesystem Hierarchy Standard (FHS) 存放，非常清晰。



```text
/
├── etc/
│   └── my.cnf                 # ♨️ 主配置文件！所有自定义配置均在此文件完成。
│   └── my.cnf.d/              # 配置片段目录 (通常无需手动修改)
│       └── mysql-server.cnf   # 服务端配置补充
├── var/
│   └── lib/
│       └── mysql/             # 💾 数据目录 (datadir) - 核心！所有数据库数据文件存放于此。
│           ├── ibdata1        # 系统表空间文件
│           ├── ib_logfile0    # InnoDB 重做日志 (Redo Log)
│           ├── ib_logfile1    # InnoDB 重做日志 (Redo Log)
│           ├── auto.cnf       # 存储服务器的 UUID
│           ├── mysql/         # 系统数据库 'mysql' 的表数据
│           ├── performance_schema/ # 系统数据库的表数据
│           └── ...
│   └── log/
│       └── mysqld.log         # 📝 错误日志文件！排查故障、查看初始密码必看。
└── usr/
    ├── bin/
    │   ├── mysql              # 🖥️  客户端命令行工具 (用于连接管理)
    │   ├── mysqldump          # 💽 数据库逻辑备份工具
    │   ├── mysqladmin         # 🛠️  管理工具 (如关闭服务、检查状态)
    │   └── ...
    ├── lib64/
    │   └── mysql/             # 📚 MySQL 相关的共享库文件
    └── share/
        └── mysql/             # 🗂️  共享数据文件 (错误消息、字符集、示例配置文件等)
```

**关键路径总结**：

- **🔧 配置目录**：`/etc/my.cnf` (主配置) `/etc/my.cnf.d/` (附加配置)
- **💾 数据目录**：`/var/lib/mysql`
- **📊 日志文件**：`/var/log/mysqld.log`
- **⚙️ 二进制工具**：`/usr/bin` (如 `mysql`, `mysqldump`)



至此，您已经严格按照要求，使用纯粹的 `rpm` 命令在离线环境中成功安装并配置了 MySQL 5.7.26。



---

---



## 3.使用 Yum 在线安装

### 🗂️ 第一部分：添加 MySQL Yum 仓库

此步骤的目的是配置系统的软件源，使其能够从 MySQL 官方服务器获取并安装软件包。

1. 下载 MySQL Yum 仓库安装包

   - 在终端中，执行以下命令下载仓库配置文件。这将获取一个 `.rpm` 包，其作用是创建 `/etc/yum.repos.d/mysql-community.repo` 文件。

   ```bash
   sudo wget https://dev.mysql.com/get/mysql57-community-release-el7-11.noarch.rpm
   ```

   - `sudo`：以超级用户权限执行命令。
   - `wget`：一个非交互式网络下载器，用于从指定的 URL 下载文件。

2. 安装 MySQL Yum 仓库包

   - 使用 `yum` 命令来本地安装刚刚下载的仓库包。这会将 MySQL 仓库信息添加到您的系统中。

   ```bas
   sudo yum localinstall -y mysql57-community-release-el7-11.noarch.rpm
   ```

   - `yum localinstall`：安装本地的 RPM 软件包，并自动处理该包本身的依赖关系。
   - `-y`：假设对所有提示回答 "yes"，自动确认安装。

3. 验证仓库是否添加成功

   ```bash
   yum repolist enabled | grep mysql
   ```

   - `yum repolist` enabled：列出所有已启用的 Yum 仓库。
   - `grep mysql`：过滤输出结果，只显示包含 "mysql" 的行。
   - 您应该能看到 `mysql-community` 和 `mysql-community-source` 仓库已被启用。

---

### 🧹 第二部分：卸载冲突的 MariaDB 和旧版 MySQL

在安装新 MySQL 之前，必须彻底清理系统上可能存在的冲突软件包，以确保安装环境干净。

1. 查找并移除 MariaDB（CentOS 7 默认自带）

   ```bash
   # 检查已安装的mariadb相关包
   rpm -qa | grep mariadb
   
   # 使用yum彻底移除它（推荐，因为它会同时移除依赖它的包）
   sudo yum remove -y mariadb-libs
   ```

   - `rpm -qa | grep mariadb`：查询所有已安装的包，并筛选出名称中包含 "mariadb" 的包。
   - `yum remove -y mariadb-libs`：移除指定的包及其所有依赖项。`-y` 选项自动确认卸载。

2. 查找并移除任何旧版的 MySQL（如果存在）

   ```bash
   # 检查已安装的mysql相关包
   rpm -qa | grep mysql
   
   # 如果上一步列出了任何包（如来自其他仓库的mysql），使用yum remove移除它们
   # 例如：sudo yum remove -y mysql57-community-release
   # 注意：如果只是旧版的仓库配置包，移除它是安全的。
   ```

   

### ⚙️ 第三部分：安装指定版本的 MySQL

默认情况下，新添加的仓库会指向 MySQL 5.7 系列的最新版本。我们需要将其配置为安装我们需要的特定版本 **5.7.26**。



1. 禁用默认仓库并启用指定版本仓库

   - 编辑 MySQL 仓库配置文件：

     ```bash
     sudo vi /etc/yum.repos.d/mysql-community.repo
     ```

   - 找到 `[mysql57-community]` 部分。

   - 确保 `enabled=1`，这表示启用 5.7 系列的仓库。

   - 为了确保安装绝对精确的版本，可以暂时将其他版本的仓库（如 `[mysql80-community]`）的 `enabled` 值设置为 `0`。

   - **关键步骤**：在 `[mysql57-community]` 部分下，添加一行 `exclude=mysql-community-server*`，然后保存退出。

     ```ini
     [mysql57-community]
     name=MySQL 5.7 Community Server
     baseurl=http://repo.mysql.com/yum/mysql-5.7-community/el/7/$basearch/
     enabled=1
     exclude=mysql-community-server* # 🚨 添加这行以排除默认安装最新server包
     gpgcheck=1
     gpgkey=file:///etc/pki/rpm-gpg/RPM-GPG-KEY-mysql
     ```

2. 清除 Yum 缓存并安装 MySQL 5.7.26

   ```bash
   # 清除缓存，确保获取最新的元数据
   sudo yum clean all
   sudo yum makecache
   
   # 安装 MySQL 5.7.26 的 server、client 等组件
   # yum 会自动解决所有依赖关系
   sudo yum install -y mysql-community-server-5.7.26 mysql-community-client-5.7.26
   ```

   - `yum clean all`：清理所有缓存的数据，如下载的软件包和旧的元数据。
   - `yum makecache`：生成新的元数据缓存。
   - `yum install -y mysql-community-server-5.7.26 ...`：安装指定版本的 MySQL 服务器和客户端包。`-y` 选项自动确认安装。

### 🚀 第四部分：启动服务并完成初始配置

安装完成后，需要启动服务并进行安全加固。

1. 启动 MySQL 服务并设置开机自启

   ```bash
   sudo systemctl start mysqld      # 启动MySQL服务
   sudo systemctl enable mysqld     # 设置开机自动启动
   sudo systemctl status mysqld     # 检查服务运行状态
   ```

   - `systemctl start`：启动一个系统服务。
   - `systemctl enable`：将一个服务设置为开机自动启动。
   - `systemctl status`：查看服务的当前状态，确认其处于 `active (running)`。

2. 获取初始临时 root 密码

   ```bash
   sudo grep 'temporary password' /var/log/mysqld.log
   ```

   - MySQL 在第一次启动时会自动初始化，并为 `root` 用户生成一个**临时随机密码**，该密码被记录在错误日志中。**请务必复制保存这个密码**。

3. 运行安全安装脚本

   ```bash
   sudo mysql_secure_installation
   ```

   - 这是一个交互式脚本，引导您完成一系列安全设置：
     1. Enter password for user root：**输入刚才获取的临时密码**。
     2. Change the password for root?：输入 `y`，然后为 root 用户设置一个**新的强密码**（需包含大小写字母、数字、特殊字符）。
     3. Remove anonymous users?：输入 `y`（移除匿名测试用户）。
     4. Disallow root login remotely?：输入 `y`（禁止 root 用户远程登录，增强安全）。
     5. Remove test database and access to it?：输入 `y`（移除测试数据库）。
     6. Reload privilege tables now?：输入 `y`（立即刷新权限，使所有更改生效）。



### 🔍 第五部分：验证安装并连接数据库

1. 使用新密码登录 MySQL 数据库

   ```bash
   mysql -u root -p
   ```

   - 执行此命令后，系统会提示您输入密码。请输入您在 `mysql_secure_installation` 步骤中设置的**新 root 密码**。
   - 如果成功，您将看到 MySQL 的命令行提示符 `mysql>`。

2. 查看已有数据库

   ```sql
   SHOW DATABASES;
   ```

   - 在 `mysql>` 提示符下执行此 SQL 命令，将显示所有初始化后的系统数据库：

   ```text
   +--------------------+
   | Database           |
   +--------------------+
   | information_schema | 📁 元数据库，存储数据库对象信息
   | mysql              | ⚙️  核心系统库，存储用户权限等
   | performance_schema | 📊 用于性能监控
   | sys                | 📈 提供性能数据的简易视图
   +--------------------+
   ```

3. 退出 MySQL 命令行

   ```sql
   exit;
   ```

   - 执行此命令即可退出 MySQL 客户端，返回系统 Shell。

### 📁 Yum 安装后的文件系统结构图

通过 Yum 方式安装，所有文件都遵循 RPM 的标准布局，与管理其他系统软件一致。

```reStructuredText
/
├── etc/
│   └── my.cnf                 # ♨️ 主配置文件！所有自定义配置均在此文件完成。
│   └── my.cnf.d/              # 配置片段目录 (通常无需手动修改)
│       └── mysql-server.cnf   # 服务端配置补充
├── var/
│   └── lib/
│       └── mysql/             # 💾 数据目录 (datadir) - 核心！所有数据库数据文件存放于此。
│           ├── ibdata1        # 系统表空间文件
│           ├── ib_logfile0    # InnoDB 重做日志 (Redo Log)
│           ├── ib_logfile1    # InnoDB 重做日志 (Redo Log)
│           ├── auto.cnf       # 存储服务器的 UUID
│           ├── mysql/         # 系统数据库 'mysql' 的表数据
│           ├── performance_schema/ # 系统数据库的表数据
│           └── ...
│   └── log/
│       └── mysqld.log         # 📝 错误日志文件！排查故障、查看初始密码必看。
└── usr/
    ├── bin/
    │   ├── mysql              # 🖥️  客户端命令行工具 (用于连接管理)
    │   ├── mysqldump          # 💽 数据库逻辑备份工具
    │   ├── mysqladmin         # 🛠️  管理工具 (如关闭服务、检查状态)
    │   └── ...
    ├── lib64/
    │   └── mysql/             # 📚 MySQL 相关的共享库文件
    └── share/
        └── mysql/             # 🗂️  共享数据文件 (错误消息、字符集、示例配置文件等)
```



**关键路径总结**：

- **🔧 配置目录**：`/etc/my.cnf` (主配置)
- **💾 数据目录**：`/var/lib/mysql`
- **📊 日志文件**：`/var/log/mysqld.log`
- **⚙️ 二进制工具**：`/usr/bin` (如 `mysql`, `mysqldump`)

至此，您已经使用纯 `yum` 命令在线成功安装并配置了指定版本（5.7.26）的 MySQL 服务器。这种方式管理起来最为方便，未来可以通过 `yum update` 命令轻松安装安全和漏洞修复更新。



# 貮、卸载MySQL 5/8/N

## 1.查看存在 MySQL 

```shell
rpm -qa | grep mysql
# 结果
mysql-community-common-5.7.43-1.el7.x86_64
mysql-community-server-5.7.43-1.el7.x86_64
mysql-community-common-8.0.26-1.el7.x86_64
mysql57-community-release-el7-10.noarch
mysql-community-client-5.7.43-1.el7.x86_64
mysql-community-libs-5.7.43-1.el7.x86_64
mysql-community-libs-compat-5.7.43-1.el7.x86_64
```

​	嗯，用户给了一个文件内容，里面是CentOS 7系统上通过rpm命令查到的MySQL相关包，主要是5.7和8.0版本的混合安装。用户想彻底卸载MySQL 5版本，包括所有相关内容。

​	首先得确认用户当前环境里到底装了哪些MySQL 5的包。从文件内容看，有5.7.43的common、server、client、libs等，还有一个8.0.26的common，可能是之前安装8.0时留下的，但主要问题在5.7版本。

​	用户可能是在准备升级到MySQL 8.0，或者完全移除MySQL，但遇到了版本冲突的问题。深层需求可能是想清理干净系统，避免残留文件影响后续安装或运行。

​	需要分步骤处理：先停止服务，再卸载所有5.7相关的包，注意处理依赖关系，然后清理残余文件和数据目录，最后验证是否卸载彻底。还得提醒用户备份数据，因为卸载会删除所有数据文件。

​	**您的系统上混合安装了 MySQL 5.7 和 8.0 的 `common` 包，但主体是 MySQL 5.7。**



---

---

## 2.卸载前极其重要的注意事项

### 2.1 数据备份！数据备份！数据备份！

卸载 MySQL 包或删除数据目录将**永久销毁所有数据库数据**。如果数据库中有任何重要数据，请务必先进行备份。

- 使用 `mysqldump` 命令备份所有数据库：

  ```shell
  # 在停止服务前执行，将密码替换为您的root密码
  mysqldump -u root -p --all-databases > all_databases_backup.sql
  ```

- 或者，直接复制整个数据目录（`/var/lib/mysql`）进行物理备份。

### 2.2 停止服务

1. **停止服务**：卸载前必须先停止正在运行的 MySQL 服务，否则可能无法正常卸载某些组件。

---

## 3.详细卸载步骤

### 3.1 第1步：检查MySQL服务状态并停止服务

```bash
# 检查 MySQL 服务是否正在运行
systemctl status mysqld
```

- **命令含义**：`systemctl status mysqld` 用于查看系统服务 `mysqld` 的当前状态（Active）、是否启用开机自启（Loaded）以及最近的日志。

```bash
# 如果服务正在运行，则停止它
systemctl stop mysqld
```

- **命令含义**：`systemctl stop mysqld` 命令会向 `mysqld` 服务发送停止信号， gracefully 地关闭 MySQL 服务器进程。

```bash
# 禁止 MySQL 服务开机自启（确保卸载后不会因试图启动一个不存在的服务而报错）
systemctl disable mysqld
```

- **命令含义**：`systemctl disable mysqld` 会移除服务的开机自启链接，防止系统重启后自动尝试启动 MySQL。

### 3.2 第2步：使用 RPM 卸载所有 MySQL 5.7 相关的包

根据您提供的列表，我们需要卸载所有名字中包含 `5.7` 的包。**请严格按照以下顺序卸载**，以避免依赖问题。

```bash
# 1. 卸载 mysql-community-server（服务器主程序）
rpm -evh --nodeps mysql-community-server-5.7.43-1.el7.x86_64

# 2. 卸载 mysql-community-client（客户端工具，如mysql命令）
rpm -evh --nodeps mysql-community-client-5.7.43-1.el7.x86_64

# 3. 卸载 mysql-community-libs 和 mysql-community-libs-compat（共享库）
rpm -evh --nodeps mysql-community-libs-5.7.43-1.el7.x86_64
rpm -evh --nodeps mysql-community-libs-compat-5.7.43-1.el7.x86_64

# 4. 卸载 mysql-community-common（公共文件）
# 注意：这里有一个 8.0 和 5.7 同名的包，务必指定完整版本号卸载 5.7 的
rpm -evh --nodeps mysql-community-common-5.7.43-1.el7.x86_64

# 5. 卸载用于安装 MySQL 5.7 的 Yum 源配置包（这不是MySQL软件本身，但建议移除）
rpm -evh --nodeps mysql57-community-release-el7-10.noarch
```



- **命令含义**：
  - `rpm -evh`：`-e` 是 erase（擦除/卸载）的意思；`-vh`是提供删除的软件包名称及其详细信息。
  - `--nodeps`：忽略依赖关系，强制卸载。**在卸载MySQL时常用此选项**，因为包之间的依赖环可能会阻止正常卸载。由于我们的目标是全部卸载，所以可以忽略它们之间的依赖。
  - 包名：必须提供完整的包名，如 `mysql-community-server-5.7.43-1.e17.x86_64`，版本和发行号必须完全匹配。

**重要**：您提供的列表中有一个 `mysql-community-common-8.0.26-1.e17.x86_64`。这是 MySQL 8.0 的组件。如果您**不打算**使用 MySQL 8.0，也应该将其卸载：`rpm -e --nodeps mysql-community-common-8.0.26-1.e17.x86_64`。如果您打算安装 MySQL 8.0，则应保留它。

### 3.3 第3步：查找并删除残余的 MySQL 文件和目录

使用 `rpm` 卸载软件不会删除用户创建的配置文件和数据文件。为了彻底清除，我们需要手动删除这些残留物。

```bash
# 查找系统中可能残留的 MySQL 相关文件和目录
find / -name '*mysql*'
```

- **命令含义**：在全盘（`/`）搜索所有名字中包含 `mysql` 的文件和目录。这可以帮助你发现任何遗漏的配置文件或数据目录。查看输出结果，重点关注以下目录：

现在，**手动删除**以下关键目录和文件：

```bash
# 删除 MySQL 的数据目录（这是最重要的，包含所有数据库文件）
rm -rf /var/lib/mysql

# 删除 MySQL 的配置文件
rm -rf /etc/my.cnf
rm -rf /etc/my.cnf.d
rm -rf /etc/mysql/

# 删除 MySQL 的日志文件
rm -rf /var/log/mysqld.log
# 旧的日志可能被轮转，例如 mysqld.log.1, mysqld.log.2.gz等，也一并检查删除
rm -rf /var/log/mysqld.log.*

# 删除 MySQL 的 socket 文件和进程 ID 文件（如果存在）
rm -rf /var/run/mysqld/

# 删除一些系统缓存和临时文件（可选）
rm -rf /tmp/mysql.sock
```



### 3.4 第4步：检查并清理 MySQL 用户和用户组（如果不再需要）

```bash
# 检查是否存在 mysql 用户和用户组
id mysql
```

- **命令含义**：`id mysql` 命令检查系统上是否存在名为 `mysql` 的用户。

如果命令返回了用户信息，并且您确认没有其他程序（如 MariaDB）使用该用户，可以删除它：

```bash
# 删除 mysql 用户
userdel mysql

# 删除 mysql 用户组
groupdel mysql
```



### 3.5 第5步：验证是否卸载干净

这是最后一步，用于确认系统已恢复洁净状态。

1. **再次检查 RPM 包列表**：

```bash
rpm -qa | grep -i mysql
```

- **命令含义**：再次列出所有已安装的 MySQL 相关包。理想的输出应该是**空**的，或者只包含您计划保留的包（如之前提到的 8.0 的 `common` 包）。如果还有 5.7 的包，请用 `rpm -e --nodeps <package-name>` 继续卸载。

2. 检查残余文件：

```bash
# 检查关键目录是否已删除
ls -lad /var/lib/mysql
ls -lad /etc/my.cnf
ls -lad /etc/my.cnf.d

# 再次运行查找命令，看是否还有大量明显的mysql文件
find / -name '*mysql*' | grep -v 'snap' | grep -v 'vim' # 过滤掉一些无关结果
```

- **命令含义**：这些 `ls` 命令会检查关键目录是否已被成功删除。如果显示 "No such file or directory" 则表示成功。`find` 命令可能会发现一些无关紧要的文件（如编辑器备份文件、Snap包相关文件），这些通常可以忽略。

3. 检查服务状态：

```bash
systemctl status mysqld
```

- **命令含义**：此时应该显示 `Unit mysqld.service could not be found.` 或 `loaded (failed...)`，这表明服务单元文件也已被移除。



### 3.6 终极决绝（完全删除）

```bash
#!/bin/bash

# 确认执行
read -p "确定要删除所有MySQL相关内容吗？(y/N): " confirm
if [[ "$confirm" != "y" && "$confirm" != "Y" ]]; then
    echo "操作已取消"
    exit 0
fi

# 查找文件（排除/home/xiaoming目录）
find / -name '*mysql*' -not -path '/home/xiaoming/*' 2>/dev/null > log.log

# 检查查找结果
if [ ! -s "log.log" ]; then
    echo "未找到任何MySQL相关文件"
    exit 0
fi

echo "即将删除以下文件："
cat log.log
echo "--------------------------------"

# 最终确认
read -p "确认删除以上所有文件？(y/N): " final_confirm
if [[ "$final_confirm" != "y" && "$final_confirm" != "Y" ]]; then
    echo "操作已取消"
    exit 0
fi

# 执行删除操作
while IFS= read -r path; do
    if [ -e "$path" ]; then
        echo "删除: $path"
        rm -rf "$path"
    fi
done < log.log

echo "--------------------------------"
echo "所有操作已完成。删除记录已保存到 log.log"
```



使用说明：

1. 将脚本保存为 `remove_mysql.sh`
2. 给执行权限：`chmod +x remove_mysql.sh`
3. 运行脚本：`./remove_mysql.sh`

脚本特点：

1. 双重确认机制，防止误操作
2. 自动排除 `/home/xiaoming` 目录（排除待安装MySQL）
3. 显示所有将被删除的路径
4. 所有删除操作都会实时显示
5. 记录文件保存在当前目录的 `log.log` 中
6. 处理了特殊字符路径（使用 `IFS=` 和 `-r` 参数）

注意事项：

- 需要 root 权限才能删除系统文件
- 删除前请务必确认备份重要数据
- 某些系统文件可能需要使用 `sudo` 执行
- 如果遇到权限错误，可能需要以 root 身份运行

---

### 3.7 完善的MySQL清理脚本（3.6足以）

以下是一个更加完善的MySQL清理脚本，包含多重保护机制、权限检查、详细日志记录和状态报告：

```bash
#!/bin/bash

# 脚本配置
LOG_FILE="./mysql_cleanup_$(date +%Y%m%d_%H%M%S).log"
EXCLUDE_PATTERNS=(
    "/home/*"
    "/var/*"
    "/usr/local/*"
    "/opt/*"
)

# 检查权限
if [ "$EUID" -ne 0 ]; then
    echo "警告: 需要root权限才能删除系统文件"
    read -p "是否继续? (y/N): " continue_as_user
    if [[ "$continue_as_user" != "y" && "$continue_as_user" != "Y" ]]; then
        echo "操作已取消"
        exit 1
    fi
fi

# 确认执行
echo "=== MySQL清理脚本 ==="
echo "此脚本将查找并删除系统上的MySQL相关文件"
echo "排除目录: ${EXCLUDE_PATTERNS[*]}"
echo "日志文件: $LOG_FILE"
echo ""
read -p "确定要继续吗? (y/N): " confirm
if [[ "$confirm" != "y" && "$confirm" != "Y" ]]; then
    echo "操作已取消"
    exit 0
fi

# 创建排除参数
exclude_args=()
for pattern in "${EXCLUDE_PATTERNS[@]}"; do
    exclude_args+=(-not -path "$pattern/*")
done

# 查找MySQL相关文件
echo "正在查找MySQL相关文件..." | tee -a "$LOG_FILE"
find / -name '*mysql*' "${exclude_args[@]}" 2>/dev/null > /tmp/mysql_files.tmp

# 检查查找结果
file_count=$(wc -l < /tmp/mysql_files.tmp)
if [ "$file_count" -eq 0 ]; then
    echo "未找到任何MySQL相关文件" | tee -a "$LOG_FILE"
    rm -f /tmp/mysql_files.tmp
    exit 0
fi

# 显示找到的文件
echo "找到 $file_count 个MySQL相关文件:" | tee -a "$LOG_FILE"
cat /tmp/mysql_files.tmp | tee -a "$LOG_FILE"
echo ""

# 最终确认
read -p "确认删除以上所有文件? (输入'DELETE'确认): " final_confirm
if [ "$final_confirm" != "DELETE" ]; then
    echo "操作已取消" | tee -a "$LOG_FILE"
    rm -f /tmp/mysql_files.tmp
    exit 0
fi

# 执行删除操作
echo "开始删除操作..." | tee -a "$LOG_FILE"
deleted_count=0
rejected_count=0

while IFS= read -r path; do
    if [ -e "$path" ]; then
        # 尝试删除
        if rm -rf "$path" 2>/dev/null; then
            echo "[DELETE] $path" | tee -a "$LOG_FILE"
            ((deleted_count++))
        else
            # 尝试使用sudo删除（如果用户有sudo权限）
            if sudo rm -rf "$path" 2>/dev/null; then
                echo "[DELETE] $path (使用sudo)" | tee -a "$LOG_FILE"
                ((deleted_count++))
            else
                echo "[REJECT] $path (权限不足)" | tee -a "$LOG_FILE"
                ((rejected_count++))
            fi
        fi
    else
        echo "[SKIP] $path (文件不存在)" | tee -a "$LOG_FILE"
    fi
done < /tmp/mysql_files.tmp

# 清理临时文件
rm -f /tmp/mysql_files.tmp

# 输出摘要
echo "" | tee -a "$LOG_FILE"
echo "=== 操作完成 ===" | tee -a "$LOG_FILE"
echo "已删除: $deleted_count 个文件" | tee -a "$LOG_FILE"
echo "拒绝访问: $rejected_count 个文件" | tee -a "$LOG_FILE"
echo "详细日志已保存到: $LOG_FILE" | tee -a "$LOG_FILE"
```

**脚本特点**

1. **权限检查**：
   - 检测是否以root权限运行
   - 提供非root用户继续选项
   - 尝试使用sudo删除需要权限的文件
2. **多重确认机制**：
   - 初始确认
   - 文件列表预览
   - 最终确认（需要输入"DELETE"）
3. **灵活的排除模式**：
   - 可配置多个排除路径模式
   - 默认排除常见需要保留的目录
4. **详细日志记录**：
   - 带时间戳的日志文件
   - 记录每个文件的操作状态（DELETE/REJECT/SKIP）
   - 操作摘要统计
5. **错误处理**：
   - 处理文件不存在的情况
   - 处理权限不足的情况
   - 提供详细的错误信息

###### **使用说明**

1. 将脚本保存为 `cleanup_mysql.sh`
2. 给执行权限：`chmod +x cleanup_mysql.sh`
3. 运行脚本：`./cleanup_mysql.sh`

**自定义排除目录**

要添加或修改排除的目录，编辑脚本中的 `EXCLUDE_PATTERNS` 数组：

```bash
EXCLUDE_PATTERNS=(
    "/home/*"
    "/var/*"
    "/usr/local/*"
    "/opt/*"
    "/your/custom/path/*"
)
```

这个脚本提供了多重保护机制，确保不会意外删除重要文件，同时提供了详细的日志记录，方便追踪操作结果。



---

ed*)RA1hsJ:F

```
/usr/local/mysql/mysql-8.0.26/bin/mysql -u root -p -S /tmp/mysql80.sock
```

```
ALTER USER 'root'@'localhost' IDENTIFIED BY '12345';
FLUSH PRIVILEGES;
```

---

## 4.总结

您已经完成了 CentOS 7 上 MySQL 5.7 的彻底卸载。整个过程的核心是：

1. **停止并禁用服务**。
2. **使用 rpm -e --nodeps 按顺序卸载所有相关 RPM 包**。
3. **手动清理残留的配置文件、数据目录和日志文件**。
4. **最后进行验证**，确保包、文件和服务都已清理干净。

现在您的系统已经准备好安装新的 MySQL 版本（如 8.0）或者其他数据库软件了。在安装新版本前，请确保已添加正确的官方 Yum 源。



>





+++

---

# 叁、MySQL多版本安装



> MySQL 多版本管理结构图.txt

```tex
/usr/local/
├── mysql/
│   ├── mysql-5.7.43/          # MySQL 5.7 安装目录
│   │   ├── bin/               # 可执行文件
│   │   ├── data/              # 数据目录 (符号链接到 /data/mysql/mysql57)
│   │   └── my.cnf             # 专用配置文件
│   └── mysql-8.0.26/          # MySQL 8.0 安装目录
│       ├── bin/               # 可执行文件
│       ├── data/              # 数据目录 (符号链接到 /data/mysql/mysql80)
│       └── my.cnf             # 专用配置文件 -- (有无都可)
├── scripts/
│   └── mysql_control.sh       # 统一管理脚本
└── etc/
    ├── my57.cnf               # MySQL 5.7 配置文件
    └── my80.cnf               # MySQL 8.0 配置文件

/data/
└── mysql/
    ├── mysql57/               # MySQL 5.7 数据目录
    └── mysql80/               # MySQL 8.0 数据目录

/etc/systemd/system/
├── mysql57.service            # MySQL 5.7 服务文件
└── mysql80.service            # MySQL 8.0 服务文件
```

​    在 CentOS 7 上安装多版本 MySQL（5.7.26 和 8.0.26）并避免冲突，建议使用**二进制包安装**（非 yum），以便灵活控制版本和路径。以下是详细步骤：

## ✅ 1、环境准备（以 root 用户操作）

```bash
# 创建目录结构（按你提供的结构图）
mkdir -p /usr/local/mysql /usr/local/scripts /usr/local/etc /data/mysql
```



## ✅ 2、安装 MySQL 8.0.26

#### 1. 下载并解压二进制包

```bash
cd /tmp
wget https://dev.mysql.com/get/Downloads/MySQL-8.0/mysql-8.0.26-linux-glibc2.12-x86_64.tar.xz
tar -xf mysql-8.0.26-linux-glibc2.12-x86_64.tar.xz -C /usr/local/mysql/
mv /usr/local/mysql/mysql-8.0.26-linux-glibc2.12-x86_64 /usr/local/mysql/mysql-8.0.26
```

#### 2. 创建 MySQL 用户和组（若不存在）

```bash
groupadd mysql
useradd -r -g mysql -s /bin/false mysql
```

#### 3. 创建数据目录并授权

```bash
mkdir -p /data/mysql/mysql80
chown -R mysql:mysql /data/mysql/mysql80
```

#### 4. 初始化 MySQL 8.0

```bash
cd /usr/local/mysql/mysql-8.0.26
./bin/mysqld --initialize --user=mysql --basedir=/usr/local/mysql/mysql-8.0.26 --datadir=/data/mysql/mysql80
```

**注意：记录输出的临时密码**，如：

```tex
[Note] A temporary password is generated for root@localhost: xxxxxx
```

#### 5. 创建配置文件

```bash
cat > /usr/local/etc/my80.cnf << EOF
[mysqld]
basedir=/usr/local/mysql/mysql-8.0.26
datadir=/data/mysql/mysql80
socket=/tmp/mysql80.sock
port=3307
log-error=/data/mysql/mysql80/error.log
pid-file=/data/mysql/mysql80/mysql.pid

[client]
socket=/tmp/mysql80.sock
port=3307
EOF
```

#### 6. 创建 systemd 服务文件

```bash
cat > /etc/systemd/system/mysql80.service << EOF
[Unit]
Description=MySQL 8.0 Server
After=network.target

[Service]
User=mysql
Group=mysql
ExecStart=/usr/local/mysql/mysql-8.0.26/bin/mysqld --defaults-file=/usr/local/etc/my80.cnf
Restart=on-failure

[Install]
WantedBy=multi-user.target
EOF
```

#### 7. 启动 MySQL 8.0

```bash
systemctl daemon-reload
systemctl start mysql80
systemctl enable mysql80
```

#### 8. 连接并修改 root 密码

```bash
/usr/local/mysql/mysql-8.0.26/bin/mysql -u root -p -S /tmp/mysql80.sock
```

输入刚才记录的临时密码，然后：

```sql
ALTER USER 'root'@'localhost' IDENTIFIED BY '你的新密码';
FLUSH PRIVILEGES;
exit;
```

## ✅ 3、安装 MySQL 5.7.26

#### 1. 下载并解压二进制包

```bash
cd /tmp
wget https://dev.mysql.com/get/Downloads/MySQL-5.7/mysql-5.7.26-linux-glibc2.12-x86_64.tar.gz
tar -xf mysql-5.7.26-linux-glibc2.12-x86_64.tar.gz -C /usr/local/mysql/
mv /usr/local/mysql/mysql-5.7.26-linux-glibc2.12-x86_64 /usr/local/mysql/mysql-5.7.26
```

#### 2. 创建数据目录并授权

```bash
mkdir -p /data/mysql/mysql57
chown -R mysql:mysql /data/mysql/mysql57
```

#### 3. 初始化 MySQL 5.7

```bash
cd /usr/local/mysql/mysql-5.7.26
./bin/mysqld --initialize --user=mysql --basedir=/usr/local/mysql/mysql-5.7.26 --datadir=/data/mysql/mysql57
```

**记录临时密码**

#### 4. 创建配置文件

```bash
cat > /usr/local/etc/my57.cnf << EOF
[mysqld]
basedir=/usr/local/mysql/mysql-5.7.26
datadir=/data/mysql/mysql57
socket=/tmp/mysql57.sock
port=3306
log-error=/data/mysql/mysql57/error.log
pid-file=/data/mysql/mysql57/mysql.pid

[client]
socket=/tmp/mysql57.sock
port=3306
EOF
```

#### 5. 创建 systemd 服务文件

```bash
cat > /etc/systemd/system/mysql57.service << EOF
[Unit]
Description=MySQL 5.7 Server
After=network.target

[Service]
User=mysql
Group=mysql
ExecStart=/usr/local/mysql/mysql-5.7.26/bin/mysqld --defaults-file=/usr/local/etc/my57.cnf
Restart=on-failure

[Install]
WantedBy=multi-user.target
EOF
```



#### 6. 启动 MySQL 5.7

```bash
systemctl daemon-reload
systemctl start mysql57
systemctl enable mysql57
```

#### 7. 连接并修改 root 密码

```bash
/usr/local/mysql/mysql-5.7.26/bin/mysql -u root -p -S /tmp/mysql57.sock
```

输入临时密码后修改密码：

```bash
ALTER USER 'root'@'localhost' IDENTIFIED BY '你的新密码';
FLUSH PRIVILEGES;
exit;
```



## ✅ 4、验证安装



```bash
# 查看服务状态
systemctl status mysql57
systemctl status mysql80

# 查看数据库列表
/usr/local/mysql/mysql-5.7.26/bin/mysql -u root -p -S /tmp/mysql57.sock -e "SHOW DATABASES;"
/usr/local/mysql/mysql-8.0.26/bin/mysql -u root -p -S /tmp/mysql80.sock -e "SHOW DATABASES;"
```



## ✅ 5、总结



| 项目        | MySQL 5.7.26                    | MySQL 8.0.26                    |
| :---------- | :------------------------------ | :------------------------------ |
| 安装目录    | `/usr/local/mysql/mysql-5.7.26` | `/usr/local/mysql/mysql-8.0.26` |
| 数据目录    | `/data/mysql/mysql57`           | `/data/mysql/mysql80`           |
| 配置文件    | `/usr/local/etc/my57.cnf`       | `/usr/local/etc/my80.cnf`       |
| 服务名      | `mysql57.service`               | `mysql80.service`               |
| Socket 文件 | `/tmp/mysql57.sock`             | `/tmp/mysql80.sock`             |
| 端口        | 3306                            | 3307                            |



### 📌 注意事项：

1. **避免 yum 安装冲突**：使用二进制包安装，完全独立于系统自带的 MySQL。
2. **端口与 socket 分离**：5.7 使用 3306，8.0 使用 3307，避免冲突。
3. **服务独立**：使用 systemd 服务文件分别管理。
4. **数据目录分离**：避免版本间数据混淆。
5. **初始化密码**：务必记录初始化时的临时密码。

如果需要进一步优化（如设置环境变量、创建快捷命令等），可自行扩展。



# 肆、优化多版本 MySQL 安装与管理

基于您的需求，我将提供一些优化建议，包括环境变量设置、命令别名创建以及符号链接策略，以简化多版本 MySQL 的管理。

## 1.优化方案

### 1.创建版本化符号链接（推荐方法）

为每个 MySQL 版本创建带有版本后缀的符号链接，这样可以避免命令冲突，同时保持清晰的版本管理。

```bash
# 为 MySQL 5.7 创建带版本后缀的符号链接
mkdir -p /usr/local/mysql/mysql-5.7.26/bin-link
cd /usr/local/mysql/mysql-5.7.26/bin
for cmd in *; do
  ln -sf ../bin/$cmd /usr/local/mysql/mysql-5.7.26/bin-link/${cmd}57
done

# 为 MySQL 8.0 创建带版本后缀的符号链接
mkdir -p /usr/local/mysql/mysql-8.0.26/bin-link
cd /usr/local/mysql/mysql-8.0.26/bin
for cmd in *; do
  ln -sf ../bin/$cmd /usr/local/mysql/mysql-8.0.26/bin-link/${cmd}80
done
```

### 2. 设置环境变量

将两个版本的符号链接目录添加到系统 PATH 中：

```bash
# 创建环境变量配置文件
cat > /etc/profile.d/mysql_versions.sh << 'EOF'
export MYSQL57_HOME=/usr/local/mysql/mysql-5.7.26
export MYSQL80_HOME=/usr/local/mysql/mysql-8.0.26
export PATH=$MYSQL57_HOME/bin-link:$MYSQL80_HOME/bin-link:$PATH
EOF

# 立即生效
source /etc/profile.d/mysql_versions.sh
```

### 3. 创建常用命令别名

为了方便使用，可以创建一些常用命令的别名：

```bash
# 添加到 ~/.bashrc 或 /etc/bashrc
echo "alias mysql57='mysql57 -S /tmp/mysql57.sock'" >> ~/.bashrc
echo "alias mysql80='mysql80 -S /tmp/mysql80.sock'" >> ~/.bashrc
echo "alias mysqldump57='mysqldump57 -S /tmp/mysql57.sock'" >> ~/.bashrc
echo "alias mysqldump80='mysqldump80 -S /tmp/mysql80.sock'" >> ~/.bashrc
source ~/.bashrc
```

### 4. 创建统一管理脚本

按照您提供的结构图，创建统一管理脚本 `/usr/local/scripts/mysql_control.sh`：

```bash
#!/bin/bash

# MySQL 多版本控制脚本
MYSQL57_SERVICE="mysql57"
MYSQL80_SERVICE="mysql80"
MYSQL57_SOCKET="/tmp/mysql57.sock"
MYSQL80_SOCKET="/tmp/mysql80.sock"

case "$1" in
    start)
        systemctl start $MYSQL57_SERVICE
        systemctl start $MYSQL80_SERVICE
        ;;
    stop)
        systemctl stop $MYSQL57_SERVICE
        systemctl stop $MYSQL80_SERVICE
        ;;
    restart)
        systemctl restart $MYSQL57_SERVICE
        systemctl restart $MYSQL80_SERVICE
        ;;
    status)
        systemctl status $MYSQL57_SERVICE
        echo "----------------------------------------"
        systemctl status $MYSQL80_SERVICE
        ;;
    connect57)
        mysql57 -S $MYSQL57_SOCKET -u root -p
        ;;
    connect80)
        mysql80 -S $MYSQL80_SOCKET -u root -p
        ;;
    *)
        echo "用法: $0 {start|stop|restart|status|connect57|connect80}"
        exit 1
        ;;
esac

exit 0
```

给脚本添加执行权限：

```bash
chmod +x /usr/local/scripts/mysql_control.sh
```

### 5. 验证优化结果

测试设置是否生效：

```bash
# 检查命令是否可用
which mysql57
which mysql80

# 检查版本
mysql57 --version
mysql80 --version

# 测试连接
mysql57 -e "SELECT VERSION();"
mysql80 -e "SELECT VERSION();"

# 测试管理脚本
/usr/local/scripts/mysql_control.sh status
```

## 2.其他建议

1. **配置文件管理**：
   - 保持每个版本的配置文件独立，如您已经做的
   - 可以考虑添加一个通用配置片段，包含共同设置，然后在各版本配置中包含它
2. **备份策略**：
   - 为每个版本创建独立的备份脚本
   - 确保备份文件命名包含版本信息和日期
3. **日志管理**：
   - 确保每个版本的错误日志、慢查询日志等分开存储
   - 定期轮转和清理日志文件
4. **监控**：
   - 为每个版本设置独立的监控项
   - 使用不同端口进行监控数据采集
5. **安全性**：
   - 确保每个版本使用不同的密码
   - 定期审计用户权限

## 3.总结

通过上述优化，您将获得一个更加清晰和易管理的多版本 MySQL 环境：

1. **命令区分**：通过版本后缀区分不同版本的命令，避免冲突
2. **环境变量**：设置版本特定的环境变量，简化路径引用
3. **统一管理**：通过统一脚本管理两个版本的服务
4. **便捷使用**：通过别名简化常用命令的使用

   这种方案既保持了版本的独立性，又提供了便捷的管理方式，符合您的要求而不使用全局的软链接，而是为每个版本创建了独立的符号链接目录。

要使用这些功能，只需记住：

- 使用 `mysql57` 和 `mysql80` 命令分别访问不同版本
- 使用 `/usr/local/scripts/mysql_control.sh` 脚本管理服务
- 通过设置的环境变量引用各版本的安装目录



---

---

# 伍、常见问题

## 1.解决 MySQL 连接错误：Socket 文件路径问题

MySQL客户端-默认配置文件顺序

#### 1. 问题复现

```bash
[root@bogon ~]# mysql80 -uroot -p
Enter password: 
ERROR 2002 (HY000): Can't connect to local MySQL server through socket '/tmp/mysql.sock' (2)
```

#### 2. 原因分析

MySQL80客户端默认读取配置文件的顺序是：`/etc/my.cnf` `/etc/mysql/my.cnf` `/usr/local/mysql/etc/my.cnf` `~/.my.cnf `(注：优先顺序从左到右，级别由低到高)

```bash
[root@bogon ~]# mysql80 --help | grep "Default options" -A 5
Default options are read from the following files in the given order:
/etc/my.cnf /etc/mysql/my.cnf /usr/local/mysql/etc/my.cnf ~/.my.cnf 
The following groups are read: mysql client
The following options may be given as the first argument:
--print-defaults        Print the program argument list and exit.
--no-defaults           Don't read default options from any option file,
```

但是我们是通过手动配置MySQL的配置文件路径，并没有选择MySQL默认安装路径，而该自定义配置文件并没有让`mysql`指令读取到`/usr/local/etc/my80.cnf`该文件中的内容，所有导致出现错误(指定的配置文件`/usr/local/etc/my80.cnf`并不在这个顺序中，因此不会被读取。)。

因此 MySQL 客户端默认尝试连接 `/tmp/mysql.sock`，但我们的 MySQL 8.0 实例实际使用的是 `/tmp/mysql80.sock`。



#### 3. 解决方法

1. 方法一: **通过在指令中添加配置路路径**(可选)

>[root@bogon ~]# mysql80 --defaults-file=/usr/local/etc/my80.cnf -uroot -p
>Enter password: 
>Welcome to the MySQL monitor.  Commands end with ; or \g.

- `--defaults-file`: 指定读取mysql客户端配置文件所在路径。



2. 方法二：**通过在指令中添加socket路径**（不推荐）

>[root@bogon ~]# mysql80 --socket=/tmp/mysql80.sock -uroot -p
>Enter password: 
>Welcome to the MySQL monitor.  Commands end with ; or \g.

- `--socket`: 指定套接字文件所在路径.（-S简写方式）

> \# 等价于下面这条指令
>
> mysql80 -S /tmp/mysql80.sock -uroot -p

> 不推荐：因为还是没有读取mysql客户端中相应的配置内容，my80.cnf没能用到，所以不推荐。



3. 方法三：**环境变量MYSQL_UNIX_PORT来指定socket路径**（不可用）

```bash
# 设置环境变量
export MYSQL_UNIX_PORT=/tmp/mysql80.sock
# 取消环境变量
unset MYSQL_UNIX_PORT
```

><mark>不可用</mark>：<span style='color:red;'>所有mysql版本共享这一个socket，这是绝对不允许的。</span>





#### 4.优化mysql指令

##### 1- 通过



##### 2- 更新环境变量和别名

1. 设置指令别名

```bash
# 更新环境变量配置文件 （之前配置了，这条指令可忽略）
cat > /etc/profile.d/mysql_versions.sh << 'EOF'
export MYSQL57_HOME=/usr/local/mysql/mysql-5.7.26
export MYSQL80_HOME=/usr/local/mysql/mysql-8.0.26
export PATH=$MYSQL57_HOME/bin-link:$MYSQL80_HOME/bin-link:$PATH
EOF

# 1. 更新别名
echo "alias mysql57='mysql57 --defaults-file=/usr/local/etc/my57.cnf'" >> ~/.bashrc
echo "alias mysql80='mysql80 --defaults-file=/usr/local/etc/my80.cnf'" >> ~/.bashrc
echo "alias mysqldump57='mysqldump57 --defaults-file=/usr/local/etc/my57.cnf'" >> ~/.bashrc
echo "alias mysqldump80='mysqldump80 --defaults-file=/usr/local/etc/my80.cnf'" >> ~/.bashrc

# 使配置生效
# （之前配置过了就跳过)
source /etc/profile.d/mysql_versions.sh
# 2. 配置别名到环境变量
source ~/.bashrc
```



2. 取消别名设置

```bash
unalias mysql57
unalias mysql80
unalias mysqldump57
unalias mysqldump80

# 删除脚本(可选)
rm -f ~/.bashrc
```

3. 验证配置

检查配置是否正确应用：

```bash
# 检查别名是否正确
which mysql80

# 检查MySQL 8.0配置
mysql80 --print-defaults

# 检查MySQL 5.7配置
mysql57 --print-defaults

# 测试连接
mysql80 -uroot -p -e "SELECT VERSION();"
```

4. 重启 MySQL 服务

```bash
# 重启MySQL服务
systemctl restart mysql80
systemctl restart mysql57

# 检查服务状态
systemctl status mysql80
systemctl status mysql57
```



#### 总结

1. **问题原因**：MySQL客户端默认尝试连接 `/tmp/mysql.sock`，但我们的多版本安装使用了不同的socket路径。
2. **解决方案**：
   - 修改各版本的配置文件，确保socket路径正确
   - 创建客户端配置文件，指定各版本的默认连接参数
   - 更新环境变量和别名，确保使用正确的配置
3. **验证方法**：
   - 使用 `--print-defaults` 检查配置
   - 测试连接是否成功
   - 检查socket文件和服务状态

## 2.2002 - Can't connect to server on '192.168.25.10' (10060)

解决Navicat连接MySQL的问题。你遇到的 `2002 - Can't connect to server on '192.168.25.10' (10060)` 错误非常典型，通常是由网络层面的问题引起的。

### 1.问题根源分析

这个错误意味着Navicat在尝试连接你指定的IP地址和端口（默认3306或其他(如3307)）时，无法建立TCP连接。可能的原因有：

1. **防火墙阻拦**：Linux服务器的防火墙（firewalld/iptables）没有允许3306端口的流量通过。
2. **MySQL未监听公网连接**：MySQL默认只监听本地的连接（`127.0.0.1`），你需要配置它监听所有网络接口（`0.0.0.0`）或特定IP。
3. **用户权限问题**：连接MySQL的用户被限定为只能从 `localhost` 或特定主机连接，而不是从你Navicat所在的机器IP连接。
4. **MySQL服务未正常运行**：但从你的 `systemctl status` 看，服务是正常运行的，所以可以排除这一点。



### 2.解决方案（请按顺序检查和操作）

#### 第1步：确认MySQL的网络绑定配置

这是最常见的原因。MySQL默认只允许本地连接，你需要修改其配置文件。

1. 编辑MySQL配置文件：

   你的配置文件路径是 `/usr/local/etc/my80.cnf`（从你的service文件里看到的）。
   使用vim或nano编辑器打开它：

   ```bash
   vim /usr/local/etc/my80.cnf
   ```

2. **找到 [mysqld] 段**，并添加或修改 `bind-address` 这一行：

   ```ini
   [mysqld]
   bind-address = 0.0.0.0  # 让MySQL监听所有网络接口
   # 或者也可以写成 bind-address = 192.168.25.10 (你服务器的IP→ifconfig)
   ```

   如果这一行存在且被注释（以 `#` 开头）或者值是 `127.0.0.1`，就按上面修改。

3. **保存文件并重启MySQL服务**：

   ```bash
   systemctl restart mysql80
   systemctl status mysql80  # 确认重启后状态依然是active (running)
   ```



#### 第2步：正确配置防火墙

你之前的操作 `firewall-cmd --add-service=mysql80` 失败是因为firewalld内置的服务列表里没有 `mysql80` 这个名称。标准的MySQL服务名是 **mysql**。



1. **添加防火墙规则，开放3306端口**。有两种方法，任选其一即可：

   **方法A：使用服务名（推荐）**

   ```bash
   sudo firewall-cmd --permanent --add-service=mysql  # 注意这里是mysql，不是mysql80
   sudo firewall-cmd --reload
   ```

   **方法B：直接指定端口号（更直接）**

   ```bash
   sudo firewall-cmd --permanent --add-port=3306/tcp
   sudo firewall-cmd --reload
   ```

2. 验证规则是否生效：

   ```bash
   sudo firewall-cmd --list-all
   ```

   你会在输出的 `services:` 或 `ports:` 部分看到 `mysql` 或 `3306/tcp`。

#### 第3步：检查MySQL用户权限

即使网络通了，如果数据库用户没有远程登录的权限，也无法连接。你需要在Linux服务器上登录MySQL，为用户授权。

1. 以root用户登录MySQL：

   ```bash
   # 使用mysql命令时，同样需要指定你的配置文件，否则可能找不到socket
   /usr/local/mysql/mysql-8.0.26/bin/mysql -u root -p --defaults-file=/usr/local/etc/my80.cnf
   ```

   输入root用户的密码。

2. 检查当前用户的授权信息：

   在MySQL命令行中执行以下SQL语句，将 `'your_username'` 替换为你在Navicat里使用的用户名（例如 `root`）。

   ```bash
   SELECT host, user FROM mysql.user WHERE user='your_username';
   ```

3. 为用户授予远程连接权限（请谨慎操作，尤其是对root用户）：

   - **选项一（推荐，更安全）**：创建一个专门用于远程管理的用户，并限制IP。

   ```bash
   CREATE USER 'remote_user'@'192.168.25.%' IDENTIFIED BY 'strong_password'; 
   GRANT ALL PRIVILEGES ON *.* TO 'remote_user'@'192.168.25.%';
   FLUSH PRIVILEGES;
   ```

   （这条命令允许用户 `remote_user` 从 `192.168.25.*` 网段的任何机器登录）

   - **选项二（修改现有用户）**：如果确定要让现有用户（如root）远程登录。

   ```bash
   -- 修改root用户的host为%，允许从任何主机登录（安全性较低，不推荐用于生产环境）
   UPDATE mysql.user SET host = '%' WHERE user = 'root';
   FLUSH PRIVILEGES;
   ```

   或者，更推荐的做法是创建一个新的root授权记录，而不是修改原有的：

   ```sql
   CREATE USER 'root'@'%' IDENTIFIED BY '你的root密码';
   GRANT ALL PRIVILEGES ON *.* TO 'root'@'%';
   FLUSH PRIVILEGES;
   ```

#### 第4步：最终测试

完成以上所有步骤后，进行测试。

1. 在Linux服务器上本地测试3306端口是否可访问：

   ```bash
   telnet 127.0.0.1 3306
   ```

   或者使用 `netstat` 查看监听状态：

   ```bash
   netstat -tlnp | grep 3306
   ```

   如果配置正确，你会看到类似这样的输出，说明MySQL正在监听所有连接（`0.0.0.0:3306`）：

   ```text
   tcp6       0      0 :::33060    :::*    LISTEN      63545/mysqld
   tcp6       0      0 :::3306     :::*    LISTEN      63545/mysqld
   ```

2. 从Navicat所在的其他机器测试端口（如果可能）：

   ```bash
   telnet 192.168.25.10 3306
   ```

   如果能连通，会看到一个空白的屏幕或者一些MySQL的版本信息。

3. 重新使用Navicat进行连接。

#### 总结与排查顺序

你的问题很大概率是 **第1步（MySQL绑定地址）** 和 **第2步（防火墙）** 的共同作用导致的。

1. **先配 bind-address** -> 重启MySQL。
2. **再配防火墙** -> 重载规则。
3. **最后检查用户权限**。











end 

