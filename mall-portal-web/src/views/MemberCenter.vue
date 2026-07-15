<template>
  <div class="member-center-page">
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="6" animated />
    </div>
    <template v-else>
      <!-- Profile Card -->
      <el-card shadow="never">
        <template #header>
          <span class="card-title">个人中心</span>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户名">{{ memberInfo.username || '-' }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ memberInfo.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ memberInfo.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ memberInfo.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">
            {{ memberInfo.createTime ? new Date(memberInfo.createTime).toLocaleDateString() : '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- Quick Links -->
      <el-card shadow="never" class="quick-links-card">
        <template #header>
          <span class="card-title">快捷入口</span>
        </template>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-card shadow="hover" class="link-card" @click="$router.push('/orders')">
              <div class="link-icon">
                <el-tag type="primary" size="large" style="font-size:24px;padding:12px;">我的订单</el-tag>
              </div>
              <p>我的订单</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="link-card" @click="$router.push('/address')">
              <div class="link-icon">
                <el-tag type="success" size="large" style="font-size:24px;padding:12px;">收货地址</el-tag>
              </div>
              <p>收货地址</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="link-card" @click="$router.push('/cart')">
              <div class="link-icon">
                <el-tag type="warning" size="large" style="font-size:24px;padding:12px;">购物车</el-tag>
              </div>
              <p>购物车</p>
            </el-card>
          </el-col>
        </el-row>
      </el-card>

      <!-- Logout -->
      <div style="text-align:center;margin-top:24px;">
        <el-button type="danger" @click="handleLogout">退出登录</el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getMemberInfo } from '@/api/member'
import { ElMessageBox, ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const memberInfo = ref({})

async function fetchMemberInfo() {
  loading.value = true
  try {
    const res = await getMemberInfo()
    memberInfo.value = res.data || {}
  } catch (e) {
    console.error('Failed to load member info', e)
  } finally {
    loading.value = false
  }
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '确认', { type: 'warning' })
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/home')
  } catch (e) {
    // cancelled
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  fetchMemberInfo()
})
</script>

<style scoped>
.member-center-page {
  min-height: 400px;
}
.loading-container {
  padding: 40px;
}
.card-title {
  font-weight: 600;
  font-size: 16px;
}
.quick-links-card {
  margin-top: 20px;
}
.link-card {
  cursor: pointer;
  text-align: center;
  transition: transform 0.2s;
}
.link-card:hover {
  transform: translateY(-4px);
}
.link-icon {
  margin-bottom: 8px;
}
.link-card p {
  font-size: 14px;
  font-weight: 500;
}
</style>
