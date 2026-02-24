<template>
  <div class="test-logout">
    <h2>退出登录功能测试</h2>
    <el-button type="primary" @click="testLogout">测试退出登录</el-button>
    <el-button @click="clearConsole">清空控制台日志</el-button>
    
    <div class="log-area">
      <h3>控制台日志:</h3>
      <pre>{{ logMessages.join('\n') }}</pre>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { logoutService } from '@/apis/suser'
import { removeToken } from '@/utils/cookie'
import router from '@/router'

const logMessages = ref([])

function addToLog(message) {
  const timestamp = new Date().toLocaleTimeString()
  logMessages.value.push(`[${timestamp}] ${message}`)
  console.log(message)
}

function clearConsole() {
  logMessages.value = []
}

async function testLogout() {
  try {
    addToLog('开始测试退出登录功能')
    
    addToLog('调用后端退出接口...')
    const response = await logoutService()
    addToLog('接口调用成功: ' + JSON.stringify(response))
    
    addToLog('清除本地token...')
    removeToken()
    addToLog('token清除完成')
    
    addToLog('跳转到登录页面...')
    router.push("/oj/login")
    addToLog('跳转完成')
    
  } catch (error) {
    addToLog('测试过程中发生错误: ' + error.message)
    console.error('详细错误信息:', error)
  }
}
</script>

<style scoped>
.test-logout {
  padding: 20px;
}

.log-area {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.log-area pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  margin: 0;
}
</style>