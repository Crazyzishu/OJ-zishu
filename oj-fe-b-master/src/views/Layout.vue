<template>
  <el-container class="layout-container">
    <el-header class="el-header">
      <el-dropdown>
        <span class="el-dropdown__box">
          <div>
            <strong>当前用户：</strong>
            <span v-if="loginUser.nickName">{{ loginUser.nickName }}</span>
            <span v-else style="color: #999;">未获取到用户信息</span>
          </div>
          <el-icon>
            <ArrowDownBold />
          </el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="refreshUserInfo" icon="Refresh">刷新用户信息</el-dropdown-item>
            <el-dropdown-item @click="logout" :icon="SwitchButton">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </el-header>
    <el-main class="layout-bottom-box">
      <div class="left">
        <el-aside width="200px" class="el-aside">
          <el-menu class="el-menu" router>
            <el-menu-item index="/oj/layout/cuser">
              <el-icon>
                <Management />
              </el-icon>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="/oj/layout/question">
              <el-icon>
                <Management />
              </el-icon>
              <span>题目管理</span>
            </el-menu-item>
            <el-menu-item index="/oj/layout/exam">
              <el-icon>
                <Management />
              </el-icon>
              <span>竞赛管理</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
      </div>
      <div class="right">
        <RouterView />
      </div>
    </el-main>

  </el-container>
</template>

<script setup>
import {
  Management,
  ArrowDownBold,
  Lock,
  SwitchButton,
  Refresh
} from '@element-plus/icons-vue'
import { reactive } from 'vue'
import router from '@/router'
import { getUserInfoService,logoutService } from '@/apis/suser'
import { removeToken } from '@/utils/cookie'

const loginUser = reactive({
  nickName: '',
  userId: null,
  avatar: ''
})

async function getUserInfo() {
  try {
    console.log('开始获取用户信息...');
    const userInfo = await getUserInfoService();
    console.log('用户信息响应:', userInfo);
    
    if (userInfo && userInfo.data) {
      loginUser.nickName = userInfo.data.nickName || '未知用户';
      loginUser.userId = userInfo.data.userId || '';
      loginUser.avatar = userInfo.data.avatar || '';
      console.log('用户信息设置成功:', loginUser);
    } else {
      console.warn('用户信息响应格式异常:', userInfo);
      throw new Error('用户信息格式错误');
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
    
    // 如果获取用户信息失败，可能是token无效，应该重新登录
    if (error.message && (error.message.includes('登录') || error.message.includes('token'))) {
      ElMessage.warning('登录状态已过期，请重新登录');
      removeToken();
      router.push('/oj/login');
    } else {
      ElMessage.error('获取用户信息失败：' + error.message);
      // 设置默认值避免界面异常
      loginUser.nickName = '加载中...';
    }
  }
}
getUserInfo()

async function refreshUserInfo() {
  try {
    console.log('手动刷新用户信息...');
    ElMessage.info('正在刷新用户信息...');
    
    // 先清除当前用户信息
    loginUser.nickName = '';
    loginUser.userId = null;
    loginUser.avatar = '';
    
    // 重新获取用户信息
    await getUserInfo();
    
    ElMessage.success('用户信息刷新成功');
  } catch (error) {
    console.error('刷新用户信息失败:', error);
    ElMessage.error('刷新用户信息失败：' + error.message);
  }
}

async function logout() {
  try {
    console.log('开始退出登录流程');
    await ElMessageBox.confirm(
      '确认退出',  
      '温馨提示',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );
    
    console.log('用户确认退出，开始调用后端接口');
    const response = await logoutService();
    console.log('后端退出接口响应:', response);
    
    removeToken();
    console.log('token已清除');
    
    router.push("/oj/login");
    console.log('跳转到登录页面');
    
  } catch (error) {
    console.error('退出登录失败:', error);
    
    // 区分不同类型的错误
    if (error === 'cancel') {
      console.log('用户取消退出操作');
      return;
    }
    
    // 网络错误或接口错误
    ElMessage.error('退出登录失败，请稍后再试');
  }
}

</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
  background: #f7f7f7;

  .layout-bottom-box {
    display: flex;
    justify-content: space-between;
    height: calc(100vh - 100px);
    overflow: hidden;

    .left {
      margin-right: 20px;
      background: #fff;
      display: flex;

      :deep(.el-menu) {
        flex: 1;

        .el-menu-item.is-active {
          color: #32c5ff;
        }

        .el-menu-item:hover {
          background: #fff;
          color: #32c5ff;
        }
      }
    }

    .right {
      flex: 1;
      overflow-y: auto;
      background: #fff;
      padding: 20px;
    }
  }

  .el-aside {
    background-color: #fff;

    &__logo {
      height: 120px;
      // background: url('@/assets/logo.png') no-repeat center / 120px auto;
    }

    .el-menu {
      border-right: none;
    }
  }

  .el-header {
    background-color: #fff;
    display: flex;
    align-items: center;
    justify-content: flex-end;
    height: 40px;

    .el-dropdown__box {
      display: flex;
      align-items: center;

      .el-icon {
        color: #4c4141;
        margin-left: 20px;
      }

      &:active,
      &:focus {
        outline: none;
      }
    }
  }

  .el-footer {
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    color: #666;
  }
}
</style>
