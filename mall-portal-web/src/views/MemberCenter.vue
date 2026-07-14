<template>
  <div class="member-center-page">
    <div class="loading-container" v-if="loading">
      <el-skeleton :rows="6" animated />
    </div>
    <template v-else>
      <!-- Profile Card -->
      <el-card shadow="never">
        <template #header>
          <span class="card-title">My Profile</span>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="Username">{{ memberInfo.username || '-' }}</el-descriptions-item>
          <el-descriptions-item label="Nickname">{{ memberInfo.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="Phone">{{ memberInfo.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="Email">{{ memberInfo.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="Member Since">
            {{ memberInfo.createTime ? new Date(memberInfo.createTime).toLocaleDateString() : '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- Quick Links -->
      <el-card shadow="never" class="quick-links-card">
        <template #header>
          <span class="card-title">Quick Links</span>
        </template>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-card shadow="hover" class="link-card" @click="$router.push('/orders')">
              <div class="link-icon">
                <el-tag type="primary" size="large" style="font-size:24px;padding:12px;">Orders</el-tag>
              </div>
              <p>My Orders</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="link-card" @click="$router.push('/address')">
              <div class="link-icon">
                <el-tag type="success" size="large" style="font-size:24px;padding:12px;">Address</el-tag>
              </div>
              <p>Addresses</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="link-card" @click="$router.push('/cart')">
              <div class="link-icon">
                <el-tag type="warning" size="large" style="font-size:24px;padding:12px;">Cart</el-tag>
              </div>
              <p>Shopping Cart</p>
            </el-card>
          </el-col>
        </el-row>
      </el-card>

      <!-- Logout -->
      <div style="text-align:center;margin-top:24px;">
        <el-button type="danger" @click="handleLogout">Logout</el-button>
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
    await ElMessageBox.confirm('Are you sure you want to logout?', 'Confirm', { type: 'warning' })
    userStore.logout()
    ElMessage.success('Logged out')
    router.push('/home')
  } catch (e) {
    // cancelled
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('Please login first')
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
