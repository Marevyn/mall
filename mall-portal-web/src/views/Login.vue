<template>
  <div class="login-page">
    <div class="login-wrapper">
      <el-card shadow="always" class="login-card">
        <div class="login-header">
          <h2 class="login-title">欢迎回来</h2>
          <p class="login-subtitle">登录您的 MALL 商城账号</p>
        </div>
        <el-tabs v-model="activeTab" class="login-tabs" :stretch="true">
          <el-tab-pane label="登录" name="login">
            <el-form
              ref="loginFormRef"
              :model="loginForm"
              :rules="loginRules"
              label-position="top"
              size="large"
            >
              <el-form-item label="用户名" prop="username">
                <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                  :prefix-icon="User"
                />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  show-password
                  placeholder="请输入密码"
                  :prefix-icon="Lock"
                />
              </el-form-item>
              <el-form-item>
                <el-button
                  type="danger"
                  @click="handleLogin"
                  :loading="submitting"
                  style="width:100%;height:44px;border-radius:22px;font-size:16px"
                >
                  登录
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
          <el-tab-pane label="注册" name="register">
            <el-form
              ref="registerFormRef"
              :model="registerForm"
              :rules="registerRules"
              label-position="top"
              size="large"
            >
              <el-form-item label="用户名" prop="username">
                <el-input
                  v-model="registerForm.username"
                  placeholder="请输入用户名"
                  :prefix-icon="User"
                />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input
                  v-model="registerForm.password"
                  type="password"
                  show-password
                  placeholder="请输入密码"
                  :prefix-icon="Lock"
                />
              </el-form-item>
              <el-form-item label="手机号" prop="telephone">
                <el-input
                  v-model="registerForm.telephone"
                  placeholder="请输入手机号"
                  :prefix-icon="Iphone"
                />
              </el-form-item>
              <el-form-item label="验证码" prop="authCode">
                <el-input
                  v-model="registerForm.authCode"
                  placeholder="请输入验证码（任意值）"
                />
              </el-form-item>
              <el-form-item>
                <el-button
                  type="danger"
                  @click="handleRegister"
                  :loading="submitting"
                  style="width:100%;height:44px;border-radius:22px;font-size:16px"
                >
                  注册
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
        <el-alert
          v-if="errorMsg"
          :title="errorMsg"
          type="error"
          show-icon
          closable
          @close="errorMsg = ''"
          style="margin-top:16px"
        />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Iphone } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('login')
const submitting = ref(false)
const errorMsg = ref('')
const loginFormRef = ref(null)
const registerFormRef = ref(null)

const loginForm = reactive({
  username: '',
  password: '',
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' },
  ],
}

const registerForm = reactive({
  username: '',
  password: '',
  telephone: '',
  authCode: '',
})

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' },
  ],
  telephone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' },
  ],
  authCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
  ],
}

async function handleLogin() {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  errorMsg.value = ''
  try {
    await userStore.login(loginForm)
    ElMessage.success('登录成功')
    router.push('/home')
  } catch (e) {
    errorMsg.value = e.message || '登录失败，请检查用户名和密码'
  } finally {
    submitting.value = false
  }
}

async function handleRegister() {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  errorMsg.value = ''
  try {
    await userStore.register(registerForm)
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
  } catch (e) {
    errorMsg.value = e.message || '注册失败，请稍后重试'
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 160px);
}
.login-wrapper {
  width: 100%;
  max-width: 420px;
  padding: 20px;
}
.login-card {
  border-radius: 12px;
  padding: 8px 16px;
}
.login-header {
  text-align: center;
  margin-bottom: 24px;
  padding-top: 16px;
}
.login-title {
  font-size: 26px;
  font-weight: 700;
  color: #222;
  margin-bottom: 8px;
}
.login-subtitle {
  font-size: 14px;
  color: #999;
}
.login-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 500;
  height: 48px;
  line-height: 48px;
}
.login-tabs :deep(.el-tabs__item.is-active) {
  color: #e4393c;
}
.login-tabs :deep(.el-tabs__active-bar) {
  background-color: #e4393c;
}
</style>
