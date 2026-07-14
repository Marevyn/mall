import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: 'Login' }
  },
  {
    path: '/',
    name: 'Main',
    redirect: '/dashboard',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: 'Dashboard', icon: 'HomeFilled' }
      },
      {
        path: 'ums/admin',
        name: 'AdminList',
        component: () => import('@/views/ums/admin.vue'),
        meta: { title: 'Admin Users', icon: 'UserFilled' }
      },
      {
        path: 'ums/role',
        name: 'RoleList',
        component: () => import('@/views/ums/role.vue'),
        meta: { title: 'Roles', icon: 'Setting' }
      },
      {
        path: 'ums/menu',
        name: 'MenuList',
        component: () => import('@/views/ums/menu.vue'),
        meta: { title: 'Menus', icon: 'Menu' }
      },
      {
        path: 'ums/member',
        name: 'MemberList',
        component: () => import('@/views/ums/member.vue'),
        meta: { title: 'Members', icon: 'UserFilled' }
      },
      {
        path: 'pms/brand',
        name: 'BrandList',
        component: () => import('@/views/pms/brand.vue'),
        meta: { title: 'Brands', icon: 'Goods' }
      },
      {
        path: 'pms/category',
        name: 'CategoryList',
        component: () => import('@/views/pms/category.vue'),
        meta: { title: 'Categories', icon: 'Goods' }
      },
      {
        path: 'pms/product',
        name: 'ProductList',
        component: () => import('@/views/pms/product.vue'),
        meta: { title: 'Products', icon: 'Goods' }
      },
      {
        path: 'pms/attribute',
        name: 'AttributeList',
        component: () => import('@/views/pms/attribute.vue'),
        meta: { title: 'Attributes', icon: 'Setting' }
      },
      {
        path: 'oms/order',
        name: 'OrderList',
        component: () => import('@/views/oms/order.vue'),
        meta: { title: 'Orders', icon: 'ShoppingCart' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  if (to.path === '/login') {
    next()
  } else {
    if (userStore.token) {
      if (!userStore.name) {
        try {
          await userStore.getInfo()
        } catch (e) {
          await userStore.logout()
          next('/login')
          return
        }
      }
      next()
    } else {
      next('/login')
    }
  }
})

export default router
