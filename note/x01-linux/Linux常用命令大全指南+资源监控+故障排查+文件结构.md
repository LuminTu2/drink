# 📂 CentOS 7文件操作命令全攻略：从入门到精通

在Linux世界中，一切皆文件！掌握文件命令是系统管理的基石。本篇深度解析CentOS 7中核心文件操作命令，涵盖查看、编辑、权限、搜索等全方位技能！

---

## 一、👁️ 文件查看类命令

### 1. **`echo`**- 文本输出与重定向 ⭐

**基本语法：**
```bash
echo [选项] [字符串] [> 文件] [>> 文件]
```

**核心选项：**
- `-e`：启用转义字符（`\n`换行, `\t`制表符）
- `-n`：不换行输出

**案例1：基础输出**
```bash
echo "Hello World"
# 输出：Hello World

echo -e "Line1\nLine2\nLine3"
# 输出：
# Line1
# Line2
# Line3

echo -n "No newline"
echo " appended"
# 输出：No newline appended
```

---

**案例2：重定向魔法**
```bash
# 覆盖写入（慎用！会清空原文件）
echo "New content" > file.txt

# 追加写入（安全推荐）
echo "New line" >> file.txt

# 创建多行文件（EOF模式）
cat <<EOF > config.ini
[database]
host=localhost
port=3306
user=admin
EOF
```

**⚠️ 注意事项：**
- 🔥**`>`会清空文件**，使用前务必确认！
- **`>>`**才是追加的正确姿势
- 变量输出要加引号：`echo "$PATH"` 而非 `echo $PATH`（避免路径被拆分）
- 转义字符在Shell脚本中常用，交互模式少用

---

### 2. **`cat`**- 文件内容查看与合并

**语法：**
```bash
cat [选项] [文件...]
```

**核心选项：**
- `-n`：显示行号
- `-A`：显示所有特殊字符（含不可见字符）
- `-b`：非空行编号
- `-s`：压缩连续空行

**案例1：基础查看**
```bash
cat /etc/hosts
cat -n /etc/passwd      # 带行号显示
```

---

**案例2：文件合并**
```bash
# 合并多个文件
cat file1.txt file2.txt > merged.txt

# 创建文件（快速但不如nano/vim灵活）
cat > quick.txt <<EOF
This is a quick file
created with cat
EOF
```

---

**案例3：显示特殊字符**
```bash
# 查看文件中的空格、制表符、换行符
cat -A /tmp/test.txt
# 输出示例：
# line1^Ivalue1$      (^I=制表符, $=换行符)
# line2^Ivalue2$
```

---

**⚠️ 注意事项：**
- 🔥**不要cat大文件**！会刷屏卡死，应使用`more`或`less`
- 纯查看大文件推荐`less`，`cat`适合小文件和合并操作
- `-A`选项是排查格式问题的利器

---

### 3. **`more`**/**`less`**- 分页查看器

**`more`语法：**
```bash
more [选项] 文件
```

**案例：**
```bash
more /var/log/messages
# 交互操作：
# 空格：下一页
# 回车：下一行  
# b：上一页
# q：退出
```

---

**`less`语法（强烈推荐）：**
```bash
less [选项] 文件
```

**⭐ `less`优势**：
- 支持向上翻页（`more`只能向下）
- 支持搜索（`/`搜索, `n`下一个, `N`上一个）
- 加载大文件更快

**案例：**
```bash
less /var/log/messages

# 交互操作：
# 空格/PgDn：下一页
# b/PgUp：上一页
# G：跳到文件尾
# g：跳到文件头
# /keyword：向下搜索
# ?keyword：向上搜索
# n：下一个匹配
# N：上一个匹配
# q：退出
```

---

**⚠️ 注意事项：**
- **生产环境查看日志**：永远用`less`而非`cat/more`
- 搜索功能在排查日志时效率提升10倍
- `less`支持`F`模式实时追踪（类似tail -f）
- `less`有安全模式`-X`，可避免清屏

---

### 4. **`head`**/**`tail`**- 头尾查看器

**`head`语法：**
```bash
head [选项] [文件]
```

**案例：**
```bash
head -n 10 /etc/passwd      # 查看前10行
head -20 /var/log/httpd/access_log  # 简写，默认10行
```

---

**`tail`语法：**
```bash
tail [选项] [文件]
```

**核心选项：**
- `-n N`：显示最后N行
- `-f`：**实时追踪**文件更新（日志监控神器）
- `-F`：追踪文件，即使文件被重命名/删除

**案例1：基础使用**
```bash
tail -n 20 /var/log/messages    # 最后20行
tail -f /var/log/nginx/access.log  # 实时监控访问日志
```

---

**案例2：组合使用（查看中间行）**
```bash
# 查看第100-120行
head -n 120 file.txt | tail -n 20
# 或更优
sed -n '100,120p' file.txt
```

---

**案例3：多文件监控**
```bash
# 同时监控多个日志文件（显示文件名前缀）
tail -f /var/log/{messages,secure,cron}
```

---

**⚠️ 注意事项：**
- 🔥**`tail -f`**会阻塞终端，用`Ctrl+C`退出
- 日志轮转场景用`tail -F`，避免文件改名后追踪失败
- **排查异常**：`tail -n 100 -f`先看最近100行再追踪
- 大文件勿用`cat | tail`，直接`tail`效率更高

---

## 二、✏️ 文件编辑与创建类

### 1. **`touch`**- 文件时间戳与空文件创建

**语法：**
```bash
touch [选项] 文件...
```

**核心选项：**
- `-a`：只修改访问时间
- `-m`：只修改修改时间  
- `-t [[CC]YY]MMDDhhmm[.ss]`：指定时间
- `-r 参考文件`：使用参考文件的时间

**案例1：创建空文件**
```bash
touch newfile.txt             # 文件不存在则创建
touch file1.txt file2.txt     # 批量创建
```

---

**案例2：更新时间戳**
```bash
# 修改文件时间为当前时间（文件存在）
touch existing.txt

# 指定具体时间
touch -t 202312311830.30 log.txt  # 2023年12月31日18:30:30
```

---

**案例3：批量更新（配合find）**
```bash
# 将所有.log文件时间更新为当前
find /var/log -name "*.log" -exec touch {} \;
```

---

**⚠️ 注意事项：**
- 创建文件需**目录有w权限**
- **时间戳陷阱**：touch不会修改文件内容，但会触发某些备份机制
- 时间格式严格：`[[CC]YY]MMDDhhmm[.ss]`，CC=世纪，YY=年
- 配合`*`通配符小心误操作：`touch *.txt`会更新所有txt文件

---

### 2. **`nano`**- 简易文本编辑器

**语法：**
```bash
nano [选项] [文件]
```

**核心操作（底部有提示）：**
- `Ctrl+O`：保存（WriteOut）
- `Ctrl+X`：退出
- `Ctrl+K`：剪切整行
- `Ctrl+U`：粘贴
- `Ctrl+W`：搜索
- `Alt+A`：选中区域

**案例1：基础编辑**
```bash
nano /etc/myapp/config.conf
```

---

**案例2：显示行号**
```bash
nano -c /etc/passwd      # -c显示光标位置（含行号）
# 或进入后Alt+#切换行号
```

---

**案例3：配置语法高亮**
```bash
# nano支持语法高亮
ls /usr/share/nano/*.nanorc  # 查看可用方案

# 在~/.nanorc中启用
echo "include /usr/share/nano/sh.nanorc" >> ~/.nanorc
```

---

**⚠️ 注意事项：**
- 🔥**默认不自动换行**：长行会显示`$`，用`Alt+$`切换
- **权限问题**：编辑系统文件需`sudo nano`
- **备份**：nano退出时若文件被修改，会提示保存
- **比vim简单**：适合新手，但功能较弱

---

### 3. **⭐ `vim` / `vi`**- 高级编辑器（必学）

虽然用户没提，但nano太简单，必须补充vim！

**基础模式：**
- **命令模式**：默认，按`i`进入插入
- **插入模式**：编辑文本，按`Esc`返回命令
- **底行模式**：命令模式下按`:`，输入命令

**案例1：基础操作**
```bash
vim /etc/nginx/nginx.conf

# 命令模式：
i          # 插入
Esc        # 返回命令
:wq        # 保存退出
:q!        # 强制退出不保存
```

---

**案例2：高效技巧**
```bash
# 搜索
/keyword    # 向下搜索
n           # 下一个
N           # 上一个

# 替换
:%s/old/new/g      # 全文替换
:10,20s/old/new/g  # 10-20行替换

# 显示行号
:set nu            # 临时
echo "set nu" >> ~/.vimrc  # 永久
```

---

**⚠️ 注意事项：**
- 🔥**vim难学但强大**：花30分钟学习，效率提升10倍
- **编辑大文件**：vim可以自由跳转，nano只能顺序
- **sudo vim**：编辑只读文件时，用`:w !sudo tee %`强制保存
- **退出陷阱**：新手常卡在插入模式，记住`Esc`返回命令模式

---

## 三、🔐 文件权限类（深入补充）

### `chmod` - 权限修改（之前已讲，补充高级用法）

**数字模式补充：**
```bash
chmod 755 script.sh      # rwxr-xr-x
chmod 600 secret.txt     # rw-------
chmod 644 doc.txt        # rw-r--r--
chmod 700 private_dir/   # rwx------
```

**符号模式高级：**
```bash
# 精确设置（非增量）
chmod u=rwx,g=rx,o=r file.txt    # 等价于754

# 递归修改（⚠️高危）
chmod -R 755 /path/to/dir

# 只改目录权限，不改文件
find /path -type d -exec chmod 755 {} \;
find /path -type f -exec chmod 644 {} \;
```

---

**特殊权限位：**
```bash
chmod 4755 /usr/bin/myapp    # SUID (4) 以所有者权限运行
chmod 2755 /data/shared      # SGID (2) 新建文件继承组
chmod 1755 /tmp              # Sticky (1) 仅所有者可删
```

---

### `chown` / `chgrp` - 所有者变更

**语法：**
```bash
chown [选项] [用户][:组] 文件...
chgrp [选项] 组 文件...
```

**案例：**
```bash
# 修改所有者
chown nginx nginx.conf

# 同时修改所有者和组
chown nginx:nginx /var/www/html/

# 只改组（两种写法）
chown :www-data index.php
chgrp www-data index.php

# 递归修改（⚠️高危）
chown -R www-data:www-data /var/www/
```

---

**⚠️ 权限管理铁律：**
1. **永不777**：文件755，目录644是黄金法则
2. **Web目录**：所有者设为运行用户（nginx/apache），权限755
3. **脚本执行**：必须`+x`，否则`bash script.sh`或`./script.sh`失败
4. **SUID风险**：慎用！可能提权漏洞，SetUID程序必须严格审计
5. **递归前备份**：`chmod -R`前用`tar -czf backup.tar.gz /path`备份

---

## 四、🔍 文件搜索与处理类

### 1. **`find`**- 文件查找神器 ⭐

**语法：**
```bash
find [路径] [表达式]
```

**案例1：按名称查找**
```bash
# 查找所有.log文件
find /var/log -name "*.log"

# 忽略大小写
find / -iname "nginx.conf"

# 查找并删除（⚠️危险）
find /tmp -name "*.tmp" -delete
```

---

**案例2：按时间查找**
```bash
# 7天内修改的文件
find /var/www -mtime -7

# 30天前访问的文件
find /data -atime +30

# 1小时内修改的文件（监控脚本常用）
find /etc -mmin -60
```

---

**案例3：按权限查找**
```bash
# 查找权限为777的文件（漏洞）
find / -perm 777

# 查找权限大于644的文件
find / -perm /222
```

---

**案例4：执行操作**
```bash
# 查找并压缩
find /var/log -name "*.log" -exec gzip {} \;

# 查找并修改权限
find /data/uploads -type f -exec chmod 644 {} \;
```

---

**⚠️ 注意事项：**
- 🔥**默认递归**：find会遍历所有子目录，可能很慢
- **指定深度**：`-maxdepth 2`限制搜索深度
- **性能优化**：`-type f`先限定类型，比-name更快
- **xargs替代**：大批量操作用`find ... | xargs`比`-exec`高效

---

### 2. **`grep`**- 文本搜索王者

**语法：**
```bash
grep [选项] "模式" [文件...]
```

**核心选项：**
- `-i`：忽略大小写
- `-r`：递归搜索
- `-n`：显示行号
- `-v`：反向匹配
- `-E`：支持扩展正则

**案例1：基础搜索**
```bash
# 在文件中搜索
grep "error" /var/log/messages

# 忽略大小写
grep -i "failed" auth.log

# 显示行号
grep -n "root" /etc/passwd
```

---

**案例2：管道结合**
```bash
# 查找进程
ps aux | grep nginx

# 查看日志中的IP
tail -f access.log | grep "192.168.1.100"

# 排除注释行
grep -v "^#" /etc/nginx/nginx.conf
```

---

**案例3：正则表达式**
```bash
# 查找IP地址
grep -E "([0-9]{1,3}\.){3}[0-9]{1,3}" access.log

# 查找邮箱
grep -E "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}" users.txt
```

---

**⚠️ 注意事项：**
- 🔥**grep递归**：`grep -r`可能很慢，用`ack`或`ag`更快
- **二进制文件**：加`-a`或`--binary-files=text`避免报错
- **颜色高亮**：`grep --color=auto`（CentOS 7默认）
- **性能**：大文件用`grep`比`vim`搜索快100倍

---

### 3. **`wc`**- 统计计数

**语法：**
```bash
wc [选项] [文件...]
```

**案例：**
```bash
wc -l /etc/passwd          # 统计行数（用户数）
wc -w essay.txt            # 统计单词数
wc -c binary.dat           # 统计字节数

# 组合使用
ls -l /etc | wc -l         # 统计/etc下文件数
grep "error" app.log | wc -l  # 统计错误数量
```

---

### 4. **`sort`**/**`uniq`**- 排序去重

**案例：**
```bash
# 排序
sort -k 3 -n access.log    # 按第3列数字排序

# 去重（需先排序）
sort ip_list.txt | uniq > unique_ips.txt

# 统计重复次数
sort access.log | uniq -c | sort -nr | head -20  # TOP 20访问IP
```

---

## 五、📦 文件压缩与归档

### 1. **`tar`**- 归档打包 ⭐

**语法：**
```bash
tar [选项] [文件...]
```

**核心选项：**
- `-c`：创建
- `-x`：解压
- `-v`：显示过程
- `-f`：指定文件
- `-z`：gzip压缩
- `-j`：bzip2压缩
- `-J`：xz压缩

**案例1：创建压缩包**
```bash
# 打包目录
tar -czf backup.tar.gz /var/www/html

# 打包多个文件
tar -czf configs.tar.gz /etc/nginx/nginx.conf /etc/php.ini

# 排除特定目录
tar -czf backup.tar.gz --exclude="*.log" /var/www
```

---

**案例2：解压**
```bash
# 解压到当前目录
tar -xzf backup.tar.gz

# 解压到指定目录
tar -xzf backup.tar.gz -C /opt/restore

# 查看压缩包内容（不解压）
tar -tzf backup.tar.gz
```

---

**案例3：增量备份**
```bash
# 创建全量备份
tar -czf full_backup.tar.gz /data

# 创建增量备份（基于时间戳）
tar -czf inc_backup.tar.gz --newer-mtime="2024-01-01" /data
```

---

**⚠️ 注意事项：**
- 🔥**绝对路径问题**：tar默认存储相对路径，用`-P`保留绝对路径（危险）
- **权限保留**：加`-p`保留文件权限和所有者
- **性能**：gzip最快，xz压缩率最高但慢
- **解压覆盖**：解压会覆盖同名文件，先检查！

---

### 2. **`gzip/gunzip`**&**`zip/unzip`**

**案例：**
```bash
# gzip单个文件（原文件消失）
gzip large.log
# 生成 large.log.gz

# 解压
gunzip large.log.gz

# zip打包（保留原文件）
zip -r backup.zip /var/www/html

# 解压zip
unzip backup.zip -d /opt/restore

# 查看zip内容
unzip -l backup.zip
```

---

**⚠️ 注意：**
- **`gzip`只能压缩单个文件** ，不能压缩目录
- `tar czf` = `tar cf - | gzip > file.tar.gz`
- `zip`跨平台兼容性更好

---

## 六、🔗 文件链接与元数据

### 1. **`ln`**- 创建链接

**语法：**
```bash
ln [选项] 源文件 链接文件
```

**案例：**
```bash
# 创建硬链接（指向同一inode）
ln /data/file.txt /backup/file_link.txt

# 创建软链接（类似Windows快捷方式）
ln -s /var/www/html /var/www/current

# 软链接目录（常用）
ln -s /usr/local/nginx-1.24.0 /usr/local/nginx
```

**差异对比：**
| 特性         | 硬链接 | 软链接 |
| ------------ | ------ | ------ |
| 跨文件系统   | ❌      | ✅      |
| 指向目录     | ❌      | ✅      |
| 原文件删除后 | 仍可用 | 失效   |
| inode        | 相同   | 不同   |
| 占用空间     | 无     | 极小   |

---

**⚠️ 注意事项：**
- 🔥**软链接路径**：建议使用绝对路径，相对路径易出错
- **循环链接**：`ln -s .. a/b/c/d`可能创建循环，避免！
- **权限**：软链接权限为`lrwxrwxrwx`，实际权限看源文件
- **备份**：tar备份时默认不跟随软链接，加`-h`才跟随

---

### 2. **`stat`**- 查看详细元数据

```bash
stat /etc/passwd

# 输出：
  File: ‘/etc/passwd’
  Size: 2345          Blocks: 8          IO Block: 4096   regular file
Device: fd01h/64769d	Inode: 131090      Links: 1
Access: (0644/-rw-r--r--)  Uid: (    0/    root)   Gid: (    0/    root)
Access: 2024-11-15 10:30:00.123456789 +0800
Modify: 2024-11-10 15:20:30.987654321 +0800
Change: 2024-11-10 15:20:30.987654321 +0800
 Birth: -
```

**用途**：
- 查看**inode**、**硬链接数**、**精确时间戳**
- 排查文件被异常修改

---

## 七、📋 实用小技巧合集

### 1. **快速清空文件**
```bash
# 方法1：echo
echo "" > large.log

# 方法2：重定向
> large.log

# 方法3：truncate（最专业）
truncate -s 0 large.log
```

---

### 2. **安全删除（防止误删）**
```bash
# 别用rm，用mv到回收站
alias rm='mv -t /tmp/trash'
mkdir -p /tmp/trash
```

---

### 3. **只读查看大文件**
```bash
# 用less，别用cat
less +G /var/log/huge.log  # 直接跳到文件尾
```

---

### 4. **实时监控文件变化**
```bash
# 方法1：tail
tail -f app.log

# 方法2：watch
watch -n 1 "wc -l access.log"

# 方法3：inotify（高级）
inotifywait -m /var/www -e modify,create,delete
```

---

### 5. **批量重命名**
```bash
# 将所有.txt改为.log
for f in *.txt; do mv "$f" "${f%.txt}.log"; done

# 或使用rename（需安装）
rename .txt .log *.txt
```

---

## 八、🚨 高危操作警示清单

| 命令             | 危险等级 | 后果       |
| ---------------- | -------- | ---------- |
| `chmod -R 777 /` | 🔥🔥🔥🔥🔥    | 系统崩溃！ |
| `rm -rf /`       | 🔥🔥🔥🔥🔥    | 删库跑路！ |
| `> /etc/passwd`  | 🔥🔥🔥🔥🔥    | 无法登录！ |
| `chmod 000 /`    | 🔥🔥🔥🔥     | 无法操作！ |
| `find / -delete` | 🔥🔥🔥🔥🔥    | 清空系统！ |

**保命法则：**
1. **操作前备份**：`cp file file.bak`
2. **先在测试环境验证**
3. **使用`ls`确认路径**：`rm -rf / path` 与 `rm -rf /path`天壤之别
4. **启用别名保护**：
```bash
alias rm='rm -i'
alias cp='cp -i'
alias mv='mv -i'
```

---

## 九、📚 终极速查表

| 需求       | 命令        | 示例                             |
| ---------- | ----------- | -------------------------------- |
| 创建空文件 | `touch`     | `touch app.log`                  |
| 查看小文件 | `cat`       | `cat /etc/hosts`                 |
| 查看大文件 | `less`      | `less /var/log/messages`         |
| 查看文件尾 | `tail`      | `tail -f app.log`                |
| 编辑文件   | `nano/vim`  | `nano config.ini`                |
| 修改权限   | `chmod`     | `chmod 755 script.sh`            |
| 修改所有者 | `chown`     | `chown nginx:nginx /var/www`     |
| 查找文件   | `find`      | `find / -name "*.log" -mtime -7` |
| 搜索文本   | `grep`      | `grep -rn "error" /var/log/`     |
| 压缩打包   | `tar`       | `tar -czf backup.tar.gz /data`   |
| 统计行数   | `wc`        | `wc -l /etc/passwd`              |
| 排序去重   | `sort/uniq` | `sort file \| uniq -c`           |

---

**🎓 总结** ：文件命令是Linux运维的基本功！记住三个原则：
1. **"less比cat好"** ：查看日志永远用`less`
2. **"软链接比硬链接灵活"** ：目录链接必须用软链接
3. **"权限最小化"** ：755/644是黄金组合，777是系统毒药！

多练习、多模拟、多备份，方能游刃有余！

---

---

# 👥 CentOS 7用户与用户组管理深度指南

Linux是**多用户多任务**操作系统，用户管理是系统安全的基石！CentOS 7提供了一套完整的用户/组管理命令，配合`/etc/passwd`、`/etc/shadow`等配置文件，构建起强大的权限隔离体系！

---

## 一、👤 用户管理核心命令

### 1. **`useradd`**- 创建用户 ⭐

**语法：**
```bash
useradd [选项] 用户名
```

**核心选项：**
- `-u UID`：指定用户ID（默认自增）
- `-g GID/组名`：指定主组
- `-G 组1,组2`：指定附加组
- `-d 家目录`：自定义家目录路径
- `-s Shell`：指定登录Shell（如`/bin/bash`, `/sbin/nologin`）
- `-m`：自动创建家目录（默认）
- `-M`：**不创建家目录**（系统用户常用）
- `-c "描述"`：添加用户说明
- `-e YYYY-MM-DD`：设置账户过期日期

---

**案例1：创建普通用户**
```bash
# 创建用户testuser，使用默认设置
useradd testuser
# 系统会：
# 1. 创建用户testuser（UID≥1000）
# 2. 创建同名主组testuser（GID=UID）
# 3. 创建家目录/home/testuser
# 4. 从/etc/skel复制默认配置文件
# 5. 在/etc/passwd、/etc/shadow添加记录
```

---

**案例2：创建系统用户**
```bash
# 创建无法登录的系统用户（如运行服务）
useradd -r -s /sbin/nologin -M nginx
# -r：系统用户（UID<1000）
# -s /sbin/nologin：禁止登录
# -M：不创建家目录
```

---

**案例3：指定UID和组**
```bash
# 先创建组
groupadd -g 1005 developers

# 创建用户并指定属性
useradd -u 1050 -g developers -G wheel,devops \
  -d /home/testuser01 -s /bin/bash \
  -c "DevOps Engineer" -e 2025-12-31 testuser01

# 查看结果
id testuser01
# uid=1050(testuser01) gid=1005(developers) groups=1005(developers),10(wheel),1006(devops)
```

---

**⚠️ 注意事项：**
- 🔥**UID冲突**：检查UID是否已存在`cat /etc/passwd | cut -d: -f3 | sort -n`
- **组不存在**：`-g`指定的组必须存在，否则会报错
- **家目录权限**：自动创建的家目录权限默认700（仅所有者可读写执行）
- **配置文件**：默认从`/etc/skel`复制，可自定义用户模板
- **密码未设置**：新建用户默认无密码，需用`passwd`设置

---

### 2. **`passwd`**- 设置/修改密码

**语法：**
```bash
passwd [选项] [用户名]
```

**核心选项：**
- `无选项`：修改当前用户密码
- `用户名`：修改指定用户密码（需root）
- `-l`：**锁定用户**（Lock）
- `-u`：**解锁用户**（Unlock）
- `-d`：删除密码（无密码登录，⚠️危险）
- `-e`：强制下次登录修改密码
- `-S`：查看密码状态
- `--stdin`：从标准输入接收密码（脚本自动化）

---

**案例1：交互式设置密码**
```bash
# root用户为testuser设置密码
passwd testuser
# 输入：New password: 
# 输入：Retype new password:
```

---

**案例2：非交互式设置（脚本必备）**
```bash
# 方法1：使用--stdin（推荐）
echo "Temp@123456" | passwd --stdin testuser

# 方法2：chpasswd（批量）
echo "testuser:Temp@123456" | chpasswd

# 方法3：批量修改（从文件）
cat users.txt | chpasswd
# users.txt格式：user1:pass1\nuser2:pass2
```

---

**案例3：密码策略管理**
```bash
# 查看密码状态
passwd -S testuser
# 输出：testuser PS 2024-11-15 0 99999 7 -1 (Password set, SHA512 crypt.)

# 锁定用户（立即禁用）
passwd -l testuser
# 锁定后，/etc/shadow密码前会加!!

# 解锁用户
passwd -u testuser
```

---

**⚠️ 注意事项：**
- 🔥**密码复杂度**：CentOS 7默认启用`pam_pwquality`模块，密码需符合复杂度要求
- **禁用用户**：锁定用户用`passwd -l`，**不要直接修改/etc/shadow**
- **root特权**：普通用户只能改自己密码，root可改任何人
- **密码安全**：避免在命令行明文写密码（history可查看），用`read -s`更安全
- **加密方式**：CentOS 7默认SHA512，可通过`authconfig --passalgo`修改

---

### 3. **`usermod`**- 修改用户属性

**语法：**
```bash
usermod [选项] 用户名
```

**核心选项：**（大部分与useradd对应）
- `-u UID`：修改用户ID
- `-g 组`：修改主组
- `-G 组1,组2`：**重置**附加组
- `-aG 组1,组2`：**追加**附加组（常用！）
- `-d 新家目录`：修改家目录路径
- `-m`：移动家目录内容到新家
- `-s Shell`：修改登录Shell
- `-L`：**锁定用户**（类似passwd -l）
- `-U`：**解锁用户**
- `-e YYYY-MM-DD`：修改账户过期日
- `-c "新描述"`：修改说明

---

**案例1：追加用户到附加组**
```bash
# 将testuser添加到wheel组（sudo权限）
usermod -aG wheel testuser

# 追加多个组（用逗号分隔，无空格）
usermod -aG devops,docker,kubernetes testuser

# 查看结果
id testuser
groups testuser
```

---

**案例2：修改家目录**
```bash
# 修改家目录并移动内容
usermod -d /home/newtestuser -m testuser
# -m必须加，否则旧家目录内容不迁移！
```

---

**案例3：锁定/解锁用户**
```bash
# 临时禁用用户（离职员工）
usermod -L testuser

# 重新启用
usermod -U testuser
```

---

**⚠️ 注意事项：**
- 🔥 **`-G` vs `-aG`** ：`-G`会**覆盖**原有附加组，`-aG`才是追加！
- **主组修改**：`-g`指定的组必须存在，用户会被移出新组
- **家目录移动**：`-m`只能在`-d`后使用，确保数据完整迁移
- **用户登录时**：不能修改当前登录用户的属性，需先退出

---

### 4. **`userdel`**- 删除用户

**语法：**
```bash
userdel [选项] 用户名
```

**核心选项：**
- `无选项`：仅删除用户，**保留家目录和邮件**
- **`-r`** ：**递归删除家目录和邮件池**（⚠️危险！）
- `-f`：强制删除（即使用户已登录）

---

**案例1：安全删除（保留数据）**
```bash
# 仅删除用户，家目录保留（后续手动处理）
userdel testuser
# 家目录变成无主之目录，需手动删除或 chown -R 新用户
```

---

**案例2：彻底删除（⚠️高危）**
```bash
# 删除用户并清理所有数据
userdel -r testuser
# 删除内容：
# 1. /etc/passwd, /etc/shadow记录
# 2. /home/testuser家目录
# 3. /var/spool/mail/testuser邮件
```

---

**⚠️ 注意事项：**
- 🔥**备份数据**：执行`-r`前，务必备份`/home/username`重要数据
- **用户进程**：删除前确保用户无运行进程`ps -u username`
- **文件归属**：删除后，该用户创建的文件会变成**数字UID**，需手动清理
- **主组问题**：如果用户主组是私有组（同名），组不会被自动删除
- **生产环境**：建议先`passwd -l`锁定，观察30天后再删除

---

### 5. **`id`**- 查看用户身份信息

**语法：**
```bash
id [选项] [用户名]
```

**案例：**
```bash
# 查看当前用户
id
# uid=1000(testuser) gid=1000(testuser) groups=1000(testuser),10(wheel)

# 查看指定用户
id root
# uid=0(root) gid=0(root) groups=0(root)

# 只显示UID
id -u testuser      # 输出：1000

# 只显示所有组（空格分隔）
id -G testuser      # 输出：1000 10
```

---

### 6. **`whoami`**/**`who`**/ **`w`** / **`last`** - 用户登录信息

```bash
whoami              # 当前用户（简单）
# 输出：testuser

who                 # 当前登录的用户、终端、登录时间
# 输出：
# testuser pts/0        2024-11-15 10:30 (192.168.1.100)
# root     pts/1        2024-11-15 11:00 (192.168.1.101)

w                   # 更详细（含负载、进程）
# 输出：
# 11:05:30 up 2 days, 3:20,  2 users,  load average: 0.10, 0.05, 0.01
# USER     TTY      FROM             LOGIN@   IDLE   JCPU   PCPU WHAT
# testuser pts/0    192.168.1.100    10:30    0.00s  0.12s  0.00s bash
# root     pts/1    192.168.1.101    11:00    2:30   0.08s  0.08s sshd

last                # 查看登录历史（读取/var/log/wtmp）
# 输出：
# testuser pts/0        192.168.1.100    Fri Nov 15 10:30   still logged in
# root     pts/1        192.168.1.101    Fri Nov 15 11:00 - 11:05  (00:05)

lastlog             # 查看所有用户最后登录时间
# 用户           端口     来自             最后登录时间
# root           pts/1    192.168.1.101    五 11月 15 11:00:01 +0800 2024
# testuser       pts/0    192.168.1.100    五 11月 15 10:30:22 +0800 2024
# nginx                                    **从未登录过**
```

---

### 7. **`su`**/**`sudo`**- 切换用户与提权

**`su`语法：**
```bash
su [选项] [用户名]
```

**`sudo`语法**：
```bash
sudo [选项] 命令
```

---

**案例1：su切换用户**
```bash
# 切换到root（需输入root密码）
su -
# 或
su - root

# 切换到testuser（进入其环境）
su - testuser

# 不切换环境变量（当前环境）
su testuser

# 执行单条命令
su -c "yum update" root
```

---

**案例2：sudo提权（推荐！）**
```bash
# 配置sudo权限（root执行）
visudo
# 或
nano /etc/sudoers
# 添加：
testuser ALL=(ALL) ALL
# 或免密码：
testuser ALL=(ALL) NOPASSWD:ALL

# 使用sudo
sudo yum install nginx
sudo systemctl restart nginx

# 切换到root shell
sudo -i
# 或
sudo su -

# 查看sudo权限
sudo -l
```

---

**⚠️ 注意事项：**
- 🔥**su vs sudo**：
  - **su**：知道root密码，完全切换
  - **sudo**：使用自己密码，可审计，更安全！
- ** wheel组**：CentOS中wheel组成员默认有sudo权限
- **sudo日志**：所有sudo操作记录在`/var/log/secure`
- **默认禁止**：安装后默认只有root能sudo，需手动配置

---

## 二、👥 用户组管理命令

### 1. **`groupadd`**- 创建用户组

**语法：**
```bash
groupadd [选项] 组名
```

**核心选项：**
- `-g GID`：指定组ID
- `-r`：创建系统组（GID<1000）

---

**案例：**
```bash
# 创建普通组
groupadd developers

# 创建指定GID的组
groupadd -g 2000 devops

# 创建系统组
groupadd -r docker
```

---

### 2. **`groupmod`**- 修改组属性

**语法：**
```bash
groupmod [选项] 组名
```

**核心选项：**
- `-g 新GID`：修改组ID
- `-n 新组名`：修改组名

---

**案例：**
```bash
# 修改组名（慎用，可能影响权限）
groupmod -n newdev developers

# 修改GID
groupmod -g 3000 newdev
```

---

**⚠️ 注意事项：**
- 🔥**组名修改**：如果文件系统使用组名授权（如ACL），需同步更新
- **GID修改**：已登录用户需重新登录才能获取新GID
- **主组问题**：用户主组改名后，需`usermod -g`重新指定

---

### 3. **`groupdel`**- 删除用户组

**语法：**
```bash
groupdel 组名
```

---

**案例：**
```bash
# 删除空组
groupdel testgroup

# 删除作为用户主组的组（会失败！）
groupdel developers
# 错误：groupdel: cannot remove the primary group of user 'testuser'
# 需先删除用户或修改用户主组
```

---

**⚠️ 注意事项：**
- 🔥**主组保护**：不能删除作为任何用户主组的组
- **附加组**：删除组后，用户会失去该附加组权限
- **无提示**：删除成功无输出，静默操作

---

### 4. **`gpasswd`**- 组密码与管理

**语法：**
```bash
gpasswd [选项] 组名
```

**核心选项：**
- `无选项`：设置组密码（极少用）
- `-a 用户`：**添加用户到组**
- `-d 用户`：**从组删除用户**
- `-A 用户1,用户2`：设置组管理员
- `-M 用户1,用户2`：批量设置组成员（重置！）

---

**案例1：管理组成员**
```bash
# 添加用户到组（推荐用这个，比usermod -aG更直观）
gpasswd -a testuser docker

# 从组删除用户
gpasswd -d testuser docker

# 批量设置组成员（⚠️会覆盖原有成员）
gpasswd -M user1,user2,user3 developers
```

---

**案例2：查看组成员**
```bash
# 方法1：getent
getent group docker
# 输出：docker:x:993:user1,user2

# 方法2：查看/etc/group
grep docker /etc/group

# 方法3：查看用户所属组
groups testuser
```

---

**⚠️ 注意事项：**
- 🔥 **`-M`是重置** ：会清空组内其他成员，慎用！
- **主组问题**：`gpasswd -d`不能删除用户的主组
- **组管理员**：非root用户如被设为组管理员，可管理该组成员

---

## 三、📋 核心配置文件解析

### 1. **`/etc/passwd`**- 用户账户信息

```bash
cat /etc/passwd
# 格式：用户名:密码占位符:UID:GID:描述:家目录:Shell
# 示例：
root:x:0:0:root:/root:/bin/bash
testuser:x:1000:1000:testuser:/home/testuser:/bin/bash
nginx:x:997:995:Nginx web server:/var/lib/nginx:/sbin/nologin
```

**字段解析：**
1. **用户名**：登录名
2. **密码**：`x`表示密码在`/etc/shadow`
3. **UID**：用户ID（0=root，1-999=系统，≥1000=普通）
4. **GID**：主组ID
5. **描述**：用户全名或说明
6. **家目录**：登录后默认目录
7. **Shell**：登录后执行的Shell（`/sbin/nologin`禁止登录）

---

### 2. **`/etc/shadow`**- 用户密码信息（仅root可读）

```bash
sudo cat /etc/shadow
# 格式：用户名:加密密码:最后修改时间:最小天数:最大天数:警告天数:失效天数:过期日期:保留
# 示例：
root:$6$rounds=656000$...:19874:0:99999:7:::
testuser:$6$...:19874:0:99999:7:::
```

**密码字段前缀：**
- `$1$` = MD5
- `$5$` = SHA-256
- `$6$` = SHA-512（CentOS 7默认）

---

### 3. **`/etc/group`**- 组账户信息

```bash
cat /etc/group
# 格式：组名:密码占位符:GID:组成员列表（逗号分隔）
# 示例：
wheel:x:10:testuser,admin
docker:x:993:
```

---

### 4. **`/etc/gshadow`**- 组密码信息

```bash
sudo cat /etc/gshadow
# 格式：组名:加密密码:组管理员:组成员
```

---

## 四、🎯 综合实战案例

### 案例1：创建项目协作用户体系

```bash
#!/bin/bash
# 为项目ProjectX创建用户体系

# 1. 创建项目组
groupadd -g 5000 projectx
groupadd -g 5001 projectx-dev
groupadd -g 5002 projectx-test

# 2. 创建项目目录
mkdir -p /opt/projectx/{dev,test,prod}
chown root:projectx /opt/projectx
chmod 775 /opt/projectx

# 3. 创建用户并分配
useradd -u 6001 -g projectx-dev -G projectx -c "Dev User" -m devuser01
useradd -u 6002 -g projectx-dev -G projectx -c "Dev User" -m devuser02
useradd -u 6101 -g projectx-test -G projectx -c "Test User" -m testuser01

# 4. 设置初始密码
echo "Dev@2024#01" | passwd --stdin devuser01
echo "Dev@2024#02" | passwd --stdin devuser02
echo "Test@2024#01" | passwd --stdin testuser01

# 5. 配置sudo权限（dev可重启服务）
echo "devuser01 ALL=(ALL) NOPASSWD:/bin/systemctl restart projectx" >> /etc/sudoers.d/projectx
echo "devuser02 ALL=(ALL) NOPASSWD:/bin/systemctl restart projectx" >> /etc/sudoers.d/projectx

# 6. 验证
id devuser01
# 输出：uid=6001(devuser01) gid=5001(projectx-dev) groups=5001(projectx-dev),5000(projectx)
```

---

### 案例2：安全删除离职员工账户

```bash
# 步骤1：锁定账户（立即失效）
passwd -l leaveruser

# 步骤2：查看进程并终止
ps -u leaveruser
kill -9 <PID>

# 步骤3：备份家目录
tar -czf /backup/leaveruser_$(date +%Y%m%d).tar.gz /home/leaveruser

# 步骤4：备份30天后删除账户
# （添加到crontab每天检查）
# 0 2 * * * find /home -maxdepth 1 -type d -mtime +30 -name "leaveruser*" | xargs -I {} userdel -r {}
```

---

### 案例3：批量创建100个测试用户

```bash
#!/bin/bash
# 批量创建用户stressuser01-100

GROUP="stress"
groupadd $GROUP

for i in {01..100}; do
  USERNAME="stressuser$i"
  useradd -g $GROUP -M -s /sbin/nologin $USERNAME
  echo "${USERNAME}:Password@2024" | chpasswd
done

# 验证
getent group $GROUP
# 输出：stress:x:5003:stressuser01,stressuser02,...stressuser100
```

---

## 五、⚠️ 安全最佳实践

### 1. **🔥 密码策略强化**
```bash
# 查看当前策略
grep -E "PASS|RETRY" /etc/login.defs

# 关键参数：
PASS_MAX_DAYS   90      # 密码最长90天
PASS_MIN_DAYS   7       # 最少7天后可改
PASS_WARN_AGE   14      # 提前14天警告
```

---

### 2. **🔥 禁用root远程登录**
```bash
# 编辑SSH配置
nano /etc/ssh/sshd_config
# 修改：
PermitRootLogin no

# 重启SSH
systemctl restart sshd

# 使用sudo用户登录后su/sudo
```

---

### 3. **🔥 wheel组权限控制**
```bash
# 确保只有wheel组可sudo
nano /etc/sudoers
# 取消注释：
%wheel  ALL=(ALL)       ALL

# 严格控制wheel组成员
getent group wheel
# 只保留必要用户
```

---

### 4. **🔥 定期审计账户**
```bash
# 查找90天未登录用户
lastlog -b 90

# 查找无密码账户（危险！）
awk -F: '($2=="") {print $1}' /etc/shadow

# 查找UID=0的非root账户（后门检测）
awk -F: '($3==0 && $1!="root") {print $1}' /etc/passwd
```

---

### 5. **🔥 账户过期管理**
```bash
# 创建临时账户（30天过期）
useradd -e $(date -d "+30 days" +%Y-%m-%d) contractor01

# 查看过期时间
chage -l contractor01
```

---

## 六、📚 快速命令手册

| 功能         | 命令       | 示例                                   |
| ------------ | ---------- | -------------------------------------- |
|**创建用户**| `useradd`  | `useradd -m -s /bin/bash user01`       |
|**设置密码**| `passwd`   | `echo "pass" \| passwd --stdin user01` |
|**修改用户**| `usermod`  | `usermod -aG wheel user01`             |
|**删除用户**| `userdel`  | `userdel -r user01`                    |
|**创建组**  | `groupadd` | `groupadd devops`                      |
|**管理组**  | `gpasswd`  | `gpasswd -a user01 docker`             |
|**查看身份**| `id`       | `id user01`                            |
|**切换用户**| `su`       | `su - user01`                          |
|**提权执行**| `sudo`     | `sudo yum install nginx`               |
|**查看登录**| `w`        | `w`                                    |
|**登录历史**| `last`     | `last \| grep user01`                  |
|**密码策略**| `chage`    | `chage -M 90 user01`                   |

---

**🎓 总结** ：用户管理是系统安全的第一道防线！牢记：
1. **最小权限原则**：用户只拥有必要权限，禁止777
2. **sudo优于su**：全程可追溯，避免root密码泄露
3. **定期审计**：每季度检查/etc/passwd和/etc/shadow
4. **离职必锁**：员工离职当天立即`passwd -l`
5. **备份策略**：删除用户前务必备份家目录！

安全无小事，用户管理疏忽可能导致整个系统沦陷！

---

---

# 📦 CentOS 7软件管理深度指南：从YUM到源码编译

软件管理是Linux系统运维的核心技能！CentOS 7采用**YUM**（Yellowdog Updater Modified）作为主力包管理器，底层依赖**RPM**（Red Hat Package Manager），支持仓库、依赖自动解决、软件组等强大功能。掌握这些命令，软件安装卸载游刃有余！

---

## 一、🎛️ YUM基础命令（强烈推荐）

### 1. **`yum update`**- 更新软件包

**语法：**
```bash
yum update [软件包名]
```

**案例1：更新所有软件包（⚠️高危操作）**
```bash
# 更新系统所有软件到最新版本
yum update -y
# -y: 自动确认yes，无需交互

# ⚠️ 警告：生产环境务必先测试！可能导致：
# 1. 内核更新需重启
# 2. 软件版本变化导致配置不兼容
# 3. 依赖冲突
```

---

**案例2：更新指定软件包**
```bash
# 只更新nginx
yum update nginx -y

# 更新多个包
yum update nginx php mysql -y
```

---

**案例3：检查可更新（不执行）**
```bash
# 只检查哪些包可更新
yum check-update

# 输出：
# Updated Packages
# kernel.x86_64                     3.10.0-1160.99.1.el7                 updates
# nginx.x86_64                      1.20.1-9.el7                         epel
```

---

**⚠️ 更新注意事项：**
- 🔥**生产环境禁忌**：绝不直接`yum update`，应在测试环境验证
- **内核更新**：如果更新kernel，需重启生效，计划维护窗口
- **版本锁定**：重要软件用`yum versionlock`锁定版本
- **备份配置**：更新前备份`/etc`目录，防止配置被覆盖

---

### 2. **`yum install`**- 安装软件包

**语法：**
```bash
yum install [选项] 软件包名
```

**核心选项：**
- `-y`：自动确认
- `--downloadonly`：仅下载不安装
- `--downloaddir=路径`：指定下载目录

---

**案例1：安装软件**
```bash
# 安装nginx
yum install nginx -y

# 安装多个软件
yum install vim git wget curl -y
```

---

**案例2：下载RPM包不安装（离线环境必备）**
```bash
# 下载nginx及依赖到/opt/rpms
yum install --downloadonly --downloaddir=/opt/rpms nginx

# 查看下载的文件
ls /opt/rpms
# nginx-1.20.1-9.el7.x86_64.rpm
# nginx-all-modules-1.20.1-9.el7.noarch.rpm
# ...
```

---

**案例3：从本地RPM安装（自动解决依赖）**
```bash
# 在/opt/rpms目录下
yum localinstall nginx-1.20.1-9.el7.x86_64.rpm -y
# 自动查找并安装依赖包
```

---

**案例4：安装特定版本**
```bash
# 查看可用版本
yum --showduplicates list mysql

# 安装指定版本
yum install mysql-5.7.38-1.el7.x86_64 -y
```

---

**⚠️ 安装注意事项：**
- 🔥**仓库优先级**：多个仓库有同名软件时，先检查`yum repolist all`的优先级
- **依赖冲突**：如果提示conflicts，用`yum deplist 包名`查看依赖树
- **32位库**：64位系统安装32位软件需`yum install glibc.i686`
- **重复安装**：如果已安装，`yum install`会提示"already installed"

---

### 3. **`yum remove`**/**`yum erase`**- 卸载软件包

**语法：**
```bash
yum remove [软件包名]
yum erase [软件包名]  # 同remove
```

---

**案例1：卸载软件**
```bash
# 卸载nginx
yum remove nginx -y

# 卸载多个
yum remove nginx php-fpm -y
```

---

**案例2：卸载并删除配置文件**
```bash
# yum remove不会删除/etc下的配置文件
# 要完全清理，需手动删除
rm -rf /etc/nginx
rm -rf /var/log/nginx
```

---

**⚠️ 卸载注意事项：**
- 🔥**依赖链风险**：卸载可能连带删除依赖此包的其他软件！
- **确认提示**：yum会列出将被删除的包，**务必仔细检查**
- **系统核心包**：切勿卸载`glibc`、`kernel`、`systemd`等核心包，系统会崩溃
- **保护机制**：可用`yum versionlock`锁定关键包，防止误删

---

### 4. **`yum search`**/**`yum provides`**- 搜索软件包

**语法：**
```bash
yum search 关键词
yum provides 文件名/命令
```

---

**案例1：按名称搜索**
```bash
yum search mysql
# 输出所有含mysql的包
```

---

**案例2：查找命令属于哪个包**
```bash
# 找不到dig命令，查在哪个包
yum provides dig

# 输出：
# bind-utils-9.11.4-26.P2.el7_9.9.x86_64 : Utilities for querying DNS name servers
# Repo        : base
# Matched from:
# Filename    : /usr/bin/dig

# 安装
yum install bind-utils -y
```

---

**案例3：查找库文件**
```bash
# 编译时提示缺少libssl.so
yum provides "*/libssl.so*"
# 输出openssl-devel包
```

---

**⚠️ 搜索技巧：**
- 🔥**provides反向查询**：非常适合解决"缺少xxx文件"问题
- **search太慢**：可用`yum search fast`或先`yum makecache`更新缓存
- **仓库未索引**：某些仓库支持不全，可尝试`epel-release`扩展

---

## 二、📦 RPM底层命令（YUM的基石）

### 1. **`rpm -q`**- 查询已安装软件包

**语法：**
```bash
rpm -q [选项] [软件包名]
```

**核心选项：**
- `-q`：查询一个包
- `-qa`：查询所有已安装包
- `-qi`：显示包详细信息
- `-ql`：列出包安装的文件
- `-qc`：列出配置文件
- `-qd`：列出文档
- `-qf 文件名`：查询文件属于哪个包（**超有用！**）

---

**案例1：查询软件是否安装**
```bash
# 查询nginx是否安装
rpm -q nginx
# 输出：nginx-1.20.1-9.el7.x86_64

# 未安装则输出：
# package nginx is not installed
```

---

**案例2：查询所有已安装包**
```bash
# 统计已安装包数量
rpm -qa | wc -l
# 输出：1200

# 查找所有mysql相关包
rpm -qa | grep mysql
```

---

**案例3：查看文件属于哪个包（反向查询）**
```bash
# 查询/usr/bin/python属于哪个包
rpm -qf /usr/bin/python

# 输出：python-2.7.5-89.el7_9.x86_64

# 查询配置文件
rpm -qf /etc/nginx/nginx.conf
# 输出：nginx-1.20.1-9.el7.x86_64
```

---

**案例4：查看包安装了哪些文件**
```bash
# 查看nginx包所有文件
rpm -ql nginx

# 只看配置文件
rpm -qc nginx
# 输出：
# /etc/logrotate.d/nginx
# /etc/nginx/nginx.conf
# /etc/nginx/fastcgi_params
```

---

**案例5：查看包的详细信息**
```bash
rpm -qi nginx
# 输出包含：Name, Version, Release, Architecture, Install Date, Group, Size, License, Signature等
```

---

**⚠️ 查询注意事项：**
- 🔥**查询精确匹配**：`-q`必须完整包名，`rpm -q mysql`不匹配`mysql-server`
- **模糊查询**：用`rpm -qa | grep 关键词`
- **文件查询**：只有rpm安装的文件才能用`-qf`查询
- **性能**：`rpm -qa`会读取整个数据库，首次执行稍慢

---

### 2. **`rpm -i`**/**`rpm -U`**- 安装/升级RPM包

**语法：**
```bash
rpm -i 包文件.rpm          # install
rpm -U 包文件.rpm          # upgrade（或安装）
rpm -F 包文件.rpm          # freshen（仅升级已安装的）
```

---

**案例1：本地安装RPM包**
```bash
# 安装单个RPM
rpm -ivh nginx-1.20.1-9.el7.x86_64.rpm
# -i: install
# -v: verbose
# -h: 显示进度条

# 输出：
Preparing...                          ################################# [100%]
Updating / installing...
   1:nginx-1.20.1-9.el7              ################################# [100%]
```

---

**案例2：升级软件**
```bash
# 升级nginx
rpm -Uvh nginx-1.20.1-10.el7.x86_64.rpm
```

---

**⚠️ RPM安装注意事项：**
- 🔥**依赖地狱**：rpm不会自动解决依赖，缺少依赖会报错
```bash
error: Failed dependencies:
        libssl.so.10()(64bit) is needed by nginx-1.20.1-9.el7.x86_64
        libcrypto.so.10()(64bit) is needed by nginx-1.20.1-9.el7.x86_64
```
- **解决方案**：用`yum localinstall`自动解决依赖
- **覆盖安装**：`--force`强制安装（⚠️危险！会覆盖文件）
- **旧版本**：`--oldpackage`降级安装

---

### 3. **`rpm -e`** - 卸载RPM包

**语法：**
```bash
rpm -e 软件包名
```

---

**案例：**
```bash
# 卸载nginx（只需包名，无需版本）
rpm -e nginx

# 忽略依赖卸载（⚠️会留孤儿包）
rpm -e --nodeps nginx
```

---

**⚠️ 卸载注意事项：**
- 🔥**依赖错误**：如果其他包依赖它，会报错
```bash
error: Failed dependencies:
        nginx is needed by (installed) web-stack-1.0-1.noarch
```
- **危险操作**：`rpm -e --nodeps glibc`会**破坏系统**！

---

### 4. **`rpm -V`**- 验证软件包文件完整性

**案例：**
```bash
# 验证nginx包所有文件
rpm -V nginx
# 无输出=所有文件正常

# 如果文件被篡改
rpm -V nginx
# 输出：
S.5....T.    /etc/nginx/nginx.conf
# 字段含义：
# S=大小改变, 5=MD5改变, T=时间改变
```

---

**⚠️ 用途**：检查系统文件是否被入侵篡改， Particularly重要！**

---

## 三、🏛️ 仓库管理（Repository）

### 1. **`yum repolist`** - 查看仓库

**语法：**
```bash
yum repolist [选项]
```

**核心选项：**
- `all`：显示所有（启用的和禁用的）
- `-v`：详细信息
- `enabled`：仅启用的（默认）
- `disabled`：仅禁用的

---

**案例1：查看启用的仓库**
```bash
yum repolist
# 输出：
repo id                                     repo name
base/7/x86_64                               CentOS-7 - Base
epel/x86_64                                 Extra Packages for Enterprise Linux 7 - x86_64
extras/7/x86_64                             CentOS-7 - Extras
updates/7/x86_64                            CentOS-7 - Updates
```

---

**案例2：查看所有仓库**
```bash
yum repolist all
# 输出：
repo id                     repo name                               status
base/7/x86_64               CentOS-7 - Base                         enabled: 10,072
base-source/7/x86_64        CentOS-7 - Base Sources                 disabled
centosplus/7/x86_64         CentOS-7 - Plus                         disabled
epel/x86_64                 Extra Packages for Enterprise Linux 7   enabled: 13,500
```

---

### 2. **`yum-config-manager`** - 仓库管理（yum-utils）

**安装：**
```bash
yum install -y yum-utils
```

**案例1：启用/禁用仓库**
```bash
# 启用centosplus仓库
yum-config-manager --enable centosplus

# 禁用epel仓库（临时）
yum-config-manager --disable epel

# 查看仓库配置
yum-config-manager --save base
```

---

**案例2：添加新仓库**
```bash
# 添加nginx官方仓库
nano /etc/yum.repos.d/nginx.repo
# [nginx-stable]
# name=nginx stable repo
# baseurl=http://nginx.org/packages/centos/7/$basearch/
# gpgcheck=1
# enabled=1
# gpgkey=https://nginx.org/keys/nginx_signing.key

# 清理缓存
yum clean all

# 验证
yum repolist | grep nginx
```

---

**案例3：使用yum-config-manager添加**
```bash
# 添加MySQL 8.0仓库
yum-config-manager --add-repo https://repo.mysql.com/yum/mysql-8.0-community/el/7/x86_64/
```

---

**⚠️ 仓库管理注意事项：**
- 🔥**仓库冲突**：不同仓库有同名软件时，优先级高的生效
- **配置位置**：仓库配置文件在`/etc/yum.repos.d/`，以`.repo`结尾
- **GPG检查**：建议保持`gpgcheck=1`验证软件签名，防篡改
- **EPEL必备**：`yum install epel-release`是CentOS第一步！

---

### 3. **`yum clean`**- 清理缓存

**语法：**
```bash
yum clean [选项]
```

**选项：**
- `all`：清理所有缓存
- `metadata`：清理元数据
- `packages`：清理下载的包
- `expire-cache`：过期缓存

---

**案例：**
```bash
# 清理所有缓存（解决metadata错误）
yum clean all

# 只清理软件包（释放磁盘）
yum clean packages

# 统计缓存大小
du -sh /var/cache/yum
```

---

**⚠️ 注意事项：**
- 🔥**缓存作用**：`yum`默认缓存元数据和下载的包，加快重复安装
- **空间占用**：长期不清理可能占数GB空间
- **错误排查**：出现`metadata corrupted`时，`yum clean all`是首选方案
- **自动清理**：可配置`/etc/yum.conf`中的`keepcache=0`禁用缓存

---

## 四、📚 软件组管理（Group）

### **`yum grouplist`** / **`groupinstall`** - 软件组

**案例1：查看可用软件组**
```bash
yum grouplist
# 输出：
# Available Environment Groups:
#    Minimal Install
#    Compute Node
#    Infrastructure Server
#    File and Print Server
#    Basic Web Server
#    Virtualization Host
#    Server with GUI
# Available Groups:
#    Compatibility Libraries
#    Development Tools
#    Scientific Support
#    Security Tools
```

---

**案例2：安装开发工具组（一键装编译环境）**
```bash
yum groupinstall "Development Tools" -y
# 包含：gcc, make, automake, gdb等数十个工具

# 验证
gcc --version
make --version
```

---

**案例3：安装桌面环境**
```bash
# 安装GNOME桌面
yum groupinstall "Server with GUI" -y

# 启动桌面
systemctl set-default graphical.target
reboot
```

---

**⚠️ 软件组注意事项：**
- 🔥**组名带空格**：必须用引号括起来
- **批量安装**：非常适合快速搭建开发、测试环境
- **组内更新**：组内软件可单独更新，不受组影响

---

## 五、🔧 源码编译安装（高级）

### 步骤1：准备编译环境
```bash
# 安装开发工具组
yum groupinstall "Development Tools" -y

# 安装常用库
yum install zlib-devel openssl-devel pcre-devel -y
```

---

### 步骤2：下载解压源码
```bash
# 下载nginx源码
wget http://nginx.org/download/nginx-1.24.0.tar.gz

# 解压
tar -xzf nginx-1.24.0.tar.gz
cd nginx-1.24.0
```

---

### 步骤3：配置编译选项
```bash
./configure --prefix=/opt/nginx \
            --with-http_ssl_module \
            --with-http_v2_module \
            --with-pcre \
            --with-zlib

# 检查依赖
# 如果缺少库，会报错，根据提示安装
# 如：./configure: error: SSL modules require the OpenSSL library
# 解决：yum install openssl-devel
```

---

### 步骤4：编译安装
```bash
# 编译（多核加速）
make -j 4

# 安装
make install

# 验证
/opt/nginx/sbin/nginx -v
```

---

**⚠️ 源码安装注意事项：**
- 🔥**维护成本**：源码安装无法yum更新，需手动跟踪安全补丁
- **卸载麻烦**：没有`make uninstall`，需手动删除文件
- **PATH问题**：安装到非标准路径需手动添加`/etc/profile`
- **推荐场景**：仅当yum仓库版本太旧或需定制功能时使用

---

## 六、📦 查询与信息获取

### 1. **`yum info`**- 查看软件包信息

**案例：**
```bash
yum info nginx
# 输出：
Name        : nginx
Arch        : x86_64
Epoch       : 1
Version     : 1.20.1
Release     : 9.el7
Size        : 1.7 M
Repo        : epel
Summary     : A high performance web server
URL         : https://nginx.org
License     : BSD
Description : nginx is a web server
```

---

### 2. **`yum list`**- 列出软件包

**案例：**
```bash
# 列出所有nginx包
yum list nginx
# 输出：
# Available Packages
# nginx.x86_64               1.20.1-9.el7               epel

# 列出已安装的
yum list installed | grep nginx

# 列出可更新的
yum list updates
```

---

### 3. **`yum history`**- 查看操作历史

**案例：**
```bash
yum history
# 输出：
ID     | Login user               | Date and time    | Action(s)      | Altered
-------------------------------------------------------------------------------
    10 | root <root>              | 2024-11-15 10:30 | Install        |    1   
     9 | root <root>              | 2024-11-10 14:20 | Update         |    5   
     8 | root <root>              | 2024-11-08 09:15 | Erase          |    1   

# 查看第10次详情
yum history info 10

# 回滚第10次操作（撤销安装）
yum history undo 10
```

---

**⚠️ history注意事项：**
- 🔥**回滚限制**：只能回滚yum操作，手动rpm安装无法回滚
- **事务完整性**：yum以事务为单位，保证操作原子性
- **清理历史**：`yum history new`清空历史

---

## 七、⚠️ 软件管理黄金法则

### 1. **🔥 生产环境铁律**
1. **永不`yum update -y`**：必须指定包名，逐个更新
2. **测试先行**：所有更新先在测试环境验证
3. **版本锁定**：关键软件（nginx/mysql）用`yum versionlock`锁定
4. **定期审计**：每月`yum list updates`检查安全更新

---

### 2. **🔥 仓库管理规范**
1. **EPEL必备**：优先安装`epel-release`
2. **官方优先**：官方仓库 > EPEL > 第三方
3. **GPG验证**：保持`gpgcheck=1`，防止恶意软件
4. **内网镜像**：生产环境搭建内网yum镜像，加快速度

---

### 3. **🔥 查询与验证**
1. **文件归属**：不确定文件来源，`rpm -qf /path/to/file`
2. **完整性检查**：定期`rpm -Va`验证系统文件完整性
3. **安全审计**：检查`/var/log/yum.log`所有安装记录

---

### 4. **🔥 源码安装准则**
1. **最后手段**：优先用yum，源码安装增加维护成本
2. **统一路径**：统一安装到`/opt`或`/usr/local`
3. **文档记录**：记录安装步骤和版本，便于交接
4. **独立用户**：服务类软件创建独立用户运行

---

## 八、📚 快速命令速查

| 需求             | 命令                     | 示例                                   |
| ---------------- | ------------------------ | -------------------------------------- |
|**安装软件**    | `yum install`            | `yum install nginx -y`                 |
|**卸载软件**    | `yum remove`             | `yum remove nginx -y`                  |
|**更新系统**    | `yum update`             | `yum update nginx -y`                  |
|**查询包**      | `yum info`               | `yum info nginx`                       |
|**搜索包**      | `yum search`             | `yum search mysql`                     |
|**找文件归属**  | `yum provides`/`rpm -qf` | `yum provides dig`                     |
|**列出已安装**  | `rpm -qa`                | `rpm -qa \| grep nginx`                |
|**查看文件列表**| `rpm -ql`                | `rpm -ql nginx`                        |
|**查看仓库**    | `yum repolist`           | `yum repolist enabled`                 |
|**安装软件组**  | `yum groupinstall`       | `yum groupinstall "Development Tools"` |
|**清理缓存**    | `yum clean`              | `yum clean all`                        |
|**查看历史**    | `yum history`            | `yum history undo 10`                  |
|**版本锁定**    | `yum versionlock`        | `yum versionlock add nginx`            |
|**本地安装**    | `yum localinstall`       | `yum localinstall *.rpm`               |

---

**🎓 总结：软件管理的"三字经"**

1. **优先yum**：能用yum不源码，自动解决依赖
2. **谨慎更新**：生产环境逐个更新，禁止批量update
3. **锁定版本**：关键服务锁定，避免意外升级
4. **善用查询**：`rpm -qf`和`yum provides`解决文件归属
5. **记录历史**：`yum history`追踪所有操作

记住：**仓库是源泉，YUM是舵手，RPM是根基，源码是终章**！

---

---

# ⚡ CentOS 7进程管理深度指南：掌控系统生命线

进程是Linux系统的灵魂！CentOS 7作为服务器系统，进程管理能力直接决定系统稳定性。从传统的`ps`、`top`到现代的`systemd`，全面掌握才能游刃有余！

---

## 一、👁️ 进程查看命令大全

### 1. **`ps`**- 静态进程快照 ⭐

**语法：**
```bash
ps [选项]
```

**核心选项：**
- `aux`：BSD风格，显示所有用户的所有进程（最常用！）
- `-ef`：System V风格，完整格式显示
- `-l`：长格式显示
- `--sort`：排序（如`--sort=-%cpu`）

---

**案例1：查看所有进程**
```bash
ps aux
# 输出字段：
# USER PID %CPU %MEM VSZ RSS TTY STAT START TIME COMMAND
# USER: 进程所有者
# PID: 进程ID
# %CPU: CPU占用率
# %MEM: 内存占用率
# VSZ: 虚拟内存大小(KB)
# RSS: 常驻内存大小(KB)
# STAT: 进程状态
# START: 启动时间
# TIME: 累计CPU时间
# COMMAND: 启动命令
```

**STAT状态码解析：**
- `R` = Running（运行）
- `S` = Sleeping（休眠）
- `D` = 不可中断休眠（I/O等待，⚠️危险状态）
- `Z` = Zombie（僵尸进程，需清理）
- `T` = Stopped（停止）
- `<` = 高优先级
- `N` = 低优先级
- `s` = 会话组长
- `+` = 前台进程组

---

**案例2：查找特定进程**
```bash
# 查找nginx进程
ps aux | grep nginx
# ⚠️ 注意：grep nginx也会出现在结果中！

# 更精确的方法
ps aux | grep [n]ginx

# 使用pgrep（推荐）
pgrep nginx
# 输出进程ID: 1234 1235 1236
```

---

**案例3：树状显示进程关系**
```bash
ps auxf
# 或
ps -ef --forest

# 更专业的树状工具
pstree -p
# 输出：
# systemd(1)─┬─auditd(855)───{auditd}(856)
#            ├─crond(1322)
#            ├─nginx(1234)─┬─nginx(1235)
#            │             └─nginx(1236)
#            └─sshd(1056)───sshd(2001)───bash(2002)───ping(3001)
```

---

**案例4：自定义输出格式**
```bash
# 只显示特定字段
ps -eo pid,ppid,user,%cpu,%mem,cmd --sort=-%cpu | head -10
# 显示：PID,父PID,用户,CPU%,内存%,命令，并按CPU降序

# 查找占用CPU最高的5个进程
ps aux --sort=-%cpu | head -6  # 6是因为第1行是表头
```

---

**⚠️ 注意事项：**
- 🔥**ps aux vs ps -ef**：`aux`显示%CPU/%MEM更直观，`-ef`显示PPID（父进程ID）
- **僵尸进程**：`STAT`为Z的进程无法kill，需kill其父进程
- **性能影响**：`ps aux`瞬间快照，频繁执行有轻微开销
- **管道grep**：总是看到grep自身，用`grep -v grep`或`pgrep`过滤

---

### 2. **`top`**- 动态进程监控 ⭐⭐

**语法：**
```bash
top [选项]
```

**核心交互按键：**
- `P`：按CPU排序（默认）
- `M`：按内存排序
- `c`：切换显示完整命令
- `k`：kill进程（输入PID）
- `r`：renice修改优先级
- `1`：显示所有CPU核心
- `d`：修改刷新间隔（默认3秒）
- `q`：退出

---

**案例1：基础监控**
```bash
top
# 输出：
# top - 11:30:50 up 2 days,  4:15,  2 users,  load average: 0.50, 0.30, 0.20
# Tasks: 180 total,   1 running, 179 sleeping,   0 stopped,   0 zombie
# %Cpu(s): 10.0 us,  5.0 sy,  0.0 ni, 85.0 id,  0.0 wa,  0.0 hi,  0.0 si,  0.0 st
# MiB Mem :   7823.5 total,   1234.5 free,   3456.7 used,   3132.3 buff/cache
# MiB Swap:   2048.0 total,   2048.0 free,      0.0 used.   4000.0 avail Mem
# 
#   PID USER      PR  NI    VIRT    RES    SHR S  %CPU %MEM     TIME+ COMMAND
#  3001 root      20   0  116900   4088   3348 R  99.9  0.1   0:05.12 stress
```

**负载(load average)解析**：
- `0.50, 0.30, 0.20`：1分钟、5分钟、15分钟平均负载
- **理想值**：应<CPU核心数
- **>5**：严重过载，需排查！

**CPU状态解析**：
- `us`：用户空间占用
- `sy`：内核空间占用
- `ni`：nice值调整占用
- `id`：空闲
- `wa`：I/O等待（⚠️高值说明磁盘瓶颈）
- `hi`：硬中断
- `si`：软中断
- `st`：被虚拟机偷取的时间

---

**案例2：监控特定用户**
```bash
top -u nginx
# 只显示nginx用户的进程
```

---

**案例3：批处理模式（输出到文件）**
```bash
# 运行5次，间隔2秒，输出到文件
top -b -n 5 -d 2 > top_log.txt
# -b: batch mode, -n: 次数, -d: 间隔
```

---

**⚠️ 注意事项：**
- 🔥**top刷新开销**：频繁刷新（<1秒）会增加系统负载
- **CPU显示**：按`1`可查看每个核心，排查单核瓶颈
- **内存迷雾**：`VIRT`含虚拟内存，`RES`才是物理内存
- **高wa值**：`wa>30%`说明磁盘I/O严重阻塞，需优化或扩容

---

### 3. **`htop`**- 更友好的top替代品 ⭐

**安装：**
```bash
yum install -y htop
```

**优势：**
- 彩色显示，支持鼠标
- 树状视图（F5）
- 搜索进程（F3）
- 直接kill进程（F9）

**案例：**
```bash
htop
```

**界面说明：**
- 顶部：CPU、内存、Swap条形图
- 中部：进程列表（支持鼠标滚动）
- 底部：功能键提示（F1帮助，F9杀进程，F10退出）

---

**⚠️ 注意事项：**
- **默认可用**：CentOS 7最小化安装**不包含**，需手动安装
- **生产环境**：某些保守环境可能禁止安装额外工具，此时用top
- **快捷键**：`F6`可按多种字段排序，比top更灵活

---

### 4. **`pgrep`** / **`pidof`** - 按名称查找PID

**`pgrep`语法：**
```bash
pgrep [选项] 进程名
```

**案例：**
```bash
# 查找nginx进程ID
pgrep nginx
# 输出：1234 1235 1236

# 查找并显示进程名
pgrep -l nginx
# 输出：1234 nginx  1235 nginx  1236 nginx

# 查找最老的进程
pgrep -o nginx      # 输出master进程ID

# 查找最新的进程
pgrep -n nginx      # 输出最新worker进程ID

# 统计进程数
pgrep -c nginx      # 输出：3
```

---

**`pidof`语法：**
```bash
pidof nginx
# 输出：1234 1235 1236

# 只返回一个PID
pidof -s nginx      # 输出：1234
```

---

**⚠️ 注意事项：**
- 🔥**pgrep vs pidof**：`pgrep`功能更强大，支持正则；`pidof`简单直接
- **脚本应用**：`pgrep -f`支持匹配完整命令行，适合复杂场景
- **进程不存在**：返回空，脚本中需判断`if pgrep nginx > /dev/null; then ...`

---

## 二、⚔️ 进程控制命令

### 1. **`kill`**- 终止进程（发送信号）

**语法：**
```bash
kill [选项] PID
```

**常用信号：**
- `15`（SIGTERM）：**优雅终止**（默认信号，允许进程清理）
- `9`（SIGKILL）：**强制终止**（⚠️无法捕获，可能丢数据）
- `1`（SIGHUP）：重载配置
- `2`（SIGINT）：Ctrl+C中断
- `18`（SIGCONT）：恢复暂停进程
- `19`（SIGSTOP）：暂停进程（Ctrl+Z）

---

**案例1：优雅终止**
```bash
# 查找进程
PID=$(pgrep nginx)

# 发送TERM信号（PID会自动清理资源）
kill $PID
# 或
kill -15 $PID
```

---

**案例2：强制终止（⚠️最后手段）**
```bash
# 当进程无响应时
kill -9 3001

# ⚠️ 危险操作：kill -9可能：
# 1. 导致数据丢失（未写入磁盘）
# 2. 产生孤儿进程
# 3. 资源无法回收（文件句柄未关闭）
```

---

**案例3：批量kill**
```bash
# kill所有nginx进程
kill $(pgrep nginx)

# 使用pkill（更简洁）
pkill nginx

# killall（按精确名称）
killall -15 nginx
```

---

**⚠️ 注意事项：**
- 🔥**权限问题**：只能kill自己进程，kill他人需root权限
- **僵尸进程**：kill无效，需kill其父进程
- **信号陷阱**：`kill -9`是**无法捕获**的，进程无法做清理工作
- **最佳实践**：先`kill -15`，等待5秒，无效再`kill -9`

---

### 2. **`pkill`**/**`killall`**- 按名称kill

**`pkill`语法：**
```bash
pkill [选项] 进程名
```

**`killall`语法：**
```bash
killall [选项] 进程名
```

---

**案例：**
```bash
# 终止所有名为nginx的进程
pkill nginx
killall nginx

# 终止匹配正则的进程
pkill -f "python.*server.py"

# 按终端kill
pkill -t pts/0

# 按用户kill（⚠️危险！）
pkill -u testuser

# killall精确匹配（包括路径）
killall /usr/bin/python
```

---

**⚠️ 注意事项：**
- 🔥**killall风险**：`killall python`会kill所有python进程，可能误伤
- **pkill更灵活**：支持正则，建议优先使用
- **大小写**：默认区分大小写，`-i`忽略大小写
- **测试模式**：`-e`显示匹配的进程名和PID，不kill（先测试！）

---

## 三、🎚️ 进程优先级管理

### 1. **`nice`**- 启动时设置优先级

**优先级范围**：-20（最高）到19（最低），默认0

**语法：**
```bash
nice [-n 优先级] 命令
```

**案例：**
```bash
# 后台运行低优先级备份任务
nice -n 10 tar -czf backup.tar.gz /data &

# 高优先级运行计算任务（需root）
sudo nice -n -5 ./stress_test
```

---

### 2. **`renice`**- 运行时修改优先级

**语法：**
```bash
renice 优先级 [-p PID] [-g PGID] [-u 用户]
```

**案例：**
```bash
# 将进程3001优先级设为15（更低）
renice 15 -p 3001

# 修改用户所有进程
renice 10 -u nginx

# 修改进程组
renice 5 -g 5000
```

---

**⚠️ 注意事项：**
- 🔥**权限限制**：普通用户只能降低优先级（>0），root可任意调整
- **效果**：优先级只影响CPU调度，不限制CPU使用率
- **实时性**：对I/O密集型进程效果不明显
- **系统负载**：高负载时nice效果明显，低负载时几乎无差别

---

## 四、🔄 后台任务管理

### 1. **`&`**- 后台运行符

**案例：**
```bash
# 后台运行，输出仍显示在终端
./long_task.sh &

# 重定向输出到文件
./backup.sh > /var/log/backup.log 2>&1 &
```

---

### 2. **`jobs`**- 查看后台任务

**案例：**
```bash
# 查看当前shell的后台任务
jobs
# 输出：
# [1]-  Running                 ./backup.sh > /var/log/backup.log 2>&1 &
# [2]+  Stopped                 vim /etc/nginx.conf

# 查看详细信息
jobs -l
# 输出含PID：[1]+  12345 Running ...
```

---

### 3. **`bg`**/**`fg`**- 后台/前台切换

**案例：**
```bash
# 将vim暂停（Ctrl+Z）
# 挂起后显示：[1]+  Stopped                 vim /etc/nginx.conf

# 恢复到后台运行
bg 1

# 恢复到前台
fg 1

# 启动暂停进程
kill -18 12345   # SIGCONT信号
```

---

### 4. **`nohup`**- 忽略挂断信号

**案例：**
```bash
# 关闭终端后进程继续运行
nohup ./server.sh &

# 输出重定向（默认nohup.out）
nohup ./server.sh > server.log 2>&1 &

# 查看nohup进程
ps aux | grep server.sh
```

---

**⚠️ 注意事项：**
- 🔥**终端关闭**：普通`&`任务在终端关闭时会被SIGHUP终止，需`nohup`
- **标准输入**：后台任务无法交互，需提前确认所有输入
- **日志管理**：`nohup.out`会无限增长，务必重定向日志
- **重新连接**：后台任务无法用`fg`恢复，需用`kill`终止

---

## 五、📊 系统资源监控命令

### 1. **`vmstat`**- 虚拟内存统计

**语法：**
```bash
vmstat [间隔] [次数]
```

**案例：**
```bash
# 显示一次
vmstat

# 每秒刷新，共5次
vmstat 1 5

# 输出解析：
# procs -----------memory---------- ---swap-- -----io---- -system-- ------cpu-----
#  r  b   swpd   free   buff  cache   si   so    bi    bo   in   cs us sy id wa st
#  1  0      0 123456  12345 456789    0    0    10    20   50  100  5  2 90  3  0
```

**关键字段：**
- `r`：运行队列长度（>CPU核心数说明过载）
- `b`：阻塞进程数（等待I/O）
- `si/so`：Swap交换（>0说明内存不足）
- `bi/bo`：块设备读写（磁盘I/O）
- `us/sy`：用户/系统CPU使用率
- `wa`：I/O等待（⚠️>30%需关注）

---

**⚠️ 注意事项：**
- **内存不足**：`si/so`持续>0说明物理内存耗尽，需扩容
- **列队过长**：`r`长期>CPU核心数×2，系统严重过载
- **wa高**：可能是磁盘瓶颈或网络文件系统问题

---

### 2. **`iostat`**- I/O设备统计

**安装：**
```bash
yum install -y sysstat
```

**案例：**
```bash
# 查看磁盘I/O
iostat -x 1 5
# -x: 扩展信息

# 输出解析：
# Device: rrqm/s wrqm/s   r/s   w/s  rkB/s  wkB/s avgrq-sz avgqu-sz await r_await w_await svctm %util
# sda       0.00   0.00  0.00  0.00   0.00   0.00     0.00     0.00    0.00    0.00    0.00  0.00  0.00
```

**关键字段：**
- `%util`：设备利用率（>80%说明饱和）
- `await`：平均I/O响应时间（>20ms性能差）
- `avgqu-sz`：平均队列长度（>2说明排队）

---

### 3. **`lsof`**- 查看打开的文件和网络连接

**语法：**
```bash
lsof [选项] [文件/端口/进程]
```

**核心选项：**
- `-i`：查看网络连接
- `-p PID`：查看进程打开的文件
- `-u 用户`：查看用户打开的文件
- `+D 目录`：查看目录下被打开的文件
- `-c 进程名`：按进程名过滤

---

**案例1：查看端口占用**
```bash
# 查看谁占用了8080端口
lsof -i :8080

# 输出：
# COMMAND   PID USER   FD   TYPE DEVICE SIZE/OFF NODE NAME
# java    12345 root   21u  IPv6  12345      0t0  TCP *:webcache (LISTEN)

# 查看TCP连接
lsof -i tcp

# 查看ESTABLISHED连接
lsof -i tcp | grep ESTABLISHED
```

---

**案例2：查看进程文件句柄**
```bash
# 查看nginx打开了哪些文件
lsof -p $(pgrep nginx | head -1)

# 统计句柄数（排查泄漏）
lsof -p 12345 | wc -l
# 正常<1000，>65535会报"Too many open files"
```

---

**案例3：删除被占用的文件**
```bash
# 文件被删除但空间未释放（被进程占用）
lsof | grep deleted
# 输出：
# nginx   12345 root    3w   REG  253,0        0 123456 /var/log/nginx/error.log (deleted)

# 解决方法：重启对应进程
systemctl restart nginx
```

---

**⚠️ 注意事项：**
- 🔥**权限**：普通用户只能查看自己的文件，root可查看所有
- **性能**：`lsof`执行较慢，大批量排查用`ss`更快
- **网络状态**：`-i @IP:PORT`可精确匹配远程地址
- **文件句柄限制**：默认1024，高并发服务需调大`ulimit -n`

---

### 4. **`uptime`**- 系统负载快速查看

**案例：**
```bash
uptime
# 输出：
#  11:45:30 up 2 days, 4:30,  2 users,  load average: 0.80, 0.50, 0.30

# 查看更详细的启动时间
who -b
# 输出：system boot  2024-11-13 07:15
```

---

## 六、🏗️ 服务管理（systemd）

### 1. **`systemctl`**- systemd服务管理 ⭐⭐

**语法：**
```bash
systemctl [命令] [单元]
```

**核心命令：**
- `start`：启动服务
- `stop`：停止服务
- `restart`：重启服务
- `reload`：重载配置（不中断）
- `status`：查看状态
- `enable`：开机自启
- `disable`：关闭自启
- `is-active`：检查是否运行
- `is-enabled`：检查是否自启

---

**案例1：管理服务生命周期**
```bash
# 启动nginx
systemctl start nginx

# 查看状态（含日志、PID）
systemctl status nginx
# 输出：
# ● nginx.service - The nginx HTTP and reverse proxy server
#    Loaded: loaded (/usr/lib/systemd/system/nginx.service; enabled; vendor preset: disabled)
#    Active: active (running) since Fri 2024-11-15 10:30:00 CST; 2h ago
#   Process: 1234 ExecStart=/usr/sbin/nginx (code=exited, status=0/SUCCESS)
#  Main PID: 1235 (nginx)
#    CGroup: /system.slice/nginx.service
#            ├─1235 nginx: master process /usr/sbin/nginx
#            └─1236 nginx: worker process

# 停止服务
systemctl stop nginx

# 重启（平滑重启）
systemctl restart nginx

# 重载配置（nginx -s reload）
systemctl reload nginx

# 开机自启
systemctl enable nginx
# Created symlink from /etc/systemd/system/multi-user.target.wants/nginx.service to /usr/lib/systemd/system/nginx.service
```

---

**案例2：排查服务失败**
```bash
# 服务启动失败，查看详细信息
systemctl status nginx.service -l
# -l: 显示完整日志

# 查看服务日志（journalctl）
journalctl -u nginx -f
# -f: 实时追踪 -u: 指定单元

# 列出所有失败的单元
systemctl --failed
```

---

**案例3：查看服务依赖**
```bash
# 查看nginx依赖哪些服务
systemctl list-dependencies nginx

# 查看哪些服务依赖nginx
systemctl list-dependencies --reverse nginx
```

---

**⚠️ 注意事项：**
- 🔥**reload vs restart**：`reload`不中断服务，但依赖应用支持（nginx支持，MySQL不支持）
- **服务配置**：修改`/usr/lib/systemd/system/nginx.service`后需`systemctl daemon-reload`
- **用户服务**：用户级服务在`~/.config/systemd/user/`
- **资源隔离**：systemd支持cgroup限制CPU/内存，比ulimit更强大

---

### 2. **`service` & `chkconfig`**- 传统服务管理（已废弃）

```bash
# CentOS 7仍兼容，但已指向systemctl
service nginx start          # 等同于 systemctl start nginx
service nginx status

chkconfig nginx on           # 等同于 systemctl enable nginx
chkconfig --list nginx
```

---

**⚠️ 注意事项：**
- **已废弃**：CentOS 6遗产，CentOS 7应全面使用`systemctl`
- **脚本兼容**：一些老脚本可能仍用`service`，底层已转发到systemd
- **混合使用危险**：`service`和`systemctl`混用可能状态不一致

---

## 七、🎯 综合实战案例

### 案例1：排查CPU 100%的恶意进程

```bash
# 1. 定位高CPU进程
top
# 假设发现PID 3001的cpu_web进程占用99%

# 2. 查看进程详细信息
ps -fp 3001
# UID        PID  PPID  C STIME TTY          TIME CMD
# root      3001     1 99 11:30 ?        00:05:12 /usr/bin/cpu_web --hidden

# 3. 查看父进程（PPID=1是systemd，说明是服务）
pstree -p | grep 3001
# systemd(1)───cpu_web(3001)

# 4. 查看打开的文件和网络连接
lsof -p 3001
# 发现连接境外IP

# 5. 查看进程启动时间和路径
ls -l /proc/3001/exe
# lrwxrwxrwx 1 root root 0 Nov 15 11:30 /proc/3001/exe -> /usr/bin/cpu_web

# 6. 定位并清理
# 如果是恶意程序：
# a. kill进程
kill -9 3001

# b. 查找相关文件
find / -name "*cpu_web*" -type f 2>/dev/null

# c. 检查定时任务
crontab -l
ls /etc/cron.d/

# d. 检查启动项
systemctl list-unit-files | grep cpu
/etc/rc.local

# e. 分析日志
journalctl -u cpu_web
```

---

### 案例2：优雅重启Java服务（不丢请求）

```bash
#!/bin/bash
# 平滑重启Tomcat

# 1. 找到Tomcat的master进程
TOMCAT_PID=$(pgrep -f "java.*tomcat")

# 2. 发送TERM信号，等待优雅关闭
kill -15 $TOMCAT_PID

# 3. 等待30秒或直到进程退出
for i in {1..30}; do
  if ! ps -p $TOMCAT_PID > /dev/null; then
    echo "Tomcat stopped gracefully"
    break
  fi
  echo "Waiting for Tomcat to stop... $i"
  sleep 1
done

# 4. 如果仍在运行，强制kill
if ps -p $TOMCAT_PID > /dev/null; then
  echo "Force killing Tomcat"
  kill -9 $TOMCAT_PID
fi

# 5. 启动新实例
systemctl start tomcat
```

---

### 案例3：监控并自动重启崩溃的服务

```bash
#!/bin/bash
# 监控nginx，崩溃后自动重启

while true; do
  if ! pgrep -x nginx > /dev/null; then
    echo "$(date): Nginx crashed, restarting..."
    systemctl restart nginx
    
    # 发送告警
    echo "Nginx restarted on $(hostname)" | mail -s "Nginx Alert" admin@example.com
  fi
  sleep 30
done

# 放入后台运行
nohup ./monitor.sh > /var/log/nginx_monitor.log 2>&1 &
```

---

### 案例4：分析进程内存泄漏

```bash
# 1. 监控进程内存增长
PID=12345
while true; do
  RSS=$(ps -p $PID -o rss=)
  echo "$(date): RSS=${RSS}KB" >> memory.log
  sleep 60
done

# 2. 生成内存转储（需gdb）
gdb -p $PID -batch -ex "gcore /tmp/process.core"

# 3. 分析内存映射
pmap $PID
# 查看哪些库占用内存

# 4. 检查句柄泄漏
lsof -p $PID | wc -l
# 持续增长说明有泄漏
```

---

### 案例5：限制进程的CPU使用率

```bash
# 方法1：cpulimit（需安装）
yum install -y cpulimit
cpulimit -p 3001 -l 50
# 限制PID 3001的CPU不超过50%

# 方法2：cgroups（systemd方式）
# 创建切片单元
nano /etc/systemd/system/stress.slice
# [Slice]
# CPUQuota=50%

# 运行服务时指定切片
systemctl set-property --runtime -- stress.service CPUQuota=50%

# 查看限制
systemd-cgtop
```

---

## 八、⚠️ 进程管理铁律与陷阱

### 1. **🔥 信号使用规范**
1. **先15后9**：永远先`kill -15`，无效再`kill -9`
2. **禁止kill -9数据库**：MySQL/PostgreSQL用`kill -9`会导致数据损坏！
3. **僵尸进程**：无法kill，必须kill其父进程
4. **init进程**：PID=1的systemd不可kill，系统会崩溃

---

### 2. **🔥 权限与提权**
```bash
# 错误：普通用户kill root进程
kill 1
# bash: kill: (1) - Operation not permitted

# 正确：sudo kill
sudo kill 3001

# 查看可kill的进程
ps -eo pid,user,comm | grep $USER
```

---

### 3. **🔥 后台任务管理**
- **`disown`**：脱离终端的后台任务
```bash
./long_task.sh &
disown
# 关闭终端后任务继续运行
```
- **`screen/tmux`** ：真正的会话管理
```bash
# 安装tmux
yum install -y tmux

# 创建会话
tmux new -s mysession

# 分离会话（Ctrl+B, D）
# 重新连接
tmux attach -t mysession
# 完美替代nohup！
```

---

### 4. **🔥 性能分析黄金组合**
```bash
# 快速诊断系统卡顿
uptime                          # 1. 看负载
vmstat 1 5                      # 2. 看wa和r队列
iostat -x 1                     # 3. 看%util
ps aux --sort=-%cpu | head -10  # 4. 看高CPU进程
ps aux --sort=-%mem | head -10  # 5. 看高内存进程
netstat -tuln | grep CLOSE_WAIT # 6. 看网络句柄泄漏
lsof | wc -l                    # 7. 看总句柄数
```

---

### 5. **🔥 systemd服务调试**
```bash
# 服务启动失败，查看详细原因
systemctl status nginx.service -l
journalctl -u nginx.service -f

# 手动运行服务命令（对比差异）
/usr/sbin/nginx -t              # 测试配置
/usr/sbin/nginx                 # 直接启动看输出

# 环境变量差异
systemctl show-environment      # 查看systemd环境
cat /etc/systemd/system/nginx.service.d/*.conf
```

---

### 6. **🔥 禁止的危险操作**
```bash
# 绝对禁止！
kill -9 -1          # kill所有进程（包括自己）
kill -9 1           # 尝试kill systemd
pkill -u root       # kill所有root进程（系统崩溃）
rm -rf /proc        # 删除procfs（内核数据丢失）
:(){ :|:& };:       # fork炸弹（定义函数不断fork自己）
```

---

## 九、📚 快速命令速查

| 需求             | 命令        | 示例                     |
| ---------------- | ----------- | ------------------------ |
|**查看所有进程**| `ps aux`    | `ps aux \| grep nginx`   |
|**动态监控**    | `top`       | `top -u nginx`           |
|**友好监控**    | `htop`      | `htop`                   |
|**查找PID**     | `pgrep`     | `pgrep -f java`          |
|**优雅终止**    | `kill`      | `kill -15 1234`          |
|**强制终止**    | `kill -9`   | `kill -9 1234`（⚠️）      |
|**按名kill**    | `pkill`     | `pkill -f python`        |
|**后台运行**    | `&`         | `./task.sh &`            |
|**脱离终端**    | `nohup`     | `nohup ./task.sh &`      |
|**会话管理**    | `tmux`      | `tmux new -s my`         |
|**查看内存**    | `free -h`   | `free -h`                |
|**查看磁盘I/O** | `iostat`    | `iostat -x 1`            |
|**查看网络**    | `ss`        | `ss -tnlp`               |
|**查看句柄**    | `lsof`      | `lsof -p 1234`           |
|**启动服务**    | `systemctl` | `systemctl start nginx`  |
|**服务状态**    | `systemctl` | `systemctl status nginx` |

---

**🎓 总结** ：进程管理是系统运维的核心技能！牢记：

1. **查看优先**：先`ps`/`top`定位问题，再`kill`
2. **优雅终止**：`kill -15`是绅士，`kill -9`是屠夫
3. **后台隔离**：生产环境用`tmux/screen`，不用`nohup`
4. **systemd为王**：全面拥抱`systemctl`，告别`service`
5. **监控预警**：`wa`>`30%`或load>`CPU核心数×2`立即排查

进程如人，需善待！强制kill易，数据恢复难！

---

---

# 🔥 CentOS 7防火墙深度解析：firewalld全面指南

CentOS 7摒弃了传统iptables，采用**firewalld**作为默认防火墙管理工具！底层仍调用iptables，但提供了动态管理、区域化配置等高级特性。

---

## 一、🔍 核心概念速览

### 1. **区域(Zone)**- 安全领域的划分
```bash
firewall-cmd --get-zones
# 输出：block dmz drop external home internal public trusted work
```
- **`public`** ：默认区域，不信任的网络
- **`trusted`** ：信任所有连接
- **`drop`** ：丢弃所有进入包
- **`home/internal`** ：家庭/内部网络

### 2. **服务(Service)**- 预定义应用规则
```bash
firewall-cmd --get-services
# 包含：ssh http https mysql redis 等预配置服务
```

---

## 二、📊 状态查看命令大全

### 1. **查看防火墙运行状态**
```bash
systemctl status firewalld
firewall-cmd --state          # 简洁输出：running/not running
```

### 2. **查看当前活动区域**
```bash
firewall-cmd --get-active-zones
# 输出示例：
# public
#   interfaces: eth0
```

### 3. **查看默认区域**
```bash
firewall-cmd --get-default-zone
```

### 4. **查看指定区域规则**
```bash
firewall-cmd --zone=public --list-all
# 输出解析：
# public (active)
#   target: default
#   icmp-block-inversion: no
#   interfaces: eth0
#   sources: 
#   services: ssh dhcpv6-client
#   ports: 8080/tcp
#   protocols: 
#   masquerade: no
#   forward-ports: 
#   source-ports: 
#   icmp-blocks: 
#   rich rules:
```

### 5. **查看所有区域详情**
```bash
firewall-cmd --list-all-zones
```

### 6. **查询端口是否开放**
```bash
firewall-cmd --zone=public --query-port=8080/tcp
# 输出：yes 或 no

# 查询服务是否开放
firewall-cmd --zone=public --query-service=ssh
```

---

## 三、🛠️ 核心操作命令与语法

### 1. **启动/停止/重启防火墙**
```bash
systemctl start firewalld
systemctl stop firewalld
systemctl restart firewalld
systemctl reload firewalld      # 重载配置（不中断连接）
```

### 2. **设置开机自启**
```bash
systemctl enable firewalld
systemctl disable firewalld
```

### 3. **添加/移除服务**
```bash
# 临时添加（立即生效，重启后失效）
firewall-cmd --zone=public --add-service=http

# 永久添加（需reload）
firewall-cmd --zone=public --add-service=http --permanent

# 移除服务
firewall-cmd --zone=public --remove-service=http --permanent
```

### 4. **添加/移除端口**
```bash
# 临时开放8080端口
firewall-cmd --zone=public --add-port=8080/tcp

# 永久开放8080-8090端口范围
firewall-cmd --zone=public --add-port=8080-8090/tcp --permanent

# 开放UDP端口
firewall-cmd --zone=public --add-port=53/udp --permanent

# 移除端口
firewall-cmd --zone=public --remove-port=8080/tcp --permanent
```

### 5. **重新加载配置**
```bash
firewall-cmd --reload
# 注意：--reload不会中断已有连接，--complete-reload会中断！
```

---

## 四、🎯 实战案例深度解析

### **案例1：开放Web服务器**
```bash
# 需求：开放80端口，且永久生效
firewall-cmd --zone=public --add-service=http --permanent
firewall-cmd --reload

# 验证：
firewall-cmd --zone=public --query-service=http  # 输出: yes
netstat -tuln | grep 80                          # 确认服务监听
```

**解析**：使用预定义服务比直接开放端口更规范，因为服务配置文件包含端口和协议信息。

---

### **案例2：开放自定义应用端口**
```bash
# 需求：部署在8080的Java应用
firewall-cmd --zone=public --add-port=8080/tcp --permanent
firewall-cmd --reload

# 查看效果：
firewall-cmd --zone=public --list-ports
# 输出：8080/tcp
```

---

### **案例3：限制特定IP访问SSH**
```bash
# 需求：仅允许192.168.1.100访问SSH
firewall-cmd --zone=public --remove-service=ssh --permanent
firewall-cmd --zone=public --add-rich-rule='rule family="ipv4" source address="192.168.1.100" service name="ssh" accept' --permanent
firewall-cmd --reload

# 查看富规则：
firewall-cmd --zone=public --list-rich-rules
```

**富规则语法结构**：
```
rule [family="ipv4|ipv6"]
  [source address="address/mask"]
  [destination address="address/mask"]
  [port port="port" protocol="tcp|udp"]
  [service name="service"]
  [log [prefix="prefix"] [level="loglevel"]]
  [accept|reject|drop]
```

---

### **案例4：端口转发**
```bash
# 需求：将公网8080转发到内网80
firewall-cmd --zone=public --add-forward-port=port=8080:proto=tcp:toport=80:toaddr=192.168.1.10 --permanent
firewall-cmd --reload

# 需开启IP伪装（NAT）
firewall-cmd --zone=public --add-masquerade --permanent
```

---

### **案例5：临时测试端口**
```bash
# 测试期间开放，不写入永久配置
firewall-cmd --zone=public --add-port=3000/tcp

# 测试完成后移除
firewall-cmd --zone=public --remove-port=3000/tcp
# 无需reload，立即生效
```

---

### **案例6：创建自定义服务**
```bash
# 1. 复制模板
cp /usr/lib/firewalld/services/ssh.xml /etc/firewalld/services/myapp.xml

# 2. 编辑服务文件
vi /etc/firewalld/services/myapp.xml
# 内容：
<?xml version="1.0" encoding="utf-8"?>
<service>
  <short>MyApp</short>
  <description>My custom application</description>
  <port protocol="tcp" port="8888"/>
</service>

# 3. 重新加载配置
firewall-cmd --reload

# 4. 使用自定义服务
firewall-cmd --zone=public --add-service=myapp --permanent
firewall-cmd --reload
```

---

## 五、⚠️ 关键注意事项

### 1. **🔥 致命误区：--permanent与立即生效**
```bash
# 错误示范：只加--permanent，忘记reload
firewall-cmd --zone=public --add-port=3306/tcp --permanent
# 此时端口并未开放！必须执行：
firewall-cmd --reload
```

**最佳实践**：先临时测试，确认无误后再加`--permanent`
```bash
firewall-cmd --zone=public --add-port=3306/tcp          # 测试
# 验证正常后
firewall-cmd --zone=public --add-port=3306/tcp --permanent
firewall-cmd --reload
```

---

### 2. **🔥 高危操作：生产环境防火墙关闭**
```bash
# 极度危险！等同于服务器裸奔
systemctl stop firewalld
systemctl disable firewalld
```
**替代方案**：如果必须调试，临时添加信任IP
```bash
firewall-cmd --zone=trusted --add-source=你的IP/32 --permanent
firewall-cmd --reload
```

---

### 3. **🎯 区域选择策略**
```bash
# 错误：所有服务都开在public区域
# 正确：根据网络环境选择区域

# 内网服务器：
firewall-cmd --set-default-zone=internal

# DMZ服务器：
firewall-cmd --set-default-zone=dmz
```

---

### 4. **🔍 验证端口真实开放**
firewalld放行 ≠ 服务已监听！必须双重检查：

```bash
# 1. 检查防火墙
firewall-cmd --zone=public --query-port=8080/tcp

# 2. 检查服务监听
ss -tuln | grep 8080
# 或
netstat -tuln | grep 8080

# 3. 外部测试（在另一台机器）
telnet 服务器IP 8080
# 或
nc -vz 服务器IP 8080
```

---

### 5. **💾 配置文件位置**
```bash
# 系统服务定义（不要修改）
/usr/lib/firewalld/services/

# 自定义服务/配置（推荐）
/etc/firewalld/services/

# 当前配置
/etc/firewalld/zones/public.xml
```

---

### 6. **🔧 防火墙与Docker冲突**
```bash
# Docker会绕过firewalld直接操作iptables
# 解决方案：使用Docker的firewallD驱动
# 在/etc/docker/daemon.json中添加：
{
  "iptables": true,
  "ip6tables": true
}
```

---

### 7. **📈 性能影响**
- 规则越多，性能损耗越大
- 建议使用`--reload`而非`--complete-reload`
- 富规则(rich rules)比普通规则性能稍低

---

### 8. **🚫 拒绝规则优先**
firewalld规则匹配顺序：
1. **源地址**匹配
2. **富规则**（按顺序）
3. **服务/端口**规则
4. **默认区域策略**

**陷阱**：富规则的拒绝可能覆盖后面的允许规则！

---

## 六、🎓 高级技巧

### 1. **运行时配置快照**
```bash
# 保存当前配置
firewall-cmd --runtime-to-permanent

# 锁定配置（防止修改）
firewall-cmd --lockdown-on
```

### 2. **查看iptables底层规则**
```bash
# 查看firewalld生成的iptables规则
iptables -L -n -v | grep 8080
```

### 3. **应急处理：恢复默认**
```bash
# 清空所有自定义规则
firewall-cmd --set-default-zone=public
firewall-cmd --runtime-to-permanent
firewall-cmd --reload
```

---

## 七、📋 快速备忘清单

| 操作         | 命令                                              | 是否持久化 |
| ------------ | ------------------------------------------------- | ---------- |
| 查看状态     | `firewall-cmd --state`                            | -          |
| 开放端口     | `firewall-cmd --add-port=8080/tcp`                | 临时       |
| 永久开放端口 | `firewall-cmd --add-port=8080/tcp --permanent`    | ✅          |
| 移除端口     | `firewall-cmd --remove-port=8080/tcp --permanent` | ✅          |
| 开放服务     | `firewall-cmd --add-service=http --permanent`     | ✅          |
| 重载配置     | `firewall-cmd --reload`                           | -          |
| 查看区域     | `firewall-cmd --get-active-zones`                 | -          |

---

**总结**：firewalld是强大的动态防火墙工具，但权限管理要遵循**"最小开放、明确目的、测试验证"**三大原则！生产环境慎用777，防火墙慎用全开！





---

---

# 🌐 CentOS 7网络命令深度解析：从传统到现代

CentOS 7网络管理迎来重大变革：**iproute2套件**（`ip`, `ss`）全面取代传统**net-tools**（`ifconfig`, `netstat`）！但老命令仍兼容，新手需掌握新工具，老手也要与时俱进！

---

## 一、🔍 传统命令 vs 现代命令对照表

| 传统命令(deprecated) | 现代命令(recommended) | 功能           |
| -------------------- | --------------------- | -------------- |
| `ifconfig`           | `ip addr` / `ip link` | 查看/配置接口  |
| `netstat`            | `ss`                  | 查看socket状态 |
| `route`              | `ip route`            | 查看/配置路由  |
| `arp`                | `ip neigh`            | 查看ARP缓存    |
| `ifup/ifdown`        | `ip link set`         | 启停接口       |

---

## 二、📡 接口配置命令详解

### 1. **`ifconfig`**- 传统接口查看（已废弃）

**语法：**
```bash
ifconfig [接口名] [选项]
```

**案例：**
```bash
# 查看所有激活接口
ifconfig

# 查看指定接口
ifconfig eth0

# 临时配置IP（重启失效）
ifconfig eth0 192.168.1.100 netmask 255.255.255.0 up

# 关闭接口
ifconfig eth0 down
```

**⚠️ 注意事项：**
- **已废弃**：CentOS 7最小化安装默认无此命令，需安装`net-tools`包
- **临时性**：所有配置重启网络后丢失
- **不显示down状态的接口**：需`ifconfig -a`才能看到

**安装net-tools：**
```bash
yum install -y net-tools
```

---

### 2. **`ip`**- 现代化网络配置神器 ⭐

**语法：**
```bash
ip [OPTIONS] OBJECT { COMMAND | help }
# OBJECT: link, addr, route, neigh, rule, tunnel等
```

#### **案例1：查看接口信息**
```bash
ip addr show                    # 查看所有接口IP
ip link show                    # 查看接口链路状态
ip -s link show eth0            # 查看eth0统计信息
```

**输出解析：**
```
2: eth0: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 qdisc pfifo_fast state UP qlen 1000
    link/ether 00:0c:29:8e:8e:8e brd ff:ff:ff:ff:ff:ff
    inet 192.168.1.100/24 brd 192.168.1.255 scope global noprefixroute eth0
       valid_lft forever preferred_lft forever
```
- **state UP**：接口已启用
- **mtu 1500**：最大传输单元
- **inet**：IPv4地址及子网掩码（/24=255.255.255.0）

---

#### **案例2：配置IP地址**
```bash
# 临时添加IP（重启失效）
ip addr add 192.168.1.200/24 dev eth0

# 删除IP
ip addr del 192.168.1.200/24 dev eth0

# 清空接口所有IP
ip addr flush dev eth0

# 启用/禁用接口
ip link set eth0 up
ip link set eth0 down
```

---

#### **案例3：查看/设置MAC地址**
```bash
# 查看当前MAC
ip link show eth0 | grep link/ether

# 临时修改MAC（需先down）
ip link set eth0 down
ip link set eth0 address 00:0c:29:8e:8e:ff
ip link set eth0 up
```

---

### 3. **`nmcli`**- NetworkManager命令行工具

CentOS 7默认使用NetworkManager管理网络，`nmcli`是其强大命令行工具！

**查看连接：**
```bash
nmcli connection show              # 查看所有连接
nmcli device status                # 查看设备状态
```

**配置静态IP（永久生效）：**
```bash
# 修改连接配置
nmcli con mod "System eth0" \
  ipv4.addresses 192.168.1.100/24 \
  ipv4.gateway 192.168.1.1 \
  ipv4.dns "8.8.8.8,114.114.114.114" \
  ipv4.method manual

# 重启连接生效
nmcli con down "System eth0"
nmcli con up "System eth0"
```

---

## 三、🛣️ 路由与ARP命令

### 1. **`route`**- 传统路由查看（已废弃）

```bash
# 查看路由表
route -n          # -n不解析主机名，显示更快

# 添加默认网关
route add default gw 192.168.1.1

# 添加静态路由
route add -net 10.0.0.0/8 gw 192.168.1.254
```

**输出解析：**
```
Destination     Gateway         Genmask         Flags Metric Ref    Use Iface
0.0.0.0         192.168.1.1     0.0.0.0         UG    100    0        0 eth0
192.168.1.0     0.0.0.0         255.255.255.0   U     100    0        0 eth0
```
- **UG**：U=Up, G=Gateway
- **Genmask**：子网掩码
- **0.0.0.0**：默认路由

---

### 2. **`ip route`**- 现代路由管理 ⭐

```bash
# 查看路由表
ip route show
# 或简写
ip r

# 添加默认路由
ip route add default via 192.168.1.1 dev eth0

# 添加静态路由
ip route add 10.0.0.0/8 via 192.168.1.254 dev eth0

# 删除路由
ip route del 10.0.0.0/8

# 查看特定路由
ip route get 8.8.8.8
```

---

### 3. **`arp`**/**`ip neigh`**- ARP表管理

```bash
# 传统命令（可能无）
arp -a                    # 查看ARP缓存

# 现代命令（推荐）
ip neigh show             # 查看邻居表

# 添加静态ARP（防ARP欺骗）
ip neigh add 192.168.1.1 lladdr 00:11:22:33:44:55 dev eth0
```

---

## 四、🔧 网络诊断命令大全

### 1. **`ping`**- 连通性测试

**语法：**
```bash
ping [选项] 目标主机
```

**案例：**
```bash
# 基础测试（Linux持续ping，Ctrl+C停止）
ping www.baidu.com

# 指定次数
ping -c 4 www.baidu.com         # 发送4次

# 指定源接口
ping -I eth0 192.168.1.1

# 指定数据包大小
ping -s 1024 www.baidu.com      # 发送1024字节

# 带时间戳
ping -D www.baidu.com
```

**输出解析：**
```
64 bytes from 220.181.38.148: icmp_seq=1 ttl=52 time=12.3 ms
```
- **ttl**：生存时间，每经过一个路由器减1
- **time**：往返时延

**⚠️ 注意事项：**
- 🔥**ping不通≠网络不通**：可能是防火墙禁ping
- **ICMP限速**：ping大包可能被QoS限制
- **TTL值判断**：Linux默认64/128，Windows默认128

---

### 2. **`curl`**- URL数据传输神器 ⭐

**语法：**
```bash
curl [选项] [URL]
```

#### **案例1：基础HTTP请求**
```bash
# GET请求（默认）
curl http://www.baidu.com

# 跟随重定向
curl -L http://www.baidu.com

# 显示请求详情（调试神器）
curl -v http://www.baidu.com

# 只显示响应头
curl -I http://www.baidu.com
```

---

#### **案例2：POST请求**
```bash
# 表单提交
curl -d "username=admin&password=123456" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  http://localhost:8080/login

# JSON提交
curl -X POST -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}' \
  http://localhost:8080/api/login
```

---

#### **案例3：下载文件**
```bash
# 下载文件
curl -O http://example.com/file.tar.gz

# 断点续传
curl -C - -O http://example.com/bigfile.iso

# 限速下载
curl --limit-rate 200k -O http://example.com/file.zip

# 自定义文件名
curl -o myfile.zip http://example.com/file.zip
```

---

#### **案例4：HTTPS与认证**
```bash
# 忽略SSL证书验证（测试用，⚠️生产环境危险）
curl -k https://self-signed.badssl.com

# 指定客户端证书
curl --cert client.pem --key key.pem https://api.example.com

# HTTP基本认证
curl -u username:password http://localhost:8080/admin
```

---

#### **案例5：高级调试**
```bash
# 显示时间统计
curl -w "@curl-format.txt" -o /dev/null -s http://www.baidu.com

# 格式文件内容：
time_namelookup:  %{time_namelookup}\n
time_connect:  %{time_connect}\n
time_starttransfer:  %{time_starttransfer}\n
time_total:  %{time_total}\n
```

**⚠️ 注意事项：**
- 🔥**证书安全**：`-k`选项忽略证书验证，**生产环境禁用**
- **协议支持**：curl支持HTTP/HTTPS/FTP/SFTP/SCP等20+协议
- **代理设置**：`-x proxy.example.com:8080`
- **超时设置**：`--connect-timeout 5 --max-time 10`

---

### 3. **`ss`**- 现代socket统计（替代netstat）⭐

**语法：**
```bash
ss [选项] [过滤]
```

#### **案例1：查看端口监听**
```bash
# 查看所有监听端口
ss -tuln

# 查看TCP监听
ss -tnl

# 查看UDP监听
ss -unl

# 查看特定端口
ss -tuln | grep 8080
```

**输出解析：**
```
LISTEN     0      128          *:22                       *:*                  
LISTEN     0      100    127.0.0.1:25                       *:*                  
LISTEN     0      128         :::8080                    :::*                  
```
- **`*:22`**：监听所有IPv4地址的22端口
- **`:::8080`**：监听所有IPv6地址的8080端口
- **128**：backlog队列长度

---

#### **案例2：查看进程连接**
```bash
# 查看所有ESTABLISHED连接
ss -tn state established

# 查看与特定IP的连接
ss -tn dst 192.168.1.100

# 查看HTTP连接状态统计
ss -tn state established '( dport = :80 or sport = :80 )' | wc -l

# 显示进程信息（需root）
ss -tnp
```

---

#### **案例3：对比netstat**
```bash
# 传统netstat（可能需要安装）
netstat -tuln

# 现代ss（更快更高效）
ss -tuln

# 性能对比：ss比netstat快10-100倍，因直接从内核读取
```

**⚠️ 注意事项：**
- 🔥**使用`-p`需要root权限**，否则无法显示进程信息
- `-a`显示所有socket，`-l`仅显示listening
- **过滤语法强大**：支持布尔表达式、端口号、状态等

---

### 4. **`netstat`**- 传统网络状态（已废弃）

```bash
# 查看路由表
netstat -rn

# 查看接口统计
netstat -i

# 查看多播组
netstat -g

# 查看连接状态统计
netstat -n | awk '/^tcp/ {++S[$NF]} END {for(a in S) print a, S[a]}'
```

**⚠️ 注意事项：**
- **已废弃**：CentOS 7默认无此命令，需`yum install net-tools`
- **性能差**：大规模连接时卡顿
- **推荐替代**：`ss`命令

---

### 5. **`traceroute`**/ **`mtr`** - 路径追踪

```bash
# 传统traceroute
traceroute www.baidu.com

# 现代mtr（实时路径质量）
mtr -r -c 10 www.baidu.com      # 报告模式，10次

# 指定端口
traceroute -T -p 80 www.baidu.com   # TCP SYN
traceroute -U -p 53 8.8.8.8         # UDP
```

---

## 五、🛠️ 综合诊断案例

### **案例：排查Web服务无法访问**

```bash
# 1. 检查本地服务监听
ss -tnl | grep 8080
# 预期：LISTEN 0 128 *:8080

# 2. 检查防火墙
firewall-cmd --query-port=8080/tcp
# 预期：yes

# 3. 本地curl测试
curl -v http://localhost:8080
# 预期：200 OK

# 4. 检查IP配置
ip addr show eth0
# 确认IP正确

# 5. 从客户端ping
ping -c 3 服务器IP
# 测试网络连通性

# 6. 从客户端telnet端口
telnet 服务器IP 8080
# 测试端口可达性

# 7. 检查路由
ip route get 客户端IP
# 确认回程路由正确
```

---

## 六、⚠️ 关键注意事项汇总

### 1. **🔥 权限问题**
- `ss -p`, `ip neigh`等需root权限
- 普通用户只能查看自己的连接

### 2. **⚡ 性能影响**
- `netstat`在大并发下会卡死，**务必使用`ss`**
- `curl`下载大文件时注意磁盘空间

### 3. **🔒 安全考虑**
- 不要在脚本中明文写密码：`curl -u user:pass` ❌
- 使用`.netrc`文件或环境变量存储凭证
- 生产环境禁用`-k`忽略证书

### 4. **🎯 IPv6支持**
```bash
# 查看IPv6地址
ip -6 addr show

# ping IPv6
ping6 ::1

# curl IPv6
curl -g "http://[2001:db8::1]:8080"
```

### 5. **💾 配置文件**
- **IP配置**：`/etc/sysconfig/network-scripts/ifcfg-eth0`
- **DNS配置**：`/etc/resolv.conf`
- **永久路由**：`/etc/sysconfig/network-scripts/route-eth0`

### 6. **🚨 排查思路**
遇到问题按顺序检查：
1. **IP配置**：`ip addr`
2. **路由表**：`ip route`
3. **服务监听**：`ss -tnl`
4. **防火墙**：`firewall-cmd`
5. **外部连通性**：`ping`
6. **应用层**：`curl`

---

## 七、📋 快速命令备忘

```bash
# 查看IP           : ip addr / ip a
# 查看路由         : ip route / ip r
# 查看监听端口     : ss -tuln
# 查看所有连接     : ss -tn
# 测试连通性       : ping -c 4 IP
# 测试端口         : telnet IP PORT
# HTTP调试         : curl -v URL
# 下载文件         : curl -O URL
# POST请求         : curl -d "data" URL
# DNS解析         : nslookup / dig / host
# 路径追踪         : mtr IP
```

---

**🎓 总结** ：CentOS 7网络管理已全面现代化！抛弃`ifconfig`和`netstat`，拥抱`ip`和`ss`是正道！网络诊断遵循**"从底层到上层"**原则，先用`ip/ss`检查本机，再用`ping/curl`验证外部，最后检查防火墙。记住：**权限最小化、配置持久化、测试常态化**！



---

---



# 💾 CentOS 7磁盘资源管理深度指南：从分区到性能调优

磁盘是系统的数据仓库，管理不当要么空间爆炸，要么性能瓶颈！CentOS 7提供了强大的磁盘管理工具链，从传统的`fdisk`到现代的`lsblk`、`LVM`，掌握这些才能驾驭海量数据！

---

## 一、🔍 磁盘信息查看命令

### 1. **`lsblk`**- 块设备树状展示 ⭐

**语法：**
```bash
lsblk [选项] [设备]
```

**核心选项：**
- `-f`：显示文件系统类型、UUID、挂载点
- `-p`：显示完整设备路径
- `-T`：显示设备类型
- `-o`：自定义输出列

**案例1：查看所有块设备**
```bash
lsblk
# 输出：
NAME            MAJ:MIN RM  SIZE RO TYPE MOUNTPOINT
sda               8:0    0   50G  0 disk 
├─sda1            8:1    0    1G  0 part /boot
└─sda2            8:2    0   49G  0 part 
  ├─centos-root 253:0    0   30G  0 lvm  /
  └─centos-swap 253:1    0    4G  0 lvm  [SWAP]
sdb               8:16   0  100G  0 disk 
sr0              11:0    1 1024M  0 rom
```

**输出解析：**
- **NAME**：设备名（`sda`=SCSI/SATA磁盘，`sr0`=光驱）
- **MAJ:MIN**：主设备号:次设备号
- **RM**：可移动设备（0=不可移动，1=可移动如U盘）
- **SIZE**：容量
- **RO**：只读（0=可读写）
- **TYPE**：类型（disk=磁盘，part=分区，lvm=逻辑卷）
- **MOUNTPOINT**：挂载点

---

**案例2：查看文件系统和UUID**
```bash
lsblk -f
# 输出：
NAME            FSTYPE      LABEL UUID                                   MOUNTPOINT
sda                                                                    
├─sda1          xfs               3b5a3e3c-...                           /boot
└─sda2          LVM2_member       8lKj3e-...                             
  ├─centos-root xfs               7c6a1b2a-...                           /
  └─centos-swap swap              9d5c4f3b-...                           [SWAP]
sdb             ext4              a1b2c3d4-e5f6-...                      /data
```

---

**案例3：自定义输出（监控脚本必备）**
```bash
lsblk -o NAME,SIZE,FSTYPE,MOUNTPOINT,UUID
# 只显示关键列，脚本解析更方便
```

---

**⚠️ 注意事项：**
- 🔥**实时性强**：`lsblk`直接从内核读取，无需root权限
- **未挂载也显示**：即使分区未挂载，lsblk也能看到
- **LVM支持**：完美展示LVM层次关系
- **对比fdisk**：`lsblk`查看设备树，`fdisk`用于分区操作

---

### 2. **`fdisk`**- 传统分区工具 ⭐

**语法：**
```bash
fdisk [选项] 设备
```

**核心交互命令：**
- `m`：帮助菜单
- `p`：打印分区表
- `n`：新建分区
- `d`：删除分区
- `t`：修改分区类型
- `w`：写入并退出
- `q`：不保存退出

---

**案例1：查看分区表**
```bash
fdisk -l /dev/sda
# 或查看所有磁盘
fdisk -l

# 输出：
Disk /dev/sda: 53.7 GB, 53687091200 bytes, 104857600 sectors
Units = sectors of 1 * 512 = 512 bytes
Sector size (logical/physical): 512 bytes / 512 bytes
I/O size (minimum/optimal): 512 bytes / 512 bytes
Disk label type: dos
Disk identifier: 0x000b4f7c

   Device Boot      Start         End      Blocks   Id  System
/dev/sda1   *        2048     2099199     1048576   83  Linux
/dev/sda2         2099200   104857599    51379200   8e  Linux LVM
```

**输出解析：**
- **Disk**：磁盘容量、扇区数
- **Units**：扇区大小
- **Disk label type**：分区表类型（dos=MBR，gpt=GPT）
- **Device**：分区设备名
- **Boot**：启动分区（`*`标记）
- **Start/End**：起始/结束扇区
- **Blocks**：块数量
- **Id**：分区类型ID（83=Linux，8e=LVM，82=Swap）
- **System**：文件系统类型

---

**案例2：新建分区（实战）**
```bash
# 给新磁盘sdb分区
fdisk /dev/sdb

# 交互过程：
Welcome to fdisk (util-linux 2.23.2).

Changes will remain in memory only, until you decide to write them.
Be careful before using the write command.

Device does not contain a recognized partition table

Command (m for help): n              # 新建分区
Partition type:
   p   primary (0 primary, 0 extended, 4 free)
   e   extended
Select (default p): p                # 主分区
Partition number (1-4, default 1): 1  # 分区号
First sector (2048-209715199, default 2048):  # 直接回车（默认）
Using default value 2048
Last sector, +sectors or +size{K,M,G} (2048-209715199, default 209715199): +50G  # 50GB

Command (m for help): p              # 查看分区表
Disk /dev/sdb: 107.4 GB, 107374182400 bytes, 209715200 sectors
...
   Device Boot      Start         End      Blocks   Id  System
/dev/sdb1            2048   104859647    52428800   83  Linux

Command (m for help): w              # 写入并退出
The partition table has been altered!

Calling ioctl() to re-read partition table.
Syncing disks.
```

---

**⚠️ 注意事项：**
- 🔥**谨慎w操作**：`w`会立即写入分区表，**会破坏数据**！
- **MBR限制**：MBR分区表最多4个主分区，需扩展分区
- **GPT优势**：支持2TB以上磁盘，无4主分区限制
- **分区后**：需`partprobe`或重启让内核重新读取分区表
- **已有分区**：不要对挂载中的分区进行fdisk操作！

---

### 3. **`parted`**- 现代分区工具（支持GPT）

**语法：**
```bash
parted [选项] 设备 [命令]
```

**核心命令：**
- `print`：显示分区表
- `mklabel`：创建分区表（msdos/gpt）
- `mkpart`：创建分区
- `rm`：删除分区
- `resizepart`：调整分区大小
- `quit`：退出

---

**案例1：创建GPT分区表**
```bash
# 选择磁盘
parted /dev/sdc

# 交互过程：
(parted) print
Error: /dev/sdc: unrecognised disk label

(parted) mklabel gpt                      # 创建GPT分区表

(parted) mkpart primary 0% 100GB         # 从0到100GB
(parted) mkpart primary 100GB 200GB      # 从100GB到200GB

(parted) print
Model: VMware Virtual disk (scsi)
Disk /dev/sdc: 214GB
Sector size (logical/physical): 512B/512B
Partition Table: gpt
Disk Flags: 

Number  Start   End     Size    File system  Name     Flags
 1      1049kB  100GB   100GB                primary
 2      100GB   200GB   100GB                primary

(parted) quit
```

---

**案例2：非交互式脚本分区**（自动化必备）
```bash
# 脚本中自动分区
parted -s /dev/sdc mklabel gpt
parted -s /dev/sdc mkpart primary 0% 50GB
parted -s /dev/sdc mkpart primary 50GB 100%

# 设置分区名称和文件系统类型
parted -s /dev/sdc name 1 "data1"
parted -s /dev/sdc name 2 "data2"
```

---

**⚠️ 注意事项：**
- 🔥**单位问题**：parted默认使用MB/GB，不是扇区，更易用
- **对齐问题**：加`align-check optimal 1`检查分区对齐，提升SSD性能
- **实时生效**：parted操作立即生效，无需partprobe
- **resize支持**：`resizepart`可在线调整分区大小（需文件系统支持）
- **兼容性**：GPT分区在旧系统可能无法识别

---

### 4. **`blkid`**- 查看块设备UUID和文件系统

**语法：**
```bash
blkid [选项] [设备]
```

**案例1：查看所有设备UUID**
```bash
blkid
# 输出：
/dev/sda1: UUID="3b5a3e3c-..." TYPE="xfs" PARTUUID="000b4f7c-01"
/dev/mapper/centos-root: UUID="7c6a1b2a-..." TYPE="xfs"
/dev/sdb1: UUID="a1b2c3d4-..." TYPE="ext4" PARTUUID="a1b2c3d4-01"
/dev/sdc1: LABEL="data" UUID="e5f6g7h8-..." TYPE="ext4" PTTYPE="gpt"
```

---

**案例2：查看特定设备**
```bash
blkid /dev/sdb1
# 输出：/dev/sdb1: UUID="a1b2c3d4-..." TYPE="ext4"
```

---

**案例3：只输出UUID（脚本友好）**
```bash
blkid -s UUID -o value /dev/sdb1
# 输出：a1b2c3d4-e5f6-...
```

---

**⚠️ 注意事项：**
- 🔥**/etc/fstab必备**：使用UUID挂载比设备名更可靠（设备名可能变化）
- **分区后**：新建分区后需`partprobe`再`blkid`才能看到
- **LVM**：逻辑卷也有UUID，`blkid`同样适用
- **性能**：`blkid`从超级块读取，比`lsblk -f`更准确

---

### 5. **`df`**- 查看文件系统磁盘空间 ⭐

**语法：**
```bash
df [选项] [文件/挂载点]
```

**核心选项：**
- `-h`：人类可读（自动转换K/M/G）
- `-H`：SI单位（1000进制，而非1024）
- `-i`：显示inode使用情况
- `-T`：显示文件系统类型
- `-t 类型`：只显示指定类型（如`df -t xfs`）

---

**案例1：查看所有挂载点空间**
```bash
df -h
# 输出：
Filesystem               Size  Used Avail Use% Mounted on
/dev/mapper/centos-root   30G   15G   16G  48% /
devtmpfs                 3.9G     0  3.9G   0% /dev
tmpfs                    3.9G     0  3.9G   0% /dev/shm
/dev/sda1               1014M  142M  873M  14% /boot
/dev/sdb1                 50G   20G   31G  40% /data
```

---

**案例2：查看inode使用（排查"空间充足但无法创建文件"）**
```bash
df -i
# 输出：
Filesystem                Inodes  IUsed   IFree IUse% Mounted on
/dev/mapper/centos-root 15728640 125000 15603640    1% /
/dev/sdb1                3276800 3276800       0  100% /data
# 小文件过多导致inode耗尽，即使空间充足也无法创建新文件！
```

---

**案例3：查看特定目录所属文件系统**
```bash
df -h /var/log
# Filesystem               Size  Used Avail Use% Mounted on
# /dev/mapper/centos-root   30G   15G   16G  48% /
```

---

**⚠️ 注意事项：**
- 🔥**可用空间≠总空间-已用**：文件系统会保留5%给root（默认）
- **tmpfs**：内存文件系统，`/dev/shm`可用于临时高速存储
- **NFS挂载**：远程文件系统可能因网络问题显示延迟
- **性能**：`df`读取`/etc/mtab`，频繁调用开销小

---

### 6. **`du`**- 查看目录/文件占用空间 ⭐

**语法：**
```bash
du [选项] [文件/目录]
```

**核心选项：**
- `-h`：人类可读
- `-s`：汇总（只显示总计，不显示子目录）
- `-a`：显示所有文件和目录
- `-c`：显示总计
- `--max-depth=N`：限制目录深度（最常用！）
- `--time`：显示最后修改时间
- `-x`：不跨越不同文件系统

---

**案例1：查看当前目录各子目录大小**
```bash
du -h --max-depth=1 /opt
# 输出：
24K     /opt/rh
1.2G    /opt/app
15M     /opt/scripts
2.5G    /opt/data
3.7G    /opt
```

---

**案例2：查看目录总大小（不展开）**
```bash
du -sh /var/log
# 输出：1.5G    /var/log

# 查看多个目录并总计
du -shc /var/log /var/spool /tmp
# 1.5G    /var/log
# 50M     /var/spool
# 100M    /tmp
# 1.6G    total
```

---

**案例3：找出占用空间最大的10个目录**
```bash
du -h /home | sort -hr | head -10
# 或使用ncdu（可视化）
yum install -y ncdu
ncdu /home
```

---

**案例4：排查日志文件大小**
```bash
# 查找/var/log下大于100M的文件
find /var/log -type f -size +100M -exec du -h {} \;

# 查看最近7天修改的大文件
find /var/log -mtime -7 -type f -exec ls -lh {} \;
```

---

**⚠️ 注意事项：**
- 🔥**性能问题**：`du`会遍历所有文件，大目录执行慢（可加`--max-depth`限制）
- **与df的区别**：`df`看文件系统，`du`看目录/tree
- **权限**：无权限访问的目录显示`du: cannot access`
- **硬链接**：`du`会重复计算硬链接（多次引用同一文件）
- **缓存**：`du`结果可能因缓存而不准确，用`du --apparent-size`查看实际大小

---

### 7. **`partprobe`**- 重新读取分区表

**语法：**
```bash
partprobe [设备]
```

**案例：**
```bash
# 分区后使内核重新读取
partprobe /dev/sdb

# 查看是否生效
lsblk
```

---

**⚠️ 注意事项：**
- 🔥**挂载中的分区**：`partprobe`对正在使用的分区可能无效，需umount或重启
- **LVM**：修改LVM物理分区后，需`pvresize`而非partprobe
- **无输出**：成功时静默，失败报错
- **udev触发**：`partprobe`会触发udev规则，可能自动挂载

---

## 二、⚙️ 文件系统管理

### 1. **`mkfs`**- 创建文件系统（格式化）

**语法：**
```bash
mkfs.ext4 [选项] 设备
mkfs.xfs [选项] 设备
```

**案例1：格式化ext4**
```bash
# 确认分区无误（⚠️会清空所有数据！）
lsblk /dev/sdb1

# 格式化为ext4
mkfs.ext4 /dev/sdb1

# 输出：
mke2fs 1.42.9 (28-Dec-2013)
Filesystem label=
OS type: Linux
Block size=4096 (log=2)
Fragment size=4096 (log=2)
Stride=0 blocks, Stripe width=0 blocks
3276800 inodes, 13107200 blocks
655360 blocks (5.00%) reserved for the super user
First data block=0
Maximum filesystem blocks=4294967296
400 block groups
32768 blocks per group, 32768 fragments per group
8192 inodes per group
Superblock backups stored on blocks: 
    32768, 98304, 163840, 229376, 294912, 819200, 884736, 1605632, 2654208, 
    4096000, 7962624, 11239424

Allocating group tables: done
Writing inode tables: done
Creating journal (32768 blocks): done
Writing superblocks and filesystem accounting information: done
```

---

**案例2：格式化xfs（CentOS 7默认）**
```bash
# 格式化为xfs（性能更好）
mkfs.xfs /dev/sdb1
# 输出：
meta-data=/dev/sdb1              isize=512    agcount=4, agsize=3276800 blks
         =                       sectsz=512   attr=2, projid32bit=1
         =                       crc=1        finobt=0, sparse=0
data     =                       bsize=4096   blocks=13107200, imaxpct=25
         =                       sunit=0      swidth=0 blks
naming   =version 2              bsize=4096   ascii-ci=0 ftype=1
log      =internal log           bsize=4096   blocks=1600, version=2
         =                       sectsz=512   sunit=0 blks, lazy-count=1
realtime =none                   extsz=4096   blocks=0, rtextents=0
```

---

**案例3：带标签和块大小格式化**
```bash
# ext4指定卷标和块大小
mkfs.ext4 -L "DataDisk" -b 4096 /dev/sdb1

# xfs指定强制格式化（覆盖）
mkfs.xfs -f /dev/sdb1
```

---

**⚠️ 注意事项：**
- 🔥**数据毁灭**：格式化会**不可逆**清空所有数据，务必确认设备名！
- **文件系统选择**：
  - **ext4**：通用，稳定，支持收缩
  - **xfs**：高性能，适合大文件，**不支持收缩**（只能扩展）
- **块大小 `-b`**：小文件多用4096，大文件可8192
- **SSD优化**：ext4加`-O extent`，xfs自动优化

---

### 2. **`fsck`**- 文件系统检查与修复

**语法：**
```bash
fsck [选项] 设备
```

**核心选项：**
- `-a`：自动修复（无交互）
- `-y`：对所有问题回答yes
- `-n`：只检查不修复
- `-t 类型`：指定文件系统类型
- `-f`：强制检查（即使文件系统标记为clean）

---

**案例1：检查分区（必须umount）**
```bash
# 1. 先umount
umount /dev/sdb1

# 2. 检查
fsck.ext4 /dev/sdb1
# 或
fsck -t ext4 /dev/sdb1

# 输出：
e2fsck 1.42.9 (28-Dec-2013)
/dev/sdb1: clean, 11/3276800 files, 126000/13107200 blocks
```

---

**案例2：强制检查并自动修复**
```bash
# ext4检查
fsck.ext4 -fy /dev/sdb1
# -f: 强制检查
# -y: 自动修复
```

---

**案例3：修复损坏的超级块**
```bash
# 查找备份超级块
dumpe2fs -h /dev/sdb1 | grep -i superblock

# 使用备份超级块修复
fsck.ext4 -b 32768 -y /dev/sdb1
# 32768是备份超级块位置
```

---

**⚠️ 注意事项：**
- 🔥**必须umount**：在挂载的文件系统上运行`fsck`会**损坏数据**！
- **根目录特殊**：根目录无法umount，需在单用户模式或救援模式运行
- **自动修复风险**：`-a`/`-y`可能修复过度，重要数据先备份
- **xfs修复**：xfs用`xfs_repair`，不是fsck！
```bash
xfs_repair /dev/sdb1
```

---

### 3. **`mount`**/**`umount`**- 挂载/卸载文件系统

**`mount`语法：**
```bash
mount [选项] 设备 挂载点
```

**核心选项：**
- `-t 类型`：指定文件系统类型（xfs/ext4/nfs）
- `-o 选项`：挂载选项（`rw`/`ro`/`noexec`/`nosuid`）
- `-a`：挂载/etc/fstab中所有未挂载项
- `-r`：只读挂载

**常用挂载选项：**
- `defaults`：rw, suid, dev, exec, auto, nouser, async
- `ro`：只读
- `rw`：读写
- `noexec`：禁止执行二进制文件（安全）
- `nosuid`：忽略suid位（安全）
- `nodev`：不解释字符/块设备
- `sync`：同步写入（慢但安全）
- `async`：异步写入（默认，快）
- `noatime`：不更新访问时间（提升性能）

---

**案例1：临时挂载**
```bash
# 创建挂载点
mkdir /mnt/data

# 挂载ext4分区
mount -t ext4 /dev/sdb1 /mnt/data

# 挂载xfs分区
mount -t xfs /dev/sdc1 /mnt/data1

# 查看挂载
mount | grep /dev/sdb1
# 输出：/dev/sdb1 on /mnt/data type ext4 (rw,relatime,data=ordered)
```

---

**案例2：挂载选项实战**
```bash
# 只读挂载（防止误修改）
mount -o ro /dev/sdb1 /mnt/backup

# 安全挂载（禁止执行，忽略suid）
mount -o noexec,nosuid /dev/sdb1 /mnt/data

# NFS挂载
mount -t nfs 192.168.1.100:/data /mnt/nfs

# CIFS挂载Windows共享
mount -t cifs -o username=admin,password=123456 //192.168.1.200/share /mnt/win
```

---

**案例3：查看所有挂载**
```bash
# 方法1：mount命令
mount

# 方法2：/etc/mtab
cat /etc/mtab

# 方法3：/proc/mounts
cat /proc/mounts

# 方法4：findmnt（树状展示，推荐）
findmnt
# 输出：
TARGET                           SOURCE     FSTYPE OPTIONS
/                                /dev/mapper/centos-root xfs    rw,relatime,attr2,inode64,noquota
├─/boot                          /dev/sda1  xfs    rw,relatime,attr2,inode64,noquota
└─/data                          /dev/sdb1  ext4   rw,relatime,data=ordered
```

---

**案例4：卸载文件系统**
```bash
# 卸载
umount /mnt/data

# 或按设备卸载
umount /dev/sdb1

# 强制卸载（进程占用时）
umount -f /mnt/data

# 懒惰卸载（立即断开，等进程结束再真正卸载）
umount -l /mnt/data
```

---

**案例5：永久挂载（/etc/fstab）**
```bash
# 编辑fstab
nano /etc/fstab

# 格式：<文件系统> <挂载点> <类型> <选项> <dump> <fsck顺序>
# 示例：
UUID=a1b2c3d4-e5f6-...   /data   ext4    defaults,noatime  0  2
# 或设备名（不推荐）：
/dev/sdb1                /data   ext4    defaults          0  2

# 测试挂载（不重启）
mount -a

# 查看是否成功
df -h /data
```

---

**⚠️ 注意事项：**
- 🔥 **`/etc/fstab`错误导致无法启动**：编辑前备份，错误配置需救援模式修复
- **UUID vs 设备名**：强烈推荐UUID，避免设备名变化导致挂载失败
- **fsck顺序**：`0`=不检查，`1`=根目录优先检查，`2`=其他分区检查
- **dump备份**：`0`=不备份，旧时代遗留，几乎不用
- **umount失败**：`umount: target is busy`说明有进程占用，用`lsof +D /mnt/data`查找
- **网络文件系统**：NFS/CIFS挂载需网络就绪，加`_netdev`延迟挂载
```bash
//192.168.1.200/share /mnt/win cifs defaults,_netdev 0 0
```

---

## 三、💽 LVM逻辑卷管理（强大灵活）

### 1. **核心概念**
- **PV（Physical Volume）**：物理卷（磁盘/分区）
- **VG（Volume Group）**：卷组（PV的集合）
- **LV（Logical Volume）**：逻辑卷（从VG划分，可动态伸缩）

**架构：物理磁盘 → PV → VG → LV → 文件系统**

---

### 2. **PV管理命令**

**`pvcreate` - 创建物理卷**
```bash
# 将分区创建为PV
pvcreate /dev/sdb1

# 输出：
  Physical volume "/dev/sdb1" successfully created.

# 查看PV
pvdisplay
# 或
pvs
```

---

**`pvremove` - 删除物理卷**
```bash
# 移除PV（需先移出VG）
pvremove /dev/sdb1
```

---

**案例：扩展现有VG**
```bash
# 1. 创建新PV
pvcreate /dev/sdc1

# 2. 扩展到VG
vgextend centos /dev/sdc1

# 3. 查看结果
vgdisplay centos
```

---

### 3. **VG管理命令**

**`vgcreate` - 创建卷组**
```bash
# 创建VG，包含两个PV
vgcreate myvg /dev/sdb1 /dev/sdc1

# 查看
vgdisplay myvg
# 输出：
  --- Volume group ---
  VG Name               myvg
  System ID             
  Format                lvm2
  Metadata Areas        2
  Metadata Sequence No  1
  VG Access             read/write
  VG Status             resizable
  MAX LV                0
  Cur LV                0
  Open LV               0
  Max PV                0
  Cur PV                2
  Act PV                2
  VG Size               149.99 GiB
  PE Size               4.00 MiB
  Total PE              38397
  Alloc PE / Size       0 / 0   
  Free  PE / Size       38397 / 149.99 GiB
  VG UUID               4kKj3e-...
```

---

**`vgextend` / `vgreduce` - 扩展/收缩卷组**
```bash
# 扩展VG
vgextend myvg /dev/sdd1

# 收缩VG（先pvmove数据）
pvmove /dev/sdb1  # 将sdb1数据移到其他PV
vgreduce myvg /dev/sdb1
```

---

**`vgremove` - 删除卷组**
```bash
# 删除VG（需先删除所有LV）
vgremove myvg
```

---

### 4. **LV管理命令**

**`lvcreate` - 创建逻辑卷**
```bash
# 从myvg创建10GB的逻辑卷mylv
lvcreate -L 10G -n mylv myvg

# 按PE数创建
lvcreate -l 100%FREE -n mylv2 myvg  # 使用所有剩余空间

# 查看
lvdisplay
# 或
lvs
```

---

**`lvextend` - 扩展逻辑卷（在线扩容核心！）**
```bash
# 扩展LV到15GB
lvextend -L 15G /dev/myvg/mylv

# 扩展LV增加5GB
lvextend -L +5G /dev/myvg/mylv

# 使用所有剩余空间
lvextend -l +100%FREE /dev/myvg/mylv

# 重要：扩展后需扩展文件系统！
# ext4：
resize2fs /dev/myvg/mylv

# xfs：
xfs_growfs /dev/myvg/mylv

# 也可一步完成（推荐）
lvextend -r -L +5G /dev/myvg/mylv
# -r: 自动调整文件系统大小
```

---

**`lvreduce` - 收缩逻辑卷（⚠️高危）**
```bash
# 收缩前必须umount
umount /dev/myvg/mylv

# 先收缩文件系统（ext4支持，xfs不支持！）
resize2fs /dev/myvg/mylv 10G

# 再收缩LV
lvreduce -L 10G /dev/myvg/mylv
```

---

**`lvremove` - 删除逻辑卷**
```bash
# 删除LV（需先umount）
umount /dev/myvg/mylv
lvremove /dev/myvg/mylv
```

---

### 5. **LVM完整实战案例**

**场景：/home目录空间不足，需在线扩容**

```bash
# 当前状态
df -h /home
# /dev/mapper/centos-home   10G   9.8G   200M  98% /home

# 1. 查看VG剩余空间
vgdisplay centos
# Free  PE / Size       0 / 0   （无剩余）

# 2. 添加新磁盘（假设已添加/dev/sdb）
fdisk /dev/sdb
# 创建分区/dev/sdb1，类型8e（LVM）

# 3. 创建PV
pvcreate /dev/sdb1

# 4. 扩展到VG
vgextend centos /dev/sdb1

# 5. 扩展LV（home逻辑卷）
lvextend -L +50G /dev/mapper/centos-home

# 6. 扩展文件系统
# ext4:
resize2fs /dev/mapper/centos-home
# xfs:
xfs_growfs /home

# 7. 验证
df -h /home
# /dev/mapper/centos-home   60G   9.8G   50G   17% /home
# ✅ 在线完成，无需重启，服务不中断！
```

---

**LVM优势总结：**
- **动态伸缩**：在线扩展/收缩（xfs不支持收缩）
- **快照**：可创建LV快照用于备份
- **跨磁盘**：VG可跨多个物理磁盘
- **灵活迁移**：PV可在线迁移数据

---

## 四、🚀 磁盘性能监控

### 1. **`iostat`**- I/O统计（sysstat包）

**安装：**
```bash
yum install -y sysstat
```

**案例：**
```bash
# 每秒刷新，共5次
iostat -x 1 5

# 输出解析：
# Device: rrqm/s wrqm/s   r/s   w/s  rkB/s  wkB/s avgrq-sz avgqu-sz await r_await w_await svctm %util
# sda       0.00   0.00  0.00  0.00   0.00   0.00     0.00     0.00    0.00    0.00    0.00  0.00  0.00
# sdb       0.00   0.00  0.00  0.00   0.00   0.00     0.00     0.00    0.00    0.00    0.00  0.00  0.00
```

**关键指标：**
- **`%util`** ：设备利用率（>80%瓶颈）
- **`await`**：I/O平均响应时间（>20ms缓慢）
- **`avgqu-sz`** ：平均队列长度（>2排队严重）
- **`r/s + w/s`** ：IOPS（每秒I/O次数）

---

### 2. **`iotop`**- I/O实时监控（类似top）

**安装：**
```bash
yum install -y iotop
```

**案例：**
```bash
# 查看实时I/O
iotop

# 只显示有I/O的进程
iotop -o

# 非交互模式，输出到文件
iotop -b -n 5 -d 1 > io.log
```

---

### 3. **`dd`**- 磁盘性能测试

**案例：**
```bash
# 测试写入性能（⚠️会覆盖数据！）
dd if=/dev/zero of=/tmp/test bs=1M count=1024 conv=fdatasync
# 输出：1073741824 bytes (1.1 GB) copied, 5.234 s, 205 MB/s

# 测试读取性能
dd if=/tmp/test of=/dev/null bs=1M

# 绕过缓存（直接测磁盘）
dd if=/dev/zero of=/tmp/test bs=1M count=1024 oflag=direct
```

---

**⚠️ 注意事项：**
- 🔥**数据毁灭**：`of=`目标文件会被覆盖，**切勿指定重要分区**！
- **缓存影响**：默认使用系统缓存，测试值偏高，加`conv=fdatasync`或`oflag=direct`
- **SSD测试**：频繁测试会消耗SSD寿命
- **标准测试**：`bs=1M count=1024`是通用标准

---

## 五、🗑️ 磁盘空间清理与维护

### 1. **`find`查找大文件**
```bash
# 查找/目录下大于100MB的文件
find / -type f -size +100M -exec ls -lh {} \;

# 查找7天前的日志并压缩
find /var/log -name "*.log" -mtime +7 -exec gzip {} \;
```

### 2. **`ncdu`** - 交互式磁盘分析
```bash
# 安装
yum install -y ncdu

# 分析根目录
ncdu /
# 按Enter进入子目录，d删除，q退出
```

### 3. **`fstrim`**- SSD Trim（释放未使用块）
```bash
# 手动trim
fstrim -v /

# 启用定期trim
systemctl enable fstrim.timer
```

---

## 六、📋 综合案例与故障排查

### 案例1：新磁盘完整上线流程

```bash
#!/bin/bash
# 新磁盘/dev/sdb上线到/data目录

# 1. 查看磁盘
lsblk /dev/sdb
# 确认大小和状态

# 2. 分区
parted -s /dev/sdb mklabel gpt
parted -s /dev/sdb mkpart primary 0% 100%
partprobe /dev/sdb

# 3. 等待系统识别
sleep 2

# 4. 创建PV（LVM方案，可选）
pvcreate /dev/sdb1

# 5. 创建VG（可选）
vgcreate vg_data /dev/sdb1

# 6. 创建LV（可选，或直接格式化分区）
lvcreate -l 100%FREE -n lv_data vg_data

# 7. 格式化
mkfs.xfs /dev/vg_data/lv_data
# 或不用LVM：
# mkfs.xfs /dev/sdb1

# 8. 创建挂载点
mkdir -p /data

# 9. 获取UUID
UUID=$(blkid -s UUID -o value /dev/vg_data/lv_data)
# 或 /dev/sdb1

# 10. 添加到fstab
echo "UUID=$UUID /data xfs defaults,noatime 0 2" >> /etc/fstab

# 11. 挂载
mount -a

# 12. 验证
df -h /data
# 输出确认挂载成功
```

---

### 案例2：根目录爆满紧急处理

```bash
# 1. 定位占用
df -h /
# /dev/mapper/centos-root   30G   30G   0G  100% /

# 2. 查找大文件
du -h --max-depth=1 / 2>/dev/null | sort -hr | head -10
# 2.5G    /var
# 1.2G    /usr
# 0.8G    /home

# 3. 深入/var
du -h --max-depth=1 /var | sort -hr | head -10
# 1.5G    /var/log

# 4. 查找具体文件
find /var/log -type f -size +100M
# /var/log/messages-20241101  (1.2G)

# 5. 压缩旧日志
gzip /var/log/messages-20241101

# 6. 清理yum缓存
yum clean all

# 7. 查找并删除大文件
find /tmp -type f -size +500M -delete

# 8. 确认释放
df -h /
# 应显示Avail有空间
```

---

### 案例3：LVM快照备份

```bash
# 创建LV快照（大小1GB）
lvcreate -L 1G -s -n home_snap /dev/centos/home

# 挂载快照
mkdir /mnt/snap
mount /dev/centos/home_snap /mnt/snap

# 从快照备份
tar -czf /backup/home_$(date +%Y%m%d).tar.gz /mnt/snap

# 卸载并删除快照
umount /mnt/snap
lvremove /dev/centos/home_snap
```

---

## 七、⚠️ 磁盘管理铁律与陷阱

### 1. **🔥 分区与格式化禁忌**
1. **绝不格式化挂载中的分区**：会导致数据损坏+系统崩溃
2. **确认设备名**：`/dev/sdb`和`/dev/sdc`插拔后可能互换，用UUID
3. **MBR vs GPT**：2TB以上磁盘必须用GPT，MBR只支持2TB
4. **备份分区表**：`sfdisk -d /dev/sda > sda.partition.bak`

---

### 2. **🔥 LVM操作规范**
1. **扩展前备份**：即使在线扩展有风险，先`lvcreate -s`创建快照
2. **xfs不支持收缩**：规划时留有余地，xfs只能扩不能缩
3. **PV移除顺序**：`pvmove`→`vgreduce`→`pvremove`
4. **VG命名冲突**：导入外部磁盘VG时可能重名，用`vgrename`

---

### 3. **🔥 /etc/fstab致命错误**
```bash
# 错误示例1：设备名变化
/dev/sdb1 /data ext4 defaults 0 2
# 插入新磁盘后可能变成/dev/sdc1，启动失败！

# 错误示例2：文件系统类型错误
/dev/sdb1 /data xfs defaults 0 2
# 实际是ext4，挂载失败！

# 正确做法：使用UUID
UUID=a1b2c3d4-e5f6... /data xfs defaults 0 2

# 测试fstab
mount -a
# 无输出=无错误
```

---

### 4. **🔥 性能监控要点**
1. **%util>80%**：磁盘饱和，考虑升级SSD或RAID
2. **await>20ms**：响应慢，检查磁盘健康（`smartctl -a /dev/sda`）
3. **iowait高**：CPU等待I/O，说明磁盘瓶颈
4. **inode耗尽**：`df -i`查看，小文件过多导致

---

### 5. **🔥 SSD特殊注意事项**
1. **分区对齐**：parted自动对齐，确保性能
2. **Trim支持**：定期`fstrim`或启用`discard`挂载选项
3. **swap on SSD**：可以，但会影响寿命
4. **监控寿命**：`smartctl -A /dev/sda | grep Wear_Leveling_Count`

---

## 八、📚 快速命令速查

| 需求           | 命令        | 示例                                            |
| -------------- | ----------- | ----------------------------------------------- |
|**查看磁盘树**| `lsblk`     | `lsblk -f`                                      |
|**查看分区表**| `fdisk -l`  | `fdisk -l /dev/sda`                             |
|**GPT分区**   | `parted`    | `parted /dev/sdb mklabel gpt`                   |
|**查看UUID**  | `blkid`     | `blkid /dev/sdb1`                               |
|**查看空间**  | `df -h`     | `df -h /`                                       |
|**目录大小**  | `du -sh`    | `du -sh /var/log`                               |
|**格式化ext4**| `mkfs.ext4` | `mkfs.ext4 /dev/sdb1`                           |
|**格式化xfs** | `mkfs.xfs`  | `mkfs.xfs /dev/sdb1`                            |
|**检查修复**  | `fsck`      | `fsck.ext4 /dev/sdb1`                           |
|**挂载**      | `mount`     | `mount /dev/sdb1 /data`                         |
|**卸载**      | `umount`    | `umount /data`                                  |
|**创建PV**    | `pvcreate`  | `pvcreate /dev/sdb1`                            |
|**创建VG**    | `vgcreate`  | `vgcreate myvg /dev/sdb1`                       |
|**创建LV**    | `lvcreate`  | `lvcreate -L 10G -n mylv myvg`                  |
|**扩展LV**    | `lvextend`  | `lvextend -r -L +5G /dev/myvg/mylv`             |
|**I/O监控**   | `iostat`    | `iostat -x 1`                                   |
|**性能测试**  | `dd`        | `dd if=/dev/zero of=/tmp/test bs=1M count=1024` |

---

**🎓 总结** ：磁盘管理是系统稳定性的基石！

1. **规划为先**：分区前想好用途，LVM比传统分区灵活
2. **UUID是王道**：避免设备名变化导致的灾难
3. **监控预警**：`df -h`每日检查，`iostat`定期分析
4. **备份分区表**：灾难恢复的救命稻草
5. **SSD特护**：对齐+Trim延长寿命

磁盘有价，数据无价！谨慎操作，备份第一！

---

---

# 📊 CentOS 7系统资源监控与排查深度指南：性能调优全景图

系统监控是运维的"听诊器"，CentOS 7提供了从基础到专业的完整监控工具链。掌握这些命令，能在问题爆发前发现征兆，在故障发生后快速定位！

---

## 一、🔥 系统整体状态监控

### 1. **`uptime`**- 快速查看系统负载

**语法：**
```bash
uptime [选项]
```

**案例：**
```bash
uptime
# 输出：
#  15:30:45 up 5 days,  8:20,  3 users,  load average: 2.15, 1.80, 1.45

# 更简洁的显示
uptime -p
# 输出：up 5 days, 8 hours, 20 minutes
```

**输出解析：**
- `15:30:45`：当前时间
- `up 5 days, 8:20`：运行时长
- `3 users`：登录用户数
- **`load average`** ：**核心指标！**
  - `2.15`：最近1分钟平均负载
  - `1.80`：最近5分钟平均负载
  - `1.45`：最近15分钟平均负载

**负载解读（假设4核CPU）** ：
- **`< 4.0`** ：系统正常运行
- **`4.0 ~ 8.0`** ：系统繁忙，但可接受
- **`> 8.0`** ：严重过载，需要立即排查！

---

**⚠️ 注意事项：**
- 🔥**负载≠CPU使用率**：负载包含**运行中+等待I/O的进程数**
- **多核考虑**：负载应除以CPU核心数。`nproc`或`lscpu`查看核心数
- **上升趋势**：如果1分钟负载远高于15分钟，说明负载正在上升
- **I/O等待**：高负载但CPU空闲，说明是**磁盘或网络瓶颈**

---

### 2. **`dmesg`**- 内核环缓冲区（硬件/驱动故障）

**语法：**
```bash
dmesg [选项]
```

**核心选项：**
- `-H`：人类可读，带时间戳
- `-T`：显示绝对时间
- `-c`：清除缓冲区
- `-l 级别`：过滤级别（emerg,alert,crit,err,warn,info）
- `--follow`：实时追踪

---

**案例1：查看硬件检测信息**
```bash
dmesg | grep -i eth
# 查看网卡识别

dmesg | grep -i memory
# 查看内存识别

dmesg | grep -i usb
# 查看USB设备
```

---

**案例2：查看错误信息**
```bash
# 只显示错误和警告
dmesg -l err,warn

# 显示时间戳（重要！）
dmesg -T | grep -i error

# 输出示例：
[Thu Nov 14 15:30:45 2024] EXT4-fs error (device sda1): ext4_lookup: deleted inode referenced: 12345
# 说明文件系统出现错误！需fsck检查
```

---

**案例3：实时监控硬件故障**
```bash
# 监控磁盘I/O错误
dmesg --follow | grep -i "i/o error"
# 出现该错误说明磁盘即将损坏！
```

---

**⚠️ 注意事项：**
- 🔥**时区问题**：`dmesg -T`显示的时间可能有时区偏差，需校准
- **缓冲区大小**：dmesg缓冲区有限，重启后清空，重要错误需及时保存
- **权限**：普通用户可查看，但某些敏感信息需root
- **与journalctl关系**：CentOS 7中`journalctl -k`功能类似，但更全面

---

### 3. **`dmidecode`** - 硬件信息查询

**语法：**
```bash
dmidecode [选项]
```

**核心选项：**
- `-t 类型`：指定类型（bios, system, processor, memory）
- `-s 关键字`：直接输出关键字值

---

**案例1：查看内存信息**
```bash
# 查看内存条数量和容量
dmidecode -t memory | grep -i size
# 输出：
# 	Size: 8192 MB
# 	Size: 8192 MB
# 说明有两条8GB内存

# 查看内存槽位
dmidecode -t memory | grep -i "locator"
# 输出：
# 	Locator: DIMM_A1
# 	Locator: DIMM_A2
```

---

**案例2：查看CPU信息**
```bash
# 查看CPU型号
dmidecode -t processor | grep -i "version"
# 输出：Version: Intel(R) Xeon(R) CPU E5-2650 v4 @ 2.20GHz

# 查看CPU核心数
dmidecode -t processor | grep -i "core"
# 输出：Core Count: 12
```

---

**案例3：查看服务器序列号**
```bash
# 查看制造商和序列号（资产管理）
dmidecode -t system | grep -E "Manufacturer|Serial Number"
# 输出：
# 	Manufacturer: Dell Inc.
# 	Serial Number: 8XYZ123
```

---

**⚠️ 注意事项：**
- 🔥**需root权限**：普通用户无法读取DMI信息
- **虚拟机限制**：虚拟机信息可能不完整或显示宿主机信息
- **准确性**：信息来自BIOS，如果BIOS有bug可能不准确
- **与lshw区别**：`lshw`信息更详细，但需要安装

---

## 二、⚡ CPU资源监控

### 1. **`top`**- 动态CPU监控（前面已讲，补充CPU视角）

**案例：CPU视角分析**
```bash
top - 16:45:30 up 5 days, 9:35,  3 users,  load average: 3.50, 2.80, 2.10
Tasks: 215 total,   3 running, 212 sleeping,   0 stopped,   0 zombie
%Cpu(s): 25.0 us, 15.0 sy,  0.0 ni, 58.0 id,  2.0 wa,  0.0 hi,  0.0 si,  0.0 st

# CPU解读：
# us(25%) + sy(15%) = 应用+内核占用40%（正常）
# id(58%) = 空闲58%
# wa(2%) = I/O等待2%（轻微）
```

**交互命令：**
- `1`：**显示每颗CPU核心**（排查单核瓶颈）
- `P`：按CPU排序
- `H`：显示线程
- `c`：显示完整命令路径

---

**⚠️ 高CPU排查流程：**
```bash
# 1. top找到高CPU进程
# 假设PID 5678占用150% CPU（多核）

# 2. 查看进程线程
ps -Lp 5678 -o pid,tid,pcpu,comm
# 找到具体哪个线程(TID)占用高

# 3. 查看进程打开的文件和调用
lsof -p 5678
strace -p 5678 -c          # 统计系统调用

# 4. 找到代码位置（Java示例）
jstack 5678 | grep <TID的十六进制>

# 5. 生成火焰图（高级）
perf record -F 99 -p 5678 -g -- sleep 60
perf script | flamegraph.pl > cpu.svg
```

---

### 2. **`mpstat`**- 多核CPU统计

**安装：**
```bash
yum install -y sysstat
```

**语法：**
```bash
mpstat [选项] [间隔] [次数]
```

**案例：**
```bash
# 查看每颗CPU统计
mpstat -P ALL 1 3
# 每秒刷新，共3次

# 输出：
Linux 3.10.0-1160.el7.x86_64 (centos7) 	11/15/2024 	_x86_64_	(4 CPU)

04:50:12 PM  CPU    %usr   %nice    %sys %iowait    %irq   %soft  %steal  %guest  %gnice   %idle
04:50:13 PM  all   25.12    0.00   15.06    2.01    0.00    0.00    0.00    0.00    0.00   57.81
04:50:13 PM    0   30.00    0.00   20.00    5.00    0.00    0.00    0.00    0.00    0.00   45.00
04:50:13 PM    1   20.00    0.00   10.00    1.00    0.00    0.00    0.00    0.00    0.00   69.00
04:50:13 PM    2   35.00    0.00   18.00    1.00    0.00    0.00    0.00    0.00    0.00   46.00
04:50:13 PM    3   15.00    0.00   12.00    1.00    0.00    0.00    0.00    0.00    0.00   72.00
```

---

**⚠️ 单核瓶颈识别：**
- 🔥**某CPU idle持续<10%**：该核过载，进程绑定不均
- **软中断不均衡**：网卡等多队列未开启，导致单核处理所有中断
- **解决方案**：启用RPS/RFS或绑定进程到特定CPU

---

### 3. **`pidstat`** - 进程级CPU统计

**安装：**
```bash
yum install -y sysstat
```

**语法：**
```bash
pidstat [选项] [间隔] [次数]
```

**核心选项：**
- `-u`：CPU统计
- `-r`：内存统计
- `-d`：I/O统计
- `-t`：线程级统计
- `-p PID`：指定进程

---

**案例：**
```bash
# 监控所有进程CPU（每秒刷新）
pidstat -u 1

# 输出：
Linux 3.10.0-1160.el7.x86_64 (centos7) 	11/15/2024 	_x86_64_	(4 CPU)

05:00:12 PM   UID       PID    %usr %system  %guest    %CPU   CPU  Command
05:00:13 PM     0       1234    5.00    2.00    0.00    7.00     2  nginx
05:00:13 PM     0       5678   85.00   15.00    0.00  100.00     1  java

# 高亮：java进程占满1核CPU（100%）
```

---

**⚠️ 注意事项：**
- 🔥**线程级分析**：`pidstat -t -p 5678 1`可定位具体哪个线程
- **综合监控**：`pidstat -urd 1`同时看CPU、内存、I/O
- **采样间隔**：生产环境建议≥5秒，避免监控本身影响性能

---

### 4. **`perf`** - 性能分析神器（Linux Profiling）

**安装：**
```bash
yum install -y perf
```

**案例1：CPU周期采样**
```bash
# 采样10秒
perf record -F 99 -a -g -- sleep 10

# 生成报告
perf report
```

**案例2：针对进程分析**
```bash
# 分析Java进程5678的CPU热点
perf record -F 99 -p 5678 -g -- sleep 30

# 查看热点函数
perf report --no-children
# 可看到是哪些函数占用CPU
```

---

**⚠️ 注意事项：**
- 🔥**需要内核调试符号**：否则只看到16进制地址
- **性能开销**：采样频率过高会影响生产环境，建议`-F 99`（99Hz）
- **生成火焰图**：需要安装`flamegraph`工具
- **权限**：普通用户只能分析自己的进程，root可分析所有

---

## 三、💾 内存资源监控

### 1. **`free`**- 内存使用情况

**语法：**
```bash
free [选项]
```

**核心选项：**
- `-h`：人类可读
- `-m`：MB单位
- `-g`：GB单位
- `-t`：显示总计

---

**案例：**
```bash
free -h
# 输出：
#               total        used        free      shared  buff/cache   available
# Mem:           7.6G        2.1G        1.2G        136M        4.3G        5.2G
# Swap:          2.0G          0B        2.0G

# 重要指标解读：
# - used：已使用（包含缓存，不反映真实占用）
# - free：完全空闲
# - buff/cache：缓存（可回收，不属于真实占用）
# - available：真正可用内存（近似free+buff/cache）
# - Swap used：swap使用量（>0说明内存不足）
```

---

**⚠️ 内存不足判断标准：**
- 🔥**available < 500MB**：内存紧张
- **Swap used持续增长**：内存泄漏或不足
- **内存回收慢**：`echo 3 > /proc/sys/vm/drop_caches`手动清理缓存（临时）

---

### 2. **`vmstat`**- 虚拟内存统计（含进程/CPU/IO）

**案例（间隔1秒，共5次）：**
```bash
vmstat 1 5
# 输出：
procs -----------memory---------- ---swap-- -----io---- -system-- ------cpu-----
 r  b   swpd   free   buff  cache   si   so    bi    bo   in   cs us sy id wa st
 2  0      0 123456  23456 4567890    0    0    10    20   50  100  5  2 90  3  0
 3  1      0 122000  23500 4568000    0    0   500  2000  100  200 10  5 70 15  0
```

**关键字段：**
- `si/so`：swap换入/换出（⚠️>0说明内存不足）
- `bi/bo`：块设备读/写（磁盘I/O）
- `wa`：CPU等待I/O时间（>10%说明I/O瓶颈）

---

**⚠️ 内存泄漏排查：**
```bash
# 持续监控，观察free和cache变化
for i in {1..60}; do
  echo "=== $(date) ==="
  vmstat -s | grep -E "used memory|swap"
  sleep 60
done

# 找到占用内存增长的进程
pidstat -r -p 5678 1
# 观察RSS（常驻内存）是否持续增加
```

---

### 3. **`smem`** - 内存使用分析（Proportional Set Size）

**安装：**
```bash
yum install -y smem
```

**案例：**
```bash
# 查看进程真实内存占用（共享内存按比例分配）
smem -s pss
# 输出：
  PID User     Command                         Swap      USS      PSS      RSS
 1234 root     nginx: worker process              0    2.1M    2.5M    4.2M
 5678 root     java -jar app.jar                  0   1.2G    1.3G    1.5G

# PSS更准确地反映进程真实占用（考虑共享库）
```

---

### 4. **`pmap`** - 进程内存映射

**语法：**
```bash
pmap [选项] PID
```

**案例：**
```bash
pmap 5678
# 输出：
5678:   java -jar app.jar
0000000000400000    884K r-x-- java
00000000007dc000      8K r---- java
...
00007f8e44000000  65536K rw---   [ anon ]  # 匿名内存（堆栈）
00007f8e48000000  131072K rw---   [ anon ]
...
total              1572864K                # 总映射1.5GB
```

---

**⚠️ 内存映射分析：**
- 🔥**[ anon ]**：匿名内存，通常是堆和栈，重点关注
- **[ stack ]**：线程栈，线程越多越大
- **libc-2.17.so**：共享库，不计入进程独占内存

---

### 5. **`sar`** - 系统活动报告（历史数据）

**安装：**
```bash
yum install -y sysstat
systemctl enable --now sysstat
```

**语法：**
```bash
sar [选项] [间隔] [次数]
```

**核心选项：**
- `-u`：CPU
- `-r`：内存
- `-b`：I/O
- `-n DEV`：网络接口
- `-f /var/log/sa/saXX`：查看历史数据

---

**案例1：查看历史CPU数据**
```bash
# 查看今天的CPU数据（每10分钟采样）
sar -u -f /var/log/sa/sa15
# sa15表示15号的数据

# 输出：
Linux 3.10.0-1160.el7.x86_64 (centos7) 	11/15/2024 	_x86_64_	(4 CPU)

12:00:01 AM     CPU     %user     %nice   %system   %iowait    %steal     %idle
12:10:01 AM     all      5.00      0.00      2.00      1.00      0.00     92.00
12:20:01 AM     all     80.00      0.00     15.00      5.00      0.00      0.00
# 12:20的idle=0%，说明当时CPU跑满！
```

---

**案例2：查看历史内存数据**
```bash
sar -r -f /var/log/sa/sa15
# 关注%memused和%swapused
```

---

**⚠️ sar配置：**
```bash
# 修改采集频率（默认10分钟太粗）
nano /etc/cron.d/sysstat
# 改为每1分钟
*/1 * * * * root /usr/lib64/sa/sa1 1 1

# 保留90天数据
nano /etc/sysconfig/sysstat
# HISTORY=90
```

---

**⚠️ 注意事项：**
- 🔥**历史回溯**：sar是唯一能看到历史性能数据的工具，故障后复盘必备
- **采样精度**：生产环境建议1-5分钟，避免数据太粗漏掉峰值
- **磁盘空间**：高频采集会占用更多磁盘，监控`/var/log/sa/`大小

---

## 四、🌐 网络资源监控

### 1. **`ss`**- 现代网络连接查看（替代netstat）

**语法：**
```bash
ss [选项] [过滤]
```

**核心选项：**
- `-t`：TCP
- `-u`：UDP
- `-n`：不解析服务名（显示端口号）
- `-l`：监听套接字
- `-p`：显示进程信息（需root）
- `-a`：所有套接字
- `-m`：内存使用
- `-i`：内部信息

---

**案例1：查看监听端口**
```bash
ss -tuln
# 输出：
State    Recv-Q   Send-Q     Local Address:Port      Peer Address:Port   
LISTEN   0        128              0.0.0.0:22             0.0.0.0:*       
LISTEN   0        128                    *:8080                 *:*       
LISTEN   0        128                 [::]:80                [::]:*       

# 快速查看端口是否被占用
ss -tuln | grep :8080
```

---

**案例2：查看ESTABLISHED连接**
```bash
ss -tn state established
# 或
ss -tn | grep ESTAB

# 统计连接数
ss -tn state established | wc -l

# 查看每个IP的连接数
ss -tn state established | awk '{print $5}' | cut -d: -f1 | sort | uniq -c | sort -rn | head -10
```

---

**⚠️ 大量连接排查：**
```bash
# 1. 查看总连接数
ss -tn | wc -l

# 2. 查看TIME_WAIT（过多会占用端口）
ss -tn state time-wait | wc -l

# 3. 查看CLOSE_WAIT（程序bug导致连接不释放）
ss -tn state close-wait | wc -l

# 4. 查看进程持有的连接
ss -tnp | grep 5678
# -p显示PID和进程名
```

---

### 2. **`iptraf-ng`** / **`iftop`** - 实时网络流量

**安装：**
```bash
yum install -y iptraf-ng iftop
```

**案例1：iftop查看实时流量**
```bash
iftop -i eth0
# 界面显示：
# 源IP -> 目的IP   实时速率   峰值   总量
# 192.168.1.100 => 8.8.8.8   1.2Mb  2.3Mb  15.6MB
```

**⚠️ 参数：**
- `-n`：不解析主机名（更快）
- `-P`：显示端口
- `-B`：字节为单位

---

**案例2：iptraf-ng交互式监控**
```bash
iptraf-ng
# 菜单选择：
# 1. IP traffic monitor（按IP统计）
# 2. General interface statistics（接口统计）
# 3. Detailed interface statistics（详细统计）
```

---

**⚠️ 注意事项：**
- 🔥**需要root**：iftop/iptraf-ng需root权限抓包
- **性能影响** ：高流量时iftop本身消耗CPU，生产环境慎用
- **端口镜像**：如需抓其他服务器流量，需交换机端口镜像

---

### 3. **`sar -n`**- 网络历史数据

```bash
# 查看今天网络流量历史
sar -n DEV -f /var/log/sa/sa15

# 输出：
12:00:01 AM     IFACE   rxpck/s   txpck/s    rxkB/s    txkB/s   rxcmp/s   txcmp/s  rxmcst/s
12:10:01 AM        lo      0.00      0.00      0.00      0.00      0.00      0.00      0.00
12:10:01 AM      eth0    100.50     80.30     12.30     15.20      0.00      0.00      0.00

# 关键指标：
# rxpck/s: 每秒接收包数
# txpck/s: 每秒发送包数
# rxkB/s: 每秒接收KB数
# txkB/s: 每秒发送KB数
```

---

### 4. **`netstat`** - 传统网络统计（已废弃）

```bash
# 虽然废弃但仍广泛使用
netstat -tuln
netstat -tn | grep ESTABLISHED
```

---

## 五、🐛 日志分析神器

### 1. **`journalctl`**- systemd日志管理 ⭐⭐

**语法：**
```bash
journalctl [选项] [匹配]
```

**核心选项：**
- `-f`：实时追踪（tail -f）
- `-u 单元`：查看服务日志
- `-p 级别`：按优先级过滤（0=emerg, 4=warning, 6=info）
- `--since "时间"`：从何时开始
- `--until "时间"`：到何时结束
- `-n 行数`：最近N行
- `-o verbose`：详细输出（含所有字段）
- `-k`：内核日志（代替dmesg）

---

**案例1：查看服务日志**
```bash
# 查看nginx日志（推荐！）
journalctl -u nginx.service

# 查看最近100行
journalctl -u nginx.service -n 100

# 实时追踪
journalctl -u nginx.service -f

# 查看今天的日志
journalctl -u nginx.service --since today
```

---

**案例2：按时间过滤**
```bash
# 查看过去1小时
journalctl --since "1 hour ago"

# 查看特定时间段
journalctl --since "2024-11-15 14:00:00" --until "2024-11-15 15:00:00"

# 查看系统启动后的日志
journalctl --since "2024-11-15 09:30:00"
```

---

**案例3：筛选错误日志**
```bash
# 只显示错误及以上级别
journalctl -p err

# 查看内核错误
journalctl -k -p err

# 组合：nginx的错误日志
journalctl -u nginx.service -p err --since today
```

---

**案例4：跟踪进程日志**
```bash
# 查看PID为5678的进程日志
journalctl _PID=5678

# 查看用户操作
journalctl _UID=1000
```

---

**⚠️ 日志管理配置：**
```bash
# 配置日志保留（避免占满磁盘）
nano /etc/systemd/journald.conf

# 关键参数：
SystemMaxUse=5G           # 日志最大占用5GB
MaxFileSec=30day          # 单个文件最多30天
ForwardToSyslog=no        # 不转发到syslog（避免重复）

# 重启服务
systemctl restart systemd-journald

# 清理旧日志
journalctl --vacuum-size=2G     # 保留最近2GB
journalctl --vacuum-time=7d     # 保留最近7天
```

---

**⚠️ 注意事项：**
- 🔥**日志持久化**：默认日志在内存（`/run/log`），重启丢失。需配置`Storage=persistent`到`/var/log/journal`
- **二进制存储**：journalctl日志是二进制，不能直接用cat查看
- **性能**：高频日志写入可能占满磁盘，务必配置上限
- **与rsyslog关系**：CentOS 7中rsyslog和journald并存，可配置互转

---

### 2. **`rsyslog`** 传统日志（`/var/log/`）

**核心日志文件：**
| 文件                | 用途                  |
| ------------------- | --------------------- |
| `/var/log/messages` | 系统通用日志          |
| `/var/log/secure`   | 安全日志（SSH登录等） |
| `/var/log/cron`     | 定时任务日志          |
| `/var/log/boot.log` | 启动日志              |
| `/var/log/dmesg`    | 内核日志              |
| `/var/log/maillog`  | 邮件日志              |

---

**案例：ssh爆破排查**
```bash
# 查看失败登录
grep "Failed password" /var/log/secure

# 统计IP
grep "Failed password" /var/log/secure | awk '{print $11}' | sort | uniq -c | sort -rn | head -20

# 查看成功登录（潜在入侵）
grep "Accepted password" /var/log/secure
```

---

### 3. **`logrotate`** - 日志轮转管理

**配置：**
```bash
# 查看配置
nano /etc/logrotate.conf

# 示例：自定义nginx日志轮转
nano /etc/logrotate.d/nginx
# /var/log/nginx/*.log {
#     daily
#     missingok
#     rotate 52
#     compress
#     delaycompress
#     notifempty
#     create 640 nginx adm
#     postrotate
#         /bin/kill -USR1 $(cat /run/nginx.pid)
#     endscript
# }
```

---

**手动触发轮转：**
```bash
logrotate -f /etc/logrotate.d/nginx
# -f: force
```

---

## 六、🛠️ 综合故障排查案例

### 案例1：系统响应慢，SSH卡顿

**排查步骤：**
```bash
# 1. 查看负载
uptime
# load average: 15.0, 10.0, 5.0  (4核CPU，严重过载)

# 2. top看CPU
top -b -n 1 | head -20
# 发现wa=60% (I/O等待！)

# 3. vmstat确认
vmstat 1 5
# wa列持续50-70%，bi/bo很大

# 4. iostat找磁盘
iostat -x 1
# sda的%util=99.9%，await=200ms（磁盘瓶颈！）

# 5. 找进程
iotop -o
# 发现mysql进程占I/O 80%

# 6. 查mysql
journalctl -u mysqld -p err
# 大量 "InnoDB: Deadlock found..." 死锁

# 结论：MySQL死锁导致磁盘I/O暴增
# 解决：kill长事务，优化SQL
```

---

### 案例2：内存耗尽，OOM Killer触发

**排查步骤：**
```bash
# 1. dmesg查看OOM日志
dmesg -T | grep -i "out of memory"
# 输出：
[Thu Nov 14 16:00:00 2024] Out of memory: Kill process 5678 (java) score 882 or sacrifice child

# 2. 查看OOM前的内存
sar -r -f /var/log/sa/sa14
# %memused 从80%直线上升到99%

# 3. 查看进程占用
ps aux --sort=-%mem | head -10
# java进程RSS=6GB，系统内存8GB

# 4. 查看内存泄漏
pmap -x 5678 | tail -1
# total kB    6291456（持续增长）

# 5. 检查jvm参数
ps -ef | grep java
# -Xmx8g，但系统只有8GB，留不足！

# 结论：JVM堆配置过大+内存泄漏
# 解决：调小-Xmx，修复代码泄漏
```

---

### 案例3：网络连接数暴增，服务无法响应

**排查步骤：**
```bash
# 1. 查看连接数
ss -tn | wc -l
# 10000+（正常应<1000）

# 2. 查看TIME_WAIT
ss -tn state time-wait | wc -l
# 8000+（连接未快速回收）

# 3. 查看端口监听
ss -tuln | grep :8080
# Recv-Q=128（队列满）

# 4. 查看进程FD限制
cat /proc/5678/limits | grep "Max open files"
# Max open files            1024                 1024                 files
# 限制太小！

# 5. 查看系统级限制
sysctl fs.file-max
# fs.file-max = 100000（够用）

# 6. 查看TCP参数
sysctl net.ipv4.tcp_tw_reuse
# net.ipv4.tcp_tw_reuse = 0（未开启复用）

# 结论：FD限制+TIME_WAIT未复用
# 解决：
# 1. ulimit -n 65535
# 2. sysctl -w net.ipv4.tcp_tw_reuse=1
# 3. 修改应用连接池配置
```

---

## 七、⚠️ 监控铁律与最佳实践

### 1. **🔥 监控的"3-3-3"原则**
- **3秒**：突发问题3秒内发现（`dmesg -w`实时）
- **3分钟**：定位到进程和原因（`top`+`ss`+`journalctl`）
- **30分钟**：解决问题或止损（`kill`/`systemctl restart`）

---

### 2. **🔥 监控工具选择矩阵**
| 场景          | 推荐工具              | 备选工具   | 避免使用            |
| ------------- | --------------------- | ---------- | ------------------- |
|**CPU瞬时高**| `top` + `pidstat`     | `htop`     | `ps aux`（静态）    |
|**CPU历史**  | `sar -u`              | `perf`     | `vmstat`（粗略）    |
|**内存泄漏** | `pmap` + `pidstat -r` | `smem`     | `free`（整体）      |
|**内存历史** | `sar -r`              | `vmstat`   | `top`（不准确）     |
|**磁盘I/O**  | `iostat -x`           | `iotop`    | `du`（无关）        |
|**网络连接** | `ss -tnp`             | `iftop`    | `netstat`（废弃）   |
|**网络历史** | `sar -n DEV`          | `iptables` | `ifconfig`（过时）  |
|**日志实时** | `journalctl -f`       | `tail -f`  | `cat`（低效）       |
|**日志历史** | `journalctl --since`  | `grep`     | `vim`（大文件卡死） |

---

### 3. **🔥 生产环境监控禁忌**
1. **禁止生产环境运行`perf record -F 9999`**：高频采样导致系统卡顿
2. **禁止`tail -f /var/log/xxx | grep xxx`监控**：占用大量内存（管道缓冲）
3. **禁止高频`lsof`**：遍历所有进程文件句柄，性能差
4. **禁止`du -h /`定时任务**：每次扫描全盘，I/O风暴

---

### 4. **🔥 监控脚本最佳实践**
```bash
#!/bin/bash
# 健康检查脚本示例

# 1. 设置超时（避免卡死）
timeout 5 ss -tn > /tmp/conn.txt

# 2. 使用ss代替netstat
CONN=$(wc -l < /tmp/conn.txt)

# 3. 阈值判断
if [ $CONN -gt 5000 ]; then
  # 4. 记录关键信息
  echo "$(date): Connection spike: $CONN" >> /var/log/health.log
  ss -tn state time-wait | wc -l >> /var/log/health.log
  
  # 5. 触发告警
  echo "High connections on $(hostname)" | mail -s "Alert" admin@example.com
fi

# 6. 清理临时文件
rm -f /tmp/conn.txt
```

---

## 八、📚 终极排查流程图

```
用户反馈：系统慢/无响应
        ↓
    uptime (load average)
        ↓
    top (CPU/内存/进程)
        ↓
    vmstat (wa/memory/swap)
        ↓
    iostat (磁盘I/O瓶颈)
        ↓
    ss/netstat (网络连接)
        ↓
    journalctl/dmesg (错误日志)
        ↓
    定位到具体进程 (PID)
        ↓
    strace/lsof/pmap (进程详情)
        ↓
    确定根本原因 (代码/配置/资源)
        ↓
    制定解决方案
```

---

**🎓 总结：监控排查的"三字经"**

1. **看整体**：`uptime`+`vmstat`判断问题类型（CPU/内存/IO/网络）
2. **抓进程**：`top`+`pidstat`定位元凶PID
3. **查细节**：`strace`+`lsof`+`pmap`分析进程行为
4. **翻旧账**：`sar`+`journalctl`追溯历史
5. **定方案**：根据证据修复，而非猜测

记住：**监控是预防医学，排查是急诊手术**。建立完善的监控体系，远胜于救火式的排查！



---

---

# 🔧 CentOS 7其他常用命令大全：系统操作与管理必备

除了前面讲解的专业领域命令，CentOS 7还提供了大量日常管理必备的基础命令。这些命令是运维工作的"瑞士军刀"，掌握它们能大幅提升效率！

---

## 一、⚡ 关机与重启命令

### 1. **`shutdown`**- 安全关机（推荐）⭐

**语法：**
```bash
shutdown [选项] 时间 [警告信息]
```

**核心选项：**
- `-h`：halt，关机
- `-r`：reboot，重启
- `-c`：取消正在进行的关机
- `-k`：只发送警告，不真正关机

---

**案例1：立即关机**（⚠️危险，需确认）
```bash
shutdown -h now
# now表示立即执行

# 或指定时间0
shutdown -h 0
```

---

**案例2：定时关机**
```bash
# 10分钟后关机，并发送警告给所有登录用户
shutdown -h +10 "系统将在10分钟后关机，请保存工作！"

# 也可指定具体时间
shutdown -h 22:30 "今晚22:30进行系统维护"
```

---

**案例3：重启系统**
```bash
# 立即重启
shutdown -r now

# 5分钟后重启
shutdown -r +5 "系统将在5分钟后重启"
```

---

**案例4：取消关机/重启**
```bash
# 如果误操作，立即取消
shutdown -c

# 输出：
# The system shutdown has been cancelled at Fri 2024-11-15 16:45:00 CST!
```

---

**⚠️ 关机注意事项：**
- 🔥**必须root权限**：普通用户无法执行shutdown
- **用户通知**：`shutdown`会发送警告给所有终端（wall命令）
- **进程处理**：默认给进程发送SIGTERM信号，等待1分钟后强制SIGKILL
- **生产环境**：务必提前通知，避免业务中断
- **最佳实践**：`shutdown -r +5`给运维窗口留出缓冲时间

---

### 2. **`reboot`**- 直接重启

**语法：**
```bash
reboot [选项]
```

**案例：**
```bash
# 直接重启
reboot

# 强制重启（不sync，⚠️危险）
reboot -f
```

---

**⚠️ 与shutdown的区别：**`reboot`立即重启，不发送警告，适合自动化脚本

---

### 3. **`poweroff`**/ **`halt`** - 直接关机

**语法：**
```bash
poweroff      # 切断电源
halt          # 停止系统（可能不断电）
```

---

**⚠️ 注意**：现在`poweroff`和`halt`通常都指向`shutdown -h`的link

---

### 4. **`init`** - 切换运行级别（兼容旧系统）

**语法：**
```bash
init 0    # 关机
init 6    # 重启
```

---

## 二、💻 系统信息查看命令

### 1. **`uname`** - 内核与系统信息 ⭐

**语法：**
```bash
uname [选项]
```

**核心选项：**
- `-a`：所有信息（最常用）
- `-r`：内核版本
- `-m`：硬件架构
- `-n`：主机名

---

**案例：**
```bash
uname -a
# 输出：Linux centos7 3.10.0-1160.el7.x86_64 #1 SMP Mon Oct 19 16:18:59 UTC 2020 x86_64 x86_64 x86_64 GNU/Linux

# 仅内核版本
uname -r
# 3.10.0-1160.el7.x86_64

# 主机名
uname -n
# centos7
```

---

### 2. **`hostnamectl`** - 主机名管理（systemd）⭐

**语法：**
```bash
hostnamectl [选项] [命令]
```

**案例1：查看主机信息**
```bash
hostnamectl
# 输出：
#    Static hostname: centos7
#          Icon name: computer-vm
#            Chassis: vm
#         Machine ID: 8f8f8f8f8f8f8f8f8f8f8f8f8f8f8f8f8
#            Boot ID: 9g9g9g9g9g9g9g9g9g9g9g9g9g9g9g
#     Virtualization: vmware
#   Operating System: CentOS Linux 7 (Core)
#        CPE OS Name: cpe:/o:centos:centos:7
#             Kernel: Linux 3.10.0-1160.el7.x86_64
#       Architecture: x86-64
```

---

**案例2：临时修改主机名**
```bash
# 立即生效（不重启）
hostnamectl set-hostname webserver01

# 验证
hostname
# webserver01
```

---

**案例3：永久修改主机名（写入/etc/hostname）**
```bash
# set-hostname本身就是永久的
hostnamectl set-hostname db-server

# 同时修改/etc/hosts
nano /etc/hosts
# 127.0.0.1   db-server localhost
```

---

**⚠️ 主机名注意事项：**
- 🔥**需root权限**：普通用户无法修改
- **特殊字符**：主机名只允许字母、数字、连字符（-）
- **长度限制**：不超过64字符
- **网络影响**：主机名会出现在日志、邮件、网络协议中

---

### 3. **`lscpu`** - CPU架构信息 ⭐

**案例：**
```bash
lscpu
# 输出：
Architecture:          x86_64
CPU op-mode(s):        32-bit, 64-bit
Byte Order:            Little Endian
CPU(s):                4          # 逻辑CPU数
On-line CPU(s) list:   0-3
Thread(s) per core:    1
Core(s) per socket:    4
Socket(s):             1
NUMA node(s):          1
Vendor ID:             GenuineIntel
CPU family:            6
Model:                 85
CPU MHz:               2199.998
L1d cache:             32K
L1i cache:             32K
L2 cache:              1024K
L3 cache:              28160K
```

---

**快速查看核心数：**
```bash
nproc
# 4

# 或
grep -c ^processor /proc/cpuinfo
# 4
```

---

### 4. **`lsmem`** - 内存物理布局

**案例：**
```bash
lsmem
# 输出：
RANGE                                  SIZE  STATE REMOVABLE BLOCK
0x0000000000000000-0x00000000bfffffff  3G    online       yes   0-23
0x0000000100000000-0x000000013fffffff  1G    online       yes   32-39
Memory block size:       128M
Total online memory:       4G
Total offline memory:      0B
```

---

### 5. **`lsusb`** / **`lspci`** - USB/PCI设备

**案例：**
```bash
# 查看USB设备
lsusb
# Bus 001 Device 002: ID 8087:8000 Intel Corp. 
# Bus 002 Device 003: ID 0e0f:0002 VMware, Inc. Virtual USB Hub

# 查看PCI设备（网卡、显卡等）
lspci | grep -i eth
# 00:03.0 Ethernet controller: Intel Corporation 82540EM Gigabit Ethernet Controller
```

---

### 6. **`dmidecode`**- 硬件详细信息（需root）

**案例：**
```bash
# 查看内存条信息
dmidecode -t memory | grep -E "Size:|Locator:|Type:"
# Size: 8192 MB
# Locator: DIMM_A1
# Type: DDR4

# 查看服务器序列号
dmidecode -t system | grep "Serial Number"
# Serial Number: VMWare-42 12 34 56 78 90 ab cd-ef gh
```

---

## 三、🌐 网络配置命令

### 1. **`ifconfig`** - 传统网络配置（已废弃但常用）

**语法：**
```bash
ifconfig [接口] [选项]
```

**案例1：查看网络接口**
```bash
ifconfig
# 输出：
eth0: flags=4163<UP,BROADCAST,RUNNING,MULTICAST>  mtu 1500
        inet 192.168.1.100  netmask 255.255.255.0  broadcast 192.168.1.255
        inet6 fe80::20c:29ff:fe8e:8e8e  prefixlen 64  scopeid 0x20<link>
        ether 00:0c:29:8e:8e:8e  txqueuelen 1000  (Ethernet)
        RX packets 123456  bytes 123456789 (117.7 MiB)
        TX packets 654321  bytes 654321987 (624.1 MiB)
        RX errors 0  dropped 0  overruns 0  frame 0
        TX errors 0  dropped 0 overruns 0  carrier 0  collisions 0
```

**案例2：临时配置IP（重启失效）**
```bash
# 配置IP
ifconfig eth0 192.168.1.200 netmask 255.255.255.0

# 启用/禁用接口
ifconfig eth0 up
ifconfig eth0 down
```

---

**⚠️ 注意事项：**
- 🔥**已废弃**：CentOS 7最小化安装无`ifconfig`，需安装`net-tools`
- **临时性**：所有配置重启后丢失，永久配置用`nmcli`或修改配置文件
- **安装net-tools： `yum install net-tools`**

---

### 2. **`ip`**- 现代网络配置（强烈推荐）⭐

**语法：**
```bash
ip [选项] OBJECT { COMMAND }
# OBJECT: link, addr, route, neigh, tunnel
```

**案例1：查看接口**
```bash
ip addr show
# 或简写
ip a

# 查看特定接口
ip a show eth0
```

---

**案例2：配置IP（临时）**
```bash
# 添加IP
ip addr add 192.168.1.200/24 dev eth0

# 删除IP
ip addr del 192.168.1.200/24 dev eth0

# 启用/禁用接口
ip link set eth0 up
ip link set eth0 down
```

---

**案例3：查看路由**
```bash
ip route
# 或
ip r

# 输出：
default via 192.168.1.1 dev eth0 proto static metric 100
192.168.1.0/24 dev eth0 proto kernel scope link src 192.168.1.100 metric 100
```

---

**案例4：添加/删除路由**
```bash
# 添加默认网关
ip route add default via 192.168.1.1 dev eth0

# 添加静态路由
ip route add 10.0.0.0/8 via 192.168.1.254 dev eth0

# 删除路由
ip route del 10.0.0.0/8
```

---

### 3. **`nmcli`**- NetworkManager命令行（CentOS 7推荐）⭐⭐

**语法：**
```bash
nmcli [选项] OBJECT { COMMAND }
# OBJECT: device, connection, general, networking
```

**案例1：查看网络状态**
```bash
nmcli general status
# STATE      CONNECTIVITY  WIFI-HW  WIFI   WWAN-HW  WWAN
# connected  full          enabled  enabled  enabled  enabled

# 查看设备
nmcli device status
# DEVICE  TYPE      STATE      CONNECTION
# eth0    ethernet  connected  eth0
# lo      loopback  unmanaged  --
```

**案例2：查看连接信息 `
```bash
nmcli connection show
# NAME   UUID                                  TYPE      DEVICE
# eth0   5fb06bd0-0bb0-7ffb-45f1-d6edd65f3e03  ethernet  eth0

# 查看详细
nmcli connection show eth0
```

---

**案例3：配置静态IP（永久生效）`**
```bash
# 修改连接配置
nmcli connection modify eth0 \
  ipv4.addresses 192.168.1.200/24 \
  ipv4.gateway 192.168.1.1 \
  ipv4.dns "8.8.8.8,114.114.114.114" \
  ipv4.method manual

# 重启连接生效
nmcli connection down eth0
nmcli connection up eth0

# 验证
ip a show eth0
```

---

**案例4：启用/禁用网络 `
```bash
# 禁用所有网络
nmcli networking off

# 启用
nmcli networking on

# 禁用特定接口
nmcli device disconnect eth0

# 启用
nmcli device connect eth0
```

---

### 4. **`ethtool`**- 网卡配置

**语法：**
```bash
ethtool [选项] 接口
```

**案例1：查看网卡状态`
```bash
ethtool eth0
# 输出：
Settings for eth0:
        Supported ports: [ TP ]
        Supported link modes:   10baseT/Half 10baseT/Full
                                100baseT/Half 100baseT/Full
                                1000baseT/Full
        Supported pause frame use: No
        Supports auto-negotiation: Yes
        Advertised link modes:  10baseT/Half 10baseT/Full
                                100baseT/Half 100baseT/Full
                                1000baseT/Full
        Speed: 1000Mb/s         # 当前速度
        Duplex: Full            # 全双工
        Link detected: yes      # 链路正常
```

**案例2：修改网卡参数 `
```bash
# 临时关闭网卡自动协商（需root）
ethtool -s eth0 autoneg off speed 100 duplex full

# 查看驱动信息
ethtool -i eth0
# driver: e1000
# version: 7.3.21-k8-NAPI
```

---

## 四、📂 文件/目录基础操作

### 1. **`mkdir`**- 创建目录

**语法：**
```bash
mkdir [选项] 目录...
```

**核心选项：**
- `-p`：**自动创建父目录**（最常用！）
- `-m`：指定权限模式

**案例：**
```bash
# 创建单级目录
mkdir /data

# 创建多级目录（父目录不存在也成功）
mkdir -p /data/app/logs/archive

# 创建并指定权限
mkdir -m 755 /data/shared
mkdir -p -m 700 /secure/data/private
```

---

**⚠️ 注意事项：**
- 🔥**-p是安全网**：推荐总是使用`mkdir -p`，避免"parent directory not exist"错误
- **权限继承**：未指定-m时，继承当前`umask`值

---

### 2. **`touch`**- 创建空文件 / 更新时间戳

**语法：**
```bash
touch [选项] 文件...
```

**核心选项：**
- `-a`：只更新访问时间
- `-m`：只更新修改时间
- `-t [[CC]YY]MMDDhhmm[.ss]`：指定时间
- `-c`：文件不存在时不创建

**案例：**
```bash
# 创建空文件
touch /tmp/test.txt

# 批量创建
touch file1.txt file2.txt file3.log

# 更新文件时间（文件已存在）
touch existing.txt

# 指定时间戳（归档文件常用）
touch -t 202312311800.30 report.pdf
# 2023年12月31日18:00:30

# 不创建新文件（仅更新已存在的）
touch -c may_not_exist.txt
```

---

### 3. **`mv`**- 移动/重命名文件或目录

**语法：**
```bash
mv [选项] 源文件... 目标
```

**核心选项：**
- `-f`：强制覆盖，不提示
- `-i`：覆盖前提示（默认别名）
- `-b`：覆盖前备份

**案例1：重命名文件**
```bash
# 将old.txt重命名为new.txt
mv old.txt new.txt

# 重命名目录
mv /data/oldapp /data/newapp
```

---

**案例2：移动文件到目录**
```bash
# 移动文件
mv report.pdf /data/archive/

# 移动多个文件
mv *.log /var/log/app/

# 移动目录
mv /home/user/tempdir /backup/
```

---

**案例3：覆盖前备份**
```bash
# 如果目标存在，备份为file.txt~
mv -b file.txt /data/

# 指定备份后缀
mv -b --suffix=.bak file.txt /data/
```

---

**⚠️ mv注意事项：**
- 🔥**跨文件系统移动**：若源和目标在不同分区，`mv`实际上是复制+删除，会消耗I/O
- **覆盖无提示**：默认系统别名`alias mv='mv -i'`，覆盖会提示确认。脚本中建议用`/bin/mv`绕过别名
- **修复技巧**：误操作`mv`可用`Ctrl+Z`撤销（如果还在shell会话中）

---

### 4. **`cp`**- 复制文件或目录

**语法：**
```bash
cp [选项] 源文件... 目标
```

**核心选项：**
- `-r` / `-R`：递归复制目录
- `-f`：强制覆盖
- `-i`：覆盖前提示
- `-p`：保留文件属性（权限、时间戳）
- `-a`：归档模式（保留所有属性，同`-dR --preserve=all`）
- `-v`：显示详细过程

**案例1：复制文件**
```bash
# 复制文件
cp config.ini config.ini.bak

# 复制到目录
cp app.jar /opt/app/
```

---

**案例2：复制目录**
```bash
# 必须加-r
cp -r /data/app01 /backup/app01

# 保留所有属性
cp -a /data/app01 /backup/app01

# 显示进度
cp -rv /data/* /backup/
```

---

**案例3：批量复制并备份已存在的文件**
```bash
# 复制前备份目标文件
cp --backup=numbered file.txt /data/

# 结果：/data/file.txt, /data/file.txt.~1~, /data/file.txt.~2~
```

---

**⚠️ cp注意事项：**
- 🔥**复制目录必须-r**：否则报错"omitting directory"
- **绝对路径陷阱**：`cp /root/* /tmp/` 与 `cp /root /tmp` 完全不同
- **权限问题**：复制到他人目录需有写权限，保留属性需root
- **硬链接**：`cp -a`保留硬链接，`cp -r`会将硬链接复制为独立文件

---

### 5. **`rm`**- 删除文件或目录（⚠️高危）

**语法：**
```bash
rm [选项] 文件...
```

**核心选项：**
- `-r` / `-R`：递归删除目录
- `-f`：强制删除，不提示
- `-i`：删除前提示（默认别名）

**案例1：删除文件**
```bash
rm test.txt

# 强制删除（无提示）
rm -f test.txt
```

---

**案例2：删除目录**
```bash
# 删除空目录
rmdir emptydir

# 删除非空目录（必须-r）
rm -r /data/temp/

# 强制删除目录（⚠️极度危险）
rm -rf /data/temp/
```

---

**案例3：安全删除（交互式）**
```bash
# 系统默认别名 alias rm='rm -i'
rm important.txt
# rm: remove regular file 'important.txt'? y

# 删除3个文件都提示
rm file1.txt file2.txt file3.txt
```

---

**⚠️ rm安全铁律** ：
- 🔥**保命别名**：在`~/.bashrc`中设置`alias rm='rm -i'`
```bash
echo "alias rm='rm -i'" >> ~/.bashrc
source ~/.bashrc
```

- **禁忌操作**：以下命令会导致**灾难**：
```bash
rm -rf /                    # 删除根目录！系统毁灭
rm -rf /*                   # 同样效果
rm -rf /data/ *             # /data和/之间空格，误删根！
rm -rf $VAR/*               # VAR未定义，变成rm -rf /*
```

- **最佳实践**：删除前先用`ls`确认路径！
```bash
# 先确认
ls -la /data/temp/*

# 再删除
rm -r /data/temp/*

# 或使用trash-cli（回收站）
yum install trash-cli
trash-put file.txt  # 移动到回收站，可恢复
```

---

### 6. **`ln`** - 创建链接

**语法：**
```bash
ln [选项] 源文件 链接文件
```

**核心选项：**
- `无选项`：创建硬链接
- `-s`：创建软链接（符号链接，推荐）

**案例1：创建软链接**
```bash
# 为日志文件创建软链接
ln -s /var/log/nginx/access.log /home/user/nginx.log

# 查看
ls -l /home/user/nginx.log
# lrwxrwxrwx 1 root root 31 Nov 15 17:00 /home/user/nginx.log -> /var/log/nginx/access.log
```

---

**案例2：创建硬链接**
```bash
# 硬链接（同一inode）
ln /data/file.txt /backup/file_link.txt

# 硬链接限制：不能跨分区，不能链接目录
```

---

**案例3：软链接目录**
```bash
# 常用来管理多版本
ln -s /opt/nginx-1.24.0 /opt/nginx

# 切换版本只需重新链接
rm /opt/nginx
ln -s /opt/nginx-1.25.0 /opt/nginx
```

---

**⚠️ 链接注意事项：**
- 🔥**软链接路径**：建议使用绝对路径，相对路径易出错
- **rm软链接**：`rm /opt/nginx` 删除链接，**不是**删除目标目录
- **权限**：软链接权限为`lrwxrwxrwx`，实际权限看源文件
- **备份**：`tar`备份时加`-h`才能跟随软链接

---

## 五、📊 变量管理

### 1. **变量定义与使用**

**语法：**
```bash
变量名=值          # 赋值（等号两侧无空格！）
$变量名           # 引用变量
${变量名}         # 安全引用（推荐）
```

---

**案例1：基础变量**
```bash
# 定义变量（注意：等号两侧不能有空格）
name="CentOS 7"
version=7.9

# 引用变量
echo $name
# CentOS 7

echo ${version}
# 7.9

# 拼接字符串
echo "${name} - Version ${version}"
# CentOS 7 - Version 7.9
```

---

**案例2：变量作用域**
```bash
# 定义局部变量
myvar="local"

# 导出为环境变量（子进程可见）
export MYENV="global"

# 查看所有环境变量
env | grep MYENV

# 删除变量
unset myvar
```

---

**案例3：特殊变量**
```bash
# $0: 脚本名
# $1-$9: 参数
# $#: 参数个数
# $$: 当前PID
# $?: 上一个命令退出码（0=成功）

echo "脚本名: $0"
echo "第一个参数: $1"
echo "参数总数: $#"
echo "当前PID: $$"

# 检查上一条命令是否成功
ls /notexist
if [ $? -ne 0 ]; then
  echo "命令失败"
fi
```

---

**⚠️ 变量注意事项：**
- 🔥**等号无空格**：`name = "value"` ❌ 会报错
- **引号使用**：值含空格必须用引号括起
- **命名规则**：只能字母、数字、下划线，不能以数字开头
- **大小写敏感**：`Var`和`var`是不同的变量
- **Shell会话**：变量默认在Shell会话中有效，关闭终端后消失

---

**案例4：变量持久化**（写入文件）
```bash
# 临时变量（当前会话）
export PATH="/opt/app/bin:$PATH"

# 永久变量（用户级）
echo 'export PATH="/opt/app/bin:$PATH"' >> ~/.bashrc
source ~/.bashrc

# 永久变量（系统级）
echo 'export JAVA_HOME="/usr/lib/jvm/java-1.8.0"' >> /etc/profile
source /etc/profile
```

---

## 六、🎯 别名管理（Alias）

### 1. **`alias`**- 创建命令别名 ⭐

**语法：**
```bash
alias 别名='命令'
```

---

**案例1：常用别名**
```bash
# 查看当前别名
alias

# 创建别名
alias ll='ls -l --color=auto'
alias la='ls -la'
alias grep='grep --color=auto'

# 使用别名
ll /etc/
```

---

**案例2：安全别名（防止误操作）**
```bash
# 删除前确认
alias rm='rm -i'

# 复制前确认
alias cp='cp -i'

# 移动前确认
alias mv='mv -i'

# 危险操作双确认
alias shutdown='echo "Use shutdown -h now"'
```

---

**案例3：带参数的复杂别名**
```bash
# 查看端口占用
alias port='ss -tnlp | grep'

# 使用
port 8080

# 查看磁盘占用前10
alias duf='du -h --max-depth=1 | sort -hr | head -10'
```

---

**案例4：查看和删除别名**
```bash
# 查看特定别名
alias ll

# 删除别名
unalias ll

# 临时禁用别名（使用原始命令）
\rm file.txt      # 使用\绕过别名
/bin/rm file.txt  # 使用完整路径
```

---

**⚠️ 别名注意事项：**
- 🔥**仅在当前会话有效**：退出终端后消失
- **永久别名**：写入`~/.bashrc`或`/etc/bashrc`
- **脚本中无效**：Shell脚本默认不继承交互模式的别名，需`shopt -s expand_aliases`
- **别名冲突**：别名名与系统命令冲突时，别名优先

---

**案例5：永久别名配置**
```bash
# 用户级（仅当前用户）
nano ~/.bashrc
# 添加：
alias ll='ls -l --color=auto'
alias rm='rm -i'

# 生效
source ~/.bashrc

# 系统级（所有用户）
nano /etc/bashrc
# 在末尾添加别名

# 对所有用户生效
source /etc/bashrc
```

---

## 七、📅 日期时间命令

### 1. **`date`**- 显示/设置系统时间 ⭐

**语法：**
```bash
date [选项] [+格式]
date [MMDDhhmm[[CC]YY][.ss]]  # 设置时间
```

**案例1：显示日期**
```bash
# 默认格式
date
# Fri Nov 15 17:30:45 CST 2024

# 显示UTC时间
date -u
# Fri Nov 15 09:30:45 UTC 2024
```

---

**案例2：自定义格式（Shell脚本常用）**
```bash
# 常用格式化
date +"%Y-%m-%d"          # 2024-11-15
date +"%H:%M:%S"          # 17:30:45
date +"%Y%m%d_%H%M%S"     # 20241115_173045（文件名用）

# 完整日期时间
date +"%Y-%m-%d %H:%M:%S"
# 2024-11-15 17:30:45

# 显示星期
date +"%A"                # Friday
date +"%a"                # Fri
```

---

**案例3：设置系统时间（需root）**
```bash
# 设置时间为2024-12-31 18:00:00
date -s "2024-12-31 18:00:00"

# 仅设置日期
date -s "2024-12-31"

# 仅设置时间
date -s "18:00:00"
```

---

**案例4：时间戳转换**
```bash
# 显示秒级时间戳（Epoch time）
date +%s
# 1731672645

# 时间戳转日期
date -d @1731672645
# Fri Nov 15 17:30:45 CST 2024

# 指定格式转换
date -d @1731672645 +"%Y-%m-%d %H:%M:%S"
```

---

**案例5：计算相对时间**
```bash
# 显示昨天
date -d "yesterday"

# 显示明天
date -d "tomorrow"

# 显示7天前
date -d "7 days ago" +"%Y-%m-%d"
# 2024-11-08

# 显示1小时后
date -d "+1 hour"

# 显示下周同星期几
date -d "next Friday"
```

---

**⚠️ date注意事项：**
- 🔥**时区影响**：`date`显示本地时区，日志分析时注意统一时区
- **NTP同步**：生产环境应使用`ntpd`或`chronyd`自动同步，**不要手动 `date -s`**
- **硬件时钟**：`date`设置的是系统时间，需`hwclock -w`同步到硬件时钟

---

### 2. **`timedatectl`** - systemd时间管理 ⭐

**语法：**
```bash
timedatectl [选项] [命令]
```

**案例1：查看时间状态**
```bash
timedatectl
# 输出：
#       Local time: Fri 2024-11-15 17:30:45 CST
#   Universal time: Fri 2024-11-15 09:30:45 UTC
#         RTC time: Fri 2024-11-15 09:30:45
#        Time zone: Asia/Shanghai (CST, +0800)
#      NTP enabled: yes
# NTP synchronized: yes
#  RTC in local TZ: no
#       DST active: n/a
```

---

**案例2：设置时区**
```bash
# 查看可用时区
timedatectl list-timezones | grep Shanghai

# 设置时区
timedatectl set-timezone Asia/Shanghai

# 设置UTC时区
timedatectl set-timezone UTC
```

---

**案例3：启用NTP同步**
```bash
# 启用NTP（推荐）
timedatectl set-ntp true

# 禁用NTP
timedatectl set-ntp false

# 查看NTP状态
timedatectl status | grep NTP
```

---

**⚠️ timedatectl优势**：取代`date`和`hwclock`，统一管理时间和时区

---

### 3. **`hwclock`**- 硬件时钟管理

**语法：**
```bash
hwclock [选项]
```

**核心选项：**：
- `-r`：显示硬件时钟
- `-w`：将系统时间写入硬件
- `-s`：将硬件时间写入系统

---

**案例：**
```bash
# 查看硬件时钟
hwclock
# Fri 15 Nov 2024 05:30:45 PM CST  -0.453818 seconds

# 系统时间写入硬件（date修改后必须执行）
hwclock -w

# 硬件时间写入系统（从硬件恢复）
hwclock -s
```

---

## 八、🔍 其他实用命令

### 1. **`which`**/**`whereis`**- 查找命令位置

**案例：**
```bash
# 查找命令路径（从PATH中）
which python
# /usr/bin/python

# 查找命令及相关文件
whereis python
# python: /usr/bin/python /usr/bin/python2.7 /usr/lib/python2.7 ...

# 查找所有匹配
which -a python
# /usr/bin/python
# /usr/local/bin/python  (如果存在)
```

---

### 2. **`type`**- 查看命令类型

**案例：**
```bash
# 查看ls是别名
type ls
# ls is aliased to `ls --color=auto'

# 查看cd是内置命令
type cd
# cd is a shell builtin

# 查看which是外部命令
type which
# which is /usr/bin/which
```

---

### 3. **`wc`**- 统计字数

**案例：**
```bash
# 统计行数
wc -l /etc/passwd
# 45 /etc/passwd

# 统计单词数
wc -w file.txt

# 统计字节数
wc -c file.txt

# 同时统计
wc file.txt
# 45  120  1800 file.txt  (行 词 字节)

# 管道使用
ps aux | wc -l
```

---

### 4. **`sort`**/**`uniq`**- 排序去重

**案例：**
```bash
# 排序
sort file.txt

# 去重（必须先排序）
sort file.txt | uniq

# 统计重复次数
sort file.txt | uniq -c | sort -nr

# 实战：统计访问IP
awk '{print $1}' access.log | sort | uniq -c | sort -nr | head -10
```

---

### 5. **`diff`**/**`cmp`**- 文件比较

**案例：**
```bash
# 比较文件差异
diff file1.txt file2.txt

# 并排比较
diff -y file1.txt file2.txt

# 二进制比较
cmp file1.bin file2.bin
```

---

### 6. **`file`**- 识别文件类型

**案例：**
```bash
file /bin/bash
# /bin/bash: ELF 64-bit LSB executable, x86-64, version 1 (SYSV), dynamically linked

file /etc/passwd
# /etc/passwd: ASCII text

file script.sh
# script.sh: Bourne-Again shell script, ASCII text executable
```

---

### 7. **`basename`**/**`dirname`**- 路径处理

**案例：**
```bash
# 获取文件名
basename /etc/nginx/nginx.conf
# nginx.conf

# 获取目录名
dirname /etc/nginx/nginx.conf
# /etc/nginx

# 脚本中常用
LOG_FILE="/var/log/app/20241115.log"
DATE=$(basename $LOG_FILE .log)  # 20241115
DIR=$(dirname $LOG_FILE)         # /var/log/app
```

---

### 8. **`seq`**- 生成序列

**案例：**
```bash
# 生成1-10
seq 10

# 生成5-15
seq 5 15

# 生成10-1倒序
seq 10 -1 1

# 带前导零
seq -f "%03g" 1 5
# 001
# 002
# 003
# 004
# 005

# for循环中
for i in $(seq 1 10); do echo "Number: $i"; done
```

---

### 9. **`tr`**- 字符转换

**案例：**
```bash
# 小写转大写
echo "hello" | tr a-z A-Z
# HELLO

# 删除字符
echo "hello world" | tr -d ' '
# helloworld

# 替换字符
echo "hello" | tr 'aeiou' '12345'
# h2ll4
```

---

### 10. **`cut`**- 字段提取

**案例：**
```bash
# 提取第1列（:分隔）
cut -d: -f1 /etc/passwd

# 提取1-3列
cut -d: -f1-3 /etc/passwd

# 按字符位置提取
echo "abcdef" | cut -c1-3
# abc
```

---

### 11. **`xargs`**- 参数构建器

**案例：**
```bash
# 删除find找到的文件
find /tmp -name "*.tmp" | xargs rm -f

# 并行处理（-P）
find . -type f | xargs -P 4 -I {} gzip {}

# 限制参数数量（-n）
ls | xargs -n 3 echo
# 每行输出3个文件名
```

---

### 12. **`timeout`**- 命令超时控制

**案例：**
```bash
# 5秒后终止命令
timeout 5 ping www.baidu.com

# 超时返回非0码
timeout 2 sleep 10
# echo $?
# 124（超时退出码）

# 超时后kill（默认TERM，-s指定信号）
timeout -s KILL 10 ./slow_script.sh
```

---

## 九、📋 终极常用命令速查表

| 功能            | 命令          | 示例                              |
| --------------- | ------------- | --------------------------------- |
|**关机**       | `shutdown -h` | `shutdown -h +10`                 |
|**重启**       | `shutdown -r` | `shutdown -r now`                 |
|**主机名**     | `hostnamectl` | `hostnamectl set-hostname web01`  |
|**内核**       | `uname -r`    | `uname -a`                        |
|**CPU**        | `lscpu`       | `lscpu \| grep CPU`               |
|**内存**       | `free -h`     | `free -m`                         |
|**网络**       | `ip addr`     | `ip a show eth0`                  |
|**配置IP**     | `nmcli`       | `nmcli con mod eth0 ipv4.addr...` |
|**创建目录**   | `mkdir`       | `mkdir -p /a/b/c`                 |
|**创建文件**   | `touch`       | `touch file.txt`                  |
|**复制**       | `cp`          | `cp -a src/ dst/`                 |
|**移动/重命名**| `mv`          | `mv old.txt new.txt`              |
|**删除**       | `rm`          | `rm -rf /data/*` (⚠️)              |
|**链接**       | `ln`          | `ln -s /opt/app /opt/current`     |
|**别名**       | `alias`       | `alias ll='ls -l'`                |
|**日期**       | `date`        | `date +"%Y%m%d"`                  |
|**变量**       | `VAR=val`     | `export PATH="/opt/bin:$PATH"`    |
|**命令路径**   | `which`       | `which python`                    |
|**命令类型**   | `type`        | `type ls`                         |
|**统计**       | `wc -l`       | `wc -l file.txt`                  |
|**排序**       | `sort`        | `sort -nr file.txt`               |
|**去重**       | `uniq`        | `sort file.txt \| uniq -c`        |
|**转换**       | `tr`          | `echo hello \| tr a-z A-Z`        |
|**提取**       | `cut`         | `cut -d: -f1 /etc/passwd`         |
|**超时**       | `timeout`     | `timeout 10 cmd`                  |

---

## 十、🛡️ 安全操作终极检查清单

在执行高危操作前，务必运行以下检查：

```bash
# 1. 确认当前用户和主机
whoami
hostname

# 2. 确认当前目录
pwd

# 3. 确认命令路径
which rm cp mv

# 4. 确认别名
alias rm cp mv

# 5. 高危操作二次确认函数
confirm() {
  read -p "确定执行: $@ ? [y/N] " -n 1 -r
  echo
  if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "操作已取消"
    exit 1
  fi
}

# 使用
confirm "rm -rf /data/temp/*"
```

---

## 十一、🎓 命令行效率提升技巧

### 1. **命令补全（Tab键）**
- 单次Tab：补全命令/文件名
- 双次Tab：列出所有匹配项

### 2. **历史命令（history）**
```bash
# 查看历史
history
# !123    执行第123条命令
# !!      执行上一条命令
# !ls     执行最近以ls开头的命令
# Ctrl+R  搜索历史命令
```

### 3. **快捷键**
```bash
# Ctrl+A  行首
# Ctrl+E  行尾
# Ctrl+C  中断
# Ctrl+Z  挂起
# Ctrl+L  清屏
# Ctrl+U  删除到行首
# Ctrl+K  删除到行尾
```

---

**🎓 总结：基础命令的"黄金法则"**

1. **确认再执行**：特别是`rm -rf`，先用`ls`确认
2. **备份是王道**：重要文件先`cp file file.bak`
3. **使用绝对路径**：避免相对路径的歧义
4. **善用别名**：`alias rm='rm -i'`保命
5. **变量加引号**：`"$VAR"` 而非 `$VAR`
6. **记录操作**：重要操作`script session.log`记录会话

记住：**基础不牢，地动山摇**。这些命令看似简单，但熟练组合使用能解决90%的日常问题！



---

---

# 🏗️ CentOS 7 文件系统结构深度解剖：从根到叶的完整指南（终极合并版）

Linux文件系统遵循**文件系统层次标准（FHS）**，CentOS 7作为企业级发行版，其目录结构严谨规范。每个目录都有明确使命，走错一步可能引发系统灾难！本篇带你从`/`开始，逐层深入第三层，彻底理解每个目录的用途、内容和禁忌！

---

## 📊 一、 第一层：根目录全景图

```
/
├── 📁 bin -> usr/bin          # 基础用户命令（软链接）⚡
├── 📁 boot                     # 启动文件（内核圣地）🔥
├── 📁 dev                      # 设备文件（万物皆文件）🔌
├── 📁 etc                      # 配置文件（系统大脑）🧠
├── 📁 home                     # 用户家目录（私人空间）🏠
├── 📁 lib -> usr/lib          # 共享库文件（系统基石）📦
├── 📁 lib64 -> usr/lib64      # 64位库文件（系统基石）📦
├── 📁 media                    # 可移动媒体挂载点（自动挂载）📀
├── 📁 mnt                      # 临时挂载点（手动挂载）🔩
├── 📁 opt                      # 第三方软件（独立王国）📦
├── 📁 proc                     # 虚拟文件系统（内核窗口）🧠
├── 📁 root                     # root用户家目录（管理员禁区）👑
├── 📁 run                      # 运行时数据（易失性）🏃
├── 📁 sbin -> usr/sbin        # 系统管理命令（特权命令）🔐
├── 📁 srv                      # 服务数据（对外提供）🎯
├── 📁 sys                      # 虚拟文件系统（设备树）🎛️
├── 📁 tmp                      # 临时文件（全局可写）🗑️
├── 📁 usr                      # 用户应用程序（程序仓库）📚
└── 📁 var                      # 可变数据（日志缓存）📈
```

---

## 🔱 二、 根目录 `/` - 万物之始

### 2.1 核心特性
- **作用**：整个文件系统的起点，所有目录和文件的祖先
- **内容特征**：仅包含第一层子目录和少数链接文件
- **黄金法则**：**必须保持最小化**，不应存放任何用户数据文件
- **分区建议**：根分区建议独立，且容量不宜过大（50-100GB足够）

### 2.2 ⚠️ 核心禁忌（🔥🔥🔥高危）
| 操作                           | 后果                 | 危险等级 |
| ------------------------------ | -------------------- | -------- |
| `rm -rf /*`                    |**系统彻底毁灭**    | 🔥🔥🔥🔥🔥    |
| 在`/`下创建文件如`/mydata.txt` | 污染根目录，备份困难 | 🔥🔥🔥      |
| 修改`/`权限                    | 导致无法登录和启动   | 🔥🔥🔥🔥     |
| 移动系统目录                   | 系统崩溃             | 🔥🔥🔥🔥     |

### 2.3 案例解析
```bash
# ✅ 正确：在子目录下操作
mkdir /data
touch /data/app.log

# ❌ 错误：在根目录下放文件（大忌！）
touch /app.log  # 污染根目录，违背FHS规范

# ✅ 正确：查看根目录占用
df -h /

# ❌ 危险：查看根目录下所有文件大小（会遍历所有子目录）
du -sh /*  # 可能导致I/O飙升
```

---

## 📂 三、 第二层：一级子目录深度解剖

### 3.1 `/bin` → `/usr/bin` - 基础用户命令

#### 3.1.1 核心特性
- **作用**：存放**所有用户**（包括普通用户和root）都需要的基础命令
- **链接关系**：CentOS 7中`/bin`是`/usr/bin`的符号链接
- **紧急模式**：单用户模式下只有`/bin`可用，是系统最后的救命稻草

#### 3.1.2 默认内容（1500+个命令）
```bash
# 核心命令
ls, cp, mv, rm, cat, mkdir, chmod, chown, grep, sed, awk, tar, gzip

# Shell
bash, sh, dash

# 工具链
echo, printf, date, sleep, whoami, pwd
```

#### 3.1.3 ⚠️ 核心禁忌
- 🔥**绝对禁止修改**：这些命令是系统运行基础，篡改会导致系统崩溃
- **误删后果**：删除`ls`会导致无数脚本失效，系统管理瘫痪
- **典型事故**：2017年某云服务商因替换`rm`命令导致数千台服务器无法删除文件

#### 3.1.4 案例深度解析
```bash
# 验证链接关系
ls -ld /bin
# lrwxrwxrwx. 1 root root 7 Nov 15 10:30 /bin -> usr/bin

# 查看命令数量
ls /bin | wc -l
# 输出：约1500个

# 查看命令依赖的库（以ls为例）
ldd /bin/ls
linux-vdso.so.1 =>  (0x00007fffd5d7e000)
libselinux.so.1 => /lib64/libselinux.so.1 (0x00007f5b1a5d5000)
libcap.so.2 => /lib64/libcap.so.2 (0x00007f5b1a5d0000)
libc.so.6 => /lib64/libc.so.6 (0x00007f5b1a200000)
/lib64/ld-linux-x86-64.so.2 (0x00007f5b1a6f8000)

# 🔥 危险演示：不要尝试！
# rm /bin/ls  # 执行后无法使用ls命令，系统管理极度困难
# 恢复方法：救援模式下从RPM包重新安装coreutils
```

---

### 3.2 `/boot` - 启动文件专用区

#### 3.2.1 核心特性
- **作用**：存放**系统启动必需**的文件，包括内核、引导加载程序
- **空间要求**：建议独立分区，大小500MB-1GB
- **文件系统**：必须是ext4（**不支持XFS做/boot**）

#### 3.2.2 默认内容详解
```bash
/boot/
├── grub2/                           # GRUB2引导配置目录
│   ├── grub.cfg                    # 主配置文件（自动生成）
│   ├── grubenv                     # GRUB环境变量
│   ├── fonts/                      # 字体文件
│   └── i386-pc/                    # GRUB模块
├── vmlinuz-3.10.0-1160.el7.x86_64   # Linux内核（压缩镜像）
├── initramfs-3.10.0-1160.el7.x86_64.img  # 初始化RAM磁盘（包含启动脚本和驱动）
├── config-3.10.0-1160.el7.x86_64    # 内核编译配置
└── System.map-3.10.0-1160.el7.x86_64 # 内核符号表（调试用）
```

#### 3.2.3 ⚠️ 核心禁忌（🔥🔥🔥🔥高危）
| 操作            | 后果                   | 修复难度           |
| --------------- | ---------------------- | ------------------ |
| 删除`vmlinuz-*` | 内核丢失，无法启动     | 需救援模式重装内核 |
| 修改`grub.cfg`  | 引导配置错误，启动失败 | 需救援模式重建GRUB |
| 填满`/boot`     | 无法安装新内核         | 清理旧内核         |

#### 3.2.4 案例深度解析
```bash
# 查看当前内核版本
uname -r
# 3.10.0-1160.el7.x86_64

# 查看/boot占用情况
du -sh /boot
# 200MB

# 查看所有内核版本（保留几个？）
rpm -qa kernel
kernel-3.10.0-1160.el7.x86_64
kernel-3.10.0-1160.95.1.el7.x86_64

# ✅ 正确清理旧内核（保留当前和最新2个版本）
package-cleanup --oldkernels --count=2
# 或
yum remove $(rpm -qa kernel | grep -v $(uname -r) | grep -v $(rpm -qa kernel | tail -1))

# 🔥 危险：直接删除内核文件（不要这样做！）
# rm /boot/vmlinuz-3.10.0-1160.el7.x86_64  # 系统无法启动

# grub.cfg损坏修复（救援模式）
chroot /mnt/sysimage
grub2-mkconfig -o /boot/grub2/grub.cfg
grub2-install /dev/sda
```

---

### 3.3 `/dev` - 设备文件目录 ⭐⭐⭐

#### 3.3.1 核心特性
- **作用**：存放**设备文件**，Linux"一切皆文件"哲学的极致体现
- **管理方式**：由udev动态管理，重启后重新生成
- **设备类型**：
  - **块设备(b)**：硬盘、光盘（随机访问）
  - **字符设备(c)**：终端、串口（顺序访问）
  - **主/次设备号**：标识设备类型和实例

#### 3.3.2 第三层核心子目录
```bash
/dev/
├── sda, sdb, sdc              # SATA/SCSI硬盘（块设备）
├── sda1, sda2                 # 分区（块设备）
├── sr0                        # 光盘驱动器（块设备）
├── tty, tty[0-63]            # 虚拟终端（字符设备）
├── pts/                       # 伪终端从设备目录
│   └── 0, 1, 2...            # 每个SSH会话对应一个pts设备
├── null                       # 数据黑洞（丢弃一切写入）
├── zero                       # 无穷零字节源
├── random                     # 随机数生成器（阻塞）
├── urandom                    # 随机数生成器（非阻塞）
├── shm/                       # POSIX共享内存（tmpfs）
└── mapper/                    # LVM设备映射
    ├── centos-root           # 根逻辑卷
    └── centos-swap           # 交换逻辑卷
```

#### 3.3.3 ⚠️ 核心禁忌（🔥🔥🔥🔥🔥高危）
| 操作                          | 后果             | 危险等级 |
| ----------------------------- | ---------------- | -------- |
| `dd if=/dev/zero of=/dev/sda` |**抹除整个硬盘**| 🔥🔥🔥🔥🔥    |
| 误删`/dev/null`               | 系统脚本失效     | 🔥🔥🔥      |
| 向`/dev/sda`写文本            | 破坏文件系统     | 🔥🔥🔥🔥     |
| 手动创建设备文件              | udev管理混乱     | 🔥🔥       |

#### 3.3.4 案例深度解析
```bash
# 查看设备文件类型和权限
ls -l /dev/sda
# brw-rw----. 1 root disk 8, 0 Nov 15 10:30 /dev/sda
# b=块设备, 8=主设备号(块设备), 0=次设备号(第一个设备)

ls -l /dev/tty
# crw-rw-rw-. 1 root tty 5, 0 Nov 15 10:30 /dev/tty
# c=字符设备, 5=主设备号, 0=次设备号

# 查看当前终端设备
tty
# /dev/pts/0

# 利用/dev/zero创建大文件（测试磁盘）
dd if=/dev/zero of=/tmp/test.img bs=1M count=1000
# 1000MB测试文件，用于磁盘性能测试

# 利用/dev/null丢弃不需要的输出
find / -name "*.log" 2>/dev/null  # 错误输出丢弃到黑洞

# 🔥 危险演示：向磁盘设备写入数据（不要尝试！）
# echo "test" > /dev/sda  # 会直接写入硬盘MBR，破坏分区表

# 查看/dev/shm共享内存
df -h /dev/shm
# tmpfs         3.9G     0  3.9G   0% /dev/shm
# 默认大小为物理内存的50%

# LVM设备查看
ls -l /dev/mapper/
# centos-root -> ../dm-0
# centos-swap -> ../dm-1
```

---

### 3.4 `/etc` - 配置文件圣地 ⭐⭐⭐⭐⭐

#### 3.4.1 核心特性
- **作用**：存放**系统级配置文件**，Linux系统的"大脑"
- **重要性**：所有服务的配置、用户信息、启动脚本
- **权限策略**：目录755，配置文件644，敏感文件600

#### 3.4.2 第三层核心配置文件详解

##### **`/etc/passwd`**- 用户账户信息 ⭐⭐⭐
```bash
# 文件格式（7个字段）：
用户名:密码占位符:UID:GID:描述:家目录:Shell

# 示例：
root:x:0:0:root:/root:/bin/bash
bin:x:1:1:bin:/bin:/sbin/nologin
testuser:x:1000:1000:testuser:/home/testuser:/bin/bash

# 权限要求：必须644，否则用户无法登录
ls -l /etc/passwd
# -rw-r--r--. 1 root root 1234 Nov 15 10:30 /etc/passwd

# 案例：修复损坏的passwd文件
# 1. 进入单用户模式
# 2. mount -o remount,rw /
# 3. cp /etc/passwd- /etc/passwd  # 使用备份恢复
```

##### **`/etc/shadow`**- 用户密码（仅root可读）⭐⭐⭐⭐⭐
```bash
# 文件格式（9个字段）：
用户名:加密密码:最后修改时间:最小修改间隔:密码有效期:警告天数:宽限天数:账号失效日期:保留

# 示例：
root:$6$rounds=656000$...:19874:0:99999:7:::
testuser:$6$...:19874:0:99999:7:::

# 权限要求：必须600，否则重大安全漏洞
ls -l /etc/shadow
# -rw-------. 1 root root 987 Nov 15 10:30 /etc/shadow

# 案例：如果权限被改为644
chmod 644 /etc/shadow
# 普通用户可以通过john等工具暴力破解密码哈希
# 修复：立即改为600
chmod 600 /etc/shadow
```

##### **`/etc/fstab`**- 静态文件系统信息（🔥高危）⭐⭐⭐⭐⭐
```bash
# 文件格式（6个字段）：
<设备> <挂载点> <文件系统类型> <选项> <dump备份> <fsck顺序>

# 示例：
UUID=a1b2c3d4-e5f6-7890-1234-56789abcdef0  /                       xfs     defaults        0 0
UUID=3b5a3e3c-d4e5-6f7a-8b9c-0d1e2f3a4b5c  /boot                   xfs     defaults        0 0
UUID=5c6d7e8f-9a0b-1c2d-3e4f-5a6b7c8d9e0f  swap                    swap    defaults        0 0
/dev/sdb1                                  /data                   ext4    defaults        0 2

# 🔥 禁忌：编辑错误会导致无法启动
# 常见错误：
# 1. UUID写错：UUID不存在，启动失败
# 2. 挂载点不存在：目录未创建
# 3. 文件系统类型错误：ext4写成xfs
# 4. 选项错误：defaults写成default

# 案例：修复fstab错误（救援模式）
# 1. 启动进入救援模式（从光盘/USB启动）
# 2. 挂载根分区为读写
mount -o remount,rw /mnt/sysimage
# 3. 编辑fstab
nano /mnt/sysimage/etc/fstab
# 4. 注释掉错误的行或修正UUID
# 5. 重启
reboot
```

##### **`/etc/hosts`**- 静态主机名解析 ⭐⭐
```bash
# 格式：IP地址 主机名 [别名]
127.0.0.1   localhost localhost.localdomain localhost4 localhost4.localdomain4
::1         localhost localhost.localdomain localhost6 localhost6.localdomain6
192.168.1.100 db-server.example.com db-server
192.168.1.101 web-server.example.com web-server

# 优先级：高于DNS解析
# 适用场景：内网固定IP、测试环境、绕过DNS

# 案例：快速切换测试环境
# 修改/etc/hosts将api.example.com指向测试服务器
echo "192.168.1.200 api.example.com" >> /etc/hosts
# 无需等待DNS生效，立即生效
curl api.example.com  # 直接访问测试服务器
```

##### **`/etc/hostname`**- 主机名（CentOS 7+）⭐
```bash
# 内容仅一行：主机名
web01.example.com

# 修改方法（3种）：
# 方法1：hostnamectl（推荐）
hostnamectl set-hostname web01

# 方法2：直接修改文件
echo "web01" > /etc/hostname

# 方法3：nmtui图形界面
nmtui

# 注意：修改后需重启或重新登录生效
# 不影响正在运行的网络服务
```

##### **`/etc/resolv.conf`**- DNS配置 ⭐⭐
```bash
# 格式：
nameserver 8.8.8.8
nameserver 114.114.114.114
search example.com corp.example.com

# 🔥 重要：CentOS 7由NetworkManager管理时，手动修改会被覆盖
# 如需永久生效，应修改NM配置：
nmcli con mod eth0 ipv4.dns "8.8.8.8 114.114.114.114"

# 案例：临时修改DNS测试
echo "nameserver 8.8.8.8" > /etc/resolv.conf
# 立即生效，但重启NetworkManager后失效
```

##### **`/etc/sysconfig/`**- 系统服务配置目录 ⭐⭐
```bash
# 关键子目录：
/etc/sysconfig/
├── network-scripts/      # 传统网络配置（ifcfg-eth0）
├── iptables-config       # iptables配置
├── firewalld             # firewalld配置
├── selinux               # SELinux配置
└── crond                 # cron配置

# 案例：修改静态IP
cat /etc/sysconfig/network-scripts/ifcfg-eth0
DEVICE=eth0
BOOTPROTO=static
ONBOOT=yes
IPADDR=192.168.1.100
NETMASK=255.255.255.0
GATEWAY=192.168.1.1
DNS1=8.8.8.8

# 重启网络
systemctl restart network
```

##### **`/etc/yum.repos.d/`**- YUM仓库配置 ⭐⭐
```bash
# 格式：INI风格
[base]
name=CentOS-$releasever - Base
baseurl=http://mirror.centos.org/centos/$releasever/os/$basearch/
gpgcheck=1
gpgkey=file:///etc/pki/rpm-gpg/RPM-GPG-KEY-CentOS-7

# 案例：添加阿里云镜像源
wget -O /etc/yum.repos.d/CentOS-aliyun.repo http://mirrors.aliyun.com/repo/Centos-7.repo

# 案例：创建本地仓库
cat > /etc/yum.repos.d/local.repo <<EOF
[local]
name=Local Repository
baseurl=file:///mnt/repo
enabled=1
gpgcheck=0
EOF

# 🔥 安全：必须开启gpgcheck=1，防止安装被篡改的包
```

##### **`/etc/systemd/system/`**- Systemd服务目录 ⭐⭐⭐⭐
```bash
# 存放用户自定义服务单元和覆盖配置
/etc/systemd/system/
├── myapp.service                    # 自定义服务
├── nginx.service.d/                 # 覆盖配置目录
│   └── override.conf
└── multi-user.target.wants/         # 开机自启链接
    └── nginx.service -> /usr/lib/systemd/system/nginx.service

# 案例：创建自定义服务
vim /etc/systemd/system/myapp.service
[Unit]
Description=My Application
After=network.target

[Service]
Type=simple
User=appuser
ExecStart=/usr/local/myapp/start.sh
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target

# 重载配置并启动
systemctl daemon-reload
systemctl enable --now myapp.service
systemctl status myapp.service
```

##### **`/etc/ssh/`**- SSH服务配置 ⭐⭐⭐⭐⭐
```bash
/etc/ssh/
├── sshd_config          # SSH服务端配置（最重要）
├── ssh_config           # SSH客户端配置
├── ssh_host_rsa_key     # 主机RSA私钥（600权限）
├── ssh_host_rsa_key.pub # 主机RSA公钥
├── ssh_host_ecdsa_key   # ECDSA私钥
└── moduli               # DH密钥交换参数

# 安全加固最佳实践：
# 1. 修改默认端口
sed -i 's/#Port 22/Port 2222/' /etc/ssh/sshd_config

# 2. 禁用root登录
sed -i 's/#PermitRootLogin yes/PermitRootLogin no/' /etc/ssh/sshd_config

# 3. 禁用密码登录，仅密钥认证
sed -i 's/#PasswordAuthentication yes/PasswordAuthentication no/' /etc/ssh/sshd_config

# 重启SSH服务
systemctl restart sshd

# 🔥 注意：修改前务必保持当前会话不断开，测试新配置
sshd -t  # 测试配置语法
# 新开终端测试连接：ssh -p 2222 user@localhost
```

##### **`/etc/logrotate.d/`**- 日志轮转配置 ⭐⭐
```bash
# 防止日志占满磁盘
cat /etc/logrotate.d/nginx
/var/log/nginx/*.log {
    daily               # 每天轮转
    missingok           # 文件不存在不报错
    rotate 30           # 保留30份
    compress            # 压缩旧日志
    delaycompress       # 延迟一天压缩
    notifempty          # 空文件不轮转
    create 640 nginx nginx  # 新文件权限
    postrotate
        # 轮转后重新打开日志
        /bin/kill -USR1 `cat /run/nginx.pid 2>/dev/null` 2>/dev/null || true
    endscript
}

# 测试配置
logrotate -d /etc/logrotate.d/nginx  # 调试模式
logrotate -f /etc/logrotate.d/nginx  # 强制轮转
```

##### **`/etc/sudoers.d/`**- sudo权限配置（推荐方式）⭐⭐⭐
```bash
# 替代直接编辑/etc/sudoers，更安全
# 每个用户/组一个独立文件

# 案例：给devuser免密码sudo权限
echo "devuser ALL=(ALL) NOPASSWD:ALL" > /etc/sudoers.d/devuser
chmod 440 /etc/sudoers.d/devuser  # 必须440权限！

# 案例：仅允许特定命令
echo "opsuser ALL=(ALL) /usr/bin/systemctl restart nginx, /usr/bin/systemctl status nginx" > /etc/sudoers.d/opsuser

# 🔥 必须使用visudo检查语法
visudo -c -f /etc/sudoers.d/devuser
```

##### **`/etc/profile.d/`**- 环境变量脚本 ⭐⭐
```bash
# 存放以.sh结尾的脚本，登录时自动执行
# 用于设置PATH、别名等

# 案例：为所有用户添加JAVA_HOME
cat > /etc/profile.d/java.sh <<EOF
export JAVA_HOME=/usr/java/jdk1.8.0_361
export PATH=$JAVA_HOME/bin:$PATH
EOF
chmod +x /etc/profile.d/java.sh

# 立即生效
source /etc/profile
```

---

### 3.5 `/home` - 用户家目录大本营

#### 3.5.1 核心特性
- **作用**：存放**普通用户**的个人数据和配置文件
- **权限**：家目录本身755，用户子目录700
- **磁盘规划**：**强烈建议独立分区**，用户数据与系统分离
- **配额管理**：使用`quota`限制用户磁盘使用

#### 3.5.2 第三层结构
```bash
/home/
├── alice/
│   ├── Desktop/          # 桌面（图形环境）
│   ├── Documents/        # 文档
│   ├── Downloads/        # 下载
│   ├── .bashrc           # bash配置（从/etc/skel复制）
│   ├── .bash_history     # 命令历史
│   ├── .ssh/             # SSH配置
│   │   ├── id_rsa        # 私钥（600权限）
│   │   ├── id_rsa.pub    # 公钥
│   │   └── authorized_keys  # 授权公钥
│   └── .local/           # 用户级应用数据
├── bob/
└── charlie/
```

#### 3.5.3 `/etc/skel` - 家目录模板
```bash
# 创建新用户时，自动复制/etc/skel下的文件到用户家目录
ls -la /etc/skel/
# -rw-r--r--. 1 root root  231 .bashrc
# -rw-r--r--. 1 root root  193 .bash_profile
# -rw-r--r--. 1 root root   18 .bash_logout

# 案例：自定义用户默认配置
# 1. 在/etc/skel添加公司标准配置
cp /opt/corp/.bash_aliases /etc/skel/
# 2. 创建新用户自动获得该配置
useradd newuser
ls /home/newuser/.bash_aliases  # 已存在
```

#### 3.5.4 案例深度解析
```bash
# ✅ 正确：创建用户并指定家目录
useradd -m -d /home/devuser devuser  # -m创建家目录，-d指定路径

# 🔥 危险：删除用户但保留家目录
userdel devuser  # 家目录残留，后续创建同名用户会冲突

# ✅ 正确：彻底删除用户和家目录
userdel -r devuser  # -r同时删除家目录和邮件

# 设置磁盘配额（需先启用quota）
# 1. 修改/etc/fstab，在/home分区添加usrquota,grpquota
UUID=xxx /home xfs defaults,usrquota,grpquota 0 0

# 2. 重新挂载
mount -o remount /home

# 3. 创建配额数据库
quotacheck -cug /home

# 4. 启用配额
quotaon /home

# 5. 设置用户配额（软限制10G，硬限制12G）
setquota -u devuser 0 10240M 0 0 /home
setquota -u devuser 0 12288M 0 0 /home

# 6. 查看配额
quota -u devuser
# Disk quotas for user devuser (uid 1000):
# Filesystem  blocks   quota   limit   grace   files   quota   limit   grace
# /dev/sda3     2048  10485760 12582960           150       0       0

# 备份所有用户数据（生产环境必备）
tar -czf /backup/home-$(date +%Y%m%d).tar.gz /home/
# 排除临时文件和缓存
tar -czf /backup/home-$(date +%Y%m%d).tar.gz --exclude='*/.cache/*' /home/
```

---

### 3.6 `/lib` → `/usr/lib` 和 `/lib64` → `/usr/lib64` - 系统库文件

#### 3.6.1 核心特性
- **作用**：存放**系统程序**共享的动态链接库
- **关键文件**：
  - `libc.so.6`：C标准库（**几乎所有程序都依赖**）
  - `libpthread.so.0`：线程库
  - `libm.so.6`：数学库
  - `ld-linux-x86-64.so.2`：动态链接器

#### 3.6.2 第三层结构
```bash
/lib/modules/                          # 内核模块（按版本）
└── 3.10.0-1160.el7.x86_64/
    ├── kernel/drivers/               # 硬件驱动
    │   ├── net/                      # 网卡驱动
    │   ├── scsi/                     # SCSI驱动
    │   └── usb/                      # USB驱动
    ├── kernel/fs/                    # 文件系统模块
    │   ├── ext4/
    │   ├── xfs/
    │   └── nfs/
    ├── kernel/net/                   # 网络协议模块
    └── modules.dep                   # 模块依赖关系

/lib64/
├── libc.so.6                        # C标准库（ldd显示几乎所有程序依赖）
├── libssl.so.10                     # OpenSSL库
├── libcrypto.so.10                  # 加密库
├── libselinux.so.1                  # SELinux库
└── libpam.so.0                      # 认证模块
```

#### 3.6.3 ⚠️ 核心禁忌（🔥🔥🔥🔥🔥高危）
| 操作               | 后果                 | 修复难度            |
| ------------------ | -------------------- | ------------------- |
| 删除`libc.so.6`    |**所有程序无法执行**| 需救援模式重装glibc |
| 替换`libssl.so.10` | 所有加密功能失效     | 需从RPM包恢复       |
| 修改库文件权限     | 程序无法加载库       | 需救援模式修复      |

#### 3.6.4 案例深度解析
```bash
# 查看程序依赖的库
ldd /bin/bash
linux-vdso.so.1 =>  (0x00007fff3b5fe000)
libtinfo.so.5 => /lib64/libtinfo.so.5 (0x00007f5b1a3a8000)
libdl.so.2 => /lib64/libdl.so.2 (0x00007f5b1a3a0000)
libc.so.6 => /lib64/libc.so.6 (0x00007f5b1a000000)
/lib64/ld-linux-x86-64.so.2 (0x00007f5b1a5d0000)

# 查找库文件
locate libssl.so
find /lib64 -name "libssl.so*"

# 库缓存（ldconfig管理）
ldconfig -p | grep libssl
# 873 libs found in cache `/etc/ld.so.cache`
# libssl.so.10 (libc6,x86-64) => /lib64/libssl.so.10

# 🔥 事故恢复：误删libc.so.6
# 症状：所有命令报错"error while loading shared libraries: libc.so.6: cannot open shared object file"
# 修复步骤：
# 1. 从Live CD启动进入救援模式
# 2. 挂载原系统
mount /dev/mapper/centos-root /mnt/sysimage
mount /dev/sda1 /mnt/sysimage/boot
chroot /mnt/sysimage
# 3. 重装glibc包（从ISO或网络）
rpm -ivh --force glibc-2.17-326.el7_9.x86_64.rpm
# 4. 重建库缓存
ldconfig
# 5. 重启
exit
reboot
```

---

### 3.7 `/mnt` vs `/media` - 挂载点对比

| 目录     | 用途                 | 管理方式           | 典型场景                |
| -------- | -------------------- | ------------------ | ----------------------- |
| `/mnt`   | 手动挂载临时文件系统 | 系统管理员手动管理 | 测试新硬盘、临时NFS挂载 |
| `/media` | 自动挂载可移动媒体   | udev/hal自动挂载   | U盘、光盘的自动挂载     |

#### 3.7.1 `/mnt` 实践案例
```bash
# 挂载NFS共享（生产环境常用）
mkdir -p /mnt/nfs/prod-data
mount -t nfs 192.168.1.100:/data/prod /mnt/nfs/prod-data
# 添加到fstab实现开机挂载
echo "192.168.1.100:/data/prod /mnt/nfs/prod-data nfs defaults 0 0" >> /etc/fstab

# 挂载USB设备
lsblk  # 查看USB设备名（如sdb1）
mkdir /mnt/usb
mount /dev/sdb1 /mnt/usb
# 如果是NTFS格式，需安装ntfs-3g
mount -t ntfs-3g /dev/sdb1 /mnt/usb
```

#### 3.7.2 `/media` 实践案例
```bash
# 现代CentOS 7桌面环境自动挂载到/run/media/用户名/
# 插入U盘后自动创建
ls /run/media/alice/
# Kingston_USB/

# 手动挂载到/media（传统方式）
mount /dev/sr0 /media/cdrom
```

---

### 3.8 `/opt` - 第三方软件独立王国

#### 3.8.1 核心特性
- **作用**：存放**大型独立软件**，如Oracle、WebLogic、第三方应用
- **结构特点**：每个软件一个子目录，自给自足
- **vs `/usr/local`**：
  - `/opt`：完整独立软件包，包含所有文件
  - `/usr/local`：用户自行编译的软件，符合FHS标准

#### 3.8.2 第三层结构
```bash
/opt/
├── myapp/                 # 应用1
│   ├── bin/              # 可执行文件
│   ├── lib/              # 库文件
│   ├── etc/              # 配置文件
│   ├── log/              # 日志
│   └── data/             # 数据
├── oracle/               # Oracle数据库
│   └── product/
│       └── 19.0.0/
│           └── dbhome_1/
│               ├── bin/
│               ├── lib/
│               └── network/
└── mysql/                # MySQL（也可放这里）
    └── mysql-8.0/
        ├── bin/
        └── lib/
```

#### 3.8.3 案例深度解析
```bash
# 安装大型软件到/opt
tar -xzf myapp-2.0.tar.gz -C /opt/
ln -s /opt/myapp-2.0 /opt/myapp  # 创建软链接便于升级

# 添加环境变量（创建profile.d脚本）
cat > /etc/profile.d/myapp.sh <<EOF
export MYAPP_HOME=/opt/myapp
export PATH=\$MYAPP_HOME/bin:\$PATH
export LD_LIBRARY_PATH=\$MYAPP_HOME/lib:\$LD_LIBRARY_PATH
EOF

# 使配置生效
source /etc/profile.d/myapp.sh

# 验证
which myapp
# /opt/myapp/bin/myapp

# 备份（生产环境）
tar -czf /backup/opt-myapp-$(date +%Y%m%d).tar.gz /opt/myapp/

# 🔥 注意：/opt通常需要独立大分区，建议50GB+
```

---

### 3.9 `/proc` - 虚拟内核文件系统 ⭐⭐⭐⭐⭐

#### 3.9.1 核心特性
- **作用**：**内存中的虚拟文件系统**，提供内核和进程运行时信息
- **特点**：
  - 不是真实磁盘，重启后清空
  - 只读为主，部分可写（用于调优）
  - 权限由内核动态控制

#### 3.9.2 第三层核心子目录

##### **`/proc/cpuinfo`**- CPU详细信息
```bash
cat /proc/cpuinfo
processor       : 0               # CPU编号
vendor_id       : GenuineIntel    # 厂商
model name      : Intel(R) Xeon(R) CPU E5-2670 v3 @ 2.30GHz
cpu MHz         : 2300.000
cache size      : 30720 KB
cpu cores       : 12              # 核心数
flags           : fpu vme de pse tsc msr pae mce cx8 apic sep mtrr ...

# 实用案例：获取CPU核心数
grep -c ^processor /proc/cpuinfo
# 24（逻辑核心数）

grep ^cpu\ cores /proc/cpuinfo | head -1
# cpu cores       : 12（物理核心数）

# 计算总线程数（逻辑核心数）
nproc
# 24
```

##### **`/proc/meminfo`**- 内存详情
```bash
cat /proc/meminfo
MemTotal:        8000000 kB   # 总内存
MemFree:         1200000 kB   # 空闲内存
MemAvailable:    5200000 kB   # 可用内存（包含缓存）
Buffers:          150000 kB
Cached:          3500000 kB
SwapTotal:       4194304 kB   # 交换分区
SwapFree:        4000000 kB
...

# 实用案例：内存使用率脚本
#!/bin/bash
TOTAL=$(grep MemTotal /proc/meminfo | awk '{print $2}')
FREE=$(grep MemAvailable /proc/meminfo | awk '{print $2}')
USED=$((TOTAL - FREE))
USAGE=$((USED * 100 / TOTAL))
echo "Memory Usage: ${USAGE}%"

# 99%以上告警
if [ $USAGE -gt 90 ]; then
    echo "WARNING: Memory usage is high!"
fi
```

##### **`/proc/<PID>/` 目录**- 进程信息宝库 ⭐⭐⭐⭐⭐
```bash
# 每个进程一个目录，以PID命名
ls -d /proc/[0-9]*/ | head -5
/proc/1/    # init进程（systemd）
/proc/2/    # kthreadd
/proc/3/    # rcu_gp
...

# 关键文件：
/proc/1234/cmdline    # 启动命令（以\0分隔）
/proc/1234/status     # 进程状态（Name, State, PPID等）
/proc/1234/environ    # 环境变量
/proc/1234/fd/        # 文件描述符（软链接）
/proc/1234/io         # I/O统计
/proc/1234/limits     # 资源限制
/proc/1234/task/      # 线程信息

# 实用案例：查看进程打开的文件
ls -l /proc/$$/fd
# lrwx------. 1 root root 64 Nov 15 10:30 0 -> /dev/pts/0
# lrwx------. 1 root root 64 Nov 15 10:30 1 -> /dev/pts/0
# lrwx------. 1 root root 64 Nov 15 10:30 2 -> /dev/pts/0

# 查看进程启动命令（替换\0为空格）
cat /proc/1/cmdline | tr '\0' ' '
# /usr/lib/systemd/systemd --switched-root --system --deserialize 22

# 查看进程环境变量
cat /proc/1234/environ | tr '\0' '\n' | grep PATH
# PATH=/usr/local/sbin:/usr/sbin:/sbin:/usr/local/bin:/usr/bin:/bin
```

##### **`/proc/sys/`**- 内核参数调优 ⭐⭐⭐⭐⭐
```bash
# 可写的内核参数，实时生效
# 相当于sysctl命令的直接接口

/proc/sys/
├── vm/                     # 虚拟内存和交换
│   ├── swappiness         # 交换倾向（0-100）
│   └── dirty_ratio        # 脏页比例
├── net/                    # 网络参数
│   └── ipv4/
│       ├── ip_forward     # IP转发开关
│       ├── tcp_syncookies # SYN Cookies
│       └── tcp_max_syn_backlog
└── kernel/
    ├── panic              # 内核恐慌后重启
    └── print_kern_info    # 内核信息打印

# 案例：开启IP转发（临时）
echo 1 > /proc/sys/net/ipv4/ip_forward
# 或
sysctl -w net.ipv4.ip_forward=1

# 永久生效需写入/etc/sysctl.conf
echo "net.ipv4.ip_forward = 1" >> /etc/sysctl.conf
sysctl -p

# 案例：调整swap使用倾向（0=尽量不用swap，100=积极使用）
echo 10 > /proc/sys/vm/swappiness
# 内存充足的服务器建议设为10，数据库服务器可设为0

# 查看所有可调整参数
sysctl -a | wc -l  # 约2000个参数
```

##### **`/proc中断点续传`**
```bash
# /proc目录也可以用于进程间通信
# 例如，通过/proc/sys/vm/drop_caches清理缓存

# 案例：手动清理缓存（生产环境慎用）
sync  # 先同步数据到磁盘
echo 1 > /proc/sys/vm/drop_caches  # 清理页缓存
echo 2 > /proc/sys/vm/drop_caches  # 清理dentries和inodes
echo 3 > /proc/sys/vm/drop_caches  # 清理所有缓存

# 🔥 警告：清理缓存会导致I/O飙升，生产环境不要随意执行
```

---

### 3.10 `/root` - root用户家目录 ⭐⭐⭐⭐

#### 3.10.1 核心特性
- **权限**：`550`或`700`，**严格禁止其他用户访问**
- **vs `/home`**：
  - 系统管理员专用
  - 通常独立分区（安全考虑）
  - 包含管理员脚本、密钥等敏感信息

#### 3.10.2 第三层结构
```bash
/root/
├── .bashrc              # root的bash配置
├── .bash_history        # 命令历史（敏感！）
├── .ssh/
│   ├── id_rsa          # root私钥（危险，建议不用）
│   ├── id_rsa.pub
│   └── authorized_keys # 授权登录公钥
├── .vimrc              # vim配置
├── scripts/            # 管理脚本目录
│   ├── backup.sh
│   ├── monitor.sh
│   └── deploy.sh
└── backups/            # 系统备份
    ├── etc-20231115.tar.gz
    └── mysql-20231115.sql
```

#### 3.10.3 安全最佳实践
```bash
# 1. 限制root家目录权限（默认已足够严格）
chmod 550 /root

# 2. 不要通过SSH密钥以root身份登录（使用普通用户+sudo）
# 在/etc/ssh/sshd_config中设置PermitRootLogin no

# 3. 敏感文件加密存储
# 使用GPG加密备份文件
gpg -c /root/backups/mysql.sql  # 会提示输入密码

# 4. 定期清理bash历史
# 在.bashrc中添加：unset HISTFILE  # 不保存历史
# 或：export HISTSIZE=1000  # 限制历史条数

# 5. 审计root操作
# 启用auditd审计root命令
auditctl -w /root -p rwxa -k root_access
```

---

### 3.11 `/run` - 运行时变量数据

#### 3.11.1 核心特性
- **文件系统**：tmpfs（内存存储），重启清空
- **作用**：存放进程PID文件、套接字、锁文件等运行时数据
- **替代**：旧的`/var/run`（现在是指向/run的链接）

#### 3.11.2 第三层结构
```bash
/run/
├── systemd/                     # systemd运行时数据
│   ├── system/                 # 系统服务状态
│   └── user/                   # 用户会话状态
├── log/journal/                # journald日志链接
├── lock/                       # 锁文件
│   └── subsys/                # 子系统锁
├── user/                       # 用户运行时数据
│   ├── 0/                      # root用户
│   │   └── systemd/
│   └── 1000/                   # UID=1000的用户
│       └── systemd/
├── sshd.pid                    # SSHD进程ID
├── docker.sock                 # Docker套接字
└── mysql/                      # MySQL运行时数据
    └── mysqld.pid
```

#### 3.11.3 案例解析
```bash
# 查看PID文件
cat /run/sshd.pid
# 1234

# 查看用户会话数据
ls /run/user/$UID/
# systemd/  dconf/  keyring/  gvfs/

# 🔥 注意：/run内容重启后丢失，不要存放持久数据
# 错误示例：将日志指向/run/myapp.log

# 正确：使用/var/log存放持久日志
```

---

### 3.12 `/sbin` → `/usr/sbin` - 系统管理命令

#### 3.12.1 核心特性
- **作用**：**仅root**可用的系统管理命令
- **链接关系**：CentOS 7中`/sbin`是`/usr/sbin`的符号链接
- **单用户模式**：系统修复时只有`/sbin`可用

#### 3.12.2 默认内容分类
```bash
# 磁盘管理
fdisk, gdisk, parted, mkfs.xfs, mkfs.ext4, fsck, e2fsck

# 网络管理
ifconfig(过时), ip, route, iptables, firewall-cmd, nmcli

# 系统控制
reboot, halt, poweroff, shutdown, init, telinit

# 内核模块
insmod, rmmod, modprobe, lsmod

# 系统信息
dmesg, lspci, lsusb, dmidecode
```

#### 3.12.3 案例深度解析
```bash
# 查看链接关系
ls -ld /sbin
# lrwxrwxrwx. 1 root root 8 Nov 15 10:30 /sbin -> usr/sbin

# 普通用户无法执行大部分命令
which reboot  # /usr/sbin/reboot
reboot        # 需要sudo或root权限

# 查看init进程信息（PID 1）
ls -l /proc/1/exe
# lrwxrwxrwx. 1 root root 0 Dec  1 10:33 /proc/1/exe -> /usr/lib/systemd/systemd

# 🔥 单用户模式修复系统
# 开机时编辑GRUB，在linux16行末尾添加init=/bin/bash
# 系统启动后只有/bin可用，没有网络，用于紧急修复
# mount -o remount,rw /
# passwd  # 修改密码
# exec /sbin/init  # 恢复正常启动
```

---

### 3.13 `/srv` - 服务数据目录

#### 3.13.1 核心特性
- **作用**：存放**服务提供的数据**（Web、FTP等）
- **vs `/var`**：详细对比

| 目录   | 用途           | 数据流向             | 示例                     |
| ------ | -------------- | -------------------- | ------------------------ |
| `/srv` | 服务提供的数据 |**向外**（对外服务） | Web站点文件、FTP下载资源 |
| `/var` | 服务产生的数据 |**向内**（日志缓存） | 日志、缓存、队列         |

#### 3.13.2 第三层结构
```bash
/srv/
├── www/                 # Web服务器数据
│   ├── html/           # HTML文档根目录（替代/var/www/html）
│   ├── cgi-bin/        # CGI脚本
│   └── assets/         # 静态资源
├── ftp/                 # FTP服务器数据
│   ├── pub/            # 公共下载区（匿名访问）
│   └── upload/         # 上传区（需权限）
└── samba/               # Samba共享
    └── share/          # 共享目录
```

#### 3.13.3 案例深度解析
```bash
# 配置Apache使用/srv/www
mkdir -p /srv/www/html
chown -R apache:apache /srv/www
chmod -R 755 /srv/www

# 修改Apache主配置
vim /etc/httpd/conf/httpd.conf
DocumentRoot "/srv/www/html"
<Directory "/srv/www/html">
    Options Indexes FollowSymLinks
    AllowOverride None
    Require all granted
</Directory>

# 重启Apache
systemctl restart httpd

# 🔥 权限安全
# 对于/srv/www/upload目录，应限制写入权限
chown apache:apache /srv/www/upload
chmod 775 /srv/www/upload  # 允许同组写入
setfacl -m u:alice:rwx /srv/www/upload  # 给特定用户权限
```

---

### 3.14 `/sys` - 虚拟内核文件系统（现代化/proc）

#### 3.14.1 核心特性
- **作用**：提供**更结构化**的内核数据接口
- **文件系统**：sysfs，按设备层次组织
- **vs `/proc`**：
  - `/proc`：进程和内核运行时信息
  - `/sys`：设备和驱动层次结构

#### 3.14.2 第三层结构
```bash
/sys/
├── class/               # 按设备类型组织
│   ├── net/            # 网络接口
│   │   ├── eth0/
│   │   │   ├── address      # MAC地址
│   │   │   ├── carrier      # 连接状态（1=已连接）
│   │   │   ├── mtu          # MTU大小
│   │   │   └── speed        # 协商速度
│   │   └── lo/
│   ├── block/          # 块设备
│   │   ├── sda/
│   │   │   ├── size         # 扇区数
│   │   │   └── queue/
│   │   └── sdb/
│   ├── usb/            # USB设备
│   └── scsi/           # SCSI设备
├── bus/                # 总线类型
│   ├── pci/
│   └── usb/
├── devices/            # 物理设备树
│   └── pci0000:00/
├── module/             # 加载的内核模块
│   └── e1000/
│       └── parameters/    # 模块参数
└── kernel/             # 内核配置
    └── mm/             # 内存管理
        └── transparent_hugepage/
            └── enabled  # 透明大页开关
```

#### 3.14.3 案例深度解析
```bash
# 查看网卡MAC地址
cat /sys/class/net/eth0/address
# 00:0c:29:8e:8e:8e

# 查看网卡连接状态
cat /sys/class/net/eth0/carrier
# 1  (0=未连接，1=已连接)

# 查看块设备大小（扇区数）
cat /sys/class/block/sda/size
# 104857600
# 实际大小 = 104857600 * 512 / 1024^3 = 50GB

# 动态调整内核参数（无需重启）
echo "never" > /sys/kernel/mm/transparent_hugepage/enabled
# never:禁用, always:启用, madvise:仅建议

# 查看USB设备信息
ls /sys/bus/usb/devices/
# 1-0:1.0  2-0:1.0  3-0:1.0  3-1  3-1:1.0

# 查看USB设备速度
cat /sys/bus/usb/devices/3-1/speed
# 480  (USB 2.0 HighSpeed)

# 查看内核模块参数
cat /sys/module/e1000/parameters/copybreak
# 256

# 修改模块参数（临时）
echo 512 > /sys/module/e1000/parameters/copybreak

# 🔥 注意：/sys参数修改立即生效，但重启后丢失
# 永久生效需写入/etc/rc.local或udev规则
```

---

### 3.15 `/tmp` - 临时文件

#### 3.15.1 核心特性
- **作用**：存放**临时文件**，所有用户可写
- **文件系统**：tmpfs（通常挂载到内存）
- **权限**：`1777`（`rwxrwxrwt`）- 粘滞位（t）防止用户删除他人文件

#### 3.15.2 vs `/var/tmp`
| 目录       | 生命周期 | 存储位置    | 适用场景       |
| ---------- | -------- | ----------- | -------------- |
| `/tmp`     | 重启清空 | 内存(tmpfs) | 短期临时文件   |
| `/var/tmp` | 重启保留 | 磁盘        | 较长期临时文件 |

#### 3.15.3 ⚠️ 安全注意
- 🔥**粘滞位（t）**：`/tmp`权限必须为`1777`
- **定期清理**：CentOS 7默认`systemd-tmpfiles`每天清理10天前的文件
- **敏感文件**：不要在`/tmp`存放密码等敏感信息（全局可读）
- **竞争条件**：`/tmp`下创建文件需使用原子操作，防止符号链接攻击

#### 3.15.4 案例深度解析
```bash
# 查看正确的/tmp权限
ls -ld /tmp
# drwxrwxrwt. 11 root root 4096 Nov 15 17:30 /tmp
# 注意最后的t！

# 粘滞位的作用演示
# alice在/tmp创建文件
su - alice -c "touch /tmp/alice-file"
ls -l /tmp/alice-file
# -rw-rw-r--. 1 alice alice 0 Nov 15 17:30 /tmp/alice-file

# bob尝试删除alice的文件（即使有写权限也会失败）
su - bob -c "rm /tmp/alice-file"
# rm: cannot remove ‘/tmp/alice-file’: Operation not permitted

# 安全创建临时文件（避免竞争条件）
mktemp /tmp/myapp.XXXXXXXX
# /tmp/myapp.3k7aB9aZ

# 查看tmpfiles定时清理配置
cat /usr/lib/tmpfiles.d/tmp.conf
# q /tmp 1777 root root 10d  # 10天清理
# q /var/tmp 1777 root root 30d # 30天清理

# 手动触发清理
systemd-tmpfiles --clean
```

---

### 3.16 `/usr` - 用户应用程序和数据 ⭐⭐⭐⭐

#### 3.16.1 核心特性
- **作用**：**次要层级**，存放用户级程序和数据
- **vs `/`**：系统启动必需的核心文件在`/`，`/usr`可独立分区，甚至网络挂载
- **挂载选项**：可只读挂载（安全加固）

#### 3.16.2 第三层庞大结构
```bash
/usr/
├── bin/              # 用户命令（约2000+个）
├── sbin/             # 系统管理命令
├── lib/              # 库文件
├── lib64/            # 64位库
├── include/          # C/C++头文件
├── src/              # 源代码
│   └── kernels/      # 内核源码
├── local/            # 本地编译软件（推荐）⭐⭐⭐
│   ├── bin/         # 本地命令
│   ├── lib/         # 本地库
│   ├── etc/         # 本地配置
│   └── share/       # 本地共享数据
└── share/            # 架构无关共享数据
    ├── doc/         # 软件文档
    ├── man/         # 手册页
    ├── zoneinfo/    # 时区数据库
    ├── icons/       # 图标
    └── locale/      # 本地化信息
```

#### 3.16.3 `/usr/local` - 本地编译软件最佳实践 ⭐⭐⭐
```bash
# 编译安装软件到/usr/local
wget https://nginx.org/download/nginx-1.24.0.tar.gz
tar -xzf nginx-1.24.0.tar.gz
cd nginx-1.24.0
./configure --prefix=/usr/local/nginx-1.24.0 \
            --with-http_ssl_module \
            --with-http_v2_module
make && make install

# 创建软链接便于版本管理
ln -s /usr/local/nginx-1.24.0 /usr/local/nginx

# 添加PATH
echo 'export PATH="/usr/local/nginx/sbin:$PATH"' > /etc/profile.d/nginx.sh

# 升级时只需更改软链接
ln -sf /usr/local/nginx-1.25.0 /usr/local/nginx

# 🔥 优势：与系统包管理隔离，不会yum update冲突
```

#### 3.16.4 案例深度解析
```bash
# 查看手册页存储位置
man -w ls
# /usr/share/man/man1/ls.1.gz

# 查看时区文件
ls /usr/share/zoneinfo/Asia/Shanghai
file /usr/share/zoneinfo/Asia/Shanghai

# 查看所有可用locale
ls /usr/share/locale/ | head -10

# 查看已安装软件的文档
ls /usr/share/doc/nginx-1.20.1/
# CHANGES  README  LICENSE

# 查找某个命令的多个版本
ls /usr/bin/python*
# python  python2  python2.7  python3  python3.6

# 查看真实路径
readlink -f /usr/bin/python
# /usr/bin/python2.7
```

---

### 3.17 `/var` - 可变数据目录 ⭐⭐⭐⭐⭐

#### 3.17.1 核心特性
- **作用**：存放**经常变化**的数据（日志、缓存、邮件、队列）
- **容量特点**：持续增长，需要监控
- **分区建议**：**强烈建议独立分区**（20-50GB）

#### 3.17.2 第三层核心子目录详解

##### **`/var/log/`**- 日志文件仓库 ⭐⭐⭐⭐⭐
```bash
/var/log/
├── messages          # 系统通用日志（rsyslog）
├── secure            # 安全日志（SSH登录等）
├── cron              # 定时任务日志
├── dmesg             # 内核启动日志
├── boot.log          # 系统启动日志
├── yum.log           # 软件包操作日志
├── maillog           # 邮件日志
├── wtmp              # 登录历史（二进制）
├── btmp              # 失败登录尝试（二进制）
├── lastlog           # 最近登录信息（二进制）
├── audit/            # auditd审计日志（安全）
│   └── audit.log
├── httpd/            # Apache日志
│   ├── access_log
│   └── error_log
├── nginx/            # Nginx日志
├── mysql/            # MySQL日志
└── journal/          # systemd日志（二进制）
    └── ...
```

**日志轮转机制**：
```bash
# logrotate配置（每天执行）
cat /etc/cron.daily/logrotate

# 日志轮转策略
cat /etc/logrotate.conf
# weekly                    # 默认每周轮转
# rotate 4                  # 保留4份
# create                    # 创建新文件
# dateext                   # 使用日期后缀
# compress                  # 压缩旧日志

# 查看日志大小
du -sh /var/log/*
# 1.2M    /var/log/messages
# 500K    /var/log/secure
# 2.0G    /var/log/httpd/access_log  # 🔥 需要轮转！

# 手动轮转
logrotate -f /etc/logrotate.d/httpd
```

**日志分析实战**：
```bash
# 实时监控日志
tail -f /var/log/messages

# 查看SSH失败登录
grep "Failed password" /var/log/secure | tail -10

# 统计IP访问次数
cut -d' ' -f1 /var/log/httpd/access_log | sort | uniq -c | sort -nr | head -20

# 查看最近登录的5个用户
last -n 5

# 查看登录失败记录
lastb -n 10

# 查看所有日志中的错误
grep -i error /var/log/messages | tail -50

# 🔥 安全：日志被清空检测
# 检查日志大小异常
find /var/log -type f -size +100M -exec ls -lh {} \;
# 检查inode占用
df -i /var
```

##### **`/var/lib/`**- 应用状态数据（极其重要！）⭐⭐⭐⭐⭐
```bash
/var/lib/
├── rpm/                # RPM数据库（损坏则yum无法工作）🔥
│   ├── Packages       # 主数据库文件
│   └── Name           # 索引
├── yum/                # Yum缓存和状态
│   ├── history        # 操作历史
│   └── repos/         # 仓库元数据
├── mysql/              # MySQL/MariaDB数据文件（必须备份）🔥
│   ├── ibdata1        # InnoDB系统表空间
│   ├── ib_logfile0    # InnoDB日志
│   └── mysql/         # 系统数据库
├── docker/             # Docker持久化数据（体积大）
│   ├── image/         # 镜像层
│   ├── containers/    # 容器数据
│   └── volumes/       # 命名卷
├── systemd/            # systemd状态
├── NetworkManager/     # 网络状态
└── rpm-state/          # RPM状态
```

**关键数据库保护**：
```bash
# RPM数据库损坏修复（症状：yum/rpm命令卡死或报错）
# 1. 备份当前数据库
cp -a /var/lib/rpm /var/lib/rpm.bak

# 2. 删除损坏的缓存
rm -f /var/lib/rpm/__db*  # Berkley DB缓存

# 3. 重建数据库
rpm --rebuilddb

# 4. 验证
rpm -qa | head -10

# 🔥 预防措施：定期备份/var/lib/rpm
tar -czf /backup/rpm-db-$(date +%Y%m%d).tar.gz /var/lib/rpm

# MySQL数据备份（生产环境）
# 物理备份（停机或锁定）
systemctl stop mysql
tar -czf /backup/mysql-$(date +%Y%m%d).tar.gz /var/lib/mysql/
systemctl start mysql

# 逻辑备份（在线）
mysqldump --all-databases --single-transaction --quick | gzip > /backup/mysql-$(date +%Y%m%d).sql.gz
```

##### **`/var/spool/`**- 任务队列
```bash
/var/spool/
├── cron/                # 用户cron任务
│   ├── alice           # alice的crontab
│   └── bob
├── mail/                # 用户邮件（传统）
│   ├── root
│   └── alice
├── cups/                # 打印队列
└── lpd/                 # 行打印机队列

# 示例：查看用户的cron任务
cat /var/spool/cron/alice
# * * * * * /home/alice/bin/monitor.sh

# 注意：不要直接编辑，使用crontab -e
crontab -u alice -e
```

##### **`/var/cache/`**- 应用缓存
```bash
/var/cache/
├── yum/                 # Yum缓存（可清理）
│   └── x86_64/7/
│       ├── base/
│       └── epel/
├── dnf/                 # DNF缓存
└── httpd/               # Apache缓存

# 清理缓存
yum clean all
# 清理后空间释放
du -sh /var/cache/yum/
```

##### **`/var/tmp/`**- 持久临时文件
```bash
# 与/tmp区别：重启不清理，适合存放较长期临时文件

# 使用场景：
# 1. 大型编译临时文件
# 2. 需要跨重启的临时数据

# 🔥 权限同样应为1777
ls -ld /var/tmp
# drwxrwxrwt. 3 root root 4096 Nov 15 10:30 /var/tmp

# 清理策略（通常30天）
cat /usr/lib/tmpfiles.d/tmp.conf
# q /var/tmp 1777 root root 30d
```

---

## 📊 四、 目录权限与安全总览矩阵

### 4.1 标准权限矩阵
| 目录             | 权限 | 所有者 | 关键文件权限 | 风险等级 | 安全建议                 |
| ---------------- | ---- | ------ | ------------ | -------- | ------------------------ |
| `/ `             | 755  | root   | -            | 🔥🔥🔥      | 保持干净，禁止创建文件   |
| `/boot`          | 755  | root   | 内核600      | 🔥🔥🔥      | 独立分区，定期清理旧内核 |
| `/etc`           | 755  | root   | 配置644      | 🔥🔥🔥      | 修改必备份，语法检查     |
| `/etc/shadow`    | -    | root   |**600**     | 🔥🔥🔥🔥🔥    | 绝对不能让其他用户可读   |
| `/etc/fstab`     | -    | root   | 644          | 🔥🔥🔥🔥     | 编辑错误导致无法启动     |
| `/home`          | 755  | root   | 用户700      | 🔥        | 独立分区，配额管理       |
| `/root`          | 550  | root   | 敏感文件600  | 🔥🔥       | 禁用root SSH密钥登录     |
| `/tmp`           | 1777 | root   | -            | 🔥        | 粘滞位必须开启           |
| `/var/log`       | 755  | root   | 日志644      | 🔥🔥       | 轮转策略，监控空间       |
| `/var/lib/mysql` | 755  | mysql  | 数据660      | 🔥🔥       | 定期备份，独立LVM卷      |
| `/var/lib/rpm`   | 755  | root   | 数据库644    | 🔥🔥🔥      | 不能手动修改，定期备份   |

### 4.2 特殊权限详解
- **粘滞位(t)**：`/tmp`的`1777`权限，允许所有用户创建文件，但只能删除自己的文件
- **SetUID(s)**：`/usr/bin/passwd`的`4755`，普通用户执行时获得root权限
- **SetGID(s)**：`/usr/bin/wall`的`2755`，执行时获得组权限

```bash
# 查看SetUID程序（潜在危险）
find /usr/bin -perm -4000 -ls
# 645236   32 -rwsr-xr-x   1 root     root        32064 May 11  2019 /usr/bin/passwd

# 🔥 安全审计：多余SetUID程序
# 例如，如果/usr/bin/vim有SetUID，普通用户可编辑任意文件
chmod u-s /usr/bin/vim  # 取消SetUID

# 检查/etc/shadow权限
stat /etc/shadow
Access: (0600/-rw-------)  Uid: (    0/    root)   Gid: (    0/    root)

# 如果权限被改为644，立即修复并调查
chmod 600 /etc/shadow
ausearch -f /etc/shadow --start recent  # 查看谁修改了
```

---

## ⚠️ 五、 终极禁忌清单（务必背诵！）

### 5.1 🔥**绝对禁止的操作**
| 操作                          | 后果         | 检测方法               | 预防措施                 |
| ----------------------------- | ------------ | ---------------------- | ------------------------ |
| `rm -rf /`                    | 系统彻底毁灭 | 无                     | 使用alias rm='rm -i'     |
| `rm -rf /etc /boot /lib`      | 核心目录删除 | 无                     | 限制root权限，使用sudo   |
| 在`/`下创建文件               | 污染根目录   | `ls / \| grep -v "^d"` | 建立文件监控告警         |
| 修改`/lib/libc.so.6`          | 所有程序崩溃 | `rpm -V glibc`         | 禁止手动修改系统库       |
| 删除`/boot/vmlinuz-*`         | 无法启动     | `rpm -qa kernel`       | package-cleanup自动清理  |
| 错误编辑`/etc/fstab`          | 启动失败     | `mount -a`测试         | 修改前备份，救援模式准备 |
| 修改`/etc/shadow`权限         | 密码泄露     | `ls -l /etc/shadow`    | 监控文件权限变化         |
| 在`/dev`中创建文件            | 设备混乱     | `dmesg`                | 禁止手动操作/dev         |
| 向`/dev/sda`写数据            | 硬盘数据毁灭 | `iostat`监控           | 权限控制，禁止直接访问   |
| `dd if=/dev/zero of=/dev/sda` | 彻底抹除硬盘 | `dd`命令审计           | 限制dd使用，使用恢复模式 |

### 5.2 高危命令审计
```bash
# 记录所有rm操作
alias rm='rm -i'

# 使用safe-rm替代rm（可配置保护目录）
yum install safe-rm
# 配置/etc/safe-rm.conf添加保护目录
# /
# /etc
# /boot
# /lib
# /lib64
# /var/lib/mysql

# 审计危险命令
auditctl -w /bin/rm -p x -k dangerous_rm

# 查看审计日志
ausearch -k dangerous_rm -ts today
```

---

## 🛠️ 六、 文件系统导航黄金法则

### 6.1 数据存放原则（🎓必须遵守）
```bash
# ✅ 配置 → /etc
# 所有服务的配置文件
vim /etc/nginx/nginx.conf

# ✅ 用户数据 → /home
# 个人文件、文档
cp report.xlsx /home/alice/Documents/

# ✅ 服务数据 → /var/lib
# 数据库、应用状态
mysqldump > /var/lib/mysql/backup.sql  # ❌ 错误！不应放在这里
# 正确：mysqldump > /backup/mysql.sql

# ✅ 临时文件 → /tmp
# 短期临时数据
mktemp /tmp/myapp.XXXX

# ✅ 第三方软件 → /opt 或 /usr/local
# 独立软件包
tar -xzf app.tar.gz -C /opt/

# ✅ 日志 → /var/log
# 应用日志
tail -f /var/log/myapp/app.log

# ✅ 可变数据 → /var
# 缓存、队列、邮件
# /var/cache, /var/spool

# ✅ 不变数据 → /usr
# 程序、文档、手册
# /usr/bin, /usr/share/doc
```

### 6.2 磁盘空间规划建议
```bash
# 生产环境推荐分区方案
/           : 50-100GB   # 系统和核心应用
/boot       : 1GB        # 内核（ext4）
/home       : 50%磁盘    # 用户数据（按需）
/var        : 50-100GB   # 日志和服务数据（必须独立）
/tmp        : 5-10GB     # tmpfs（内存，可选独立）
swap        : 8-16GB     # 内存1.5-2倍（或4GB固定）
------------------------------------------------------------
LVM建议：
- 使用LVM管理所有分区（除/boot）
- /var和/home分配大逻辑卷，方便扩展
- 保留10%未分配空间用于紧急扩展

# 查看当前分区使用情况
df -h
# Filesystem           Size  Used Avail Use% Mounted on
# /dev/mapper/centos-root   50G   8G   42G  16% /
# /dev/sda1            1014M  200M  815M  20% /boot
# /dev/mapper/centos-home   100G   10G   90G  10% /home
# /dev/mapper/centos-var    50G   15G   35G  30% /var
# tmpfs                3.9G     0  3.9G   0% /dev/shm
```

### 6.3 故障排查路径（🚨快速定位）
```bash
# 系统无法启动 → /boot, /etc/fstab
journalctl -xb  # 查看启动日志
ls /boot
cat /etc/fstab

# 服务启动失败 → /etc, /var/log
systemctl status nginx
journalctl -u nginx
tail -f /var/log/nginx/error.log
cat /etc/nginx/nginx.conf

# 磁盘空间满 → /var/log, /var/lib, /home
du -sh /var/log/*
du -sh /var/lib/docker/
du -sh /home/* | sort -rh | head -10

# 权限问题 → /home, /root, /etc
ls -ld /home/alice
ls -l /etc/shadow
getenforce  # 检查SELinux

# 库缺失 → /lib, /lib64
ldd /usr/bin/python
yum whatprovides "*/libssl.so.10"

# 设备问题 → /dev, /sys
ls -l /dev/sd*
dmesg | grep -i error
cat /sys/class/net/eth0/carrier

# 内核参数 → /proc, /sys
cat /proc/sys/net/ipv4/ip_forward
sysctl -a | grep tcp
```

---

## 📚 七、 实战案例：文件系统故障排查与恢复

### 7.1 案例1：根分区空间不足导致系统卡死

**现象**：系统提示`No space left on device`，无法登录，SSH超时

**紧急处理**：
```bash
# 1. 保持冷静，不要重启！
# 2. 如果还能登录，立即清理
df -h /

# 3. 查找大文件（快速定位）
du -sh /* 2>/dev/null | sort -rh | head -10
# 重点关注：
# /var/log/
# /var/lib/docker/
# /var/cache/
# /home/

# 4. 清理日志（最常见原因）
# 清理systemd日志
journalctl --vacuum-size=100M
# 或清理15天前日志
journalctl --vacuum-time=15d

# 5. 强制轮转日志
logrotate -f /etc/logrotate.conf

# 6. 清理yum缓存
yum clean all

# 7. 清理临时文件
find /tmp -type f -atime +10 -delete
find /var/tmp -type f -atime +30 -delete

# 8. 如果无法登录，进入单用户模式
# 重启，在GRUB界面按e，在linux16行末尾添加rw init=/bin/bash
# mount -o remount,rw /
# 执行上述清理操作
# exec /sbin/init

# 🔥 长期解决方案
# 1. /var独立分区
# 2. logrotate配置优化
# 3. 设置磁盘空间告警（80%警告，90%严重）
```

### 7.2 案例2：误删/lib目录导致系统无法启动

**现象**：误执行`rm -rf /lib`，系统立即崩溃，所有命令失效

**根源分析**：
```bash
# libc.so.6被删除后，任何依赖它的命令都无法执行
# 包括：ls, cp, mv, rm, bash等
# 系统进入"死亡状态"
```

**救援流程**（需要CentOS 7安装介质）：
```bash
# 1. 从CentOS 7安装U盘/DVD启动
# 2. 选择"Troubleshooting" → "Rescue a CentOS system"
# 3. 选择语言和键盘
# 4. 救援模式自动挂载原系统到/mnt/sysimage
# 5. 进入Shell
chroot /mnt/sysimage

# 6. 如果/lib只是被部分删除，从备份恢复
# 如果有完整备份：
cd /mnt/sysimage
tar -xzf /backup/lib-backup.tar.gz

# 7. 如果没有备份，从RPM包重装
# 查找glibc包（包含libc.so.6）
rpm -qf /lib64/libc.so.6  # glibc-2.17-326.el7_9.x86_64

# 从ISO或网络重装
rpm -ivh --force /run/media/CentOS/Packages/glibc-2.17-326.el7_9.x86_64.rpm

# 8. 重建符号链接（CentOS 7）
cd /mnt/sysimage
ln -s usr/lib lib
ln -s usr/lib64 lib64

# 9. 重建库缓存
ldconfig

# 10. 退出并重启
exit
reboot

# 🔥 预防措施
# 1. 使用alias rm='rm -i'
# 2. 使用safe-rm
# 3. 启用文件系统快照（LVM或Btrfs）
# 4. 重要目录定期备份
```

### 7.3 案例3：/var/log日志被恶意清空

**现象**：/var/log/secure文件被清空，无法查看登录记录

**检测与恢复**：
```bash
# 1. 检查是否启用auditd
systemctl status auditd
# 如果运行，audit.log会记录谁访问了日志

# 2. 查看audit日志
ausearch -f /var/log/secure --start recent
# 显示访问记录，包括进程名、PID、用户

# 3. 如果auditd未启用，检查文件状态
stat /var/log/secure
# 查看最近修改时间

# 4. 检查最近重启记录
last reboot

# 5. 从备份恢复
# 如果有logrotate轮转备份：
ls /var/log/secure-*
# secure-20231114.gz
gzip -d /var/log/secure-20231114.gz
cp /var/log/secure-20231114 /var/log/secure

# 如果没有备份，只能从journal恢复部分
journalctl -u sshd --since "2023-11-14 00:00:00" > /var/log/secure

# 6. 加强日志保护
# 添加不可变属性（防止删除，但logrotate也会失效）
chattr +a /var/log/secure  # 仅追加模式

# 更好的方案：远程日志服务器
# 配置rsyslog转发到远程日志服务器
cat >> /etc/rsyslog.conf <<EOF
*.* @@192.168.1.200:514  # TCP转发
EOF
systemctl restart rsyslog

# 7. 调查入侵迹象
# 检查可疑进程
ps aux | grep -v grep

# 检查网络连接
netstat -tunap | grep ESTABLISHED

# 检查定时任务
for user in $(getent passwd | cut -f1 -d:); do crontab -u $user -l; done

# 检查系统完整性
rpm -Va | grep "^..5"  # 检查被修改的系统文件

# 🔥 严重情况：如果已rootkit入侵，建议重装系统
# 隔离网络，备份数据，重装
```

### 7.4 案例4：/etc/fstab配置错误导致启动失败

**现象**：修改fstab后重启，系统无法启动，进入紧急模式

**救援步骤**：
```bash
# 1. 系统提示"Give root password for maintenance"或进入dracut紧急模式
# 2. 输入root密码

# 3. 根分区以只读挂载，需重新挂载为读写
mount -o remount,rw /

# 4. 编辑fstab，注释掉错误的行或修正
nano /etc/fstab
# # UUID=错误 /data xfs defaults 0 0

# 5. 如果不知道正确UUID，查看
ls -l /dev/disk/by-uuid/

# 6. 测试挂载
mount -a  # 无输出表示正确

# 7. 重启
reboot

# 🔥 最佳实践
# 1. 修改fstab后必须执行mount -a测试
# 2. 保持当前会话不断开，测试新挂载
# 3. UUID比设备名更可靠（设备名可能变化）
# 4. NFS挂载添加nofail选项，网络不可用时不影响启动
echo "192.168.1.100:/data /mnt/nfs nfs defaults,nofail 0 0" >> /etc/fstab

# 5. 保留备份
cp /etc/fstab /etc/fstab.bak
```

---

## 🎓 八、 最佳实践总结与Checklist

### 8.1 系统安装阶段
- [ ] `/var`、`/home`、`/boot`必须独立分区
- [ ] 使用LVM管理，保留10%未分配空间
- [ ] xfs文件系统（/boot用ext4）
- [ ] 设置swap=内存1.5倍（或4GB固定）
- [ ] 启用SELinux（enforcing模式）

### 8.2 日常运维
- [ ] 修改/etc前必备份：`cp file.conf{,.bak}`
- [ ] 测试配置：`nginx -t`,`apache2ctl configtest`
- [ ] 监控磁盘空间（80%/90%告警）
- [ ] 配置logrotate，清理旧日志
- [ ] 使用`visudo`编辑sudo配置
- [ ] 定期备份/var/lib/mysql、/var/lib/rpm
- [ ] 使用safe-rm或rm别名
- [ ] 关键目录设置不可变属性（chattr +i）

### 8.3 安全加固
- [ ] /etc/shadow权限600
- [ ] /tmp权限1777
- [ ] /root权限550
- [ ] SSH禁用root登录（PermitRootLogin no）
- [ ] SSH修改默认端口
- [ ] 配置远程日志服务器
- [ ] 使用auditd审计关键文件访问
- [ ] 定期rpm -Va检查文件完整性

### 8.4 故障预案
- [ ] 制作CentOS 7救援U盘
- [ ] 关键配置文件/etc备份到远程
- [ ] 创建LVM快照脚本
- [ ] 编写应急联系手册

---

## 🎯 结语：尊重结构，驾驭系统

**记住：目录结构是Linux的灵魂，破坏结构就是破坏系统！**

每个目录都承载着30年Unix/Linux的设计哲学和历史使命：
- `/etc` 是系统的"大脑"，修改需谨慎
- `/bin`和`/lib`是系统的"心脏"，绝不可触碰
- `/var`是系统的"肠胃"，需要定期清理
- `/home`是用户的"家园"，需要独立和保护
- `/proc`和`/sys`是内核的"窗口"，只读浏览

**掌握这些结构，你将能在Linux世界中：**
- 🔧 快速定位故障根源
- 🛡️ 避免毁灭性操作
- 📈 合理规划磁盘资源
- 🚨 及时预警潜在风险
- 🎓 深入理解系统本质

**记住黄金法则：在不确定时，先备份，再测试，最后应用！**

---

🎉**希望这份指南能帮助你深入理解CentOS 7文件系统的精髓！掌握这些结构，你将能在Linux世界中游刃有余。有任何疑问，随时欢迎交流探讨！**

