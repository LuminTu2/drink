# JDK 安装

JDK具体安装如下：

## 1. 上传安装包

使用FinalShel1(或XShell)自带的上传工具将jdk的二进制发布包上传到Linux

由于上述在进行文件上传时，选择的上传目录为根目录/，上传完毕后，我们执行指令cd／切换到根目录下，查看上传的安装包

[![pVcjbsP.png](https://s21.ax1x.com/2025/09/01/pVcjbsP.png)](https://imgse.com/i/pVcjbsP)

## 2.解压安装包

执行如下指令，将上传上来的压缩包进行解压，并通过-c参数指定解压文件存放目录为/usr/1ocal。



```shell
tar -zxvf jdk-8ul71-linux-x64.tar.gz -C /usr/local
```



[![pVcjjIg.png](https://s21.ax1x.com/2025/09/01/pVcjjIg.png)](https://imgse.com/i/pVcjjIg)





## 3.配置环境变量

使用vim命令修改/etc/profile文件，在文件末尾加入如下配置



```bash
JAVA_HOME=/usr/local/jdkl.8.0_171 
PATH=$PATH:$JAVA_HOME/bin
```

具体操作指令如下：

```te
1). 编辑/etc/profile文件，进入命令模式

vim /etc/profile

2). 在命令模式中，输入指令G，切换到文件最后
 G

3).在命令模式中输入i/a/。进入插入模式，然后切换到文件最后一行 
 i

4). 将上述的配置拷贝到文件中

JAVA_HOME=/usr/local/jdkl.8.0_171 
PATH=$PATH:$JAVA_HOME/bin

5). 保存

```



## 4. 重新加载 rpofile文件





```sh
source /etc/profile
```





## 5. 检查是否配置成功



在终端界面运行下面指令

```shell
java -version
```



如果有下面内容，则配置成功，否则需要重复上述过程

```text
Java(TM) sE Runtime Environment (build 1.8.0 17l-bli)
Java HotSpot(TM) 64-Bit Server vM (buiid 25.171-bl,mixedmode)
```





# MyCat安装



## 1. 上传MyCat压缩包到服务器





## 2. 解压MyCat的压缩包





```shell
tar -zxvf Mycat-server-1.6.7.4-release-20200105164103-linux.tar.gz -C /usr/local/
```



替换mysql驱动包 mysql-connector-java-5.1.35.jar

/usr/local/mycat/lib/mysql-connector-java-5.1.35.jar

```
rm -rf myql-connector-java-5.1.35.jar
# 上传mysql-connector-java-8.0.22.jar 到 /usr/local/mycat/lib/目录下
# 赋予权限
chmod 777 mysql-connector-java-8.0.22.jar
```















