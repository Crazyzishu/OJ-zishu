@echo off
echo ========================================
echo OJ系统诊断工具
echo ========================================

echo 检查Docker服务状态...
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: Docker服务未运行！请先启动Docker Desktop
    exit /b 1
)

echo.
echo 当前运行的容器:
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo.
echo 检查关键服务...

echo 1. 检查MySQL连接...
docker exec oj-zishu mysql -uroot -p123456 -e "SELECT 1;" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ MySQL连接正常
) else (
    echo ✗ MySQL连接失败
)

echo 2. 检查Redis连接...
docker exec oj-redis redis-cli -a 123456 ping >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Redis连接正常
) else (
    echo ✗ Redis连接失败
)

echo 3. 检查Nacos状态...
curl -s http://localhost:8848/nacos >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Nacos服务正常
) else (
    echo ✗ Nacos服务异常
)

echo 4. 检查端口占用...
echo MySQL端口(3306):
netstat -an | findstr :3306 | findstr LISTENING >nul
if %errorlevel% equ 0 (echo ✓ 端口正常) else (echo ✗ 端口异常)

echo Redis端口(6379):
netstat -an | findstr :6379 | findstr LISTENING >nul
if %errorlevel% equ 0 (echo ✓ 端口正常) else (echo ✗ 端口异常)

echo Nacos端口(8848):
netstat -an | findstr :8848 | findstr LISTENING >nul
if %errorlevel% equ 0 (echo ✓ 端口正常) else (echo ✗ 端口异常)

echo.
echo 容器日志摘要:
echo === MySQL最后10行日志 ===
docker logs --tail 10 oj-zishu 2>nul

echo === Nacos最后10行日志 ===
docker logs --tail 10 oj-nacos 2>nul

echo.
echo ========================================
echo 诊断完成
echo ========================================