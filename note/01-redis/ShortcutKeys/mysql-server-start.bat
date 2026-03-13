@echo off
setlocal enabledelayedexpansion

:: 定义MySQL相关路径和信息
set "MYSQL_HOME=D:\Instruction-software\mysql-8.0.17-winx64"
set "MYSQL_DATA_DIR=%MYSQL_HOME%\data"
set "MYSQL_LOG_DIR=%MYSQL_HOME%\logs"
set "MYSQL_PORT=3306"
set "MYSQL_USER=root"

:: 获取当前时间
for /f "tokens=2 delims==" %%a in ('wmic os get localdatetime /value') do set datetime=%%a
set "current_time=%datetime:~0,4%-%datetime:~4,2%-%datetime:~6,2% %datetime:~8,2%:%datetime:~10,2%:%datetime:~12,2%"

:: 获取本机IP
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /i "IPv4 Address"') do set "local_ip=%%a"
set "local_ip=%local_ip: =%"

:: 输出启动日志
echo.
echo 正在尝试以管理员权限运行...
echo.
echo 当前时间: %current_time%
echo 本机IP: %local_ip%
echo 服务名称: MySQL
echo MySQL服务所在目录: %MYSQL_HOME%
echo MySQL数据目录: %MYSQL_DATA_DIR%
echo MySQL日志目录: %MYSQL_LOG_DIR%
echo MySQL服务端口号: %MYSQL_PORT%
echo MySQL服务用户: %MYSQL_USER%

:: 启动MySQL服务
net start mysql
if %errorlevel% neq 0 (
    echo.
    echo 无法启动MySQL服务，请以管理员身份运行此脚本。
) else (
    echo.
    echo MySQL服务已成功启动。
    echo.

    :: 获取MySQL进程号
    for /f "tokens=2 delims=," %%a in ('tasklist /fi "IMAGENAME eq mysqld.exe" /fo csv /nh') do set "mysql_pid=%%a"
    set "mysql_pid=!mysql_pid:~1,-1!"
    echo MySQL进程号: !mysql_pid!

    :: 检查MySQL服务是否对外开放
    echo.
    echo 查看MySQL服务对外开放:
    echo "  协议  本地地址          外部地址        状态"
    for /f "tokens=1-4" %%a in ('netstat -an ^| findstr ":3306"') do (
        echo "  %%a    %%b           %%c              %%d"
    )
)

pause