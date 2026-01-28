<template>
  <el-container class="layout-container">
    <el-header class="header">
      <div class="header-content">
        <h3>图书馆图书借阅管理系统</h3>
        <div class="menu-container">
          <el-menu
            mode="horizontal"
            :default-active="activeMenu"
            router
            :ellipsis="false"
          >
            <el-menu-item index="/user/home">首页</el-menu-item>
            <el-menu-item index="/user/books">图书浏览</el-menu-item>
            <el-menu-item index="/user/borrows">我的借阅</el-menu-item>
            <el-menu-item index="/user/reservations">我的预约</el-menu-item>
            <el-menu-item index="/user/ai-chat">AI助手</el-menu-item>
            <el-menu-item index="/user/notification"> 通知管理 </el-menu-item>
          </el-menu>
        </div>
        <div class="user-info">
          <template v-if="userStore.token">
            <el-dropdown @command="handleCommand">
              <span class="el-dropdown-link">
                <el-avatar :src="userStore.userInfo?.avatar" />
                {{
                  userStore.userInfo?.nickname || userStore.userInfo?.username
                }}
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile"
                    >个人中心</el-dropdown-item
                  >
                  <el-dropdown-item v-if="userStore.isAdmin()" command="admin"
                    >管理后台</el-dropdown-item
                  >
                  <el-dropdown-item command="logout" divided
                    >退出登录</el-dropdown-item
                  >
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')"
              >注册</el-button
            >
          </template>
        </div>
      </div>
    </el-header>
    <el-main class="main-content">
      <router-view />
    </el-main>

    <!-- AI助手悬浮窗 -->
    <AiChatWidget v-if="userStore.token" />
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import AiChatWidget from '@/components/AiChatWidget.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/user/profile')
      break
    case 'admin':
      router.push('/admin/dashboard')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('退出登录成功')
      router.push('/login')
      break
  }
}
</script>

<style scoped>
.layout-container {
  height: 100%;
}

.header {
  background: linear-gradient(135deg, #06b6d4 0%, #0891b2 100%);
  box-shadow: 0 2px 12px rgba(6, 182, 212, 0.15);
  padding: 0;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 100%;
  margin: 0;
  padding: 0 40px;
  height: 100%;
  position: relative;
}

.header-content h3 {
  margin: 0;
  color: #fff;
  font-weight: 600;
  font-size: 20px;
  letter-spacing: 1px;
  flex-shrink: 0;
}

.menu-container {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  justify-content: center;
}

:deep(.el-menu) {
  background: transparent;
  border: none;
  display: flex;
  justify-content: center;
}

:deep(.el-menu-item) {
  color: #fff !important;
  font-weight: 500;
  font-size: 15px;
  border-bottom: 3px solid transparent;
  transition: all 0.3s ease;
  padding: 0 24px;
}

:deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.15) !important;
  color: #fff !important;
  border-bottom-color: #fff;
}

:deep(.el-menu-item.is-active) {
  background: rgba(255, 255, 255, 0.2) !important;
  color: #fff !important;
  border-bottom-color: #fff;
  font-weight: 600;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info :deep(.el-button) {
  border-radius: 8px;
  font-weight: 500;
}

.user-info :deep(.el-button--default) {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.user-info :deep(.el-button--default:hover) {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.5);
}

.user-info :deep(.el-button--primary) {
  background: #fff;
  border-color: #fff;
  color: #06b6d4;
}

.user-info :deep(.el-button--primary:hover) {
  background: #f0f9ff;
  border-color: #f0f9ff;
  color: #0891b2;
}

.el-dropdown-link {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
  color: #fff;
  font-weight: 500;
}

.el-dropdown-link:hover {
  background: rgba(255, 255, 255, 0.15);
}

.el-dropdown-link .el-avatar {
  border: 2px solid rgba(255, 255, 255, 0.5);
}

.main-content {
  background: #f8f9fa;
  padding: 24px;
  min-height: calc(100vh - 60px);
}
</style>
