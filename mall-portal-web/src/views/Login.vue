<template>
  <div class="login-page">
    <el-card shadow="always" class="login-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="Login" name="login">
          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            label-width="80px"
            size="large"
          >
            <el-form-item label="Username" prop="username">
              <el-input v-model="loginForm.username" placeholder="Enter username" />
            </el-form-item>
            <el-form-item label="Password" prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                show-password
                placeholder="Enter password"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleLogin" :loading="submitting" style="width:100%">
                Login
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="Register" name="register">
          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            label-width="80px"
            size="large"
          >
            <el-form-item label="Username" prop="username">
              <el-input v-model="registerForm.username" placeholder="Enter username" />
            </el-form-item>
            <el-form-item label="Password" prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                show-password
                placeholder="Enter password"
              />
            </el-form-item>
            <el-form-item label="Phone" prop="phone">
              <el-input v-model="registerForm.phone" placeholder="Enter phone number" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleRegister" :loading="submitting" style="width:100%">
                Register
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
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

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
  username: [{ required: true, message: 'Please enter username', trigger: 'blur' }],
  password: [{ required: true, message: 'Please enter password', trigger: 'blur' }],
}

const registerForm = reactive({
  username: '',
  password: '',
  phone: '',
})

const registerRules = {
  username: [{ required: true, message: 'Please enter username', trigger: 'blur' }],
  password: [{ required: true, message: 'Please enter password', trigger: 'blur' }],
  phone: [{ required: true, message: 'Please enter phone number', trigger: 'blur' }],
}

async function handleLogin() {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  errorMsg.value = ''
  try {
    await userStore.login(loginForm)
    ElMessage.success('Login successful')
    router.push('/home')
  } catch (e) {
    errorMsg.value = e.message || 'Login failed'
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
    ElMessage.success('Registration successful, please login')
    activeTab.value = 'login'
  } catch (e) {
    errorMsg.value = e.message || 'Registration failed'
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding-top: 60px;
  min-height: 500px;
}
.login-card {
  width: 420px;
}
</style>
