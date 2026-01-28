<template>
  <div class="reservation-management-container">
    <el-card>
      <el-table :data="reservations" v-loading="loading">
        <el-table-column prop="username" label="用户" />
        <el-table-column prop="bookTitle" label="图书" />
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
import { getAllReservations } from '@/api/reservation'

const loading = ref(false)
const reservations = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAllReservations({ page: page.value, size: size.value })
    reservations.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.reservation-management-container {
  padding: 20px;
}
</style>

