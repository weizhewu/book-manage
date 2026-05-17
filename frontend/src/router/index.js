/**
 * Vue Router 路由配置
 *
 * 定义管理端和用户端的所有路由，包括：
 * - 管理端：/admin 开头，使用 AdminLayout 布局
 * - 用户端：/ 开头，使用 UserLayout 布局
 * - 登录/注册页面：独立页面，不使用布局
 *
 * 路由守卫：检查登录状态和角色权限
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  /* ==================== 管理端路由 ==================== */
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/Login.vue'),
    meta: { title: '管理员登录', requireAuth: false }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requireAuth: true, role: 'admin' },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '首页看板' }
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'category',
        name: 'AdminCategory',
        component: () => import('@/views/admin/CategoryManage.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'book',
        name: 'AdminBook',
        component: () => import('@/views/admin/BookManage.vue'),
        meta: { title: '图书管理' }
      },
      {
        path: 'borrow',
        name: 'AdminBorrow',
        component: () => import('@/views/admin/BorrowManage.vue'),
        meta: { title: '借阅管理' }
      },
      {
        path: 'notice',
        name: 'AdminNotice',
        component: () => import('@/views/admin/NoticeManage.vue'),
        meta: { title: '公告管理' }
      },
      {
        path: 'log',
        name: 'AdminLog',
        component: () => import('@/views/admin/LogManage.vue'),
        meta: { title: '操作日志' }
      },
      {
        path: 'setting',
        name: 'AdminSetting',
        component: () => import('@/views/admin/SystemSetting.vue'),
        meta: { title: '系统设置' }
      }
    ]
  },

  /* ==================== 用户端路由 ==================== */
  {
    path: '/login',
    name: 'UserLogin',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '用户登录', requireAuth: false }
  },
  {
    path: '/register',
    name: 'UserRegister',
    component: () => import('@/views/user/Register.vue'),
    meta: { title: '用户注册', requireAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/UserLayout.vue'),
    redirect: '/home',
    meta: { requireAuth: true, role: 'user' },
    children: [
      {
        path: 'home',
        name: 'UserHome',
        component: () => import('@/views/user/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'books',
        name: 'BookList',
        component: () => import('@/views/user/BookList.vue'),
        meta: { title: '图书列表' }
      },
      {
        path: 'book/:id',
        name: 'BookDetail',
        component: () => import('@/views/user/BookDetail.vue'),
        meta: { title: '图书详情' }
      },
      {
        path: 'my-borrow',
        name: 'MyBorrow',
        component: () => import('@/views/user/MyBorrow.vue'),
        meta: { title: '我的借阅' }
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 全局前置守卫
 * 1. 设置页面标题
 * 2. 检查是否需要登录
 * 3. 检查用户角色权限
 */
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 图书管理系统` : '图书管理系统'

  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

  // 不需要登录的页面直接放行
  if (to.meta.requireAuth === false) {
    next()
    return
  }

  // 需要登录但没有token，跳转到对应登录页
  if (!token) {
    if (to.path.startsWith('/admin')) {
      next('/admin/login')
    } else {
      next('/login')
    }
    return
  }

  // 检查角色权限
  const requiredRole = to.matched.find(r => r.meta.role)?.meta.role
  if (requiredRole && userInfo.role !== requiredRole) {
    // 角色不匹配，跳转到对应的首页
    if (userInfo.role === 'admin') {
      next('/admin/dashboard')
    } else {
      next('/home')
    }
    return
  }

  next()
})

export default router
