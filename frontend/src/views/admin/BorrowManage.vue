<template>
  <!-- 借阅管理页面 -->
  <div class="page-card">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.bookName"
        placeholder="请输入图书名称"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-select
        v-model="queryParams.status"
        placeholder="借阅状态"
        clearable
        style="width: 140px"
      >
        <el-option label="待审核" :value="0" />
        <el-option label="借阅中" :value="1" />
        <el-option label="已归还" :value="2" />
        <el-option label="已拒绝" :value="3" />
        <el-option label="已逾期" :value="4" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      <el-button type="warning" :icon="Warning" @click="handleMarkOverdue">标记逾期</el-button>
    </div>

    <!-- 借阅记录表格 -->
    <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="userName" label="用户名" min-width="100" />
      <el-table-column prop="bookName" label="图书名" min-width="150" show-overflow-tooltip />
      <el-table-column prop="borrowTime" label="借阅时间" min-width="160" />
      <el-table-column prop="dueTime" label="归还截止时间" min-width="160" />
      <el-table-column prop="returnTime" label="实际归还时间" min-width="160" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <!-- 不同状态使用不同颜色的标签 -->
          <el-tag :type="statusTagType(row.status)">
            {{ statusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="130" show-overflow-tooltip />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <!-- 待审核：通过 / 拒绝 -->
          <template v-if="row.status === 0">
            <el-button type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button type="danger" link @click="handleReject(row)">拒绝</el-button>
          </template>
          <!-- 借阅中或已逾期：确认归还 -->
          <el-button
            v-if="row.status === 1 || row.status === 4"
            type="primary"
            link
            @click="handleReturn(row)"
          >确认归还</el-button>
          <!-- 所有状态都可以删除 -->
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 底部分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
/**
 * 借阅管理页面
 *
 * 功能：借阅记录的查看、审核（通过/拒绝）、确认归还、标记逾期、删除
 */
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Warning } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBorrowPage, approveBorrow, rejectBorrow, confirmReturn, markOverdue, deleteBorrow } from '@/api'

// ==================== 状态映射 ====================

/**
 * 借阅状态文本映射
 * @param {number} status - 状态码
 * @returns {string} 状态文本
 */
const statusLabel = (status) => {
  const map = { 0: '待审核', 1: '借阅中', 2: '已归还', 3: '已拒绝', 4: '已逾期' }
  return map[status] ?? '未知'
}

/**
 * 借阅状态 Tag 颜色映射
 * @param {number} status - 状态码
 * @returns {string} Element Plus Tag 类型
 */
const statusTagType = (status) => {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'danger', 4: 'warning' }
  return map[status] ?? 'info'
}

// ==================== 表格数据 ====================

// 加载状态
const loading = ref(false)
// 表格数据列表
const tableData = ref([])
// 数据总数
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  bookName: '',
  status: ''
})

/**
 * 加载借阅记录列表
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getBorrowPage(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error('获取借阅记录失败')
  } finally {
    loading.value = false
  }
}

/**
 * 搜索按钮点击，重置页码后查询
 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置搜索条件
 */
const handleReset = () => {
  queryParams.bookName = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadData()
}

// ==================== 审核操作 ====================

/**
 * 审核通过
 * @param {Object} row - 当前行数据
 */
const handleApprove = (row) => {
  ElMessageBox.confirm(`确定通过「${row.bookName}」的借阅申请吗？`, '审核确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await approveBorrow(row.id)
      ElMessage.success('审核通过')
      loadData()
    } catch (err) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {
    // 用户取消，不做处理
  })
}

/**
 * 拒绝借阅（弹出输入拒绝原因）
 * @param {Object} row - 当前行数据
 */
const handleReject = (row) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝借阅', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '请输入拒绝原因',
    inputType: 'textarea'
  }).then(async ({ value }) => {
    try {
      await rejectBorrow(row.id, { reason: value })
      ElMessage.success('已拒绝')
      loadData()
    } catch (err) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {
    // 用户取消，不做处理
  })
}

// ==================== 归还操作 ====================

/**
 * 确认归还
 * @param {Object} row - 当前行数据
 */
const handleReturn = (row) => {
  ElMessageBox.confirm(`确定「${row.bookName}」已归还吗？`, '归还确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await confirmReturn(row.id)
      ElMessage.success('归还成功')
      loadData()
    } catch (err) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {
    // 用户取消，不做处理
  })
}

// ==================== 标记逾期 ====================

/**
 * 批量标记逾期
 */
const handleMarkOverdue = () => {
  ElMessageBox.confirm('确定要将所有超期未还的借阅标记为逾期吗？', '标记逾期', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await markOverdue()
      ElMessage.success('标记逾期完成')
      loadData()
    } catch (err) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {
    // 用户取消，不做处理
  })
}

// ==================== 删除 ====================

/**
 * 删除借阅记录（带确认弹窗）
 * @param {Object} row - 当前行数据
 */
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除该借阅记录吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteBorrow(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 用户取消删除，不做处理
  })
}

// 页面加载时获取数据
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 页面卡片容器 */
.page-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  min-height: calc(100vh - 140px);
}

/* 搜索栏 */
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

/* 分页容器 */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
