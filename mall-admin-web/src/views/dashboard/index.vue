<template>
  <div class="dashboard">
    <h2 class="welcome">Welcome back, {{ userName }}!</h2>
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-card class="dashboard-card">
      <template #header>
        <span>System Overview</span>
      </template>
      <p>Welcome to the Mall Admin Management System. Use the sidebar to navigate between different management modules.</p>
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const userName = computed(() => userStore.name || 'Admin')

const stats = [
  { label: 'Brands', value: '--' },
  { label: 'Products', value: '--' },
  { label: 'Orders', value: '--' },
  { label: 'Members', value: '--' }
]
</script>

<style scoped>
.dashboard {
  padding: 10px;
}
.welcome {
  margin-bottom: 20px;
  font-size: 22px;
  color: #303133;
}
.stats-row {
  margin-bottom: 20px;
}
.stat-card {
  text-align: center;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}
.dashboard-card p {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
}
</style>
