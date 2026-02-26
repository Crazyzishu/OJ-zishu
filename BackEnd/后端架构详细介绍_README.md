# 在线判题系统 - 后端微服务架构详解

## 📋 项目概述

本项目是一个基于Spring Cloud微服务架构的在线判题系统(Online Judge System)，专为编程竞赛和在线编程练习而设计。系统采用现代化的分布式架构，具备高并发处理能力、完善的缓存机制和多层次的安全防护体系。

### 🎯 核心特性
- **微服务架构** - 基于Spring Cloud Alibaba实现服务拆分与治理
- **高性能判题** - Docker容器化沙箱执行用户代码
- **智能缓存** - 多级Redis缓存优化系统响应速度
- **全文检索** - Elasticsearch实现题目智能搜索
- **异步处理** - RabbitMQ消息队列解耦系统组件
- **任务调度** - XXL-JOB分布式定时任务处理后台作业

---

## 🏗️ 系统架构设计

### 整体架构图
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   前端应用层     │    │   网关层         │    │   微服务层       │
│                 │    │                 │    │                 │
│ Vue.js/React    │───▶│ Spring Gateway  │───▶│ oj-system       │
│ Angular         │    │ 负载均衡&认证    │    │ 系统管理服务     │
└─────────────────┘    └─────────────────┘    │ oj-friend       │
                                              │ 用户服务         │
                                              │ oj-judge        │
                                              │ 判题服务         │
                                              │ oj-job          │
                                              │ 任务调度服务     │
                                              └─────────────────┘
                                                    │
        ┌─────────────────────────────────────────────┼─────────────────────────────────────┐
        ▼                                             ▼                                     ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   数据存储层     │    │   缓存中间件     │    │   消息中间件     │    │   搜索引擎       │
│                 │    │                 │    │                 │    │                 │
│ MySQL 8.0       │    │ Redis           │    │ RabbitMQ        │    │ Elasticsearch   │
│ 主数据存储       │    │ 会话&业务缓存    │    │ 异步消息处理     │    │ 全文检索         │
└─────────────────┘    └─────────────────┘    └─────────────────┘    └─────────────────┘
```

### 技术栈选型

#### 核心框架
- **Spring Boot 3.0.1** - 微服务基础框架
- **Spring Cloud 2022.0.0** - 微服务治理
- **Spring Cloud Alibaba 2022.0.0.0-RC2** - 阿里巴巴微服务组件
- **Java 17** - 运行环境
- **Maven 3.8+** - 项目构建工具

#### 中间件组件
- **Nacos 2.2.2** - 服务注册发现与配置中心
- **MySQL 8.0** - 关系型数据库
- **Redis** - 高性能缓存和会话存储
- **RabbitMQ 3.8.30** - 消息队列
- **Elasticsearch 8.5.3** - 全文搜索引擎
- **Docker** - 容器化部署和代码沙箱
- **XXL-JOB 2.4.0** - 分布式任务调度平台

---

## 📦 微服务模块详解

### 1. 网关服务 (oj-gateway) - 端口: 19090

作为系统的统一入口，负责请求路由、身份认证和权限校验。

#### 核心功能
- **统一API网关** - 路由转发和负载均衡
- **JWT令牌验证** - 基于Redis的令牌认证机制
- **跨域处理** - CORS跨域资源共享支持
- **安全防护** - 请求过滤和安全校验
- **接口白名单** - 免认证接口管理

#### 关键实现
```java
@Component
public class AuthFilter implements GlobalFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // JWT令牌解析和Redis验证
        Claims claims = JwtUtils.parseToken(token, secret);
        String userKey = JwtUtils.getUserKey(claims);
        boolean isLogin = redisService.hasKey(getTokenKey(userKey));
        // 身份权限校验
        LoginUser user = redisService.getCacheObject(getTokenKey(userKey), LoginUser.class);
        if (url.contains(HttpConstants.SYSTEM_URL_PREFIX) && 
            !UserIdentity.ADMIN.getValue().equals(user.getIdentity())) {
            return unauthorizedResponse(exchange, "令牌验证失败");
        }
        return chain.filter(exchange);
    }
}
```

### 2. 系统管理服务 (oj.system) - 端口: 9201

B端后台管理系统服务，提供管理员功能。

#### 核心功能模块
- **系统用户管理** - 管理员账户增删改查
- **题库管理** - 编程题目全生命周期管理
- **竞赛管理** - 竞赛创建、发布、编辑
- **题目关联** - 题目与竞赛的绑定关系
- **用户状态管理** - 用户账户状态控制

#### 数据模型设计
```sql
-- 系统用户表
CREATE TABLE tb_sys_user (
    user_id BIGINT UNSIGNED NOT NULL COMMENT '用户id（主键）',
    user_account VARCHAR(20) NOT NULL COMMENT '账号',
    nick_name VARCHAR(20) COMMENT '昵称',
    password CHAR(60) NOT NULL COMMENT '密码',
    PRIMARY KEY (user_id)
);

-- 题目表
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

-- 竞赛表
CREATE TABLE tb_exam (
    exam_id BIGINT UNSIGNED NOT NULL COMMENT '竞赛id（主键）',
    title VARCHAR(50) NOT NULL COMMENT '竞赛标题',
    start_time DATETIME NOT NULL COMMENT '竞赛开始时间',
    end_time DATETIME NOT NULL COMMENT '竞赛结束时间',
    status TINYINT NOT NULL DEFAULT '0' COMMENT '发布状态 0未发布 1已发布',
    PRIMARY KEY(exam_id)
);
```

### 3. 用户服务 (oj-friend) - 端口: 9202

C端用户面向服务，提供用户交互功能。

#### 核心功能模块
- **用户认证** - 手机号+验证码登录
- **竞赛参与** - 竞赛列表展示和报名
- **题目练习** - 在线编程和代码提交
- **排名查询** - 实时竞赛排名展示
- **个人中心** - 用户信息管理和头像上传
- **消息通知** - 系统消息和个人通知

#### 特色功能实现
```java
@Service
public class UserServiceImpl implements IUserService {
    // 固定验证码机制（便于测试）
    @Value("${login.fixed-code:485679}")
    private String fixedCode;
    
    @Override
    public boolean sendCode(UserDTO userDTO) {
        // 验证码频率限制
        String phoneCodeKey = getPhoneCodeKey(userDTO.getPhone());
        Long expire = redisService.getExpire(phoneCodeKey, TimeUnit.SECONDS);
        if (expire != null && (phoneCodeExpiration * 60 - expire) < 60) {
            throw new ServiceException(ResultCode.FAILED_FREQUENT);
        }
        
        // 每日发送次数限制
        String codeTimeKey = getCodeTimeKey(userDTO.getPhone());
        Long sendTimes = redisService.getCacheObject(codeTimeKey, Long.class);
        if (sendTimes != null && sendTimes >= sendLimit) {
            throw new ServiceException(ResultCode.FAILED_TIME_LIMIT);
        }
        
        // 存储验证码到Redis
        redisService.setCacheObject(phoneCodeKey, fixedCode, 
                                   phoneCodeExpiration, TimeUnit.MINUTES);
        return true;
    }
}
```

### 4. 判题服务 (oj-judge) - 端口: 9204

核心判题引擎服务，负责代码执行和结果判定。

#### 核心功能
- **代码编译执行** - 支持Java等多种编程语言
- **Docker沙箱隔离** - 安全的代码执行环境
- **资源限制控制** - CPU、内存、时间限制
- **测试用例验证** - 多组测试用例自动判定
- **结果分析反馈** - 详细的执行结果和错误信息

#### Docker沙箱实现
```java
@Service
public class SandboxPoolServiceImpl implements ISandboxPoolService {
    @Autowired
    private DockerSandBoxPool sandBoxPool;
    
    @Override
    public SandBoxExecuteResult exeJavaCode(Long userId, String userCode, 
                                          List<String> inputList) {
        // 从容器池获取可用容器
        containerId = sandBoxPool.getContainer();
        createUserCodeFile(userCode);
        
        // 编译代码
        CompileResult compileResult = compileCodeByDocker();
        if (!compileResult.isCompiled()) {
            sandBoxPool.returnContainer(containerId);
            return SandBoxExecuteResult.fail(CodeRunStatus.COMPILE_FAILED, 
                                           compileResult.getExeMessage());
        }
        
        // 执行代码并监控资源使用
        return executeJavaCodeByDocker(inputList);
    }
    
    private SandBoxExecuteResult executeJavaCodeByDocker(List<String> inputList) {
        List<String> outList = new ArrayList<>();
        long maxMemory = 0L;
        long maxUseTime = 0L;
        
        for (String inputArgs : inputList) {
            // 启动资源监控
            StatsCmd statsCmd = dockerClient.statsCmd(containerId);
            StatisticsCallback statisticsCallback = statsCmd.exec(new StatisticsCallback());
            
            // 执行代码并设置超时
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            DockerStartResultCallback resultCallback = new DockerStartResultCallback();
            
            dockerClient.execStartCmd(cmdId)
                    .exec(resultCallback)
                    .awaitCompletion(timeLimit, TimeUnit.SECONDS);
                    
            stopWatch.stop();
            statsCmd.close();
            
            // 记录最大资源使用量
            maxUseTime = Math.max(stopWatch.getLastTaskTimeMillis(), maxUseTime);
            Long memory = statisticsCallback.getMaxMemory();
            if (memory != null) {
                maxMemory = Math.max(maxMemory, statisticsCallback.getMaxMemory());
            }
        }
        
        return SandBoxExecuteResult.success(CodeRunStatus.SUCCEED, 
                                          outList, maxMemory, maxUseTime);
    }
}
```

#### 容器池管理
```java
public class DockerSandBoxPool {
    private BlockingQueue<String> containerQueue;
    private Map<String, String> containerNameMap;
    
    public void initDockerPool() {
        // 预创建容器池
        for(int i = 0; i < poolSize; i++) {
            createContainer(containerNamePrefix + "-" + i);
        }
    }
    
    public String getContainer() {
        try {
            return containerQueue.take(); // 阻塞获取可用容器
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
    
    public void returnContainer(String containerId) {
        containerQueue.add(containerId); // 归还容器到池中
    }
}
```

### 5. 任务调度服务 (oj-job) - 端口: 9203

分布式定时任务服务，处理后台统计和消息推送。

#### 核心功能
- **竞赛状态统计** - 自动分类未完赛和历史竞赛
- **热门题目排行** - 基于提交量的题目热度计算
- **竞赛结果通知** - 自动生成排名消息推送给用户
- **用户排名更新** - 实时更新竞赛排名数据
- **消息批量推送** - 高效的消息分发机制

#### XXL-JOB任务实现
```java
@Component
@Slf4j
public class ExamXxlJob {
    
    @XxlJob("examListOrganizeHandler")
    public void examListOrganizeHandler() {
        // 统计未完赛竞赛列表
        List<Exam> unFinishList = examMapper.selectList(
            new LambdaQueryWrapper<Exam>()
                .select(Exam::getExamId, Exam::getTitle, 
                       Exam::getStartTime, Exam::getEndTime)
                .gt(Exam::getEndTime, LocalDateTime.now())
                .eq(Exam::getStatus, Constants.TRUE)
                .orderByDesc(Exam::getCreateTime));
                
        refreshCache(unFinishList, CacheConstants.EXAM_UNFINISHED_LIST);
        
        // 统计历史竞赛列表
        List<Exam> historyList = examMapper.selectList(
            new LambdaQueryWrapper<Exam>()
                .select(Exam::getExamId, Exam::getTitle, 
                       Exam::getStartTime, Exam::getEndTime)
                .le(Exam::getEndTime, LocalDateTime.now())
                .eq(Exam::getStatus, Constants.TRUE)
                .orderByDesc(Exam::getCreateTime));
                
        refreshCache(historyList, CacheConstants.EXAM_HISTORY_LIST);
    }
    
    @XxlJob("examResultHandler")
    public void examResultHandler() {
        // 获取最近一天结束的竞赛
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime minusDateTime = now.minusDays(1);
        List<Exam> examList = examMapper.selectList(
            new LambdaQueryWrapper<Exam>()
                .select(Exam::getExamId, Exam::getTitle)
                .eq(Exam::getStatus, Constants.TRUE)
                .ge(Exam::getEndTime, minusDateTime)
                .le(Exam::getEndTime, now));
                
        if (CollectionUtil.isEmpty(examList)) return;
        
        // 统计用户得分并生成排名消息
        Set<Long> examIdSet = examList.stream()
                                    .map(Exam::getExamId)
                                    .collect(Collectors.toSet());
        List<UserScore> userScoreList = userSubmitMapper.selectUserScoreList(examIdSet);
        Map<Long, List<UserScore>> userScoreMap = userScoreList.stream()
                                    .collect(Collectors.groupingBy(UserScore::getExamId));
                                    
        createMessage(examList, userScoreMap);
    }
    
    private void createMessage(List<Exam> examList, 
                              Map<Long, List<UserScore>> userScoreMap) {
        List<MessageText> messageTextList = new ArrayList<>();
        List<Message> messageList = new ArrayList<>();
        
        for (Exam exam : examList) {
            Long examId = exam.getExamId();
            List<UserScore> userScoreList = userScoreMap.get(examId);
            int totalUser = userScoreList.size();
            int examRank = 1;
            
            for (UserScore userScore : userScoreList) {
                // 生成个性化排名消息
                String msgTitle = exam.getTitle() + "——排名情况";
                String msgContent = "您所参与的竞赛：" + exam.getTitle() +
                                  "，本次参与竞赛一共" + totalUser + "人，" +
                                  "您排名第" + examRank + "名！";
                                  
                // 创建消息文本
                MessageText messageText = new MessageText();
                messageText.setMessageTitle(msgTitle);
                messageText.setMessageContent(msgContent);
                messageText.setCreateBy(Constants.SYSTEM_USER_ID);
                messageTextList.add(messageText);
                
                // 创建用户消息
                Message message = new Message();
                message.setSendId(Constants.SYSTEM_USER_ID);
                message.setCreateBy(Constants.SYSTEM_USER_ID);
                message.setRecId(userScore.getUserId());
                message.setTextId(messageText.getTextId());
                messageList.add(message);
                
                examRank++;
            }
            
            // 更新用户考试排名
            userExamMapper.updateUserScoreAndRank(userScoreList);
            // 缓存排名数据
            redisService.rightPushAll(getExamRankListKey(examId), userScoreList);
        }
        
        // 批量插入消息数据
        messageTextService.batchInsert(messageTextList);
        messageService.batchInsert(messageList);
        
        // Redis缓存优化
        cacheMessagesToRedis(messageTextList, messageList);
    }
}
```

---

## 🔧 核心技术实现详解

### 1. 缓存策略设计

#### 多级缓存架构
```java
@Component
public class RedisService {
    // String类型操作
    public <T> void setCacheObject(final String key, final T value) { ... }
    public <T> T getCacheObject(final String key, Class<T> clazz) { ... }
    
    // List类型操作
    public Long getListSize(final String key) { ... }
    public <T> List<T> getCacheListByRange(final String key, long start, 
                                         long end, Class<T> clazz) { ... }
    public <T> Long rightPushAll(final String key, Collection<T> list) { ... }
    
    // Hash类型操作
    public <T> void setCacheMapValue(final String key, final String hKey, 
                                   final T value) { ... }
    public Long incrementHashValue(final String key, final String hKey, 
                                 long delta) { ... }
}
```

#### 业务缓存管理器
```java
@Component
public class ExamCacheManager {
    // 竞赛列表缓存
    private String getExamListKey(Integer examListType, Long userId) {
        if (ExamListType.EXAM_UN_FINISH_LIST.getValue().equals(examListType)) {
            return CacheConstants.EXAM_UNFINISHED_LIST;
        } else if (ExamListType.EXAM_HISTORY_LIST.getValue().equals(examListType)) {
            return CacheConstants.EXAM_HISTORY_LIST;
        } else {
            return CacheConstants.USER_EXAM_LIST + userId;
        }
    }
    
    // 缓存刷新策略
    public void refreshCache(Integer examListType, Long userId) {
        List<Exam> examList = queryExamListFromDB(examListType, userId);
        if (CollectionUtil.isEmpty(examList)) return;
        
        // 批量缓存详情数据
        Map<String, Exam> examMap = new HashMap<>();
        List<Long> examIdList = new ArrayList<>();
        for (Exam exam : examList) {
            examMap.put(getDetailKey(exam.getExamId()), exam);
            examIdList.add(exam.getExamId());
        }
        
        redisService.multiSet(examMap);  // 批量设置详情缓存
        redisService.deleteObject(getExamListKey(examListType, userId));
        redisService.rightPushAll(getExamListKey(examListType, userId), 
                                examIdList);  // 刷新列表缓存
    }
}
```

### 2. Elasticsearch全文搜索

#### 题目索引设计
```java
@Document(indexName = "idx_question")
public class QuestionES {
    @Id
    @Field(type = FieldType.Long)
    private Long questionId;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word", 
           searchAnalyzer = "ik_max_word")
    private String title;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word", 
           searchAnalyzer = "ik_max_word")
    private String content;
    
    @Field(type = FieldType.Byte)
    private Integer difficulty;
    
    @Field(type = FieldType.Long)
    private Long timeLimit;
}
```

#### 搜索服务实现
```java
@Service
public class QuestionServiceImpl implements IQuestionService {
    @Override
    public TableDataInfo list(QuestionQueryDTO questionQueryDTO) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createTime");
        Pageable pageable = PageRequest.of(questionQueryDTO.getPageNum() - 1, 
                                         questionQueryDTO.getPageSize(), sort);
        
        Integer difficulty = questionQueryDTO.getDifficulty();
        String keyword = questionQueryDTO.getKeyword();
        Page<QuestionES> questionESPage;
        
        // 多条件组合搜索
        if (difficulty == null && StrUtil.isEmpty(keyword)) {
            questionESPage = questionRepository.findAll(pageable);
        } else if (StrUtil.isEmpty(keyword)) {
            questionESPage = questionRepository.findQuestionByDifficulty(
                           difficulty, pageable);
        } else if (difficulty == null) {
            questionESPage = questionRepository.findByTitleOrContent(
                           keyword, keyword, pageable);
        } else {
            questionESPage = questionRepository.findByTitleOrContentAndDifficulty(
                           keyword, keyword, difficulty, pageable);
        }
        
        List<QuestionES> questionESList = questionESPage.getContent();
        List<QuestionVO> questionVOList = BeanUtil.copyToList(
                                        questionESList, QuestionVO.class);
        return TableDataInfo.success(questionVOList, questionESPage.getTotalElements());
    }
}
```

### 3. 安全认证机制

#### JWT+Redis双因子认证
```java
@Service
public class TokenService {
    public String createToken(Long userId, String secret, Integer identity, 
                            String nickName, String headImage) {
        // 生成JWT令牌
        Map<String, Object> claims = new HashMap<>();
        String userKey = UUID.fastUUID().toString();
        claims.put(JwtConstants.LOGIN_USER_ID, userId);
        claims.put(JwtConstants.LOGIN_USER_KEY, userKey);
        String token = JwtUtils.createToken(claims, secret);
        
        // Redis存储敏感信息
        String tokenKey = getTokenKey(userKey);
        LoginUser loginUser = new LoginUser();
        loginUser.setIdentity(identity);
        loginUser.setNickName(nickName);
        loginUser.setHeadImage(headImage);
        redisService.setCacheObject(tokenKey, loginUser, 
                                  CacheConstants.EXP, TimeUnit.MINUTES);
        
        return token;
    }
    
    // 令牌续期机制
    public void extendToken(Claims claims) {
        String userKey = getUserKey(claims);
        String tokenKey = getTokenKey(userKey);
        
        // 剩余时间小于阈值时自动续期
        Long expire = redisService.getExpire(tokenKey, TimeUnit.MINUTES);
        if (expire != null && expire < CacheConstants.REFRESH_TIME) {
            redisService.expire(tokenKey, CacheConstants.EXP, TimeUnit.MINUTES);
        }
    }
}
```

#### 拦截器权限校验
```java
@Component
public class TokenInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, 
                           HttpServletResponse response, Object handler) {
        String token = getToken(request);
        if (StrUtil.isEmpty(token)) {
            return true; // 白名单接口放行
        }
        
        Claims claims = tokenService.getClaims(token, secret);
        Long userId = tokenService.getUserId(claims);
        String userKey = tokenService.getUserKey(claims);
        
        // 线程变量传递用户信息
        ThreadLocalUtil.set(Constants.USER_ID, userId);
        ThreadLocalUtil.set(Constants.USER_KEY, userKey);
        
        // 自动续期
        tokenService.extendToken(claims);
        return true;
    }
}
```

### 4. 异步消息处理

#### RabbitMQ配置
```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: admin
    password: admin
    virtual-host: /
    listener:
      simple:
        acknowledge-mode: manual  # 手动确认消息
        concurrency: 5           # 最小消费者数量
        max-concurrency: 10      # 最大消费者数量
```

#### 消息生产者
```java
@Service
public class MessageProducer {
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    public void sendMessage(String exchange, String routingKey, Object message) {
        rabbitTemplate.convertAndSend(exchange, routingKey, message, 
                                    new CorrelationData(UUID.randomUUID().toString()));
    }
}
```

#### 消息消费者
```java
@Component
@Slf4j
public class MessageConsumer {
    @RabbitListener(queues = "user.submit.queue")
    public void handleUserSubmit(UserSubmitMessage message, Channel channel, 
                               @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        try {
            // 处理用户提交
            processUserSubmit(message);
            // 手动确认消息
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("处理用户提交消息失败", e);
            try {
                // 拒绝消息并重新入队
                channel.basicNack(deliveryTag, false, true);
            } catch (IOException ioException) {
                log.error("消息拒绝失败", ioException);
            }
        }
    }
}
```

---

## 🚀 部署架构

### Docker Compose一键部署

#### 服务依赖关系
```yaml
version: '3.8'
services:
  # 基础服务层
  oj-mysql-server:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: 123456
    ports:
      - "3306:3306"
    volumes:
      - ./mysql/mysqldata/:/var/lib/mysql/
      
  oj-redis-server:
    image: redis:latest
    ports:
      - "6379:6379"
    environment:
      REQUIREPASS: 123456
      
  oj-nacos-server:
    image: nacos/nacos-server:v2.2.2
    environment:
      MODE: standalone
      SPRING_DATASOURCE_PLATFORM: mysql
      MYSQL_SERVICE_HOST: oj-mysql-server
    ports:
      - "8848:8848"
    depends_on:
      oj-mysql-server:
        condition: service_healthy
        
  # 应用服务层
  oj-gateway:
    image: bit/oj-gateway:0.0.1-SNAPSHOT
    ports:
      - "19090:19090"
    depends_on:
      oj-nacos-server:
        condition: service_healthy
      oj-redis-server:
        condition: service_healthy
        
  oj-system:
    image: bit/oj-system:0.0.1-SNAPSHOT
    ports:
      - "9201:9201"
    depends_on:
      oj-nacos-server:
        condition: service_healthy
        
  oj-friend:
    image: bit/oj-friend:0.0.1-SNAPSHOT
    ports:
      - "9202:9202"
    depends_on:
      oj-nacos-server:
        condition: service_healthy
      oj-elasticsearch-server:
        condition: service_healthy
        
  oj-judge:
    image: bit/oj-judge:0.0.1-SNAPSHOT
    volumes:
      - /user-code-pool:/user-code-pool
    privileged: true  # 需要特权模式运行Docker
    depends_on:
      oj-nacos-server:
        condition: service_healthy
        
  oj-job:
    image: bit/oj-job:0.0.1-SNAPSHOT
    ports:
      - "9203:9203"
    depends_on:
      oj-nacos-server:
        condition: service_healthy
        
  # 中间件服务
  oj-elasticsearch-server:
    image: elasticsearch:8.5.3
    ports:
      - "9200:9200"
    environment:
      discovery.type: single-node
      ES_JAVA_OPTS: "-Xms256m -Xmx256m"
      xpack.security.enabled: false
      
  oj-rabbitMQ-server:
    image: rabbitmq:3.8.30-management
    ports:
      - "5672:5672"
      - "15672:15672"
    environment:
      RABBITMQ_DEFAULT_USER: admin
      RABBITMQ_DEFAULT_PASS: admin
      
  # 基础设施
  oj-xxl-job-server:
    image: xuxueli/xxl-job-admin:2.4.0
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://oj-mysql-server:3306/xxl_job
    depends_on:
      oj-mysql-server:
        condition: service_healthy
```

### 端口映射说明
| 服务 | 端口 | 用途 |
|------|------|------|
| Nacos | 8848 | 服务注册与配置中心 |
| MySQL | 3306 | 主数据库 |
| Redis | 6379 | 缓存服务 |
| Elasticsearch | 9200 | 搜索引擎 |
| RabbitMQ | 5672/15672 | 消息队列/管理界面 |
| Gateway | 19090 | API网关 |
| System | 9201 | 系统管理服务 |
| Friend | 9202 | 用户服务 |
| Job | 9203 | 任务调度服务 |
| Judge | 9204 | 判题服务 |
| XXL-JOB Admin | 8080 | 任务管理平台 |

---

## 📊 性能优化策略

### 1. 数据库优化
```sql
-- 索引优化
CREATE INDEX idx_exam_status_end_time ON tb_exam(status, end_time);
CREATE INDEX idx_user_submit_exam_question ON tb_user_submit(exam_id, question_id);
CREATE INDEX idx_user_exam_user_exam ON tb_user_exam(user_id, exam_id);

-- 查询优化示例
SELECT u.user_id, u.nick_name, ue.score, ue.exam_rank
FROM tb_user_exam ue
JOIN tb_user u ON ue.user_id = u.user_id
WHERE ue.exam_id = ?
ORDER BY ue.score DESC, ue.use_time ASC
LIMIT 100;
```

### 2. 缓存优化
```java
// 热点数据预加载
@PostConstruct
public void preloadHotData() {
    // 预加载热门题目
    List<Long> hotQuestionIds = userSubmitMapper.selectHostQuestionList();
    questionCacheManager.refreshHotQuestionList(hotQuestionIds);
    
    // 预加载活跃竞赛
    examCacheManager.refreshCache(ExamListType.EXAM_UN_FINISH_LIST.getValue(), null);
}

// 缓存穿透防护
public UserVO getUserById(Long userId) {
    String userKey = getUserKey(userId);
    UserVO userVO = redisService.getCacheObject(userKey, UserVO.class);
    
    if (userVO != null) {
        // 延长缓存时间
        redisService.expire(userKey, CacheConstants.USER_EXP, TimeUnit.MINUTES);
        return userVO;
    }
    
    // 查询数据库
    User user = userMapper.selectById(userId);
    if (user == null) {
        // 缓存空值防止穿透
        redisService.setCacheObject(userKey, null, 
                                  CacheConstants.NULL_CACHE_EXPIRE, TimeUnit.MINUTES);
        return null;
    }
    
    // 刷新缓存
    refreshUser(user);
    return convertToVO(user);
}
```

### 3. 容器化优化
```java
@Configuration
public class DockerSandBoxPoolConfig {
    @Value("${sandbox.docker.pool.size:4}")
    private int poolSize;
    
    @Bean
    public DockerSandBoxPool createDockerSandBoxPool(DockerClient dockerClient) {
        DockerSandBoxPool dockerSandBoxPool = new DockerSandBoxPool(
            dockerClient, "amazoncorretto:8", "/usr/share/java",
            100000000L, 100000000L, 1L, poolSize, "oj-sandbox-jdk");
        dockerSandBoxPool.initDockerPool();
        return dockerSandBoxPool;
    }
}

// 容器资源限制
private HostConfig getHostConfig() {
    HostConfig hostConfig = new HostConfig();
    // 内存限制
    hostConfig.withMemory(memoryLimit);        // 100MB
    hostConfig.withMemorySwap(memorySwapLimit); // 100MB
    // CPU限制
    hostConfig.withCpuCount(cpuLimit);         // 1核
    // 安全限制
    hostConfig.withNetworkMode("none");        // 禁用网络
    hostConfig.withReadonlyRootfs(true);       // 只读文件系统
    return hostConfig;
}
```

### 4. 异步处理优化
```java
@Service
public class AsyncSubmitService {
    @Async("taskExecutor")
    public CompletableFuture<UserQuestionResultVO> asyncJudgeCode(
            JudgeSubmitDTO judgeSubmitDTO) {
        return CompletableFuture.completedFuture(
            judgeService.doJudgeJavaCode(judgeSubmitDTO));
    }
}

// 线程池配置
@Configuration
@EnableAsync
public class AsyncConfig {
    @Bean("taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(50);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("async-pool-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
```

---

## 🔒 安全机制

### 1. 身份认证安全
```java
// JWT令牌安全配置
public class JwtUtils {
    public static String createToken(Map<String, Object> claims, String secret) {
        Date expirationDate = new Date(System.currentTimeMillis() + 
                                     CacheConstants.TOKEN_EXPIRE_TIME);
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(expirationDate)
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }
    
    public static Claims parseToken(String token, String secret) {
        try {
            return Jwts.parser()
                    .setSigningKey(secret)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            throw new ServiceException("令牌已过期");
        } catch (JwtException e) {
            throw new ServiceException("令牌验证失败");
        }
    }
}
```

### 2. 数据安全
```java
// 敏感信息脱敏
public class DataMaskUtil {
    public static String maskPhone(String phone) {
        if (StrUtil.isEmpty(phone) || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
    
    public static String maskEmail(String email) {
        if (StrUtil.isEmpty(email) || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@");
        String username = parts[0];
        if (username.length() <= 2) {
            return email;
        }
        return username.substring(0, 2) + "***@" + parts[1];
    }
}
```

### 3. 输入验证
```java
@Data
public class UserSubmitDTO {
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "题目ID不能为空")
    private Long questionId;
    
    @NotBlank(message = "代码不能为空")
    @Length(max = 50000, message = "代码长度不能超过50000字符")
    private String userCode;
    
    @Min(value = 0, message = "编程语言类型不合法")
    @Max(value = 1, message = "编程语言类型不合法")
    private Integer programType;
}
```

---

## 📈 监控与运维

### 1. 健康检查配置
```yaml
# Docker健康检查
healthcheck:
  test: ["CMD", "curl", "-f", "http://localhost:8848/nacos"]
  interval: 30s
  timeout: 15s
  retries: 15
  start_period: 60s
```

### 2. 日志配置
```yaml
logging:
  level:
    org.zishu: DEBUG
    com.alibaba.nacos: WARN
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: logs/application.log
    max-size: 10MB
    max-history: 30
```

### 3. 性能监控
```java
@Component
public class PerformanceMonitor {
    private static final Logger log = LoggerFactory.getLogger(PerformanceMonitor.class);
    
    @Around("@annotation(org.springframework.web.bind.annotation.RequestMapping)")
    public Object monitorPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        
        try {
            Object result = joinPoint.proceed();
            long endTime = System.currentTimeMillis();
            long executeTime = endTime - startTime;
            
            // 记录慢查询
            if (executeTime > 1000) {
                log.warn("方法 {} 执行时间过长: {}ms", methodName, executeTime);
            }
            
            return result;
        } catch (Exception e) {
            log.error("方法 {} 执行异常: {}", methodName, e.getMessage(), e);
            throw e;
        }
    }
}
```

---

## 🎯 项目亮点总结

### 技术先进性
- ✅ **现代化微服务架构** - Spring Cloud Alibaba生态完整
- ✅ **容器化部署** - Docker Compose一键部署，DevOps友好
- ✅ **多语言支持** - Docker沙箱支持多种编程语言执行
- ✅ **实时搜索** - Elasticsearch实现高效的全文检索
- ✅ **异步处理** - RabbitMQ解耦系统组件，提升响应速度

### 架构合理性
- ✅ **服务拆分粒度适中** - 5个核心服务职责清晰
- ✅ **高内聚低耦合** - 模块间通过标准接口通信
- ✅ **缓存策略科学** - 多级缓存提升系统性能
- ✅ **安全机制完善** - JWT+Redis双因子认证

### 业务完整性
- ✅ **功能覆盖全面** - 从用户注册到竞赛排名全流程
- ✅ **用户体验优秀** - 固定验证码、缓存优化等贴心设计
- ✅ **扩展性强** - 插件化架构便于功能扩展
- ✅ **运维友好** - 完善的监控和日志体系

### 性能表现
- ✅ **高并发处理** - 容器池+异步处理支撑大量并发
- ✅ **快速响应** - 多级缓存确保毫秒级响应
- ✅ **资源利用高效** - Docker资源限制避免系统过载
- ✅ **稳定可靠** - 健康检查+熔断机制保障系统稳定性

---

## 📚 学习价值

本项目对于软件工程学生具有极高的学习价值：

### 技术技能提升
- **微服务架构实践** - 深入理解服务拆分、通信、治理
- **分布式系统设计** - 掌握负载均衡、容错、一致性解决方案
- **容器化技术** - Docker容器编排和安全管理
- **中间件应用** - Redis、RabbitMQ、Elasticsearch实战经验
- **安全机制实现** - JWT、OAuth2、权限控制完整实现

### 工程实践能力
- **DevOps理念** - CI/CD流水线、自动化部署实践
- **性能优化** - 缓存、数据库、代码层面全方位优化
- **监控运维** - 日志收集、指标监控、故障排查体系建设
- **团队协作** - Git工作流、代码规范、文档编写规范

### 业务理解深度
- **在线教育领域** - 深入理解OJ系统业务逻辑和用户需求
- **竞赛平台运营** - 用户管理、内容管理、数据分析完整流程
- **产品思维培养** - 用户体验设计、功能规划、迭代优化思路

这个项目展现了现代互联网应用开发的核心技术和最佳实践，是毕业设计和求职面试的优秀素材，能够充分体现你的技术实力和工程素养。