<template>
  <div class="ai-chat-widget">
    <!-- 悬浮按钮 -->
    <transition name="bounce">
      <div v-if="!isOpen" class="chat-button" @click="toggleChat">
        <el-badge :value="unreadCount" :hidden="unreadCount === 0">
          <el-icon :size="28"><ChatDotRound /></el-icon>
        </el-badge>
        <div class="button-text">AI助手</div>
      </div>
    </transition>

    <!-- 聊天窗口 -->
    <transition name="slide-up">
      <div v-if="isOpen" class="chat-window">
        <!-- 头部 -->
        <div class="chat-header">
          <div class="header-left">
            <el-avatar :size="36" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Cpu /></el-icon>
            </el-avatar>
            <div class="header-info">
              <div class="header-title">AI助手</div>
              <div class="header-status" v-if="isConfigured">
                <span class="status-dot"></span>
                在线
              </div>
              <div class="header-status offline" v-else>
                <span class="status-dot"></span>
                未配置
              </div>
            </div>
          </div>
          <div class="header-actions">
            <el-tooltip content="清空对话" placement="bottom">
              <el-icon class="action-icon" @click="handleClearHistory" v-if="messages.length > 0">
                <Delete />
              </el-icon>
            </el-tooltip>
            <el-tooltip content="最小化" placement="bottom">
              <el-icon class="action-icon" @click="toggleChat">
                <ArrowDown />
              </el-icon>
            </el-tooltip>
          </div>
        </div>

        <!-- 未配置提示 -->
        <div v-if="!isConfigured" class="chat-body">
          <div class="config-prompt">
            <el-icon class="prompt-icon" :size="48"><Setting /></el-icon>
            <p>请先配置AI助手</p>
            <el-button type="primary" size="small" @click="goToConfig">前往配置</el-button>
          </div>
        </div>

        <!-- 消息列表 -->
        <div v-else class="chat-body" ref="chatBody">
          <!-- 欢迎消息 -->
          <div v-if="messages.length === 0" class="welcome-msg">
            <el-icon :size="40" class="welcome-icon"><ChatDotRound /></el-icon>
            <p>您好！我是AI助手</p>
            <p class="welcome-subtitle">有什么可以帮助您的吗？</p>
          </div>

          <!-- 消息列表 -->
          <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
            <div class="message-avatar" v-if="msg.role === 'assistant'">
              <el-avatar :size="32" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
                <el-icon><Cpu /></el-icon>
              </el-avatar>
            </div>
            <div class="message-bubble" v-html="formatMessage(msg.content)"></div>
            <div class="message-avatar" v-if="msg.role === 'user'">
              <el-avatar :size="32">
                <el-icon><User /></el-icon>
              </el-avatar>
            </div>
          </div>

          <!-- 加载中 -->
          <div v-if="loading" class="message assistant">
            <div class="message-avatar">
              <el-avatar :size="32" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
                <el-icon><Cpu /></el-icon>
              </el-avatar>
            </div>
            <div class="message-bubble loading">
              <span class="dot"></span>
              <span class="dot"></span>
              <span class="dot"></span>
            </div>
          </div>
        </div>

        <!-- 输入框 -->
        <div class="chat-footer" v-if="isConfigured">
          <el-input
            v-model="inputMessage"
            placeholder="输入您的问题..."
            @keydown.enter="handleSend"
            :disabled="loading"
            class="message-input"
          >
            <template #suffix>
              <el-button
                :icon="Promotion"
                circle
                type="primary"
                size="small"
                @click="handleSend"
                :loading="loading"
                :disabled="!inputMessage.trim()"
              />
            </template>
          </el-input>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAiConfig, sendMessage, getChatHistory, clearChatHistory } from '@/api/ai'
import { ChatDotRound, Cpu, User, Delete, ArrowDown, Setting, Promotion } from '@element-plus/icons-vue'
import { marked } from 'marked'

const router = useRouter()
const isOpen = ref(false)
const isConfigured = ref(false)
const messages = ref([])
const inputMessage = ref('')
const loading = ref(false)
const chatBody = ref(null)
const unreadCount = ref(0)

// 切换聊天窗口
const toggleChat = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    unreadCount.value = 0
    nextTick(() => {
      scrollToBottom()
    })
  }
}

// 检查配置
const checkConfig = async () => {
  try {
    const res = await getAiConfig()
    isConfigured.value = res.data && res.data.isEnabled === 1
    if (isConfigured.value) {
      loadHistory()
    }
  } catch (error) {
    console.error(error)
  }
}

// 加载历史消息
const loadHistory = async () => {
  try {
    const res = await getChatHistory(20)
    messages.value = res.data.reverse()
    await nextTick()
    scrollToBottom()
  } catch (error) {
    console.error(error)
  }
}

// 发送消息
const handleSend = async () => {
  if (!inputMessage.value.trim() || loading.value) return

  const userMsg = inputMessage.value.trim()
  inputMessage.value = ''

  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: userMsg,
    createdAt: new Date().toISOString()
  })

  await nextTick()
  scrollToBottom()

  loading.value = true

  try {
    const res = await sendMessage(userMsg)

    // 添加AI回复
    messages.value.push({
      role: 'assistant',
      content: res.data,
      createdAt: new Date().toISOString()
    })

    // 如果窗口未打开，显示未读数
    if (!isOpen.value) {
      unreadCount.value++
    }

    await nextTick()
    scrollToBottom()
  } catch (error) {
    console.error(error)
    ElMessage.error(error.response?.data?.message || 'AI对话失败，请检查配置')
  } finally {
    loading.value = false
  }
}

// 清空历史
const handleClearHistory = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有对话记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await clearChatHistory()
    messages.value = []
    ElMessage.success('对话记录已清空')
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// 前往配置
const goToConfig = () => {
  router.push('/user/profile')
  isOpen.value = false
}

// 滚动到底部
const scrollToBottom = () => {
  if (chatBody.value) {
    chatBody.value.scrollTop = chatBody.value.scrollHeight
  }
}

// 格式化消息
const formatMessage = (content) => {
  return marked(content, { breaks: true })
}

// 重新检查配置（供外部调用）
const recheckConfig = () => {
  checkConfig()
}

// 暴露方法给外部
defineExpose({
  recheckConfig
})

// 监听窗口打开状态
watch(isOpen, (newVal) => {
  if (newVal) {
    // 每次打开窗口都重新检查配置
    checkConfig()
    if (isConfigured.value) {
      nextTick(() => {
        scrollToBottom()
      })
    }
  }
})

onMounted(() => {
  checkConfig()
  
  // 监听配置更新事件
  window.addEventListener('ai-config-updated', checkConfig)
})

onUnmounted(() => {
  // 清理事件监听
  window.removeEventListener('ai-config-updated', checkConfig)
})
</script>

<style scoped>
.ai-chat-widget {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 9999;
}

/* 悬浮按钮 */
.chat-button {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  color: #fff;
  gap: 2px;
}

.chat-button:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 30px rgba(102, 126, 234, 0.6);
}

.button-text {
  font-size: 10px;
  font-weight: 500;
  margin-top: -2px;
}

/* 聊天窗口 */
.chat-window {
  width: 380px;
  height: 550px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 头部 */
.chat-header {
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.header-title {
  font-weight: 600;
  font-size: 16px;
}

.header-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  opacity: 0.9;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4ade80;
  animation: pulse 2s infinite;
}

.header-status.offline .status-dot {
  background: #94a3b8;
  animation: none;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

.header-actions {
  display: flex;
  gap: 8px;
}

.action-icon {
  cursor: pointer;
  font-size: 18px;
  padding: 4px;
  border-radius: 6px;
  transition: all 0.2s;
}

.action-icon:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* 消息区域 */
.chat-body {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  background: #f8f9fa;
}

.chat-body::-webkit-scrollbar {
  width: 6px;
}

.chat-body::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 3px;
}

/* 配置提示 */
.config-prompt {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  gap: 16px;
  color: #64748b;
}

.prompt-icon {
  color: #667eea;
}

/* 欢迎消息 */
.welcome-msg {
  text-align: center;
  padding: 40px 20px;
  color: #64748b;
}

.welcome-icon {
  color: #667eea;
  margin-bottom: 12px;
}

.welcome-msg p {
  margin: 8px 0;
  font-size: 16px;
}

.welcome-subtitle {
  font-size: 14px !important;
  opacity: 0.8;
}

/* 消息 */
.message {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-bubble {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  line-height: 1.5;
  font-size: 14px;
  word-break: break-word;
}

.message.user .message-bubble {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.message-bubble :deep(p) {
  margin: 0.3em 0;
}

.message-bubble :deep(p:first-child) {
  margin-top: 0;
}

.message-bubble :deep(p:last-child) {
  margin-bottom: 0;
}

.message-bubble :deep(code) {
  background: rgba(0, 0, 0, 0.05);
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 13px;
}

.message.user .message-bubble :deep(code) {
  background: rgba(255, 255, 255, 0.2);
}

/* 加载动画 */
.message-bubble.loading {
  display: flex;
  gap: 4px;
  padding: 12px 14px;
}

.dot {
  width: 6px;
  height: 6px;
  background: #667eea;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out;
}

.dot:nth-child(1) {
  animation-delay: -0.32s;
}

.dot:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

/* 输入框 */
.chat-footer {
  padding: 12px 16px;
  background: #fff;
  border-top: 1px solid #e5e7eb;
}

.message-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  padding: 8px 16px;
  box-shadow: none;
  border: 1px solid #e5e7eb;
  transition: all 0.3s;
}

.message-input :deep(.el-input__wrapper:hover),
.message-input :deep(.el-input__wrapper.is-focus) {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

/* 动画 */
.bounce-enter-active {
  animation: bounceIn 0.5s;
}

.bounce-leave-active {
  animation: bounceOut 0.3s;
}

@keyframes bounceIn {
  0% {
    transform: scale(0);
    opacity: 0;
  }
  50% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@keyframes bounceOut {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  100% {
    transform: scale(0);
    opacity: 0;
  }
}

.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from {
  transform: translateY(20px);
  opacity: 0;
}

.slide-up-leave-to {
  transform: translateY(20px);
  opacity: 0;
}

/* 响应式 */
@media (max-width: 768px) {
  .chat-window {
    width: calc(100vw - 40px);
    height: calc(100vh - 100px);
  }
}
</style>

