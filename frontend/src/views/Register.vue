<template>
  <div class="register-container">
    <div class="register-background">
      <div class="bg-shape shape-1"></div>
      <div class="bg-shape shape-2"></div>
      <div class="bg-shape shape-3"></div>
    </div>
    
    <div class="register-wrapper">
      <div class="register-left">
        <div class="welcome-content">
          <div class="logo-section">
            <div class="logo-icon">
              <el-icon :size="60"><Reading /></el-icon>
            </div>
            <h1 class="system-title">加入我们</h1>
            <p class="system-subtitle">开启您的阅读之旅</p>
          </div>
          <div class="benefit-list">
            <div class="benefit-item">
              <div class="benefit-icon">
                <el-icon><Check /></el-icon>
              </div>
              <div class="benefit-text">
                <h3>海量图书资源</h3>
                <p>上万本图书任你选择</p>
              </div>
            </div>
            <div class="benefit-item">
              <div class="benefit-icon">
                <el-icon><Check /></el-icon>
              </div>
              <div class="benefit-text">
                <h3>便捷借阅管理</h3>
                <p>在线预约，一键借阅</p>
              </div>
            </div>
            <div class="benefit-item">
              <div class="benefit-icon">
                <el-icon><Check /></el-icon>
              </div>
              <div class="benefit-text">
                <h3>智能推荐系统</h3>
                <p>为你推荐感兴趣的书籍</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="register-right">
        <div class="register-card">
          <div class="card-header">
            <h2>创建账号</h2>
            <p>Create Your Account</p>
          </div>
          
          <el-form :model="form" :rules="rules" ref="formRef" class="register-form">
            <el-form-item prop="username">
              <el-input 
                v-model="form.username" 
                placeholder="用户名"
                size="large"
                :prefix-icon="User"
                clearable
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input 
                v-model="form.password" 
                type="password" 
                placeholder="密码"
                size="large"
                :prefix-icon="Lock"
                show-password
              />
            </el-form-item>

            <el-form-item prop="nickname">
              <el-input 
                v-model="form.nickname" 
                placeholder="昵称（选填）"
                size="large"
                :prefix-icon="UserFilled"
                clearable
              />
            </el-form-item>

            <el-form-item prop="email">
              <el-input 
                v-model="form.email" 
                placeholder="邮箱"
                size="large"
                :prefix-icon="Message"
                clearable
              />
            </el-form-item>

            <el-form-item prop="phone">
              <el-input 
                v-model="form.phone" 
                placeholder="手机号"
                size="large"
                :prefix-icon="Iphone"
                clearable
              />
            </el-form-item>

            <el-form-item>
              <el-button 
                type="primary" 
                @click="handleRegister" 
                :loading="loading"
                size="large"
                class="register-button"
              >
                <span v-if="!loading">注册</span>
                <span v-else>注册中...</span>
              </el-button>
            </el-form-item>
          </el-form>

          <div class="card-footer">
            <span class="footer-text">已有账号？</span>
            <router-link to="/login" class="login-link">立即登录</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Reading, User, Lock, UserFilled, Message, Iphone, Check } from '@element-plus/icons-vue'
import { register } from '@/api/auth'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: '',
  phone: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  await formRef.value.validate()
  loading.value = true
  
  try {
    await register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #0891b2 0%, #06b6d4 50%, #22d3ee 100%);
}

/* 动画背景 */
.register-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 0;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 20s infinite ease-in-out;
}

.shape-1 {
  width: 600px;
  height: 600px;
  top: -300px;
  left: -300px;
  animation-delay: 0s;
}

.shape-2 {
  width: 450px;
  height: 450px;
  bottom: -225px;
  right: -225px;
  animation-delay: 7s;
}

.shape-3 {
  width: 350px;
  height: 350px;
  top: 40%;
  right: 15%;
  animation-delay: 14s;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(30px, -30px) scale(1.1);
  }
  66% {
    transform: translate(-20px, 20px) scale(0.9);
  }
}

/* 主要包装器 */
.register-wrapper {
  position: relative;
  z-index: 1;
  display: flex;
  max-width: 1200px;
  width: 90%;
  min-height: 700px;
  background: white;
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  overflow: hidden;
  animation: slideIn 0.6s ease;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 左侧欢迎区域 */
.register-left {
  flex: 1;
  background: linear-gradient(135deg, #06b6d4 0%, #0891b2 100%);
  padding: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.register-left::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
  animation: pulse 8s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.5;
  }
}

.welcome-content {
  position: relative;
  z-index: 1;
  color: white;
  text-align: center;
}

.logo-section {
  margin-bottom: 50px;
}

.logo-icon {
  width: 120px;
  height: 120px;
  margin: 0 auto 24px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.system-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 12px 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.system-subtitle {
  font-size: 18px;
  margin: 0;
  opacity: 0.95;
}

.benefit-list {
  display: flex;
  flex-direction: column;
  gap: 28px;
  text-align: left;
}

.benefit-item {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.benefit-icon {
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.benefit-icon .el-icon {
  font-size: 24px;
}

.benefit-text h3 {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 6px 0;
}

.benefit-text p {
  font-size: 14px;
  margin: 0;
  opacity: 0.9;
}

/* 右侧注册表单 */
.register-right {
  flex: 1;
  padding: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  overflow-y: auto;
}

.register-card {
  width: 100%;
  max-width: 420px;
}

.card-header {
  text-align: center;
  margin-bottom: 36px;
}

.card-header h2 {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px 0;
}

.card-header p {
  font-size: 16px;
  color: #666;
  margin: 0;
  font-weight: 400;
}

.register-form {
  margin-bottom: 24px;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.register-form :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 12px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.register-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(6, 182, 212, 0.15);
}

.register-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 4px 12px rgba(6, 182, 212, 0.25);
}

.register-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #06b6d4 0%, #0891b2 100%);
  border: none;
  transition: all 0.3s ease;
  margin-top: 8px;
}

.register-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(6, 182, 212, 0.3);
}

.register-button:active {
  transform: translateY(0);
}

.card-footer {
  text-align: center;
  padding-top: 24px;
  border-top: 1px solid #eee;
}

.footer-text {
  color: #666;
  font-size: 14px;
  margin-right: 8px;
}

.login-link {
  color: #06b6d4;
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  transition: all 0.3s ease;
}

.login-link:hover {
  color: #0891b2;
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .register-wrapper {
    flex-direction: column;
    width: 95%;
    min-height: auto;
  }

  .register-left {
    padding: 40px 30px;
  }

  .system-title {
    font-size: 28px;
  }

  .system-subtitle {
    font-size: 16px;
  }

  .benefit-list {
    gap: 20px;
  }

  .register-right {
    padding: 40px 30px;
  }

  .card-header h2 {
    font-size: 28px;
  }
}

@media (max-width: 576px) {
  .register-wrapper {
    width: 100%;
    border-radius: 0;
    min-height: 100vh;
  }

  .register-left {
    padding: 30px 20px;
  }

  .logo-icon {
    width: 80px;
    height: 80px;
  }

  .logo-icon .el-icon {
    font-size: 40px !important;
  }

  .system-title {
    font-size: 24px;
  }

  .system-subtitle {
    font-size: 14px;
  }

  .benefit-item {
    gap: 16px;
  }

  .benefit-icon {
    width: 40px;
    height: 40px;
  }

  .benefit-icon .el-icon {
    font-size: 20px;
  }

  .benefit-text h3 {
    font-size: 16px;
  }

  .benefit-text p {
    font-size: 13px;
  }

  .register-right {
    padding: 30px 20px;
  }

  .card-header h2 {
    font-size: 24px;
  }

  .register-form :deep(.el-form-item) {
    margin-bottom: 16px;
  }
}
</style>

