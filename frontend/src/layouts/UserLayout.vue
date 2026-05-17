<template>
  <!-- 用户端布局：顶部导航 + 内容区 + 底部 -->
  <div class="user-layout">
    <!-- 顶部导航栏 -->
    <el-header class="user-header">
      <div class="header-inner">
        <!-- Logo区域 -->
        <div class="logo" @click="router.push('/home')">
          <el-icon :size="24"><Reading /></el-icon>
          <span class="logo-text">图书管理系统</span>
        </div>
        <!-- 导航菜单 -->
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          router
          :ellipsis="false"
          class="nav-menu"
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/books">图书列表</el-menu-item>
          <el-menu-item index="/my-borrow">我的借阅</el-menu-item>
          <el-menu-item index="/profile">个人中心</el-menu-item>
        </el-menu>
        <!-- 用户信息 -->
        <div class="user-area">
          <el-dropdown @command="handleCommand">
            <span class="user-name">
              <el-icon><User /></el-icon>
              {{ userInfo.realName || userInfo.username || '用户' }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>

    <!-- 内容区域 -->
    <main class="user-main">
      <router-view />
    </main>

    <!-- 底部信息 -->
    <footer class="user-footer">
      <p>图书管理系统 &copy; 2024 毕业设计作品</p>
    </footer>
  </div>
</template>

<script setup>
/**
 * UserLayout.vue - 用户端布局组件
 * 包含顶部导航栏、内容区域和底部版权信息
 */
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 当前激活菜单
const activeMenu = computed(() => {
  // 图书详情页高亮图书列表菜单
  if (route.path.startsWith('/book/')) return '/books'
  return route.path
})

// 用户信息
const userInfo = computed(() => userStore.userInfo)

/** 下拉菜单命令处理 */
const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}
.user-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  padding: 0;
  z-index: 100;
  position: sticky;
  top: 0;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 60px;
  padding: 0 20px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #409eff;
  font-weight: bold;
  font-size: 18px;
  margin-right: 40px;
  white-space: nowrap;
}
.nav-menu {
  flex: 1;
  border-bottom: none !important;
}
.user-area {
  white-space: nowrap;
}
.user-name {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: #606266;
  font-size: 14px;
}
.user-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 20px;
}
.user-footer {
  text-align: center;
  padding: 20px;
  color: #909399;
  font-size: 13px;
  background: #fff;
  border-top: 1px solid #ebeef5;
}
</style>
