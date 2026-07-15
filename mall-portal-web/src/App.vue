<template>
  <div id="mall-app">
    <header class="app-header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/home')">MALL <span class="logo-accent">商城</span></div>
        <div class="search-bar">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索商品"
            clearable
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button @click="handleSearch" class="search-btn">搜索</el-button>
            </template>
          </el-input>
        </div>
        <nav class="nav-links">
          <router-link to="/home">首页</router-link>
          <router-link to="/search">商品分类</router-link>
          <router-link to="/cart">购物车</router-link>
          <router-link v-if="userStore.isLoggedIn" to="/member">个人中心</router-link>
          <router-link v-else to="/login">登录</router-link>
        </nav>
      </div>
    </header>
    <main class="app-main">
      <router-view />
    </main>
    <footer class="app-footer">
      <p>&copy; 2026 MALL 商城. All rights reserved.</p>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const searchKeyword = ref('')

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push('/search?keyword=' + encodeURIComponent(searchKeyword.value.trim()))
  }
}
</script>

<style scoped>
#mall-app {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}
.app-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 1000;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 64px;
  gap: 32px;
}
.logo {
  font-size: 24px;
  font-weight: 700;
  cursor: pointer;
  letter-spacing: 1px;
  color: #222;
  white-space: nowrap;
}
.logo-accent {
  color: #e4393c;
}
.search-bar {
  flex: 1;
  max-width: 480px;
}
.search-input :deep(.el-input__wrapper) {
  border-radius: 20px 0 0 20px;
}
.search-btn {
  border-radius: 0 20px 20px 0;
  background: #e4393c;
  color: #fff;
  border-color: #e4393c;
}
.search-btn:hover {
  background: #c82c2f;
  border-color: #c82c2f;
}
.nav-links {
  display: flex;
  align-items: center;
  gap: 24px;
  white-space: nowrap;
}
.nav-links a {
  color: #555;
  font-size: 14px;
  transition: color 0.2s;
  position: relative;
}
.nav-links a:hover {
  color: #e4393c;
}
.nav-links a.router-link-active {
  color: #e4393c;
  font-weight: 500;
}
.nav-links a.router-link-active::after {
  content: '';
  position: absolute;
  bottom: -20px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 2px;
  background: #e4393c;
}
.app-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 20px;
}
.app-footer {
  text-align: center;
  padding: 20px 0;
  color: #999;
  font-size: 13px;
  border-top: 1px solid #eee;
  background: #fff;
  margin-top: 40px;
}
</style>
