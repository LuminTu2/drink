---

 [Bilibili]<黑马程序员> 《黑马程序员Docker快速入门到项目部署，MySQL部署+Nginx部署+docker自定义镜像+DockerCompose项目实战一套搞定》R:2023-19-12 T:9h S:2025-09-03  

---





# 课程介绍

1. 原始服务部署时，软件安装

> 传统安装的缺点:
>
> 命令太多!记不住！
>
> 安装包太多！不知道去哪下！
>
> 安装步骤太复杂！容易出错!



<img src="https://gitee.com/LuminKu/picture/raw/master/pictures/202509030807118.png" alt="docker" style="zoom: 5%;" />



2. docker技术，一键安装，一键部署，一条龙服务。

![image-20250903081406456](https://gitee.com/LuminKu/picture/raw/master/pictures/202509030814045.png)

目录:

- 快速入门
- Docker基础
- 项目部署



> 快速入门
>
> - 部署MySQL
> - 命令解读

> Docker基础
>
> - 常见命令
> - 数据卷
>   自定义镜像
> - 容器网络

> 项目部署
>
> - 部署前端
> - 部署Java
> - DockerCompose



# 快速入门

### 部署MySQL

先停掉虚拟机中的MySQL，确保你的虚拟机已经安装Docker，且网络开通的情况下，执行下面命令即可安装MySQL

```shell
docker run -d \
    --name mysql \
    -p 3306:3306 \
    -e TZ=Asia/Shanghai \
    -e MYSQL_ROOT_PASSWORD=123 \
	mysql
```



**镜像和容器**

​	当我们利用Docker安装应用时，Docker会自动搜索并下载应用**镜像**（image）。镜像不仅包含应用本身，还包含应用运行所需要的环境、配置、系统函数库。Docker会在运行镜像时创建一个隔离环境，称为**容器**（container）。



**镜像仓库**：存储和管理镜像的平台，Docker官方维护了一个公共仓库：[<u>Docker Hub</u>](https://hub.docker.com/)。



![image-20250903105937149](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031059590.png)

### 命令解读

```shell
docker run -d \
    --name mysql \
    -p 3306:3306 \
    -e TZ=Asia/Shanghai \
    -e MYSQL_ROOT_PASSWORD=123 \
    mysql
```

> - `docker run`：创建并运行一个容器，`-d` 是让容器在后台运行
> - `--name mysql`：容器起个名字，必须唯一
> - `-p 3306:3306`：设置端口映射，宿主机端口，容器中服务端口
> - `-e Key=Value`：设置环境变量（注：不同镜像的环境变量不一样，在Docker Hub搜索该镜像，该镜像会有介绍。
> - `mysql`：指定运行的镜像的名字
>   - 镜像名称规范:
>     1. 镜像名称一般分两部分组成：[repository]:[tag]
>     2. `repository`: 镜像名 
>     3. `tag`: 镜像的版本号
>   - 在没有指定`tag`时，默认是*latest*，代表最新版本的镜像
>
> ```shell
>  		mysql:5.7
>  Repository		Tag(release)
> ```
>
>  

![image-20250903110915574](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031109326.png)



## 总结

docker run命令中的常见参数：

- -d：让容器后台运行
- --name：给容器命名
- -e：环境变量
- -P：宿主机端口映射到容器内端口
- 镜像名称结构：
  - `Repository:TAG` → （镜像名:版本号)

例如运行nginx:

```shell
docker run -d \
	--name nginx \
	-p 80:80
	nginx
```



# Docker基础



> 目录：
>
> - 常见命令
> - 数据卷
> - 自定义镜像
> - 网络

### 常见命令

Docker最常见的命令就是操作镜像、容器的命令，详见官方文档：https://docs.docker.com/

![image-20250903123813271](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031238720.png)





案例：查看Docker Hub，拉取Nginx镜像，创建并运行Nginx容器

需求：

> - 在Docker Hub中搜索Nginx镜像，查看镜像的名称
> - 拉取Nginx镜像
> - 查看本地镜像列表
> - 创建并运行Nginx容器
> - 查看容器
> - 停止容器
> - 再次启动容器
> - 进入Nginx容器
> - 删除容器



```shell
# 1. - 在Docker Hub中搜索Nginx镜像，查看镜像的名称

# 2. 拉取Nginx镜像（默认最新版本）
docker pull nginx

# 3. 查看本地镜像列表
docker images

```





```

区
ENV JAVA_DIR=/usr/local

# 拷贝jdk和java项目的包

COPY ./jdk8.tar.gz $JAVA_DIR/
COPY ./docker-demo.jar /tmp/app.jar

# 安装JDK

RUN cd $JAVA_DIR \ && tar -xf ./jdk8.tar.gz \
&& mv ./jdk1.8.0_144 ./java8

# 配置环境变量

ENV JAVA_HOME=$JAVA_DIR/java8
ENV PATH=$PATH:$JAVA_HOME/bin

# 入口，java项目的启动命令

ENTRYPOINT ["java", "-jar", "/app.jar"]
我们可以基于Ubuntu基础镜像，利用Dockerfile描述镜像结构，也可以直接基于JDK为基础镜像，省略前面的步骤：

​```dockerfile
# 基础镜像
FROM openjdk:11.0-jre-buster
# 拷贝jar包
COPY docker-demo.jar /app.jar
# 入口
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

![image-20250903163911237](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031639827.png)





------





```bash
# 3. 查看数据卷

docker volume ls

# 4. 详细内容

docker volume inspect html

# 5. 进入数据卷

cd /var/lib/docker/volumes/html/_data

# 访问虚拟机浏览器输入网址：192.168.25.10 (命令 ifconfig，ens33之下的网站)

wget 192.168.25.10

# 查看下载内容 

ll

# 6. 下载一张图片并命名为 pic.png

wget https://imgs.xuanyuan.run/img/xuanyuandocker-200.png -O pic.png

# 再次访问浏览器

# 7. 进入容器

docker exec -it NGINX bash

# 8. 进入 /usr/shared/nginx/html

cd /usr/share/nginx/html

# 查看是否有内容

ls
```









总结



> 什么是数据卷？
>
> 1. 数据卷是一个虚拟自录，它将宿主机自录映射到容器内目录，方便我们操作容器内文件，或者方便迁移容器产生的数据
>
> 如何挂载数据卷？
>
> 1. 在创建容器时，利用-V数据卷名：容器内自录完成挂载
> 2. 容器创建时，如果发现挂载的数据卷不存在时，会自动创建
>
> 数据卷的常见命令有哪些？
>
> 1. docker volume ls：查看数据卷 
> 2. docker volume rm：删除数据卷
> 3. docker volume inspect:查看数据卷详情
> 4. docker volume prune：删除未使用的数据卷



### 匿名卷挂载

容器默认提供的数据卷挂载目录，不推荐使用。

```bash
# 1. 查看容器中详情
docker inspect mysql
# 默认的数据卷、太长，不方便操作
```



> 挂载: 
>
> 1. 数据解耦
> 2. 数据迁移
> 3. 容器干净
> 4. 容器升级
>
> 注意：删掉容器后，数据卷还在（即数据安全性）。



### 本地目录挂载



案例 案例2-mysql容器的数据挂载

> 需求：
>
> - 查看mysql容器，判断是否有数据卷挂载
> - 基于宿主机自录实现MySQL数据自录、配置文件、初始化脚本的挂载（查阅官方镜像文档）
>   - 挂载/root/mysql/data到容器内的/var/lib/mysql目录
>   - 挂载/root/mysql/init到容器内的/docker-entrypoint-initdb.d目录，携带课前资料准备的SQL脚本
>   - 挂载/root/mysql/conf到容器内的/etc/mysql/conf.d目录，携带课前资料准备的配置文件



> [!NOTE]
>
> - 在执行docker run命令时，使用 -v 本地目录：容器内目录 可以完成本地目录挂载
> - 本地目录必须以 “/” 或 "./" 开头，如果直接以名称开头，会被识别为数据卷而非本地目录
>   - -v mysql : /var/lib/mysql 会被识别为一个数据卷叫mysql
>   - -v ./mysql : /var/lib/mysql 会被识别为当前目录下的mysql目录



```bash
# 1. 查看容器中详情
docker inspect mysql
# 默认的数据卷、太长，不方便操作

# 删除容器
docker rm mysql

# 2. 创建本地目录
mkdir -p /root/mysql/data
mkdir -p /root/mysql/init
mkdir -p /root/mysql/conf

# (可选) 创建数据库初始化脚本，文件名随便写 （创建 数据库 uiqi, 创建表 user，插入数据）
cat <<EOF >/root/mysql/init/init.sql
CREATE DATABASE IF NOT EXISTS uiqi CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE uiqi;
CREATE TABLE IF NOT EXISTS user (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL
);
INSERT INTO user (name, email) VALUES ('Alice', 'alice@example.com');
INSERT INTO user (name, email) VALUES ('Bob', 'bob@example.com');
EOF

# (可选) 配置conf文件，文件名随便写
cat <<EOF >/root/mysql/conf/my.cnf
[mysqld]
sql_mode=STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION
character-set-server=utf8mb4
collation-server=utf8mb4_general_ci
init_connect='SET NAMES utf8mb4'

[client]
default-character-set=utf8mb4

[mysql]
default-character-set=utf8mb4
EOF

# 3. 启动MySQL容器
docker run -d \
    --name mysql \
    --privileged=true \
    -p 3306:3306 \
    -e TZ=Asia/Shanghai \
    -e MYSQL_ROOT_PASSWORD=123 \
    -v /root/mysql/data:/var/lib/mysql \
    -v /root/mysql/init:/docker-entrypoint-initdb.d \
    -v /root/mysql/conf:/etc/mysql/conf.d \
    mysql:8.0.32
    
# 4. 验证
docker ps
# 若出错，查看日志，排错，检查上述
docker logs mysql

# 查看 /root/mysql/data是否有数据
ls /root/mysql/data

# 1. 进入容器
docker exec -it mysql bash

# 2. 验证
# 1) 登录mysql，直后进入mysql>
mysql -uroot -p

# 2) 查看 不同端 编码情况
show variables like '%char%';

# 3) 查看 uiqi.user表中是否有数据
select * from uiqi.user;

```



> 如下可选: 进行文件上传至宿主机。
>
> /root/mysql/conf/hm.cnf
>
> ```ini
> [client]
> default_character_set=utf8mb4
> 
> [mysql]
> default_character_set=utf8mb4
> 
> [mysqld]
> character_set_server=utf8mb4
> collation_server=utf8mb4_unicode_ci
> init_connect='SET NAMES utf8mb4'
> ```





## 自定义镜像

### dockerfile 语法

> 镜像就是包含了应用程序、程序运行的系统函数库、运行配置等文件的文件包。构建镜像的过程其实就是把上述文件打包的过程。

#### 构建镜像步骤(无框架构建)

![image-20250903161644980](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031616973.png)

![image-20250903161806951](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031618250.png)

![image-20250903161828134](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031618514.png)

![image-20250903161859535](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031619251.png)

![image-20250903161921645](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031619584.png)

![image-20250903161950701](D:/vitality/general/utility/PicGo_v2.3.0/image-20250903161950701.png)



镜像结构

![image-20250903162049601](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031620521.png)

![image-20250903162259775](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031623178.png)

![image-20250903162601440](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031626503.png)



镜像分成案例

```bash
docker pull redis
```

```text
Using default tag: latest
latest: Pulling from library/redis
b1badc6e5066: Already exists 
e51f60c71d8e: Pull complete 
311d9cf20af5: Pull complete 
```



------

#### Dockerfile(有架构构建)

> ​	`Dockerfile`就是一个文本文件，其中包含一个个的`指令(Instruction)`，用指令来说明要执行什么操作来构建镜像。将来Docker可以根据Dockerfile帮我们构建镜像。常见指令如下：

| 指令       | 说明                                         | 示例                                                         |
| ---------- | -------------------------------------------- | ------------------------------------------------------------ |
| FROM       | 指定基础镜像                                 | FROM centos:6                                                |
| ENV        | 设置环境变量，可在后面指令使用               | ENV key value                                                |
| COPY       | 拷贝本地文件到镜像的指定目录                 | COPY ./jre11.tar.gz /tmp                                     |
| RUN        | 执行Linux的shell命令，一般是安装过程的命令   | RUN tar -zxvf /tmp/jre11.tar.gz && EXPORTS path=/tmp/jre11:\$path |
| EXPOSE     | 指定容器运行时监听的端口，是给镜像使用者看的 | EXPOSE 8080                                                  |
| ENTRYPOINT | 镜像中应用的启动命令，容器运行时调用         | ENTRYPOINT java -jar xx.jar                                  |



更新详细语法说明，请参考官网文档：https://docs.docker.com/engine/reference/builder





我们可以基于Ubuntu基础镜像，利用Dockerfile描述镜像结



```dockerfile
# 指定基础镜像
FROM ubuntu:16.04
# 配置环境变量，JDK的安装目录、容器内的区
ENV JAVA_DIR=/usr/local
# 拷贝jdk和java项目的包
COPY ./jdk8.tar.gz $JAVA_DIR/
COPY ./docker-demo.jar /tmp/app.jar
# 安装JDK
RUN cd $JAVA_DIR \ && tar -xf ./jdk8.tar.gz \
&& mv ./jdk1.8.0_144 ./java8
# 配置环境变量
ENV JAVA_HOME=$JAVA_DIR/java8
ENV PATH=$PATH:$JAVA_HOME/bin
# 入口，java项目的启动命令
ENTRYPOINT ["java", "-jar", "/app.jar"]
```



我们可以基于Ubuntu基础镜像，利用Dockerfile描述镜像结构，也可以直接基于JDK为基础镜像，省略前面的步骤：

```dockerfile
# 基础镜像
FROM openjdk:11.0-jre-buster
# 拷贝jar包
COPY docker-demo.jar /app.jar
# 入口
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

![image-20250903163911237](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031639827.png)



### 自定义镜像



我们可以基于Ubuntu基础镜像，利用Dockerfile描述镜像结构，也可以直接基于JDK为基础镜像，省略前面的步骤

![image-20250903164149297](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031641896.png)

当编写好了Dockerfile，可以利用下面命令来构建镜像：

```bash
docker build -t myImage:l.0 .
```

> - -t：是给镜像起名，格式依然是repository:tag的格式，不指定tag时，默认为latest
> - ：是指定Dockerfile所在自录，如果就在当前自录，则指定为"."，当前目录运行 dockerfile文件中的内容，注意文件所在位置与文件内容的相对路径要相关联。



```bash
# 1. 创建 ~/demo 目录，再进入
mkdir ~/demo
cd ~/demo

# 2. 准备自己得 docker-demo.jar包
# 必应搜索：如何将Hello.java转为jar包

# 3. 创建dockerfile文件
cat <<EOF > dockerfile
# 基础镜像
FROM openjdk:11.0-jre-buster
# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
# 拷贝jar包
COPY docker-demo.jar /app.jar
# 入口
ENTRYPOINT ["java", "-jar", "/app.jar"]
EOF


# 4. 创建镜像
docker build -t docker-demo .

# 5. 查看是否创建成功
docker images

# 6. 运行镜像
docker run -d --name dd -p 8080:8080 docker-demo

# 7. 测试（由于是运行即结束服务）
# 没有那么快检测到
docker ps
# 查看日志就行
docker logs dd
# 当前时间是: 2025-09-03T18:20:38.334360
# 出现上述内容就是 部署成功了✨
```

![image-20250903171633190](https://gitee.com/LuminKu/picture/raw/master/pictures/202509031716974.png)





#### 总结



> **镜像的结构是怎样的？**
>
> - 镜像中包含了应用程序所需要的运行环境、函数库、配置、以及应用本身等各种文件，这些文件分层打包而成。
>
> **Dockerfile是做什么的？**
>
> - Dockerfile就是利用固定的指令来描述镜像的结构和构建过程，这样Docker才可以依次来构建镜像。
>
> **构建镜像的命令是什么？**
>
> - docker build -t 镜像名 Dockerfile目录





### 容器网络互联

网络

默认情况下，所有容器都是以bridge方式连接到Docker的一个虚拟网桥上

![image-20250903212001308](https://gitee.com/LuminKu/picture/raw/master/pictures/202509032120306.png)



加入**自定义网络的容器才可以通过容器名互相访问**，Docker的网络操作命令如下：



| 命令                      | 说明                     | 文档地址                                                     |
| ------------------------- | ------------------------ | ------------------------------------------------------------ |
| docker network create     | 创建一个网络             | [docker\_network\_create](https://docs.docker.com/engine/reference/commandline/network_create/) |
| docker network ls         | 查看所有网络             | [docker\_network\_ls](https://docs.docker.com/engine/reference/commandline/network_ls/) |
| docker network rm         | 删除指定网络             | [docker\_network\_rm](https://docs.docker.com/engine/reference/commandline/network_rm/) |
| docker network prune      | 清除未使用的网络         | [docker\_network\_prune](https://docs.docker.com/engine/reference/commandline/network_prune/) |
| docker network connect    | 使指定容器连接加入某网络 | [docker\_network\_connect](https://docs.docker.com/engine/reference/commandline/network_connect/) |
| docker network disconnect | 使指定容器连接离开某网络 | [docker\_network\_disconnect](https://docs.docker.com/engine/reference/commandline/network_disconnect/) |
| docker network inspect    | 查看网络详细信息         | [docker\_network\_inspect](https://docs.docker.com/engine/reference/commandline/network_inspect/) |



> [!NOTE]
>
> 查看网络地址分配情况
>
> ```bash
> ip addr
> ```



```bash
# 1. 查看docker默认网络情况，列出所有网络
docker network ls

# 2. 查看某个网络的详细信息 (替换 <network> 为网络名称 或 ID) 如 siti
docker network inspect <network>
docker network inspect siti

# 查看新创建的网卡
ip addr

# 3. 创建一个新的网络
docker network create <network>
docker network create siti

# 4. 删除一个网络 (替换 <network> 为网络名称 或 ID)
docker network rm <network>
docker network rm siti

# 5. 将容器连接到网络
# docker network connect <network> <container>
docker network connect siti mysql

```







# 项目部署



> 目录：
>
> 部署Java应用
>
> 部署前端
> DockerCompose



## 案例 部署Java应用



> 需求：将课前资料提供的hmall项自打包为镜像并部署，镜像名hmall

> 1. 将 hmall 目录下的 hm-service 的java项目进行打包，（用Idea中的Maven进行package，得到target目录下的hm-service.jar）
> 2. 将hm-service.jar、以及hm-service中的Dockerfile上传至宿主机，/root/hmall（mkdir /root/hmall）
> 3. 进入



```bash
# 1. 将 hmall 目录下的 hm-service 的java项目进行打包，（用Idea中的Maven进行package，得到target目录下的hm-service.jar）

# 2. 将hm-service.jar、以及hm-service中的Dockerfile上传至宿主机，/root/hmall，在进入
mkdir /root/hmall
cd /root/hmall

# 3. 查看内容（Dockerfile、hm-service.jar）
ll

# 4. 构建镜像 
docker build -t hmall .

# 5. 检查是否构建成功
docker images

# 6. 删除 dd 容器（占用8080端口）
docker stop dd
docker rm dd

# 7. 创建容器
docker run -d --name hm -p 8080:8080 --network siti hmall

# 8. 容器是否正常启动
docker ps
docker logs hm

# 7. 尝试访问
# 获取宿主机ip地址 (192.168.25.10)
ipconfig
# ping 192.168.25.10 8080 （发现ping不通，应为ping是测试两台主机是否连同，不涉及端口概念（服务层）
# ping 使用的是ICMP协议，不涉及端口概念，属于传输层（OSI模型中的第三层）
ping 192.168.25.10 8080

# 浏览器访问 http://192.168.25.10:8080/hi
# 用 nc (netcat)
nc -zv 192.168.25.10 8080
# 或 
wget http://192.168.25.10:8080/hi
cat hi

# 8. (可选) 尝试以下访问
http://192.168.25.10:8080/search/list?pageNo=1&pageSize=5

```





















# 项目部署



> 目录：
>
> 部署Java应用
>
> 部署前端
> DockerCompose



## 案例 部署Java应用



> 需求：将课前资料提供的hmall项自打包为镜像并部署，镜像名hmall

> 1. 将 hmall 目录下的 hm-service 的java项目进行打包，（用Idea中的Maven进行package，得到target目录下的hm-service.jar）
> 2. 将hm-service.jar、以及hm-service中的Dockerfile上传至宿主机，/root/hmall（mkdir /root/hmall）
> 3. 进入



```bash
# 1. 将 hmall 目录下的 hm-service 的java项目进行打包，（用Idea中的Maven进行package，得到target目录下的hm-service.jar）

# 2. 将hm-service.jar、以及hm-service中的Dockerfile上传至宿主机，/root/hmall，在进入
mkdir /root/hmall
cd /root/hmall

# 3. 查看内容（Dockerfile、hm-service.jar）
ll

# 4. 构建镜像 
docker build -t hmall .

# 5. 检查是否构建成功
docker images

# 6. 删除 dd 容器（占用8080端口）
docker stop dd
docker rm dd

# 7. 创建容器
docker run -d --name hm -p 8080:8080 --network siti hmall

# 8. 容器是否正常启动
docker ps
docker logs hm

# 7. 尝试访问
# 获取宿主机ip地址 (192.168.25.10)
ipconfig
# ping 192.168.25.10 8080 （发现ping不通，应为ping是测试两台主机是否连同，不涉及端口概念（服务层）
# ping 使用的是ICMP协议，不涉及端口概念，属于传输层（OSI模型中的第三层）
ping 192.168.25.10 8080

# 浏览器访问 http://192.168.25.10:8080/hi
# 用 nc (netcat)
nc -zv 192.168.25.10 8080
# 或 
wget http://192.168.25.10:8080/hi
cat hi

# 8. (可选) 尝试以下访问
http://192.168.25.10:8080/search/list?pageNo=1&pageSize=5

```





## 部署前端应用

需求：创建一个新的nginx容器，将课前资料提供的nginx.conf、html目录与容器挂载





> 1. 前端配置nginx.conf中网络访问（发现问题），自定义网络中可以通过容器名来替代ip地址进行相互访问。（必须：二选一，建议二）
>
>    1. 修改修改 nginx.conf 中 http://hmall改为http:hm
>    2. 删除容器hmall，重新创建即可
>
>    ```bash
>    docker stop hm
>    docker rm hm
>    docker run -d --name hmall -p 8080:8080 --network siti hmall
>    ```
>
>    



```bash
# 1. 创建 /root/nginx 目录，再进入
mkdir /root/nginx
cd /root/nginx

# 2. 将html、和nginx.conf放在 /usr/nginx/目录下

# 3. 查看是否放置正确
ll

# 4. 删除容器 nginx （或 NGINX）
docker stop nginx NGINX
docker rm nginx NGINX
docker ps -a
 
# 5. 创建nginx容器, 连接到siti网络
docker run -d \
    --name nginx \
    --network siti \
    -p 18080:18080 \
    -p 18081:18081 \
    -v /root/nginx/html:/usr/share/nginx/html \
    -v /root/nginx/nginx.conf:/etc/nginx/nginx.conf \
    nginx

# 6. 检查容器是否启动成功
docker ps

# 7. 测试
# 浏览器访问 http://192.168.25.10:18080/
docker logs nginx -f
# 浏览器访问 http://192.168.25.10:18081/

```





## DockerCompose



​	DockerCompose通过一个单独的docker-compose.yml模板文件（YAML格式）来定义一组相关联的应用容器，帮助我们实现多个相互关联的Docker容器的快速部署。

<img src="https://gitee.com/LuminKu/picture/raw/master/pictures/202509041025345.png" alt="image-20250904102510789" style="zoom:25%;" />

<img src="https://gitee.com/LuminKu/picture/raw/master/pictures/202509041027934.png" alt="image-20250904102754243" style="zoom:50%;" />









<img src="D:/vitality/general/utility/PicGo_v2.3.0/image-20250904103249863-1756953465628-7.png" alt="image-20250904103249863" style="zoom:50%;" />  <img src="D:/vitality/general/utility/PicGo_v2.3.0/image-20250904103432215-1756953465629-8.png" alt="image-20250904103432215" style="zoom:50%;" />



**docker compose 命令格式：**



```bash
docker compose [OPTIONS] [COMMAND]
```



| 类型     | 参数或指令 | 说明                          |
| -------- | ---------- | ----------------------------- |
| Options  | -f         | 指定 compose 文件的路径和名称 |
|          | -p         | 指定 project 名称             |
| Commands | up         | 创建并启动所有 service 容器   |
|          | down       | 停止并移除所有容器、网络      |
|          | ps         | 列出所有启动的容器            |
|          | logs       | 查看指定容器的日志            |
|          | stop       | 停止容器                      |
|          | start      | 启动容器                      |
|          | restart    | 重启容器                      |
|          | top        | 查看运行的进程                |
|          | exec       | 在指定的运行中容器中执行命令  |





```bash
# 1. 删除所容器
# 查看所有容器的名称
docker ps -a --format "{{.Names}}"
# 停止所有容器
docker stop $(docker ps -a -q)
# 删除所有容器
docker rm $(docker ps -a -q)

# 2. 创建 /root/siti目录，后进入
mkdir /root/siti
cd /root/siti

# 3. 将资料中的内容放在该目录下 （内容如下图） 
ls
# docker-compose.yml  Dockerfile  hm-service.jar  mysql  nginx

# 4. 创建镜像、容器、网络等，再启所有动服务
docker compose up -d

# 5. 查看服务状态 (列出当前项目的所有服务及其状态)
docker compose ps

# 6. 测试
# 再次通过宿主机的浏览器访问 http://192.168.25.10:18081/

# 7. 暂停容器组件
docker compose stop

# 8. 启动容器组件
docker compose start


# 9. 终止容器组件 (并删除容器、网络等资源)
docker compose down

```

![image-20250904145726154](https://gitee.com/LuminKu/picture/raw/master/pictures/202509041457550.png)

~~~bash
# 1. 创建目录 /root/uiqi，在进入
mkdir /root/uiqi
cd /root/uiqi

# 2. 创建 docker-compose.yml
version: '3.8'
services:
  nginx:
    image: nginx
    container_name: nginx-test
    networks:
      - net1

networks:
  net1:
    driver: bridge
```
# 3. 要构建并启动这个项目，你可以在包含 docker-compose.yml 文件的目录中运行以下命令：
docker compose -p test  up -d --build
~~~











end























end

