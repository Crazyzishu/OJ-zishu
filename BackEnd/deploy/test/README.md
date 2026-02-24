# OJ系统Docker容器管理指南

## 📋 文件说明

- `docker-compose.yml` - 主要的容器编排文件（已优化）
- `start-all-services.bat` - 完整启动脚本（推荐日常使用）
- `quick-fix.bat` - 快速修复脚本（电脑重启后使用）
- `diagnose.bat` - 系统诊断工具
- `init-database.sql` - 数据库初始化脚本

## 🔧 日常使用流程

### 首次启动
```bash
# 1. 初始化数据库（只需要执行一次）
docker exec oj-zishu mysql -uroot -p123456 < init-database.sql

# 2. 使用完整启动脚本
start-all-services.bat
```

### 电脑重启后启动
```bash
# 方法1: 使用快速修复脚本（推荐）
quick-fix.bat

# 方法2: 使用完整启动脚本
start-all-services.bat
```

## 🚀 启动顺序说明

按照依赖关系分层启动：

1. **第一层：基础数据库**
   - MySQL (3306端口)
   - 等待30秒确保完全启动

2. **第二层：中间件服务**
   - Redis (6379端口)
   - RabbitMQ (5672/15672端口)
   - Elasticsearch (9200/9300端口)
   - 等待45秒确保完全启动

3. **第三层：配置中心**
   - Nacos (8848端口)
   - 等待60秒确保完全启动

4. **第四层：业务服务**
   - XXL-JOB (8080端口)
   - 微服务 (9201-9203端口)
   - 网关和前端

## 🔍 故障排除

### 使用诊断工具
```bash
diagnose.bat
```

### 常见问题解决

**1. Nacos启动失败**
```bash
# 重启Nacos容器
docker restart oj-nacos

# 查看详细日志
docker logs oj-nacos --tail 50
```

**2. 数据库连接失败**
```bash
# 检查MySQL状态
docker exec oj-zishu mysql -uroot -p123456 -e "SHOW DATABASES;"

# 重启MySQL
docker restart oj-zishu
```

**3. 端口冲突**
```bash
# 查看端口占用
netstat -an | findstr :8848

# 杀掉占用进程（谨慎使用）
taskkill /f /pid [进程ID]
```

## 🔐 默认账户信息

- **Nacos**: http://localhost:8848/nacos
  - 用户名: nacos
  - 密码: nacos

- **XXL-JOB**: http://localhost:8080/xxl-job-admin
  - 用户名: admin
  - 密码: 123456

- **RabbitMQ管理界面**: http://localhost:15672
  - 用户名: admin
  - 密码: admin

## 📊 监控命令

```bash
# 查看所有容器状态
docker ps

# 查看容器资源使用
docker stats

# 查看容器日志
docker logs [容器名]

# 实时查看日志
docker logs -f [容器名]
```

## ⚠️ 注意事项

1. **首次启动需要耐心等待**，特别是Nacos需要较长时间初始化
2. **定期备份数据卷**，避免数据丢失
3. **不要随意删除容器**，除非确定要重新初始化
4. **遇到问题先用诊断工具**，再手动排查

## 🔄 更新日志

- 2024-02-24: 优化启动顺序和健康检查机制
- 2024-02-24: 添加完整的诊断和修复工具
- 2024-02-24: 改进网络配置和依赖管理