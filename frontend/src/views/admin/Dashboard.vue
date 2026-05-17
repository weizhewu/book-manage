<template>
  <!-- 管理员首页看板 -->
  <div class="dashboard-container">
    <!-- 顶部统计卡片区域 -->
    <el-row :gutter="20" class="stat-row">
      <!-- 图书总数 -->
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #ecf5ff;">
              <el-icon :size="28" color="#409EFF"><Reading /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.bookCount }}</div>
              <div class="stat-label">图书总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 用户总数 -->
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #f0f9eb;">
              <el-icon :size="28" color="#67C23A"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.userCount }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 当前借阅 -->
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #fdf6ec;">
              <el-icon :size="28" color="#E6A23C"><List /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.borrowCount }}</div>
              <div class="stat-label">当前借阅</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 逾期未还 -->
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #fef0f0;">
              <el-icon :size="28" color="#F56C6C"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.overdueCount }}</div>
              <div class="stat-label">逾期未还</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近借阅记录表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <span class="card-header-title">最近借阅记录</span>
      </template>

      <el-table
        :data="stats.recentBorrows"
        stripe
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column prop="userName" label="用户名" min-width="100" />
        <el-table-column prop="bookName" label="图书名" min-width="160" />
        <el-table-column prop="borrowTime" label="借阅时间" min-width="160" />
        <el-table-column prop="dueTime" label="归还截止时间" min-width="160" />
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <!-- 根据状态显示不同颜色的标签 -->
            <el-tag :type="statusTagType(row.status)">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 管理员首页看板
 *
 * 展示系统关键统计数据（图书、用户、借阅、逾期），
 * 以及最近的借阅记录列表。
 */
import { ref, reactive, onMounted } from 'vue'
import { Reading, User, List, Warning } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getStatistics } from '@/api'

// 加载状态
const loading = ref(false)

// 统计数据
const stats = reactive({
  bookCount: 0,
  userCount: 0,
  borrowCount: 0,
  overdueCount: 0,
  recentBorrows: []
})

/**
 * 状态值 -> 标签类型映射
 * @param {string} status - 借阅状态
 * @returns {string} Element Plus Tag 的 type 值
 */
const statusTagType = (status) => {
  const map = {
    'PENDING': 'info',       // 待审核
    'BORROWED': '',          // 借阅中（primary，默认蓝色）
    'RETURNED': 'success',   // 已归还
    'REJECTED': 'danger',    // 已拒绝
    'OVERDUE': 'warning'     // 已逾期
  }
  return map[status] ?? 'info'
}

/**
 * 状态值 -> 中文标签映射
 * @param {string} status - 借阅状态
 * @returns {string} 中文显示文本
 */
const statusLabel = (status) => {
  const map = {
    'PENDING': '待审核',
    'BORROWED': '借阅中',
    'RETURNED': '已归还',
    'REJECTED': '已拒绝',
    'OVERDUE': '已逾期'
  }
  return map[status] ?? status
}

/**
 * 加载统计数据
 */
const loadStatistics = async () => {
  loading.value = true
  try {
    const res = await getStatistics()
    const data = res.data
    stats.bookCount = data.bookCount || 0
    stats.userCount = data.userCount || 0
    stats.borrowCount = data.borrowCount || 0
    stats.overdueCount = data.overdueCount || 0
    stats.recentBorrows = data.recentBorrows || []
  } catch (err) {
    ElMessage.error('获取统计数据失败')
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
/* 页面容器 */
.dashboard-container {
  padding: 20px;
}

/* 统计卡片行 */
.stat-row {
  margin-bottom: 20px;
}

/* 统计卡片 */
.stat-card {
  border-radius: 8px;
}

/* 卡片内容布局：图标 + 数据 */
.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 图标容器：圆角方块背景 */
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-shrink: 0;
}

/* 数据信息区域 */
.stat-info {
  flex: 1;
}

/* 统计数字：大号加粗 */
.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}

/* 统计标签文字 */
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

/* 表格卡片 */
.table-card {
  border-radius: 8px;
}

/* 表格卡片标题 */
.card-header-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
</style>
