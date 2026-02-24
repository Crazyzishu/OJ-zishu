@echo off
echo ========================================
echo OJ系统快速修复脚本
echo ========================================

echo 1. 停止所有相关容器
docker stop oj-nacos oj-mysql-server oj-redis-server oj-rabbitMQ-server oj-elasticsearch-server 2>nul
docker rm oj-nacos oj-mysql-server oj-redis-server oj-rabbitMQ-server oj-elasticsearch-server 2>nul

echo 2. 清理Docker网络
docker network prune -f

echo 3. 重新创建网络
docker network create oj-network 2>nul

echo 4. 启动基础服务
docker run -d ^
  --name oj-mysql-server ^
  --network oj-network ^
  -e MYSQL_ROOT_PASSWORD=123456 ^
  -e TZ=Asia/Shanghai ^
  -p 3306:3306 ^
  -v %cd%/mysql/mysqldata:/var/lib/mysql ^
  mysql:8.0 ^
  --character-set-server=utf8mb4 ^
  --collation-server=utf8mb4_general_ci

echo 等待MySQL启动...
timeout /t 30 /nobreak >nul

echo 5. 启动Redis
docker run -d ^
  --name oj-redis-server ^
  --network oj-network ^
  -e REQUIREPASS=123456 ^
  -p 6379:6379 ^
  -v %cd%/redis/data:/data ^
  redis:latest

echo 6. 启动RabbitMQ
docker run -d ^
  --name oj-rabbitMQ-server ^
  --network oj-network ^
  -e RABBITMQ_DEFAULT_USER=admin ^
  -e RABBITMQ_DEFAULT_PASS=admin ^
  -p 5672:5672 ^
  -p 15672:15672 ^
  -v %cd%/rabbit/data:/var/lib/rabbitmq ^
  rabbitmq:3.8.30-management

echo 7. 启动Elasticsearch
docker run -d ^
  --name oj-elasticsearch-server ^
  --network oj-network ^
  -e discovery.type=single-node ^
  -e ES_JAVA_OPTS="-Xms256m -Xmx256m" ^
  -e xpack.security.enabled=false ^
  -p 9200:9200 ^
  -p 9300:9300 ^
  -v %cd%/elasticsearch/es-plugins:/usr/share/elasticsearch/plugins ^
  elasticsearch:8.5.3

echo 等待中间件启动完成...
timeout /t 45 /nobreak >nul

echo 8. 启动Nacos
docker run -d ^
  --name oj-nacos ^
  --network oj-network ^
  -e MODE=standalone ^
  -e JVM_XMS=256m ^
  -e JVM_XMX=256m ^
  -e SPRING_DATASOURCE_PLATFORM=mysql ^
  -e MYSQL_SERVICE_HOST=oj-mysql-server ^
  -e MYSQL_SERVICE_PORT=3306 ^
  -e MYSQL_SERVICE_DB_NAME=oj_nacos_local ^
  -e MYSQL_SERVICE_USER=ojtest ^
  -e MYSQL_SERVICE_PASSWORD=123456 ^
  -p 8848:8848 ^
  -p 9848:9848 ^
  nacos/nacos-server:v2.2.3

echo 等待Nacos启动...
timeout /t 60 /nobreak >nul

echo.
echo 检查服务状态:
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | findstr oj-

echo.
echo ========================================
echo 修复完成！
echo Nacos地址: http://localhost:8848/nacos
echo ========================================