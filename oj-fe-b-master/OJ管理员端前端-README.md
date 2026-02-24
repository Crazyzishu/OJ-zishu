# OJ在线判题系统 - 管理员端前端

## 项目概述

这是一个基于Vue 3构建的在线判题系统（Online Judge）的管理员端前端项目，主要面向系统管理员，提供用户管理、考试管理、题目管理等核心功能。该项目采用现代化前端技术栈，具有良好的用户体验和响应式界面。

## 技术架构

### 核心技术栈

- **前端框架**: [Vue.js](https://vuejs.org/) v3.4.21 - 渐进式JavaScript框架
- **UI组件库**: [Element Plus](https://element-plus.org/) v2.7.6 - 专为Vue 3设计的桌面端组件库
- **路由管理**: [Vue Router](https://router.vuejs.org/) v4.3.0 - Vue.js官方路由管理器
- **HTTP客户端**: [Axios](https://github.com/axios/axios) v1.7.2 - 基于Promise的HTTP客户端
- **构建工具**: [Vite](https://vitejs.dev/) v5.2.8 - 新一代前端构建工具
- **样式预处理器**: [Sass](https://sass-lang.com/) v1.77.6 - CSS扩展语言
- **代码编辑器**: [Ace Editor](https://ace.c9.io/) (via ace-builds v1.43.6) - 基于Web的代码编辑器
- **富文本编辑器**: [@vueup/vue-quill](https://quilljs.com/) v1.2.0 - 富文本编辑器组件

### 主要依赖

| 依赖包 | 版本 | 功能 |
|--------|------|------|
| @vueup/vue-quill | ^1.2.0 | 富文本编辑器 |
| ace-builds | ^1.43.6 | 代码编辑器 |
| axios | ^1.7.2 | HTTP请求客户端 |
| element-plus | ^2.7.6 | UI组件库 |
| js-cookie | ^3.0.5 | Cookie操作工具 |
| vue | ^3.4.21 | 核心框架 |
| vue-router | ^4.3.0 | 路由管理 |

### 开发依赖

| 依赖包 | 版本 | 功能 |
|--------|------|------|
| @vitejs/plugin-vue | ^5.0.4 | Vue 3支持插件 |
| sass | ^1.77.6 | CSS预处理器 |
| unplugin-auto-import | ^0.17.6 | 自动导入API |
| unplugin-vue-components | ^0.27.0 | 自动导入组件 |

## 项目结构

```
src/
├── apis/                 # API接口封装
│   ├── cuser.js          # 管理员用户相关接口
│   ├── exam.js           # 考试管理相关接口
│   ├── question.js       # 题目管理相关接口
│   └── suser.js          # 学生用户相关接口
├── assets/               # 静态资源
│   └── main.scss         # 全局样式
├── components/           # 可复用组件
│   ├── CodeEditor.vue    # 代码编辑器组件
│   ├── QuestionDrawer.vue # 题目抽屉组件
│   └── QuestionSelector.vue # 题目选择器组件
├── router/               # 路由配置
│   └── index.js          # 路由定义和守卫
├── utils/                # 工具函数
│   ├── cookie.js         # Cookie操作工具
│   └── request.js        # HTTP请求配置
├── views/                # 页面视图
│   ├── Cuser.vue         # 用户管理页面
│   ├── Exam.vue          # 考试管理页面
│   ├── Layout.vue        # 主布局页面
│   ├── Login.vue         # 登录页面
│   ├── Question.vue      # 题目管理页面
│   ├── TestLogout.vue    # 注销测试页面
│   └── UpdateExam.vue    # 更新考试页面
├── App.vue               # 根组件
└── main.js               # 应用入口文件
```

## 功能模块详解

### 1. 用户认证与授权

#### 登录验证
- 登录页面路径: `/oj/login`
- 使用[loginService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Csuser.js#L4-L9)函数进行登录验证
- 验证成功后将token存储在Cookie中
- 通过路由守卫确保用户登录状态

#### 路由守卫
```javascript
router.beforeEach((to, from, next) => {
  if (getToken()) {  //已经登陆过
    if (to.path === '/oj/login') {
      next({ path: '/oj/layout/question' })
    } else {
      next()
    }
  } else {
    if (to.path !== '/oj/login') {
      next({path:'/oj/login'})
    } else {
      next()
    }
  }
})
```

### 2. 题目管理模块 (Question Management)

#### 功能描述
- 题目列表展示
- 题目添加/编辑功能
- 题目详情查看
- 题目删除功能

#### 相关API接口
- [getQuestionListService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cquestion.js#L3-L8): 获取题目列表
- [addQuestionService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cquestion.js#L10-L15): 添加题目
- [getQuestionDetailService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cquestion.js#L17-L23): 获取题目详情
- [editQuestionService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cquestion.js#L25-L30): 编辑题目
- [delQuestionService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cquestion.js#L32-L38): 删除题目

#### 对应页面
- 路径: `/oj/layout/question`
- 文件: [Question.vue](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Cviews%5CQuestion.vue)

### 3. 考试管理模块 (Exam Management)

#### 功能描述
- 考试列表展示
- 考试创建/编辑功能
- 考试试题管理（添加/删除试题）
- 考试发布/取消发布功能
- 考试删除功能

#### 相关API接口
- [getExamListService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cexam.js#L3-L8): 获取考试列表
- [examAddService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cexam.js#L10-L15): 创建考试
- [addExamQuestionService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cexam.js#L17-L22): 添加考试题目
- [getExamDetailService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cexam.js#L24-L30): 获取考试详情
- [editExamService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cexam.js#L32-L37): 编辑考试
- [delExamQuestionService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cexam.js#L39-L45): 删除考试中的题目
- [delExamService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cexam.js#L47-L52): 删除考试
- [publishExamService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cexam.js#L54-L59): 发布考试
- [cancelPublishExamService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Cexam.js#L61-L66): 取消发布考试

#### 对应页面
- 路径: `/oj/layout/exam`
- 文件: [Exam.vue](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Cviews%5CExam.vue)

### 4. 用户管理模块 (User Management)

#### 功能描述
- 管理员用户列表展示
- 用户状态管理（启用/禁用）
- 用户权限管理

#### 相关API接口
- [getUserListService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Ccuser.js#L3-L8): 获取用户列表
- [updateStatusService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Ccuser.js#L10-L15): 更新用户状态

#### 对应页面
- 路径: `/oj/layout/cuser`
- 文件: [Cuser.vue](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Cviews%5CCuser.vue)

### 5. 通用功能

#### HTTP请求配置
- 文件: [request.js](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Cutils%5Crequest.js)
- 封装了Axios实例，统一处理请求拦截器、响应拦截器
- 自动添加认证Token到请求头
- 统一错误处理

#### Cookie操作
- 文件: [cookie.js](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Cutils%5Ccookie.js)
- 封装Cookie的读取、写入、删除操作
- 提供获取Token、用户信息等功能

## 组件设计

### 1. 代码编辑器 ([CodeEditor.vue](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Ccomponents%5CCodeEditor.vue))
- 集成Ace Editor，提供专业的代码编辑体验
- 支持多种编程语言语法高亮
- 可自定义编辑器主题和配置

### 2. 题目选择器 ([QuestionSelector.vue](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Ccomponents%5CQuestionSelector.vue))
- 提供题目选择功能
- 支持搜索和筛选题目
- 可复用于多个考试管理场景

### 3. 题目抽屉 ([QuestionDrawer.vue](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Ccomponents%5CQuestionDrawer.vue))
- 以抽屉形式展示题目详情
- 支持题目的查看、编辑和保存
- 提供良好的用户体验

## 业务流程

### 1. 管理员登录流程
1. 访问系统时检查是否有登录Token
2. 如果没有Token，则重定向到登录页面
3. 输入用户名密码，调用[loginService](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Capis%5Csuser.js#L4-L9)进行验证
4. 验证成功后将Token存储在Cookie中
5. 重定向到主页面（题目管理页面）

### 2. 题目管理流程
1. 管理员进入题目管理页面
2. 加载题目列表，显示现有题目
3. 可通过按钮新增题目或编辑现有题目
4. 编辑时弹出[QuestionDrawer.vue](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Ccomponents%5CQuestionDrawer.vue)组件
5. 保存后更新列表

### 3. 考试管理流程
1. 管理员进入考试管理页面
2. 查看考试列表，包括考试名称、发布时间等信息
3. 可创建新考试或编辑现有考试
4. 编辑考试时可以添加/移除考试题目
5. 可发布/取消发布考试

### 4. 用户管理流程
1. 管理员进入用户管理页面
2. 查看用户列表，包括用户状态
3. 可更改用户状态（启用/禁用）

## 开发指南

### 环境准备
1. 安装Node.js (建议v16+版本)
2. 安装项目依赖: `npm install`

### 运行项目
- 开发模式: `npm run dev`
- 构建生产版本: `npm run build`
- 预览生产构建: `npm run preview`

### 代码规范
- 使用ES6+语法
- 组件命名采用PascalCase格式
- API调用统一使用[service](file:///d:%5COJ-zishu%5Coj-fe-b-master%5Csrc%5Cutils%5Crequest.js#L1-L22)封装
- 异常处理使用try-catch包装

## 项目特色

1. **响应式设计**: 使用Element Plus组件库，适配不同屏幕尺寸
2. **模块化架构**: API、组件、工具函数分离，便于维护
3. **路由权限控制**: 通过路由守卫实现登录验证
4. **代码编辑支持**: 集成Ace Editor，支持多语言代码编辑
5. **富文本编辑**: 集成Vue Quill，支持富文本内容编辑

## 适用场景

该系统适用于：
- 在线编程教育平台
- 算法竞赛平台
- 企业面试编程测试
- 学校编程课程作业系统
- 技术面试编程考核

## 总结

这是一个功能完整的在线判题系统管理员端前端项目，采用了现代前端技术栈，具有良好的可维护性和扩展性。对于实习生来说，这个项目可以帮助了解企业级前端项目的架构设计、状态管理、权限控制等关键技术点，是学习前端工程化开发的良好实践案例。