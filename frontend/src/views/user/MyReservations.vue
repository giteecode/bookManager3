<template>
  <div class="my-reservations-container">
    <el-card>
      <template #header>
        <span>我的预约</span>
      </template>
      
      <el-table :data="reservations" v-loading="loading">
        <el-table-column prop="bookTitle" label="图书名称" />
        <el-table-column prop="queuePosition" label="队列位置" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0">排队中</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">可借阅</el-tag>
            <el-tag v-else-if="row.status === 2" type="info">已取消</el-tag>
            <el-tag v-else type="success">已完成</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="预约时间" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="danger" size="small" @click="handleCancel(row.id)">
              取消预约
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        @current-change="fetchData"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyReservations, cancelReservation } from '@/api/reservation'

const loading = ref(false)
const reservations = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyReservations({ page: page.value, size: size.value })
    reservations.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleCancel = async (id) => {
  try {
    await cancelReservation(id)
    ElMessage.success('取消成功')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.my-reservations-container {
  padding: 20px;
}
</style>

