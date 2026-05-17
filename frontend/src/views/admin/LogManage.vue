<template>
  <!-- 操作日志页面 -->
  <div class="page-card">
    <!-- 日志列表表格 -->
    <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="操作用户" min-width="120" />
      <el-table-column label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'admin' ? 'primary' : 'success'">
            {{ row.role === 'admin' ? '管理员' : '用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="操作描述" min-width="200" />
      <el-table-column prop="method" label="请求方法" width="100" />
      <el-table-column prop="url" label="请求URL" min-width="200" />
      <el-table-column prop="ip" label="IP地址" min-width="140" />
      <el-table-column prop="createTime" label="操作时间" min-width="170" />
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
 * 操作日志页面
 *
 * 功能：查看系统操作日志，仅支持分页查看，无增删改操作
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getLogPage } from '@/api'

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
  pageSize: 10
})

/**
 * 加载操作日志列表数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getLogPage(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error('获取操作日志失败')
  } finally {
    loading.value = false
  }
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

/* 分页容器 */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
