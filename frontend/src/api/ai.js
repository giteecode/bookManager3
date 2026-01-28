import request from '@/utils/request'

// 获取AI配置
export const getAiConfig = () => {
  return request({
    url: '/ai/config',
    method: 'get'
  })
}

// 保存AI配置
export const saveAiConfig = (data) => {
  return request({
    url: '/ai/config',
    method: 'post',
    data
  })
}

// 删除AI配置
export const deleteAiConfig = () => {
  return request({
    url: '/ai/config',
    method: 'delete'
  })
}

// 发送消息
export const sendMessage = (message) => {
  return request({
    url: '/ai/chat/send',
    method: 'post',
    data: { message }
  })
}

// 获取对话历史
export const getChatHistory = (limit = 50) => {
  return request({
    url: '/ai/chat/history',
    method: 'get',
    params: { limit }
  })
}

// 清空对话历史
export const clearChatHistory = () => {
  return request({
    url: '/ai/chat/history',
    method: 'delete'
  })
}

