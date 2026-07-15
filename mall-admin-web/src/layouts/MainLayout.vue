<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" class="aside">
      <div class="logo">Mall Admin</div>
      <el-menu
        :default-active="activeMenu"
        :router="true"
        background-color="#1e1f2c"
        text-color="#fff"
        active-text-color="#409EFF"
      >
        <template v-for="menu in menuTree" :key="menu.id">
          <el-menu-item v-if="!menu.children || menu.children.length === 0" :index="menu.path">
            <el-icon><component :is="menuIcon(menu.icon)" /></el-icon>
            <span>{{ menu.name }}</span>
          </el-menu-item>
          <el-sub-menu v-else :index="menu.path">
            <template #title>
              <el-icon><component :is="menuIcon(menu.icon)" /></el-icon>
              <span>{{ menu.name }}</span>
            </template>
            <el-menu-item v-for="child in menu.children" :key="child.id" :index="child.path">
              <span>{{ child.name }}</span>
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><UserFilled /></el-icon>
              {{ userName }}
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">Profile</el-dropdown-item>
                <el-dropdown-item command="logout" divided>Logout</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'
import { ArrowDown, UserFilled } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const flatMenus = computed(() => userStore.menus || [])
const userName = computed(() => userStore.name || 'Admin')

const activeMenu = computed(() => route.path)

const currentTitle = computed(() => route.meta?.title || '')

// Route path mapping from menu name to route path
const routeMap = {
  'pms': '/pms/brand',
  'product': '/pms/product',
  'addProduct': '/pms/product',
  'productCate': '/pms/category',
  'productAttr': '/pms/attribute',
  'brand': '/pms/brand',
  'oms': '/oms/order',
  'order': '/oms/order',
  'orderSetting': '/oms/order',
  'returnApply': '/oms/order',
  'returnReason': '/oms/order',
  'ums': '/ums/admin',
  'admin': '/ums/admin',
  'role': '/ums/role',
  'menu': '/ums/menu',
  'member': '/ums/member',
  'resource': '/ums/admin',
}

function buildMenuTree(menus) {
  const map = {}
  const tree = []
  menus.forEach(m => { map[m.id] = { ...m, children: [] } })
  menus.forEach(m => {
    if (m.parentId === 0) tree.push(map[m.id])
    else if (map[m.parentId]) map[m.parentId].children.push(map[m.id])
  })
  return tree
}

function mapItemPath(item) {
  const mapped = { ...item }
  if (routeMap[mapped.name]) {
    mapped.path = routeMap[mapped.name]
  } else if (!mapped.path) {
    mapped.path = '/' + mapped.name
  }
  if (mapped.children && mapped.children.length > 0) {
    mapped.children = mapped.children.map(mapItemPath)
  }
  return mapped
}

const menuTree = computed(() => {
  const tree = buildMenuTree(flatMenus.value)
  return tree.map(mapItemPath)
})

function menuIcon(iconName) {
  if (!iconName) return 'Menu'
  const iconMap = {
    'HomeFilled': 'HomeFilled',
    'UserFilled': 'UserFilled',
    'Goods': 'Goods',
    'ShoppingCart': 'ShoppingCart',
    'Setting': 'Setting',
    'Menu': 'Menu'
  }
  return iconMap[iconName] || 'Menu'
}

async function handleCommand(command) {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('Are you sure you want to logout?', 'Confirm', {
        confirmButtonText: 'Yes',
        cancelButtonText: 'Cancel',
        type: 'warning'
      })
      await userStore.logout()
      router.push('/login')
    } catch {
      // cancelled
    }
  }
}
</script>

<style scoped>
.aside {
  background-color: #1e1f2c;
  overflow-y: auto;
  overflow-x: hidden;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  letter-spacing: 2px;
  background-color: #181926;
}
.header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  z-index: 10;
}
.header-left {
  flex: 1;
}
.header-right {
  cursor: pointer;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #333;
  font-size: 14px;
}
.main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
