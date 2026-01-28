<template>
  <div class="my-notifications-container">
    <el-card>
      <template #header>
        <span>我的通知</span>
      </template>

      <!-- 通知列表表格 -->
      <el-table :data="notifications" v-loading="loading" border stripe>
        <!-- 通知标题 -->
        <el-table-column prop="title" label="通知标题" min-width="200" />
        <!-- 通知类型 -->
        <el-table-column prop="type" label="通知类型" width="120" />
        <!-- 通知内容 -->
        <el-table-column
          prop="content"
          label="通知内容"
          min-width="300"
          show-overflow-tooltip
        />
        <!-- 阅读状态 -->
        <el-table-column prop="isRead" label="阅读状态" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.isRead === 0" type="warning">未读</el-tag>
            <el-tag v-else-if="row.isRead === 1" type="success">已读</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间 -->
        <el-table-column prop="createdAt" label="创建时间" width="200" />
        <!-- 操作列（可扩展：标记已读、删除等） -->
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button
              v-if="row.isRead === 0"
              type="primary"
              size="small"
              @click="handleMarkAsRead(row.id)"
            >
              标记已读
            </el-button>
            <el-button v-else type="text" size="small" disabled>
              已读
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        @current-change="fetchData"
        @size-change="fetchData"
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[10, 20, 50, 100]"
        style="margin-top: 20px; text-align: right"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
// 引入通知相关API（需根据实际项目路径调整，后续需自行实现接口）
import { getMyNotifications, markNotificationAsRead } from '@/api/notification'

// 响应式数据定义
const loading = ref(false) // 表格加载状态
const notifications = ref([]) // 通知列表数据
const page = ref(1) // 当前页码
const size = ref(10) // 每页显示条数
const total = ref(0) // 总记录数

/**
 * 加载通知列表数据
 */
const fetchData = async () => {
  loading.value = true
  try {
    // 调用API获取通知列表，传递分页参数
    const res = await getMyNotifications({
      page: page.value,
      size: size.value,
    })
    // 适配接口返回格式，假设接口返回 { data: { records: [], total: 0 } }
    notifications.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取通知列表失败：', error)
    ElMessage.error('获取通知列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

/**
 * 处理标记通知为已读
 * @param {Number} id 通知ID
 */
const handleMarkAsRead = async (id) => {
  try {
    await markNotificationAsRead(id)
    ElMessage.success('标记已读成功')
    // 重新加载列表，更新状态
    fetchData()
  } catch (error) {
    console.error('标记已读失败：', error)
    ElMessage.error('标记已读失败，请稍后重试')
  }
}

// 页面挂载时加载初始数据
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.my-notifications-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}
</style>
