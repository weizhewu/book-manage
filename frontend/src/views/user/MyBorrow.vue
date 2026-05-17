<template>
  <!-- 用户端 - 我的借阅页面 -->
  <div class="my-borrow-page">
    <div class="page-card">
      <h3 class="page-heading">我的借阅记录</h3>

      <!-- 借阅记录表格 -->
      <el-table :data="borrowList" stripe v-loading="loading" empty-text="暂无借阅记录">
        <el-table-column prop="bookName" label="图书名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="borrowTime" label="借阅时间" width="170" />
        <el-table-column prop="dueTime" label="归还截止" width="170" />
        <el-table-column prop="returnTime" label="实际归还" width="170">
          <template #default="{ row }">
            {{ row.returnTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.remark || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <!-- 借阅中或已逾期状态可以申请归还 -->
            <el-button
              v-if="row.status === 1 || row.status === 4"
              type="primary"
              link
              @click="handleReturn(row)"
            >
              申请归还
            </el-button>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadBorrows"
          @current-change="loadBorrows"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * MyBorrow.vue - 用户端我的借阅页面
 *
 * 展示当前用户的所有借阅记录，包括借阅中、待审核、已归还等状态，
 * 支持对"借阅中"和"已逾期"的记录申请归还。
 */
import { ref, onMounted } from 'vue'
import { getMyBorrows, applyReturn } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const borrowList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

/**
 * 借阅状态文本映射
 * 0-待审核 1-借阅中 2-已归还 3-已拒绝 4-已逾期
 */
const statusText = (status) => {
  const map = { 0: '待审核', 1: '借阅中', 2: '已归还', 3: '已拒绝', 4: '已逾期' }
  return map[status] || '未知'
}

/** 借阅状态Tag颜色映射 */
const statusTagType = (status) => {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'danger', 4: 'warning' }
  return map[status] || 'info'
}

/** 加载借阅记录 */
const loadBorrows = async () => {
  loading.value = true
  try {
    const res = await getMyBorrows({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    borrowList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* 错误已在拦截器处理 */ }
  loading.value = false
}

/** 申请归还 */
const handleReturn = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要归还《${row.bookName}》吗？`,
      '确认归还',
      { type: 'info' }
    )
    await applyReturn(row.id)
    ElMessage.success('归还成功')
    loadBorrows()
  } catch (e) { /* 用户取消或请求失败 */ }
}

onMounted(() => {
  loadBorrows()
})
</script>

<style scoped>
.page-heading {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}
.text-muted {
  color: #c0c4cc;
  font-size: 13px;
}
</style>
