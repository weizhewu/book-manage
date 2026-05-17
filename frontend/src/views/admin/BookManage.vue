<template>
  <!-- 图书管理页面 -->
  <div class="page-card">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.title"
        placeholder="请输入书名"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-input
        v-model="queryParams.author"
        placeholder="请输入作者"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-select
        v-model="queryParams.categoryId"
        placeholder="请选择分类"
        clearable
        style="width: 160px"
      >
        <el-option
          v-for="item in categoryList"
          :key="item.id"
          :label="item.name"
          :value="item.id"
        />
      </el-select>
      <el-select
        v-model="queryParams.status"
        placeholder="请选择状态"
        clearable
        style="width: 140px"
      >
        <el-option label="可借阅" :value="1" />
        <el-option label="已下架" :value="0" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增图书</el-button>
    </div>

    <!-- 图书列表表格 -->
    <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="封面" width="90">
        <template #default="{ row }">
          <!-- 图书封面，无封面时显示默认图标 -->
          <el-image
            v-if="row.coverUrl"
            :src="row.coverUrl"
            style="width: 60px; height: 80px"
            fit="cover"
            :preview-src-list="[row.coverUrl]"
            preview-teleported
          />
          <el-icon v-else :size="40" style="color: #c0c4cc">
            <Picture />
          </el-icon>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="书名" min-width="150" show-overflow-tooltip />
      <el-table-column prop="author" label="作者" min-width="120" show-overflow-tooltip />
      <el-table-column prop="publisher" label="出版社" min-width="130" show-overflow-tooltip />
      <el-table-column prop="isbn" label="ISBN" min-width="140" show-overflow-tooltip />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column label="数量" width="120">
        <template #default="{ row }">
          <!-- 总数量 / 可借数量 -->
          {{ row.totalCount ?? 0 }} / {{ row.availableCount ?? 0 }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '可借阅' : '已下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="130" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

    <!-- 新增/编辑图书弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑图书' : '新增图书'"
      width="600px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="书名" prop="title">
          <el-input v-model="formData.title" placeholder="请输入书名" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="formData.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="出版社" prop="publisher">
          <el-input v-model="formData.publisher" placeholder="请输入出版社" />
        </el-form-item>
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="formData.isbn" placeholder="请输入ISBN" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="item in categoryList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="封面URL" prop="coverUrl">
          <el-input v-model="formData.coverUrl" placeholder="请输入封面图片URL" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入图书简介"
          />
        </el-form-item>
        <el-form-item label="总数量" prop="totalCount">
          <el-input-number v-model="formData.totalCount" :min="0" @change="handleTotalChange" />
        </el-form-item>
        <el-form-item label="可借数量" prop="availableCount">
          <el-input-number v-model="formData.availableCount" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">可借阅</el-radio>
            <el-radio :value="0">已下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 图书管理页面
 *
 * 功能：图书的增删改查、分页检索、分类筛选、状态管理
 */
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Plus, Picture } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminBookPage, addBook, updateBook, deleteBook, getCategoryList } from '@/api'

// ==================== 分类数据 ====================

// 分类列表（用于搜索栏和表单下拉框）
const categoryList = ref([])

/**
 * 加载分类列表
 */
const loadCategoryList = async () => {
  try {
    const res = await getCategoryList()
    categoryList.value = res.data || []
  } catch (err) {
    ElMessage.error('获取分类列表失败')
  }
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
  title: '',
  author: '',
  categoryId: '',
  status: ''
})

/**
 * 加载图书列表数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdminBookPage(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error('获取图书列表失败')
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
  queryParams.title = ''
  queryParams.author = ''
  queryParams.categoryId = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadData()
}

// ==================== 新增/编辑弹窗 ====================

// 弹窗可见性
const dialogVisible = ref(false)
// 是否为编辑模式
const isEdit = ref(false)
// 提交加载状态
const submitLoading = ref(false)
// 表单引用
const formRef = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  title: '',
  author: '',
  publisher: '',
  isbn: '',
  categoryId: '',
  coverUrl: '',
  description: '',
  totalCount: 0,
  availableCount: 0,
  status: 1
})

// 表单验证规则
const formRules = reactive({
  title: [
    { required: true, message: '请输入书名', trigger: 'blur' }
  ],
  author: [
    { required: true, message: '请输入作者', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ]
})

/**
 * 总数量变化时，新增模式下自动同步可借数量
 */
const handleTotalChange = (val) => {
  if (!isEdit.value) {
    formData.availableCount = val
  }
}

/**
 * 打开新增弹窗
 */
const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
}

/**
 * 打开编辑弹窗，回显数据
 * @param {Object} row - 当前行数据
 */
const handleEdit = (row) => {
  isEdit.value = true
  // 回显表单数据
  formData.id = row.id
  formData.title = row.title
  formData.author = row.author
  formData.publisher = row.publisher
  formData.isbn = row.isbn
  formData.categoryId = row.categoryId
  formData.coverUrl = row.coverUrl
  formData.description = row.description
  formData.totalCount = row.totalCount
  formData.availableCount = row.availableCount
  formData.status = row.status
  dialogVisible.value = true
}

/**
 * 重置表单数据
 */
const resetForm = () => {
  formData.id = null
  formData.title = ''
  formData.author = ''
  formData.publisher = ''
  formData.isbn = ''
  formData.categoryId = ''
  formData.coverUrl = ''
  formData.description = ''
  formData.totalCount = 0
  formData.availableCount = 0
  formData.status = 1
  // 清除校验状态
  formRef.value?.resetFields()
}

/**
 * 提交表单（新增或编辑）
 */
const handleSubmit = async () => {
  // 校验表单
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      // 编辑图书
      await updateBook({ ...formData })
      ElMessage.success('编辑成功')
    } else {
      // 新增图书
      await addBook({ ...formData })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (err) {
    ElMessage.error(isEdit.value ? '编辑失败' : '新增失败')
  } finally {
    submitLoading.value = false
  }
}

// ==================== 删除 ====================

/**
 * 删除图书（带确认弹窗）
 * @param {Object} row - 当前行数据
 */
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除图书「${row.title}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteBook(row.id)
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
  loadCategoryList()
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
