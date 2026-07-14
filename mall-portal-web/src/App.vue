<template>
  <div id="mall-app">
    <header class="app-header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/home')">MacroMall</div>
        <nav class="nav-links">
          <router-link to="/home">Home</router-link>
          <router-link to="/search">Search</router-link>
          <router-link to="/cart">Cart</router-link>
          <router-link v-if="userStore.isLoggedIn" to="/orders">My Orders</router-link>
          <router-link v-if="userStore.isLoggedIn" to="/member">{{ userStore.nickname || 'Account' }}</router-link>
          <router-link v-else to="/login">Login</router-link>
        </nav>
      </div>
    </header>
    <main class="app-main">
      <router-view />
    </main>
    <footer class="app-footer">
      <p>&copy; 2026 MacroMall. All rights reserved.</p>
    </footer>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'
const userStore = useUserStore()
</script>

<style scoped>
#mall-app {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}
.app-header {
  background: #409eff;
  color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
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
  height: 60px;
}
.logo {
  font-size: 22px;
  font-weight: bold;
  cursor: pointer;
  letter-spacing: 1px;
}
.nav-links a {
  color: #fff;
  margin-left: 24px;
  font-size: 14px;
  transition: opacity 0.2s;
}
.nav-links a:hover {
  opacity: 0.8;
}
.app-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 20px auto;
  padding: 0 20px;
}
.app-footer {
  background: #f5f5f5;
  text-align: center;
  padding: 16px 0;
  color: #999;
  font-size: 13px;
  border-top: 1px solid #eee;
}
</style>
