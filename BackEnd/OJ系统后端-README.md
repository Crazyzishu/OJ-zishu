# Online Judge System - 后端微服务项目

## 项目概述

这是一个基于Spring Cloud微服务架构的在线判题系统(Online Judge System)，主要用于编程竞赛和在线编程练习。该系统采用现代化的微服务架构设计，具备高并发处理能力、完善的缓存机制和安全的身份认证体系。

## 技术架构概览

### 核心技术栈
- **Spring Boot 3.0.1** - 微服务基础框架
- **Spring Cloud 2022.0.0** - 微服务治理
- **Spring Cloud Alibaba 2022.0.0.0-RC2** - 阿里巴巴微服务组件
- **Java 17** - 运行环境
- **Maven** - 项目构建工具

### 主要中间件
- **Nacos 2.2.2** - 服务注册发现与配置中心
- **MySQL 8.0** - 主数据库
- **Redis** - 缓存和会话存储
- **RabbitMQ 3.8.30** - 消息队列
- **Elasticsearch 8.5.3** - 全文搜索引擎
- **Docker** - 容器化部署和代码沙箱
- **XXL-JOB 2.4.0** - 分布式任务调度

## 微服务模块架构

### 1. 网关服务 (oj-gateway)
**端口: 19090**

作为系统的统一入口，负责请求路由、身份认证和权限校验。

**主要功能:**
- 统一API网关
- JWT令牌验证
- 请求转发和负载均衡
- 跨域处理
- 安全防护

**核心技术:**
```yaml
- Spring Cloud Gateway
- JWT认证
- Redis缓存验证
- 白名单机制
```

### 2. 系统管理服务 (oj.system)
**端口: 9201**

B端后台管理系统服务，提供管理员功能。

**主要功能:**
- 系统用户管理
- 题库管理（增删改查）
- 竞赛管理（创建、发布、编辑）
- 题目与竞赛关联管理
- 用户状态管理

**核心组件:**
```java
- 系统用户认证
- 权限控制
- 数据管理API
- MyBatis-Plus ORM
```

### 3. 用户服务 (oj-friend)
**端口: 9202**

C端用户面向服务，提供用户交互功能。

**主要功能:**
- 用户注册登录（手机号+验证码）
- 竞赛列表展示
- 题目练习和提交
- 竞赛排名查询
- 个人信息管理
- 文件上传下载
- 消息通知

**特色功能:**
```java
- 阿里云短信验证码
- Redis缓存优化
- Elasticsearch全文搜索
- RabbitMQ异步消息处理
```

### 4. 判题服务 (oj-judge)
**端口: 9204**

核心判题引擎服务，负责代码执行和结果判定。

**主要功能:**
- 代码编译执行
- Docker沙箱隔离
- 资源限制控制
- 测试用例验证
- 结果分析反馈

**核心技术:**
```java
- Docker容器化沙箱
- 资源监控（CPU、内存、时间）
- 容器池管理
- 多语言支持（Java为主）
```

### 5. 任务调度服务 (oj-job)
**端口: 9203**

分布式定时任务服务，处理后台统计和消息推送。

**主要功能:**
- 竞赛状态统计
- 热门题目排行
- 竞赛结果通知
- 用户排名更新
- 消息批量推送

**调度任务:**
```java
- @XxlJob("examListOrganizeHandler") - 竞赛列表组织
- @XxlJob("examResultHandler") - 竞赛结果处理
- @XxlJob("hostQuestionListHandler") - 热门题目统计
```

## 数据库设计

### 核心数据表结构

#### 1. 系统用户表 (tb_sys_user)
```sql
CREATE TABLE tb_sys_user (
    user_id BIGINT UNSIGNED NOT NULL COMMENT '用户id（主键）',
    user_account VARCHAR(20) NOT NULL COMMENT '账号',
    nick_name VARCHAR(20) COMMENT '昵称',
    password CHAR(60) NOT NULL COMMENT '密码',
    PRIMARY KEY (user_id)
);
```

#### 2. 题目表 (tb_question)
```sql
CREATE TABLE tb_question (
    question_id BIGINT UNSIGNED NOT NULL COMMENT '题目id',
    title VARCHAR(50) NOT NULL COMMENT '题目标题',
    difficulty TINYINT NOT NULL COMMENT '题目难度 1简单 2中等 3困难',
    time_limit INT NOT NULL COMMENT '时间限制(ms)',
    space_limit INT NOT NULL COMMENT '空间限制(byte)',
    content VARCHAR(1000) NOT NULL COMMENT '题目内容',
    question_case VARCHAR(1000) COMMENT '题目用例',
    default_code VARCHAR(500) NOT NULL COMMENT '默认代码块',
    main_fuc VARCHAR(500) NOT NULL COMMENT 'main函数',
    PRIMARY KEY(question_id)
);
```

#### 3. 竞赛表 (tb_exam)
```sql
CREATE TABLE tb_exam (
    exam_id BIGINT UNSIGNED NOT NULL COMMENT '竞赛id（主键）',
    title VARCHAR(50) NOT NULL COMMENT '竞赛标题',
    start_time DATETIME NOT NULL COMMENT '竞赛开始时间',
    end_time DATETIME NOT NULL COMMENT '竞赛结束时间',
    status TINYINT NOT NULL DEFAULT '0' COMMENT '发布状态 0未发布 1已发布',
    PRIMARY KEY(exam_id)
);
```

#### 4. 用户表 (tb_user)
```sql
CREATE TABLE tb_user (
    user_id BIGINT UNSIGNED NOT NULL COMMENT '用户id（主键）',
    nick_name VARCHAR(20) COMMENT '用户昵称',
    head_image VARCHAR(100) COMMENT '用户头像',
    phone CHAR(11) NOT NULL COMMENT '手机号',
    status TINYINT NOT NULL COMMENT '状态 0拉黑 1正常',
    PRIMARY KEY(user_id)
);
```

#### 5. 用户提交记录表 (tb_user_submit)
```sql
CREATE TABLE tb_user_submit (
    submit_id BIGINT UNSIGNED NOT NULL COMMENT '提交记录id',
    user_id BIGINT UNSIGNED NOT NULL COMMENT '用户id',
    question_id BIGINT UNSIGNED NOT NULL COMMENT '题目id',
    exam_id BIGINT UNSIGNED COMMENT '竞赛id',
    program_type TINYINT NOT NULL COMMENT '代码类型 0Java 1CPP',
    user_code TEXT NOT NULL COMMENT '用户代码',
    pass TINYINT NOT NULL COMMENT '是否通过 0未通过 1通过',
    exe_message VARCHAR(500) NOT NULL COMMENT '执行结果',
    score INT NOT NULL DEFAULT '0' COMMENT '得分',
    PRIMARY KEY(submit_id)
);
```

## 核心业务流程

### 1. 用户认证流程
```
1. 用户输入手机号获取验证码
2. 系统生成固定验证码(485679)或发送真实短信
3. 用户输入验证码进行登录
4. 服务端验证验证码有效性
5. 生成JWT令牌并存储到Redis
6. 返回token给客户端
7. 后续请求携带token进行身份验证
```

### 2. 代码判题流程
```
1. 用户提交代码到oj-friend服务
2. 服务组装判题参数发送到oj-judge服务
3. 判题服务获取Docker容器（从容器池）
4. 将用户代码写入容器指定目录
5. 编译用户代码
6. 执行代码并传入测试用例
7. 监控资源使用情况（内存、时间）
8. 收集执行结果和输出
9. 对比期望输出进行判定
10. 记录判题结果到数据库
11. 返回判题结果给用户
```

### 3. 缓存优化策略
```
Redis缓存层次：
1. 竞赛列表缓存 (e:t:l:type:userId)
2. 竞赛详情缓存 (e:d:examId)  
3. 题目列表缓存 (q:l)
4. 热门题目缓存 (q:h:l)
5. 用户信息缓存 (u:d:userId)
6. 排名列表缓存 (e:r:l:examId)
7. 消息列表缓存 (u:m:l:userId)
```

## 部署架构

### Docker Compose部署
项目采用Docker容器化部署，包含以下服务：

```yaml
核心服务层：
- oj-mysql-server (MySQL 8.0)
- oj-redis-server (Redis latest)
- oj-nacos-server (Nacos v2.2.2)
- oj-rabbitMQ-server (RabbitMQ 3.8.30)
- oj-elasticsearch-server (Elasticsearch 8.5.3)

应用服务层：
- oj-gateway (网关服务)
- oj-system (系统管理服务)
- oj-friend (用户服务)
- oj-judge (判题服务)
- oj-job (任务调度服务)
- oj-nginx-server (反向代理)

基础设施：
- oj-xxl-job-server (任务管理平台)
- oj-kibana-server (日志分析)
```

### 端口映射
```
- 8848: Nacos控制台
- 9200: Elasticsearch
- 5672: RabbitMQ服务端口
- 15672: RabbitMQ管理界面
- 6379: Redis
- 3306: MySQL
- 19090: 网关服务
- 9201: 系统管理服务
- 9202: 用户服务
- 9203: 任务调度服务
- 9204: 判题服务
- 80: Nginx HTTP
- 443: Nginx HTTPS
```

## 性能优化措施

### 1. 数据库优化
- 使用MyBatis-Plus提高开发效率
- 合理设计索引结构
- 连接池配置优化
- SQL语句优化

### 2. 缓存策略
- 多级缓存架构（本地缓存+Redis）
- 热点数据预加载
- 缓存失效策略
- 缓存穿透防护

### 3. 容器化优化
- Docker容器池预创建
- 资源限制配置
- 容器复用机制
- 沙箱安全隔离

### 4. 异步处理
- RabbitMQ消息队列解耦
- 异步任务处理
- 批量操作优化

## 安全机制

### 1. 身份认证
- JWT令牌机制
- Redis存储用户会话
- 令牌自动续期
- 多端登录控制

### 2. 权限控制
- 基于角色的访问控制(RBAC)
- API接口白名单
- 请求签名验证
- 敏感操作二次确认

### 3. 数据安全
- 密码BCrypt加密存储
- 敏感信息脱敏显示
- SQL注入防护
- XSS攻击防范

### 4. 系统安全
- Docker沙箱隔离
- 资源使用限制
- 网络访问控制
- 日志审计追踪

## 监控与运维

### 1. 服务监控
- Nacos服务健康检查
- Docker容器状态监控
- 数据库连接池监控
- Redis性能监控

### 2. 日志管理
- 统一日志格式
- 日志级别控制
- 异常堆栈追踪
- 性能指标记录

### 3. 故障处理
- 服务降级策略
- 熔断机制
- 自动故障恢复
- 告警通知机制

## 项目亮点

### 1. 技术先进性
- 采用最新Spring Boot 3和Java 17
- 微服务架构设计合理
- 容器化部署方案成熟
- 多种中间件集成运用

### 2. 架构合理性
- 服务拆分粒度适中
- 高内聚低耦合设计
- 缓存策略科学有效
- 异步处理提升性能

### 3. 业务完整性
- 功能模块覆盖全面
- 业务流程设计完善
- 用户体验考虑周到
- 扩展性强易维护

### 4. 性能表现
- 高并发处理能力
- 快速响应用户体验
- 资源利用效率高
- 系统稳定性好

## 学习价值

该项目对于软件工程学生具有很高的学习价值：

### 技术技能提升
- **微服务架构实践** - 理解服务拆分、通信、治理
- **分布式系统设计** - 掌握负载均衡、容错、一致性
- **容器化技术** - Docker容器编排和管理
- **中间件应用** - Redis、RabbitMQ、Elasticsearch实战
- **安全机制实现** - JWT、OAuth2、权限控制

### 工程实践能力
- **DevOps理念** - CI/CD、自动化部署
- **性能优化** - 缓存、数据库、代码层面优化
- **监控运维** - 日志收集、指标监控、故障排查
- **团队协作** - Git工作流、代码规范、文档编写

### 业务理解深度
- **在线教育领域** - 理解OJ系统业务逻辑
- **竞赛平台运营** - 用户管理、内容管理、数据分析
- **产品思维培养** - 用户体验、功能规划、迭代优化

这个项目涵盖了现代互联网应用开发的核心技术和最佳实践，是非常优秀的实习项目选择，能够帮助你在求职时展现扎实的技术功底和工程实践能力。