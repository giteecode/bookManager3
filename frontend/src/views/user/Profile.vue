<template>
  <div class="profile-container">
    <el-card>
      <el-tabs v-model="activeTab">
        <!-- 个人信息 -->
        <el-tab-pane label="个人信息" name="profile">
          <el-form :model="form" label-width="100px" style="max-width: 600px;">
            <el-form-item label="头像">
              <el-avatar :size="100" :src="form.avatar" />
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="form.username" disabled />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="form.nickname" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="form.email" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="form.phone" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdate">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <!-- AI配置 -->
        <el-tab-pane label="AI助手配置" name="ai">
          <div class="ai-config-section">
            <el-alert
              title="配置说明"
              type="info"
              :closable="false"
              style="margin-bottom: 20px;">
              <p>请配置您的AI助手参数，支持智谱AI等平台。配置后可在AI助手页面使用对话功能。</p>
              <p>获取API Key: <a href="https://open.bigmodel.cn/" target="_blank">https://open.bigmodel.cn/</a></p>
            </el-alert>
            
            <el-form :model="aiForm" label-width="120px" style="max-width: 800px;">
              <el-form-item label="模型名称">
                <el-input v-model="aiForm.modelName" placeholder="例如: glm-4-flash">
                  <template #prepend>
                    <el-icon><Setting /></el-icon>
                  </template>
                </el-input>
                <el-text size="small" type="info">推荐: glm-4-flash (更快), glm-4 (更强)</el-text>
              </el-form-item>
              
              <el-form-item label="API地址">
                <el-input v-model="aiForm.apiUrl" placeholder="智谱AI API地址">
                  <template #prepend>
                    <el-icon><Link /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              
              <el-form-item label="API Key">
                <el-input
                  v-model="aiForm.apiKey"
                  type="password"
                  placeholder="请输入您的API Key"
                  show-password>
                  <template #prepend>
                    <el-icon><Key /></el-icon>
                  </template>
                </el-input>
                <el-text size="small" type="warning">请妥善保管您的API Key</el-text>
              </el-form-item>
              
              <el-form-item label="最大Token数">
                <el-input-number v-model="aiForm.maxTokens" :min="512" :max="32768" :step="512" />
                <el-text size="small" type="info" style="margin-left: 10px;">控制回复长度，越大越长</el-text>
              </el-form-item>
              
              <el-form-item label="温度参数">
                <el-slider v-model="temperatureValue" :min="0" :max="100" :step="5" show-input style="max-width: 400px;" />
                <el-text size="small" type="info">值越高回复越随机，越低越确定</el-text>
              </el-form-item>
              
              <el-form-item label="启用状态">
                <el-switch v-model="aiEnabled" />
                <el-text size="small" type="info" style="margin-left: 10px;">关闭后无法使用AI助手功能</el-text>
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="handleSaveAiConfig">
                  <el-icon><Check /></el-icon>
                  保存配置
                </el-button>
                <el-button @click="handleDeleteAiConfig" v-if="aiConfigExists">
                  <el-icon><Delete /></el-icon>
                  删除配置
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProfile, updateProfile } from '@/api/user'
import { getAiConfig, saveAiConfig, deleteAiConfig } from '@/api/ai'
import { Setting, Link, Key, Check, Delete } from '@element-plus/icons-vue'

const activeTab = ref('profile')

// 个人信息表单
const form = ref({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  avatar: ''
})

// AI配置表单
const aiForm = ref({
  modelName: 'glm-4-flash',
  apiUrl: 'https://open.bigmodel.cn/api/paas/v4/chat/completions',
  apiKey: '',
  maxTokens: 2048,
  temperature: 0.95
})

// 温度值转换（0-100 映射到 0-1）
const temperatureValue = computed({
  get: () => Math.round(aiForm.value.temperature * 100),
  set: (val) => { aiForm.value.temperature = val / 100 }
})

// AI启用状态
const aiEnabled = ref(true)
const aiConfigExists = ref(false)

// 获取个人信息
const fetchData = async () => {
  try {
    const res = await getProfile()
    form.value = res.data
  } catch (error) {
    console.error(error)
  }
}

// 获取AI配置
const fetchAiConfig = async () => {
  try {
    const res = await getAiConfig()
    if (res.data) {
      aiForm.value = {
        modelName: res.data.modelName || 'glm-4-flash',
        apiUrl: res.data.apiUrl || 'https://open.bigmodel.cn/api/paas/v4/chat/completions',
        apiKey: res.data.apiKey || '',
        maxTokens: res.data.maxTokens || 2048,
        temperature: res.data.temperature || 0.95
      }
      aiEnabled.value = res.data.isEnabled === 1
      aiConfigExists.value = true
    }
  } catch (error) {
    console.error(error)
  }
}

// 更新个人信息
const handleUpdate = async () => {
  try {
    await updateProfile(form.value)
    ElMessage.success('更新成功')
  } catch (error) {
    console.error(error)
  }
}

// 保存AI配置
const handleSaveAiConfig = async () => {
  if (!aiForm.value.apiKey) {
    ElMessage.warning('请输入API Key')
    return
  }
  
  try {
    const data = {
      ...aiForm.value,
      isEnabled: aiEnabled.value ? 1 : 0
    }
    await saveAiConfig(data)
    ElMessage.success('AI配置保存成功')
    aiConfigExists.value = true
    fetchAiConfig() // 重新加载配置（获取脱敏后的key）
    
    // 通知AI助手组件重新检查配置
    window.dispatchEvent(new CustomEvent('ai-config-updated'))
  } catch (error) {
    console.error(error)
  }
}

// 删除AI配置
const handleDeleteAiConfig = async () => {
  try {
    await ElMessageBox.confirm('确定要删除AI配置吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteAiConfig()
    ElMessage.success('删除成功')
    
    // 重置表单
    aiForm.value = {
      modelName: 'glm-4-flash',
      apiUrl: 'https://open.bigmodel.cn/api/paas/v4/chat/completions',
      apiKey: '',
      maxTokens: 2048,
      temperature: 0.95
    }
    aiEnabled.value = true
    aiConfigExists.value = false
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// 切换到AI标签页时加载配置
watch(activeTab, (newTab) => {
  if (newTab === 'ai') {
    fetchAiConfig()
  }
})

onMounted(() => {
  fetchData()
  fetchAiConfig()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.ai-config-section {
  padding: 20px 0;
}

.ai-config-section :deep(.el-alert) {
  border-radius: 8px;
}

.ai-config-section :deep(.el-alert p) {
  margin: 5px 0;
  line-height: 1.6;
}

.ai-config-section :deep(.el-alert a) {
  color: #06b6d4;
  text-decoration: none;
}

.ai-config-section :deep(.el-alert a:hover) {
  text-decoration: underline;
}

.ai-config-section :deep(.el-form-item__content) {
  flex-direction: column;
  align-items: flex-start;
}

.ai-config-section :deep(.el-text) {
  margin-top: 5px;
}
</style>

