# zishu-OJ 在线判题系统 - 用户端前端

## 项目概述

zishu-OJ 是一个面向大学生的在线编程练习和竞赛平台，旨在帮助学生提升编程能力和算法思维。本项目是系统的用户端前端部分，采用现代化的前端技术栈构建，提供了完整的在线编程体验。

### 项目特点
- 🎯 **教育导向**: 专门为大学生设计，注重学习效果和编程能力提升
- 💻 **实时编码**: 集成Ace代码编辑器，支持在线编程和即时提交
- ⚡ **高效判题**: 后端异步判题机制，实时反馈执行结果
- 🏆 **竞赛功能**: 完整的在线编程竞赛体系，支持排名和历史回顾
- 🔐 **安全认证**: 基于Token的身份验证机制

## 技术架构

### 核心技术栈

#### 前端框架
- **Vue 3** (^3.4.29) - 渐进式JavaScript框架，采用Composition API
- **Vue Router** (^4.3.3) - 官方路由管理器，实现SPA应用
- **Element Plus** (^2.7.8) - Vue 3组件库，提供丰富的UI组件

#### 构建工具
- **Vite** (^5.3.1) - 新一代前端构建工具，提供极快的开发体验
- **@vitejs/plugin-vue** (^5.0.5) - Vue单文件组件支持

#### 开发增强
- **unplugin-auto-import** (^0.18.2) - 自动导入Vue和Element Plus API
- **unplugin-vue-components** (^0.27.4) - 按需自动注册Vue组件

#### 核心依赖
- **axios** (^1.7.2) - HTTP客户端，处理所有API请求
- **js-cookie** (^3.0.5) - Cookie管理工具
- **ace-builds** (^1.4.13) - 在线代码编辑器核心库

### 项目结构

```
src/
├── apis/                 # API接口封装
│   ├── exam.js          # 竞赛相关接口
│   ├── message.js       # 消息相关接口
│   ├── question.js      # 题目相关接口
│   └── user.js          # 用户相关接口
├── assets/              # 静态资源
│   └── main.scss        # 全局样式文件
├── components/          # 可复用组件
│   ├── CodeEditor.vue   # 代码编辑器组件
│   ├── Navbar.vue       # 导航栏组件
│   └── QuestionSelector.vue # 题目筛选器组件
├── router/              # 路由配置
│   └── index.js         # 路由定义文件
├── utils/               # 工具函数
│   ├── cookie.js        # Cookie操作工具
│   └── request.js       # Axios请求封装
├── views/               # 页面视图组件
│   ├── Answer.vue       # 答题页面
│   ├── Exam.vue         # 竞赛列表页面
│   ├── Home.vue         # 主页布局
│   ├── Login.vue        # 登录页面
│   ├── Question.vue     # 题库页面
│   ├── UserDetail.vue   # 用户详情页面
│   ├── UserExam.vue     # 我的竞赛页面
│   └── UserMessage.vue  # 消息中心页面
├── App.vue              # 根组件
└── main.js              # 应用入口文件
```

## 核心功能模块

### 1. 用户认证系统

#### 登录流程
- 手机号验证码登录（核心功能）
- 基于Token的身份验证机制
- 用户状态持久化存储

#### 关键实现
```javascript
// 登录核心逻辑
async function loginFun() {
  // 验证输入
  if (!validatePhone(mobileForm.phone)) {
    showToast('请输入正确的手机号', 'error')
    return
  }
  
  // 调用后端登录接口
  const response = await codeLoginService({
    phone: mobileForm.phone,
    code: mobileForm.code
  })
  
  if (response.code === 1000) {
    setToken(response.data)
    router.push('/c-oj/home/question')
  }
}
```

### 2. 题库管理系统

#### 功能特性
- 题目分类浏览（简单/中等/困难）
- 关键词搜索功能
- 热门题目推荐
- 分页展示机制

#### 技术实现
```vue
<!-- 题目难度显示 -->
<template #default="{ row }">
  <div style="color:#3EC8FF;" v-if="row.difficulty === 1">简单</div>
  <div style="color:#FE7909;" v-if="row.difficulty === 2">中等</div>
  <div style="color:#FD4C40;" v-if="row.difficulty === 3">困难</div>
</template>
```

### 3. 在线编程环境

#### 核心组件：CodeEditor.vue
- 集成Ace Editor代码编辑器
- 支持Java语言高亮和自动补全
- 实时代码内容同步

#### 关键配置
```javascript
const options = {
  theme: `ace/theme/eclipse`,
  mode: `ace/mode/java`,
  maxLines: 25,
  minLines: 25,
  fontSize: 15,
};
```

### 4. 竞赛系统

#### 竞赛状态管理
- 未开赛/进行中/已完赛三种状态
- 实时倒计时功能
- 竞赛排名展示

#### 状态判断逻辑
```javascript
function isStartExam(exam) {
  const now = new Date();
  return new Date(exam.startTime) < now && 
         new Date(exam.endTime) > now && 
         exam.enter;
}

function isHistoryExam(exam) {
  const now = new Date();
  return new Date(exam.endTime) < now;
}
```

### 5. 判题反馈系统

#### 异步判题机制
- 提交后轮询获取执行结果
- 多种状态显示（未通过/通过/处理中）
- 详细错误信息和测试用例对比

#### 状态管理
```javascript
const userQuestionResultVO = ref({
  pass: 2,  // 0:未通过 1:通过 2:未提交 3:处理中
  exeMessage: '',
  userExeResultList: [],
})
```

## 技术亮点

### 1. 响应式设计
- 移动端适配（媒体查询）
- Flexbox布局系统
- 组件化样式管理

### 2. 性能优化
- 组件懒加载（路由级别）
- 代码分割
- 静态资源优化

### 3. 用户体验
- 平滑动画过渡
- 自定义提示弹窗
- 加载状态管理
- 表单验证机制

### 4. 代码质量
- 统一的API封装
- 规范的组件结构
- 完善的错误处理
- 清晰的状态管理

## API接口设计

### 统一请求封装
```javascript
// src/utils/request.js
const service = axios.create({
  baseURL: "/dev-api",
  timeout: 5000,
})

// 请求拦截器 - 自动添加Token
service.interceptors.request.use((config) => {
  if (getToken()) {
    config.headers["Authorization"] = "Bearer " + getToken();
  }
  return config;
})

// 响应拦截器 - 统一错误处理
service.interceptors.response.use((res) => {
  const code = res.data.code;
  if (code === 3001) {
    // Token过期处理
    removeToken()
    return Promise.reject(new Error(msg));
  } else if (code !== 1000) {
    ElMessage.error(msg);
    return Promise.reject(new Error(msg));
  } else {
    return Promise.resolve(res.data);
  }
})
```

### 接口分类管理
```javascript
// 用户相关接口
export function codeLoginService(params) {
  return service({
    url: "/friend/user/code/login",
    method: "post",
    data: params,
  });
}

// 题目相关接口
export function getQuestionListService(params) {
  return service({
    url: "/question/semiLogin/list",
    method: "get",
    params,
  });
}
```

## 路由架构

### 路由配置
```javascript
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: "/",
      redirect: '/c-oj/home/question',
    },
    {
      path: "/c-oj/home", 
      component: () => import("@/views/Home.vue"),
      children: [
        {
          path: 'question',
          component: () => import('@/views/Question.vue'),
          meta: {showBanner: true}
        },
        // ... 其他子路由
      ]
    }
  ]
})
```

### 路由守卫
- 基于meta字段的权限控制
- 登录状态检查
- 页面访问控制

## 开发环境配置

### 环境要求
- Node.js >= 16.0.0
- npm/yarn/pnpm 包管理器

### 启动项目
```bash
# 安装依赖
npm install

# 开发环境启动
npm run dev

# 生产环境构建
npm run build

# 预览生产构建
npm run preview
```

### 代理配置
```javascript
// vite.config.js
server: {
  port: 5174,
  host: '0.0.0.0',
  proxy: {
    "/dev-api": {
      target: "http://127.0.0.1:9202",
      changeOrigin: true,
      rewrite: (p) => p.replace(/^\/dev-api/, ""),
    },
  },
}
```

## 项目价值体现

### 技术能力展示
1. **现代前端框架应用**: 熟练掌握Vue 3 + Composition API
2. **工程化实践**: Vite构建工具、模块化开发、代码规范
3. **用户体验设计**: 响应式布局、交互优化、视觉设计
4. **系统集成能力**: 前后端协作、API对接、状态管理

### 业务理解深度
1. **教育产品思维**: 理解在线教育产品的用户需求和使用场景
2. **复杂业务建模**: 竞赛系统、判题机制、用户成长体系
3. **数据驱动设计**: 基于用户行为的数据展示和功能优化

### 可扩展性思考
1. **架构设计**: 组件化、模块化、可维护性强
2. **技术选型**: 选择适合的技术栈平衡开发效率和性能
3. **未来发展**: 支持多语言、更多题型、社交功能扩展

## 总结

该项目展示了完整的前端开发能力，从业务理解到技术实现，从前端架构到用户体验，都体现了扎实的技术功底和产品思维。作为求职简历项目，能够很好地展现候选人的：

- ✅ **技术实力**: 现代前端技术栈的熟练运用
- ✅ **工程能力**: 完整的项目架构和开发流程
- ✅ **产品思维**: 对教育类产品需求的深入理解
- ✅ **解决问题能力**: 复杂业务逻辑的实现和优化

这个项目不仅是一个功能完整的在线判题系统，更是展示个人技术能力和项目经验的优秀作品。