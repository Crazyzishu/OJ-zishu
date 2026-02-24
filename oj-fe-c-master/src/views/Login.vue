<template>
    <div class="login-container">
      <!-- 背景装饰元素 -->
      <div class="background-elements">
        <div class="circle circle-1"></div>
        <div class="circle circle-2"></div>
        <div class="circle circle-3"></div>
        <div class="floating-element element-1"></div>
        <div class="floating-element element-2"></div>
      </div>
  
      <!-- 主登录面板 -->
      <div class="login-card">
        <!-- Logo区域 -->
        <div class="logo-section">
          <div class="logo-wrapper">
            <img src="@/assets/logo.png" alt="Logo" class="logo-img">
          </div>
          <div class="brand-info">
            <h1 class="brand-title">zishu-OJ</h1>
            <p class="brand-subtitle">帮助大学生提升编程能力</p>
          </div>
        </div>
  
        <!-- 登录方式切换 -->
        <div class="login-mode-tabs">
          <div 
            class="tab-item active"
            @click="switchToPhoneLogin"
          >
            <i class="icon-phone"></i>
            <span>手机号登录</span>
          </div>
        </div>
  
        <!-- 登录表单 -->
        <div class="login-form">
          <!-- 手机号输入 -->
          <div class="input-group">
            <div class="input-wrapper input-border-wrapper">
              <i class="input-icon icon-mobile"></i>
              <input
                v-model="mobileForm.phone"
                type="tel"
                placeholder="请输入手机号"
                class="form-input"
                :disabled="isLoading"
                maxlength="11"
              >
            </div>
          </div>
  
          <!-- 验证码登录区域 -->
          <div class="verification-section">
            <div class="input-group verification-group">
              <div class="input-wrapper input-border-wrapper">
                <i class="input-icon icon-code"></i>
                <input
                  v-model="mobileForm.code"
                  type="text"
                  placeholder="请输入验证码"
                  class="form-input code-input"
                  :disabled="isLoading"
                  maxlength="6"
                  @input="handleCodeInput"
                >
                <button
                  class="send-code-btn"
                  @click="getCode"
                  :disabled="isLoading || isCountingDown"
                  :class="{ disabled: isLoading || isCountingDown }"
                >
                  {{ codeButtonText }}
                </button>
              </div>
            </div>
          
            <button
              class="login-button primary-button"
              @click="loginFun"
              :disabled="isLoading"
              :class="{ loading: isLoading }"
            >
  {{ isLoading ? '登录中...' : '登录' }}
            </button>
          </div>
        </div>
  
        <!-- 底部协议 -->
        <div class="agreement-section">
          <p class="agreement-text">
            注册登录即表示同意
            <a href="javascript:void(0)" class="agreement-link">《服务条款》</a>
            和
            <a href="javascript:void(0)" class="agreement-link">《隐私政策》</a>
          </p>
        </div>
      </div>
  
      <!-- 自定义提示弹窗 -->
      <transition name="toast-fade">
        <div v-if="toast.visible" class="custom-toast" :class="toast.type">
          <div class="toast-content">
            <div class="toast-icon">
              <i :class="getToastIcon(toast.type)"></i>
            </div>
            <div class="toast-message">{{ toast.message }}</div>
            <button class="toast-close" @click="hideToast">
              <i class="close-icon">×</i>
            </button>
          </div>
        </div>
      </transition>
    </div>
  </template>
  
  <script setup>
  import { ref, reactive, computed, onUnmounted } from 'vue'
  import { setToken } from '@/utils/cookie'
  import { 
    sendCodeService,
    codeLoginService
  } from '@/apis/user'
  import router from '@/router'
  
  // 登录表单
  let mobileForm = reactive({
    phone: '',
    code: ''
  })
  
  let txt = ref('获取验证码')
  let timer = null
  let isLoading = ref(false)
  let isCountingDown = ref(false)
  
  // 弹窗状态管理
  const toast = reactive({
    visible: false,
    message: '',
    type: 'info'
  })
  
  // 计算验证码按钮文本
  const codeButtonText = computed(() => {
    return isCountingDown.value ? txt.value : '获取验证码'
  })
  
  // 切换到手机号登录
  function switchToPhoneLogin() {
    // 清空表单
    mobileForm.phone = ''
    mobileForm.code = ''
    isCountingDown.value = false
    txt.value = '获取验证码'
    
    // 清理定时器
    if (timer) {
      clearInterval(timer)
      timer = null
    }
  }
  
  // 显示消息提示
  function showMessage(message, type = 'info') {
    if (window.ElMessage) {
      window.ElMessage[type](message)
    } else {
      alert(message)
    }
  }
  
  // 验证手机号格式
  function validatePhone(phone) {
    const regex = /^1[3-9]\d{9}$/
    return regex.test(phone)
  }
  
  // 验证码输入处理
  function handleCodeInput() {
    // 限制只能输入数字
    mobileForm.code = mobileForm.code.replace(/\D/g, '')
  }
  
  // 发送短信验证码（核心功能）
  async function getCode() {
    if (isLoading.value || isCountingDown.value) return
    
    try {
      isLoading.value = true
      
      // 验证手机号
      if (!validatePhone(mobileForm.phone)) {
        showToast('请输入正确的手机号', 'error')
        isLoading.value = false
        return
      }
      
      console.log('🚀 开始发送验证码请求...')
      console.log('📱 手机号:', mobileForm.phone)
      
      // 模拟发送验证码，不实际调用后端接口
      // 延迟一小段时间以模拟发送过程
      await new Promise(resolve => setTimeout(resolve, 800))
      
      // 模拟成功发送验证码
      showToast('验证码已发送', 'success')
      console.log('✅ 验证码发送成功，实际为模拟发送')
      startCountdown()
    } catch (error) {
      console.error('💥 发送验证码异常:', error)
      showToast('获取验证码失败，请稍后重试', 'error')
    } finally {
      isLoading.value = false
    }
  }
  
  // 验证码登录（核心功能）
  async function loginFun() {
    if (isLoading.value) return
    
    try {
      isLoading.value = true
      
      // 验证输入
      if (!validatePhone(mobileForm.phone)) {
        showToast('请输入正确的手机号', 'error')
        isLoading.value = false
        return
      }
      
      if (!mobileForm.code) {
        showToast('请输入验证码', 'error')
        isLoading.value = false
        return
      }
      
      if (mobileForm.code.length !== 6) {
        showToast('验证码为6位数字', 'error')
        isLoading.value = false
        return
      }
      
      console.log('开始验证登录，手机号:', mobileForm.phone, '验证码:', mobileForm.code)
      
      // 调用后端登录接口
      const response = await codeLoginService({
        phone: mobileForm.phone,
        code: mobileForm.code
      })
      
      if (response.code === 1000) {
        setToken(response.data)
        showToast('登录成功', 'success')
        setTimeout(() => {
          router.push('/c-oj/home/question')
        }, 1500)
      } else {
        showToast('登录失败: ' + response.msg, 'error')
      }
    } catch (error) {
      console.error('登录过程出错:', error)
      showToast('登录失败，请稍后重试', 'error')
    } finally {
      isLoading.value = false
    }
  }
  
  // 开始倒计时
  function startCountdown() {
    isCountingDown.value = true
    txt.value = '60s'
    let num = 59
    timer = setInterval(() => {
      num--
      if (num < 1) {
        txt.value = '重新获取'
        isCountingDown.value = false
        clearInterval(timer)
        timer = null
      } else {
        txt.value = num + 's'
      }
    }, 1000)
  }
  
  // 显示自定义提示弹窗
  function showToast(message, type = 'info') {
    toast.message = message
    toast.type = type
    toast.visible = true
    
    setTimeout(() => {
      hideToast()
    }, 3000)
  }
  
  // 隐藏提示弹窗
  function hideToast() {
    toast.visible = false
  }
  
  // 获取提示图标
  function getToastIcon(type) {
    const icons = {
      success: '✓',
      error: '✕',
      warning: '⚠',
      info: 'ℹ'
    }
    return icons[type] || icons.info
  }
  
  // 组件卸载时清理定时器
  onUnmounted(() => {
    if (timer) {
      clearInterval(timer)
    }
  })
  </script>

  
  <style lang="scss" scoped>
  .login-container {
    position: fixed;
    top: 0;
    left: 0;
    width: 100vw;
    height: 100vh;
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    overflow: hidden;
    padding: 0;
    margin: 0;
    z-index: 1000;

    // 背景装饰元素
    .background-elements {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      
      .circle {
        position: absolute;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.1);
        backdrop-filter: blur(10px);
        
        &.circle-1 {
          width: 300px;
          height: 300px;
          top: -100px;
          right: -100px;
          animation: float 6s ease-in-out infinite;
        }
        
        &.circle-2 {
          width: 200px;
          height: 200px;
          bottom: -50px;
          left: -50px;
          animation: float 8s ease-in-out infinite reverse;
        }
        
        &.circle-3 {
          width: 150px;
          height: 150px;
          top: 50%;
          left: 10%;
          animation: float 7s ease-in-out infinite;
        }
      }
      
      .floating-element {
        position: absolute;
        background: rgba(255, 255, 255, 0.05);
        border-radius: 20px;
        backdrop-filter: blur(5px);
        
        &.element-1 {
          width: 80px;
          height: 80px;
          top: 20%;
          right: 20%;
          animation: rotate 12s linear infinite;
        }
        
        &.element-2 {
          width: 60px;
          height: 60px;
          bottom: 30%;
          right: 10%;
          animation: rotate 15s linear infinite reverse;
        }
      }
    }

    // 主登录卡片
    .login-card {
      width: 100%;
      max-width: 420px;
      background: rgba(255, 255, 255, 0.95);
      backdrop-filter: blur(20px);
      border-radius: 24px;
      padding: 40px 35px;
      box-shadow: 0 25px 50px rgba(0, 0, 0, 0.15);
      position: relative;
      z-index: 10;
      border: 1px solid rgba(255, 255, 255, 0.2);
      transform: translateY(0);
      transition: all 0.3s ease;
      margin: 20px;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 30px 60px rgba(0, 0, 0, 0.2);
      }

      .logo-section {
        text-align: center;
        margin-bottom: 35px;
        
        .logo-wrapper {
          margin-bottom: 20px;
          
          .logo-img {
            width: 72px;
            height: 72px;
            object-fit: contain;
            animation: pulse 2s ease-in-out infinite;
          }
        }
        
        .brand-info {
          .brand-title {
            font-size: 28px;
            font-weight: 700;
            color: #2d3748;
            margin: 0 0 8px 0;
            letter-spacing: 1px;
          }
          
          .brand-subtitle {
            font-size: 16px;
            color: #718096;
            margin: 0;
            font-weight: 400;
          }
        }
      }

      // 登录方式切换
      .login-mode-tabs {
        display: flex;
        justify-content: center;
        margin-bottom: 30px;
        
        .tab-item {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 12px 24px;
          border-radius: 50px;
          background: rgba(102, 126, 234, 0.1);
          color: #667eea;
          font-weight: 500;
          cursor: pointer;
          transition: all 0.3s ease;
          
          &.active {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
          }
          
          .icon-phone {
            &::before {
              content: "📱";
              font-size: 16px;
            }
          }
        }
      }

      .login-form {
        .input-group {
          margin-bottom: 20px;
        
          .input-wrapper {
            position: relative;
            display: flex;
            align-items: center;
            
            // 添加边框样式的输入框包装器
            &.input-border-wrapper {
              border: 1px solid #e2e8f0;
              border-radius: 14px;
              padding: 2px;
              transition: all 0.3s ease;
              
              &:focus-within {
                border-color: #667eea;
                box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
              }
              
              &:hover:not(:focus-within) {
                border-color: #cbd5e0;
              }
            }
            
            .input-icon {
              position: absolute;
              left: 16px;
              z-index: 2;
              color: #a0aec0;
              
              &.icon-mobile::before {
                content: "📞";
              }
              
              &.icon-code::before {
                content: "🔢";
              }
            }
            
            .form-input {
              width: 100%;
              padding: 16px 16px 16px 48px;
              border: none;
              border-radius: 12px;
              font-size: 16px;
              transition: all 0.3s ease;
              background: transparent;
              
              &:focus {
                outline: none;
                background: white;
              }
              
              &:disabled {
                background: #f7fafc;
                cursor: not-allowed;
              }
              
              &.code-input {
                flex: 1;
                margin-right: 12px;
              }
            }
            
            .send-code-btn {
              padding: 16px 20px;
              background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
              color: white;
              border: none;
              border-radius: 12px;
              font-weight: 500;
              cursor: pointer;
              transition: all 0.3s ease;
              white-space: nowrap;
              margin: 2px;
              
              &:hover:not(:disabled) {
                transform: translateY(-2px);
                box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
              }
              
              &:disabled {
                background: #cbd5e0;
                cursor: not-allowed;
                transform: none;
              }
            }
          }
        }

        .login-button {
          width: 100%;
          padding: 18px;
          border: none;
          border-radius: 14px;
          font-size: 16px;
          font-weight: 600;
          cursor: pointer;
          transition: all 0.3s ease;
          display: flex;
          align-items: center;
          justify-content: center;
          
          &.primary-button {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            margin-top: 10px;
            
            &:hover:not(:disabled) {
              transform: translateY(-3px);
              box-shadow: 0 10px 25px rgba(102, 126, 234, 0.4);
            }
          }
          
          &:disabled {
            opacity: 0.6;
            cursor: not-allowed;
            transform: none !important;
          }
        }

        .verification-section {
          .verification-group {
            margin-bottom: 15px;
          }
        }
      }

      // 协议区域
      .agreement-section {
        margin-top: 30px;
        text-align: center;
        
        .agreement-text {
          font-size: 13px;
          color: #a0aec0;
          margin: 0;
          line-height: 1.5;
          
          .agreement-link {
            color: #667eea;
            text-decoration: none;
            font-weight: 500;
            
            &:hover {
              text-decoration: underline;
            }
          }
        }
      }
    }
  }

  // 动画定义
  @keyframes float {
    0%, 100% {
      transform: translateY(0px) rotate(0deg);
    }
    50% {
      transform: translateY(-20px) rotate(10deg);
    }
  }

  @keyframes rotate {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }

  @keyframes pulse {
    0%, 100% {
      transform: scale(1);
    }
    50% {
      transform: scale(1.05);
    }
  }

  // 全局样式覆盖
  :global(.login-route) {
    body {
      padding: 0 !important;
      margin: 0 !important;
      background: transparent !important;
    }
  
    #app {
      padding: 0 !important;
      margin: 0 !important;
    }
  }

  // 自定义提示弹窗样式
  .custom-toast {
    position: fixed;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    z-index: 9999;
    min-width: 300px;
    max-width: 90vw;
    padding: 0;
    border-radius: 12px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
    backdrop-filter: blur(10px);
    animation: toast-pop 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
    
    &.success {
      background: linear-gradient(135deg, #48bb78 0%, #38a169 100%);
      border: 1px solid rgba(72, 187, 120, 0.3);
    }
    
    &.error {
      background: linear-gradient(135deg, #f56565 0%, #e53e3e 100%);
      border: 1px solid rgba(245, 101, 101, 0.3);
    }
    
    &.warning {
      background: linear-gradient(135deg, #ed8936 0%, #dd6b20 100%);
      border: 1px solid rgba(237, 137, 54, 0.3);
    }
    
    &.info {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: 1px solid rgba(102, 126, 234, 0.3);
    }
    
    .toast-content {
      display: flex;
      align-items: center;
      padding: 16px 20px;
      position: relative;
      
      .toast-icon {
        margin-right: 12px;
        font-size: 20px;
        font-weight: bold;
        color: white;
        min-width: 24px;
        text-align: center;
      }
      
      .toast-message {
        flex: 1;
        color: white;
        font-size: 16px;
        font-weight: 500;
        line-height: 1.4;
      }
      
      .toast-close {
        position: absolute;
        top: 8px;
        right: 8px;
        width: 24px;
        height: 24px;
        border: none;
        background: rgba(255, 255, 255, 0.2);
        border-radius: 50%;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.2s ease;
        
        &:hover {
          background: rgba(255, 255, 255, 0.3);
          transform: scale(1.1);
        }
        
        .close-icon {
          color: white;
          font-size: 14px;
          font-weight: bold;
        }
      }
    }
  }

  // 弹窗动画
  .toast-fade-enter-active,
  .toast-fade-leave-active {
    transition: all 0.3s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  }

  .toast-fade-enter-from,
  .toast-fade-leave-to {
    opacity: 0;
    transform: translate(-50%, -50%) scale(0.8);
  }

  @keyframes toast-pop {
    0% {
      transform: translate(-50%, -50%) scale(0.8);
      opacity: 0;
    }
    70% {
      transform: translate(-50%, -50%) scale(1.05);
    }
    100% {
      transform: translate(-50%, -50%) scale(1);
      opacity: 1;
    }
  }

  // 响应式设计
  @media (max-width: 480px) {
    .login-container {
      padding: 15px;
      
      .login-card {
        padding: 30px 25px;
        margin: 10px;
        
        .logo-section {
          .brand-title {
            font-size: 24px;
          }
          
          .brand-subtitle {
            font-size: 14px;
          }
        }
        
        .login-mode-tabs {
          .tab-item {
            padding: 10px 20px;
            font-size: 14px;
          }
        }
      }
    }
    
    .custom-toast {
      min-width: 280px;
      margin: 0 10px;
      
      .toast-content {
        padding: 14px 16px;
        
        .toast-message {
          font-size: 15px;
        }
      }
    }
  }
</style>
