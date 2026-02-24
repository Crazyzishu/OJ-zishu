@echo off
echo ========================================
echo OJ系统容器启动脚本
echo ========================================

echo 正在清理可能存在的僵尸进程...
taskkill /f /im java.exe 2>nul
taskkill /f /im mysqld.exe 2>nul

echo.
echo 步骤1: 启动基础数据库服务
echo ================================
docker-compose up -d oj-mysql-server
echo 等待MySQL启动完成...
timeout /t 30 /nobreak >nul

echo.
echo 步骤2: 启动中间件服务
echo ================================
docker-compose up -d oj-redis-server oj-rabbitMQ-server oj-elasticsearch-server
echo 等待中间件启动完成...
timeout /t 45 /nobreak >nul

echo.
echo 步骤3: 启动Nacos配置中心
echo ================================
docker-compose up -d oj-nacos-server
echo 等待Nacos启动完成...
timeout /t 60 /nobreak >nul

echo.
echo 步骤4: 启动调度中心
echo ================================
docker-compose up -d oj-xxl-job-server
echo 等待XXL-JOB启动完成...
timeout /t 30 /nobreak >nul

echo.
echo 步骤5: 启动微服务
echo ================================
docker-compose up -d oj-system oj-friend oj-job oj-judge
echo 等待微服务启动完成...
timeout /t 60 /nobreak >nul

echo.
echo 步骤6: 启动网关和前端
echo ================================
docker-compose up -d oj-gateway oj-nginx-server
echo 等待网关启动完成...
timeout /t 30 /nobreak >nul

echo.
echo 步骤7: 检查所有服务状态
echo ================================
echo.
echo 当前运行的容器:
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
echo.
echo 健康检查状态:
docker ps --format "table {{.Names}}\t{{.Status}}" | findstr -v "CONTAINER"

echo.
echo ========================================
echo 启动完成！
echo 访问地址:
echo Nacos: http://localhost:8848/nacos (用户名/密码: nacos/nacos)
echo XXL-JOB: http://localhost:8080/xxl-job-admin (用户名/密码: admin/123456)
echo 前端页面: http://localhost
echo ========================================