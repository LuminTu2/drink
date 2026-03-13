# windows安装CentOS7流程

> **🔋支持:**
>
> 1. [解决CentOS 7停止更新后yum源失效问题【图文教程】-阿里云开发者社区](https://developer.aliyun.com/article/1643648)
> 2. [CentOS7没有图形化界面，怎么安装图形化界面_安装centos系统过程无法图形化安装](https://blog.csdn.net/weixin_46709219/article/details/108824293)
> 3. [虚拟机安装CentOS 7以及解决图形化界面问题](https://blog.csdn.net/qq_61897141/article/details/129229578)
> 4. [VMware安装CentOS7](https://blog.csdn.net/qq_26960887/article/details/130256163)
> 5. [VMware三种网络模式配置详解](https://blog.csdn.net/m0_61503020/article/details/128215674)
> 6. [2025年CentOS镜像下载地址，包括CentOS官网、国内镜像下载](https://blog.csdn.net/a350904150/article/details/129833998)
> 7. [CentOS 7轻松开启22端口：详细步骤及常见问题解答](https://www.oryoy.com/news/centos-7-qing-song-kai-qi-22-duan-kou-xiang-xi-bu-zhou-ji-chang-jian-wen-ti-jie-da.html)

> 1. 软件准备：推荐使用VMware Workstation或VirtualBox等虚拟化软件。例如，使用VMware Workstation 16+，打开VMware选择文件->新建虚拟机，选择本地“安装程序光盘映像文件（iso）”，并选择“稍后安装操作系统（s）”.

![1761796427080](C:\Users\Lenovo\AppData\Roaming\Typora\typora-user-images\1761796427080.png)



> 2. 下载CentOS 7镜像：从CentOS官方镜像站或其他镜像源下载CentOS 7的ISO文件。推荐从国内的镜像网站下载，以获得更快的下载速度。



> 3. 安装虚拟机





## 2💫下载CentOS 7镜像



### 1.官网下载

#### 下载

> 1.进入官网
>
> 官网：https://vault.centos.org/

![1761819196692](D:\桌面\windows安装CentOS7流程.assets\1761819196692.png)

> 2. 下载 CentOS 7
>
> 系统详细版本号：CentOS 7.9.2009
>
> 组件选择：isos
>
> 系统架构：x86_64
>
> 版本选择：CentOS-7-x86_64-DVD-2009.iso
>
> Index of /7.9.2009/isos/x86_64：https://vault.centos.org/7.9.2009/isos/x86_64/

#### 补充-不同文件的含义

![1761819472379](D:\桌面\windows安装CentOS7流程.assets\1761819472379.png)

```plain
这些目录代表了CentOS Vault Mirror中不同的存储库和组件，每个目录都有其特定的作用。以下是每个目录的简要说明：

1. atomic/：
   - 包含与CentOS Atomic Host相关的资源，这是一个基于容器的轻量级操作系统。

2. centosplus/：
   - 提供额外的软件包，这些软件包不在标准的CentOS发行版中，但由CentOS社区支持。

3. cloud/：
   - 包含云平台相关的软件包和工具，用于在云环境中部署和管理CentOS实例。

4. configmanagement/：
   - 包含配置管理工具，如Ansible、Chef、Puppet等，用于自动化配置和部署。

5. c7/：
   - 可能是CentOS 7的特定资源或工具。

6. dotnet/：
   - 包含与Microsoft .NET相关的软件包，用于在CentOS上开发和运行.NET应用程序。

7. extras/：
   - 提供额外的软件包，这些软件包可能不在主发行版中，但对某些用户有用。

8. fasttrack/：
   - 可能包含快速更新或预发布版本的软件包。

9. infra/：
   - 包含基础设施相关的软件包和工具，用于构建和管理数据中心基础设施。

10. isos/：
    - 包含CentOS的ISO安装镜像文件，用户可以从这里下载操作系统的安装介质。

11. messaging/：
    - 包含消息队列和消息传递相关的软件包，如RabbitMQ、ActiveMQ等。

12. nfv/：
    - 网络功能虚拟化（NFV）相关的软件包和工具。

13. ostools/：
    - 包含操作系统工具和实用程序，用于系统管理和维护。

14. os/：
    - 包含操作系统的核心组件和软件包。

15. paas/：
    - 平台即服务（PaaS）相关的软件包和工具，用于在云中部署和管理应用程序。

16. rt/：
    - 实时（Real-Time）操作系统相关的软件包，用于需要实时性能的应用程序。

17. solo/：
    - 可能包含独立或单独部署的软件包和工具。

18. storage/：
    - 包含存储相关的软件包和工具，用于管理存储资源。

19. updates/：
    - 提供CentOS的更新和补丁，用户可以从这里获取最新的安全更新和错误修复。

20. virt/：
    - 包含虚拟化相关的软件包和工具，用于在虚拟环境中部署和管理CentOS实例。

这些目录为用户提供了丰富的资源，以满足不同的需求和使用场景。
```

![1761817701609](D:\桌面\windows安装CentOS7流程.assets\1761817701609.png)

```plaint
以下是CentOS Vault Mirror页面上列出的不同文件的作用：

1. 0README.txt：
   - 通常包含关于该目录或镜像的基本信息和使用说明。

2. CentOS-7-x86_64-DVD-2009.iso：
   - 这是CentOS 7的完整安装镜像，包含所有标准软件包，适合进行全新安装。

3. CentOS-7-x86_64-DVD-2009.torrent：
   - 这是上述ISO文件的BitTorrent种子文件，用于通过P2P方式下载ISO文件，通常比直接下载更快。

4. CentOS-7-x86_64-DVD-2207-02.iso：
   - 这是CentOS 7的另一个版本或更新的安装镜像，可能包含不同的软件包或更新。

5. CentOS-7-x86_64-Everything-2009.iso：
   - 包含所有可用软件包的完整镜像，适合需要大量软件包的用户。

6. CentOS-7-x86_64-Everything-2009.torrent：
   - 上述Everything ISO的BitTorrent种子文件。

7. CentOS-7-x86_64-Everything-2207-02.iso：
   - 可能是Everything ISO的更新版本。

8. CentOS-7-x86_64-Minimal-2009.iso：
   - 最小化安装镜像，只包含最基本的系统组件，适合需要最小化环境的用户。

9. CentOS-7-x86_64-Minimal-2009.torrent：
   - 上述Minimal ISO的BitTorrent种子文件。

10. CentOS-7-x86_64-Minimal-2207-02.iso：
    - 可能是Minimal ISO的更新版本。

11. CentOS-7-x86_64-NetInstall-2009.iso：
    - 网络安装镜像，通过互联网下载所需的软件包进行安装。

12. CentOS-7-x86_64-NetInstall-2009.torrent：
    - 上述NetInstall ISO的BitTorrent种子文件。

13. sha256sum.txt：
    - 包含所有镜像文件的SHA256校验和，用于验证下载文件的完整性和正确性。

14. sha256sum.txt.asc：
    - 包含上述SHA256校验和的PGP签名，用于验证文件的来源和完整性。

这些文件提供了多种安装和下载选项，以满足不同用户的需求。

```

### 补充-文件完整性校验

#### PGPPC

> 工具：PGPPC
>
> 下载链接：https://www.gnupg.org
>
> 教学视频：https://www.bilibili.com/video/BV1NK411b7WP

#### Get-FileHash

> windows中PowerShell程序自带命令
>
> 格式: `Get-FileHash "文件路径" [-A HASH算法]`
>
> 格式: `(Get-FileHash "文件路径" [-A HASH算法]).hash -eq "Hash值"`
>
> 注：
>
> - []: 中为可选内容
>
> - HASH算法有：MD4、MD5、SAH1、SHA256等等

```po
# 取哈希值（对文件进行 数字签名、指纹生成)
Get-FileHash "D:\Linux\Virtual Machines installer\CentOS-7-x86_64-DVD-2009bak.iso" -A MD5

# 进行校验
(Get-FileHash "D:\Linux\Virtual Machines installer\CentOS-7-x86_64-DVD-2009bak.iso").hash -eq "E33D7B1EA7A9E2F38C8F693215DD85254C3A4FE446F93F563279715B68D07987"
```

![1761820567584](D:\桌面\windows安装CentOS7流程.assets\1761820567584.png)![1761820879898](D:\桌面\windows安装CentOS7流程.assets\1761820879898.png)



### 3. 创建虚拟机：

在虚拟化软件中新建虚拟机，设置虚拟机的名称、文件地址、内存大小（建议2048MB或以上）和硬盘大小。
选择操作系统类型为Linux，并指定操作系统版本为CentOS 7 64位。

1、打开VMware Workstation软件，选择==创建新的虚拟机==。![1761821587835](D:\桌面\windows安装CentOS7流程.assets\1761821587835.png)

2、进入新建虚拟机向导界面，配置类型选择==典型==。

![1761821702486](D:\桌面\windows安装CentOS7流程.assets\1761821702486.png)

3、安装来源选择==安装程序光盘映像文件(iso)==，浏览刚下载的 ==.iso==文件（CentOS7驱动文件）。

![1761822032534](D:\桌面\windows安装CentOS7流程.assets\1761822032534.png)

4、给虚拟机==取名==，并选择虚拟机==存放路径==（注意：建议存放目录有20G+的磁盘空余，路径不建议有中文出现）

![1761822391250](D:\桌面\windows安装CentOS7流程.assets\1761822391250.png)

5、设置虚拟机==占用磁盘最大容量==（建议20G+），选择==拆分成多个文件==（本身存放虚拟机的磁盘的空闲容量较小如30G，可能都30G空闲空间中都没有一块能容纳20G的一整块文件的空间）

![1761822761184](D:\桌面\windows安装CentOS7流程.assets\1761822761184.png)

6、进入==自定义硬件==

![1761822819084](D:\桌面\windows安装CentOS7流程.assets\1761822819084.png)

7、根据自己需要配置的硬件大小

> 查看计算机硬件配置方式
>
> 1.命令行界面CLI
>
> 1) systeminfo: 显示操作系统版本、计算机名称、处理器型号、内存大小等详细信息。
>
> 2) dxdiag：设备全部信息（90%以上）
>
> 2.图形化工具GUI
>
> 1) DirectX：

![1761823710087](D:\桌面\windows安装CentOS7流程.assets\1761823710087.png)

8、点击==完成==，进入到正式的安装界面

![1761823892465](D:\桌面\windows安装CentOS7流程.assets\1761823892465.png)

9、光标点击==Install CentOS 7==（白色字体），再按 `Enter` 键，开始安装。（注：鼠标退出虚拟机内部：`Ctrl+Alt`键、鼠标；输入进入虚拟机内部：`Ctrl+G`键，==善于观察软件的提示信息==）

![1761824088331](D:\桌面\windows安装CentOS7流程.assets\1761824088331.png)

10、语言选择==简体中文==，继续

![1761824181877](D:\桌面\windows安装CentOS7流程.assets\1761824181877.png)

12、找到警告图标，这需要我们确认CentOS 7的正式安装位置（分配的20G虚拟空间位置）

> 特别提醒：软件选择(S)最小安装，如果需要==图形化操作系统界面==，需要进行选择，如果不需要图形化界面则不选择即可。

![1761824511573](D:\桌面\windows安装CentOS7流程.assets\1761824511573.png)



13、分区：选择默认的==自动配置分区==，点击==完成==。（注：不用注重其他磁盘配置，因为还没进行系统及学习，不用考虑过多）

![1761825065992](D:\桌面\windows安装CentOS7流程.assets\1761825065992.png)

14、点击开始安装，在系统进行安装过程中，必须设置root账号密码，创建用户（注：CentOS相当于一家公司，root相当于管理员，用户相当于员工）

![1761825059243](D:\桌面\windows安装CentOS7流程.assets\1761825059243.png)

15、设置root密码，如果密码过于简单，需要连续==点击两次**完成**==。（注：==root密码需要牢记和保密==，如果忘记了root就只能重新安装CentOS 7了）

![1761825274941](D:\桌面\windows安装CentOS7流程.assets\1761825274941.png)

16、创建用户 可选项，（注：相当于公司入职了一名员工）

![1761825312268](D:\桌面\windows安装CentOS7流程.assets\1761825312268.png)

17、点击<kbd>完成配置</kbd>，即安装成功，点击<kbd>重启</kbd>，即可进入CentOS 7操作系统界面。![1761825631376](D:\桌面\windows安装CentOS7流程.assets\1761825631376.png)

![1761825906858](D:\桌面\windows安装CentOS7流程.assets\1761825906858.png)

18、进入系统，并登录

![1761826044184](D:\桌面\windows安装CentOS7流程.assets\1761826044184.png)



## CentOS 7图形化界面安装

通常情况下虚拟机无法连接网络，需要先进行网络配置。

1、 检查当前安装模式

在终端输入以下命令，检查系统是否已安装图形界面：

```bash
systemctl get-default
```

![1761839641754](D:\桌面\windows安装CentOS7流程.assets\1761839641754.png)

> - 如果返回 *multi-user.target*，表示当前是命令行模式。
> - 如果返回 *graphical.target*，说明已安装图形界面。

2、安装GNOME桌面环境

> 须知：
>
> ​	红帽系统官方通知CentOS7.X 系统于美国时间2024年7月1日全面停止维护，导致全网的CentOS7.X 系统无法使用，需要更换yum源后即可恢复正常使用。
>
> 一键更换yum源命令：
>
> ```bash
> # 支持CentOS7全系列更换YUM源，阿里云YUM源作为主要仓库，Vault源作为备份仓库。
> curl -O https://file.tsyvps.com/yumcentos7.sh && chmod +x yumcentos7.sh && ./yumcentos7.sh
> ```

```bash
# 更新系统包管理器（更新yum源，目前不能更新了，若更新了又会回到CentOS源：死循环）
# yum update -y

# 安装 X Window 系统（可选，如果未安装）：（包括 音频服务、图形渲染等等服务受限制，但不影响Linux内核的运行）
# sudo yum groupinstall "X Window System" --setopt=group_package_types=mandatory,default,optional -y

# 安装GNOME桌面
yum groupinstall "GNOME Desktop" -y
```

3、 设置图形界面为默认启动

```bash
# 设置图形界面为默认
systemctl set-default graphical.target
```

4、重启CentOS

```
# 方式一：先关机 再 手动启动
shoutdown -h now

# 方式二：重启
shutdown -r now
```

![1761843379283](D:\桌面\windows安装CentOS7流程.assets\1761843379283.png)

5、重启后，系统会直接进入 GNOME 图形界面。如果未自动进入，可以手动启动：

```bash
startx
```

> 注意事项与提示
>
> - 确保网络连接正常，否则无法下载所需的软件包。
>
> - 如果需要远程访问图形界面，可以结合安装 *xrdp* 实现远程桌面功能。
>
> - 安装完成后，可通过以下命令验证已安装的环境：
>
>   ```bash
>   yum grouplist
>   ```
>
>   <img src="D:/%E6%A1%8C%E9%9D%A2/windows%E5%AE%89%E8%A3%85CentOS7%E6%B5%81%E7%A8%8B.assets/image-20251031093440518-1761874571596-1.png" alt="image-20251031093440518" style="zoom: 50%;" />





## CentOS 7 网络配置

### 一、配置VMware网络

#### 1 配置VMware虚拟网络

> - 打开VMware Workstation
> - 点击菜单 "编辑" → "虚拟网络编辑器"
> - 选择 "NAT模式"（通常为VMnet8）
> - 确保 "将主机虚拟适配器连接到此网络" 已勾选
> - 点击 "NAT设置"，记下网关IP（通常是[192.168.xxx](https://192.168.xxx/).2）
> - 点击 "确定" 保存

1、点击菜单 "编辑" → "虚拟网络编辑器"

![1761827069342](D:\桌面\windows安装CentOS7流程.assets\1761827069342.png)

2、选择 "NAT模式"（通常为VMnet8），确保 "将主机虚拟适配器连接到此网络" 已勾选

> 注：需要点击 "==更改设置=="，方可进行配置修改，一般不需要点击，默认配置好了，只需要记下==网关IP==。

![1761827592767](D:\桌面\windows安装CentOS7流程.assets\1761827592767.png)

3、点击 "NAT设置"，记下网关IP（通常是192.168.xxx.2）

![1761827315470](D:\桌面\windows安装CentOS7流程.assets\1761827315470.png)

4、点击 "确定" 保存

![1761827450655](D:\桌面\windows安装CentOS7流程.assets\1761827450655.png)

#### 2 配置虚拟机网络适配器

1、在VMware中选中你的CentOS虚拟机

![1761827986906](D:\桌面\windows安装CentOS7流程.assets\1761827986906.png)

2、点击"虚拟机" → "设置"

![1761827830762](D:\桌面\windows安装CentOS7流程.assets\1761827830762.png)

3、选择 "网络适配器"，确保已连接且选择"NAT模式"，点击 "确定"

![1761828088490](D:\桌面\windows安装CentOS7流程.assets\1761828088490.png)



### 二、配置CentOS 7网络

前提：VMware的服务确保已经开启（闭坑：之前配了一晚上Linux系统中的网路配置，没想到windows中没开启相关服务，导致CentOS无法联网，之前手痒关闭了一些windows中服务😭）

![1761838525971](D:\桌面\windows安装CentOS7流程.assets\1761838525971.png)

1、 启动CentOS并登录root用户

![1761828304267](D:\桌面\windows安装CentOS7流程.assets\1761828304267.png)

2、查看网络接口

```ba
ip addr
# 或
ifconfig
或
ping baidu.com
```

![1761828514992](D:\桌面\windows安装CentOS7流程.assets\1761828514992.png)

![1761838737901](D:\桌面\windows安装CentOS7流程.assets\1761838737901.png)

> 注：如果有类似的结果则说明，CentOS能连接网络，就不需要配置网络了。如果没有回复则参考下面内容：

3、配置网络连接

```bash
# 进入网络配置目录
cd /etc/sysconfig/network-scripts/

# 查看网络配置文件，通常为ifcfg-ens33或ifcfg-ens32
ls ifcfg-*

# 编辑网络配置文件（以ifcfg-ens33为例）
vi ifcfg-ens33
```

![1761828733250](D:\桌面\windows安装CentOS7流程.assets\1761828733250.png)

### 配置网络的3种方式

#### 方式一NAT模式

>  vi /etc/sysconfig/network-scripts/ifcfg-ens33

方式一：dhcp动态分配宿主机IP

```text
TYPE=Ethernet	 # 网络类型（通常是Ethemet，以太网）
PROXY_METHOD=none	#  指定了代理方法为 默认 dhcp
BROWSER_ONLY=no		# 指定浏览器不独占网络连接
BOOTPROTO=dhcp	 # 引导协议，IP的配置方法[none|static|bootp|dhcp]（引导时不使用协议|静态分配IP|BOOTP协议|DHCP协议）
DEFROUTE=yes	# 指定该接口为默认路由
IPV4_FAILURE_FATAL=no	# 设置IPv4失败时不致命
IPV6INIT=yes # IPV6是否有效（yes/no）
IPV6_AUTOCONF=yes
IPV6_DEFROUTE=yes
IPV6INIT=yes # IPV6是否有效（yes/no）
IPV6_ADDR_GEN_MODE=stable-privacy
NAME=ens33 # 网卡名，接口名称
UUID=9c863b9c-f7f4-4066-a430-945851e79dae # 全局唯一标识，接口的唯一标识符
DEVICE=ens33 # 系统逻辑设备名，设备名称
ONBOOT=yes # 系统启动的时候网络接口是否自动启动（yes/no），即系统启动时是否 启动网络服务
```

方式二：使用静态IP，配置如下：

```text
TYPE=Ethernet
PROXY_METHOD=none
BROWSER_ONLY=no
BOOTPROTO=static	# IP的配置方法为静态分配id
DEFROUTE=yes
IPV4_FAILURE_FATAL=no	# 设置IPv6失败时不致命。

# 这些配置通常没有问题，但如果您不需要IPv6，可以设置 IPV6INIT=no 来禁用IPv6。
IPV6INIT=yes # IPV6是否有效（yes/no）
IPV6_AUTOCONF=yes
IPV6_DEFROUTE=yes
IPV6INIT=yes
IPV6_ADDR_GEN_MODE=stable-privacy	# 设置IPv6地址生成模式为稳定隐私。


NAME=ens33
UUID=9c863b9c-f7f4-4066-a430-945851e79dae
DEVICE=ens33
ONBOOT=yes

# IP地址配置：
IPADDR=192.168.xxx.100  # 静态IP地址，指定Linux的的局域网网址，与网关同网段
NETMASK=255.255.255.0	# 子网掩码，IP的配置方法为静态分配id
GATEWAY=192.168.xxx.2   # 网关，之前记下的网关IP

# DNS配置：
DNS1=8.8.8.8	# 域名服务器，可以是网关ip，（DNS, domain name server，域名系统，即将域名解析为IP地址的互联网的服务工具）
# 这个DNS服务器是Google的公共DNS，通常是有效的。但是，如果您的网络环境要求使用特定的DNS服务器，您需要更改这个设置。
```

![1761839331069](D:\桌面\windows安装CentOS7流程.assets\1761839331069.png)

5、 重启网络服务

```bash
systemctl restart network
或者
service network restart
```

![1761839510257](D:\桌面\windows安装CentOS7流程.assets\1761839510257.png)

6、 测试网络连接

```bash
ping www.baidu.com
# 按Ctrl+C停止
```

![1761839575947](D:\桌面\windows安装CentOS7流程.assets\1761839575947.png)





## 补充



### 镜像是什么

> 1. 镜像是什么

> ​	镜像是一种轻量级、可执行的独立软件包，用来打包软件运行环境和基于运行环境开发的软件，它包含运行某个软件所需的所有内容，包括代码、运行时（库、环境变量和配置文件）。镜像的特点包括稳定性高、社区支持、长期支持、免费和开源、兼容性好、安全性高、灵活的定制性、轻量级和可移植性、软件包管理、广泛的硬件支持以及活跃的社区。



> 2. 镜像分类
>
> ​	使用镜像时需要注意，选择合适的镜像对于系统安装后的使用体验和性能表现至关重要。例如，在安装Linux系统时，可以选择不同类型的ISO镜像，如Minimal、DVD、KDE等，每种镜像都有其特定的用途和特点。



> 3. 镜像使用场景
>
> ​	镜像的使用场景广泛，包括但不限于服务器环境、开发和测试环境、云平台部署等。它们可以用于快速部署应用程序，确保环境的一致性，并简化软件的分发和管理过程。



> 4. CentOS 7镜像与Docker中的镜像有联系也有区别
>
> 联系在于，它们都是用于创建虚拟化环境的技术，可以用于快速部署和运行软件。
>
> 区别在于:
>
> - CentOS 7镜像通常指的是操作系统级别的镜像，用于安装和运行整个操作系统，
> - 而Docker镜像则是一种轻量级的、用于创建容器化应用的镜像。
>
> - Docker镜像可以包含操作系统、应用程序及其依赖，但它们通常比传统的操作系统镜像要小，因为它们是基于层的，可以共享公共层来减少存储空间和提高构建速度。

> 5. 国内开源镜像网站
>
> ​	为什么需要国内镜像网站，是因为它们提供了高速、稳定的开源软件下载服务，对于国内用户来说，访问这些镜像站通常比访问国外的镜像站要快得多，这可以大大减少下载和更新软件的时间。此外，国内镜像站还可能提供一些特定于本地的服务和支持，比如中文文档和本地技术支持，这对于国内用户来说是非常有帮助的。

> 这些开源镜像站的特点包括：
>
> - 高速稳定：采用了高速网络连接和分布式存储技术，能够提供快速、稳定的下载服务。
> - 全面丰富：收录了大量的开源软件，涵盖了多个领域和多个版本，用户可以方便地找到所需的软件。
> - 安全可靠：定期更新软件包，并进行安全检测，确保用户下载的软件是安全可靠的。



### 占用磁盘对比

> 1. 安装CentOS 7 的命令命令行界面（内核），占用磁盘空间 -> 1.5G；运行时，占用磁盘空间 -> 3.6G
> 2. 安装CentOs 7 的图形化界面(GNOME Desktop)，占用磁盘空间 -> 6.7G；运行时，占用磁盘空间 -> 

![1761839720788](D:\桌面\windows安装CentOS7流程.assets\1761839720788.png)

### Linux中没有安装"X Window System"而是直接安装"GNOME Desktop"会怎么样

在 Linux 系统中，X Window System（通常简称为 X11 或 X）和 GNOME Desktop 是两个不同层次的组件，它们在图形用户界面（GUI）的构建中扮演着不同的角色。如果在 Linux 系统中没有安装 X Window System 而直接安装 GNOME Desktop，可能会出现以下情况：

#### 1. **无法正常启动图形界面**
   - **原因**：GNOME Desktop 是一个桌面环境，它依赖于底层的显示服务器（如 X Window System 或 Wayland）来管理和显示图形界面。如果没有 X Window System 或其他显示服务器，GNOME Desktop 将无法正常启动。
   - **表现**：系统启动时，可能会停留在命令行界面，无法进入图形界面。

#### 2. **部分功能受限**
   - **原因**：即使 GNOME Desktop 的某些组件可以运行，但它们可能无法正常工作，因为这些组件依赖于 X Window System 提供的显示和窗口管理功能。
   - **表现**：例如，窗口管理、多显示器支持、图形渲染等功能可能会出现异常或完全不可用。

#### 3. **依赖问题**
   - **原因**：GNOME Desktop 的安装包通常会依赖于 X Window System 或其他显示服务器的相关库和工具。如果没有安装这些依赖项，安装过程可能会失败或报错。
   - **表现**：在安装 GNOME Desktop 时，包管理器可能会提示缺少必要的依赖项，导致安装无法完成。

#### 4. **系统稳定性问题**
   - **原因**：没有底层的显示服务器，系统在处理图形相关任务时可能会出现不稳定的情况，甚至可能导致系统崩溃。
   - **表现**：系统可能会频繁出现错误，尤其是在尝试启动图形应用程序时。

#### 5. **兼容性问题**
   - **原因**：许多图形应用程序和工具都依赖于 X Window System 或其他显示服务器。如果没有这些底层支持，这些应用程序可能无法正常运行。
   - **表现**：一些图形应用程序可能无法启动，或者在启动时出现错误提示。

#### 正确的安装顺序
为了确保系统能够正常运行图形界面，建议按照以下顺序安装：

1. **安装 X Window System**：
   - 在大多数 Linux 发行版中，可以使用包管理器安装 X Window System。例如，在基于 Debian 的系统中，可以运行以下命令：
     ```bash
     sudo apt-get update
     sudo apt-get install xorg
     ```
   - 在基于 Red Hat 的系统中，可以运行以下命令：
     ```bash
     sudo dnf install xorg-x11-server-utils
     ```

2. **安装 GNOME Desktop**：
   - 在基于 Debian 的系统中，可以运行以下命令：
     ```bash
     sudo apt-get install gnome-desktop-environment
     ```
   - 在基于 Red Hat 的系统中，可以运行以下命令：
     ```bash
     sudo dnf groupinstall "GNOME Desktop"
     ```

#### 总结
​	在 Linux 系统中，X Window System 是 GNOME Desktop 的基础依赖。没有安装 X Window System 而直接安装 GNOME Desktop，会导致图形界面无法正常启动，部分功能受限，依赖问题，系统稳定性问题以及兼容性问题。因此，建议在安装 GNOME Desktop 之前，先安装 X Window System 或其他显示服务器，以确保系统的正常运行。

### 常用命令

#### 1 CentOS重启命令

```bash
1. 使用 reboot 命令
这是最简单的重启方式，直接执行以下命令即可立即重启系统：
sudo reboot

2. 使用 shutdown -r now 命令
此命令也可以立即重启系统，其中 -r 表示重启，now 表示立即执行：
sudo shutdown -r now

3. 延迟重启
可以通过 shutdown 命令设置延迟时间。例如，10 分钟后重启：
sudo shutdown -r +10

4. 定时重启
指定具体时间进行重启，例如在晚上 20:35 重启：
sudo shutdown -r 20:35

5. 取消已计划的重启
如果之前设置了延迟或定时重启，可以通过以下命令取消：
sudo shutdown -c
```

> 注意事项
>
> - 使用这些命令需要管理员权限（*root* 用户或使用 *sudo*）。
> - 在执行重启前，请确保保存所有未完成的工作，以免数据丢失。
> - 如果是生产环境，建议提前通知用户并安排好维护时间。



#### 2 CentOS网络配置指南

在CentOS 7中配置网络是一个常见的任务，特别是在使用虚拟机时。以下是详细的步骤，帮助你在CentOS 7中配置网络。

```bash
#1. 更改网络配置文件

# 首先，进入网络配置文件目录并编辑相应的配置文件。假设你的网络接口是ens33，你需要编辑/etc/sysconfig/network-scripts/ifcfg-ens33文件：
vi /etc/sysconfig/network-scripts/ifcfg-ens33

#在文件中进行以下修改：
BOOTPROTO=static
ONBOOT=yes
IPADDR=192.168.XX.250
NETMASK=255.255.255.0
GATEWAY=192.168.XX.1
DNS1=114.114.114.114
DNS2=8.8.8.8

# 这些设置将网络接口配置为静态IP，并启用网络接口。

# 2. 编辑DNS配置文件（不用管知道就行，重启网络服务，Linux系统自动添加 域名服务）
# 接下来，编辑DNS配置文件/etc/resolv.conf，添加DNS服务器地址：
vi /etc/resolv.conf
# 添加以下内容：

nameserver 114.114.114.114
nameserver 8.8.8.8

# 3. 重启网络服务
# 完成上述配置后，重启网络服务以使更改生效：
service network restart

# 4. 验证网络连接

# 最后，使用ping命令验证网络连接是否成功：

ping www.baidu.com
# 如果能够成功ping通，说明网络配置已经正确。
```

#### 3 测试Linux是否联网

```bash
# 使用ping命令：在终端输入 ping www.baidu.com，如果能够收到回应，说明可以正常连接到互联网。 

# 使用ifconfig命令：输入 ifconfig 查看网络接口信息，如果显示了网络接口，表示已经连接到网络。 

# 使用curl或wget命令：输入 curl -I http://www.baidu.com 或 wget http://www.baidu.com 来检测是否可以访问互联网。 

# 检查网络接口状态：确保网络接口已经激活，并且具有正确的IP地址、子网掩码和网关设置。 

# 使用traceroute命令：可以检测数据包从服务器到目标主机的路径，帮助定位网络问题。
```









