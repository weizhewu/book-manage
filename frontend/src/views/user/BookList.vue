<template>
  <!-- 用户端 - 图书列表页面 -->
  <div class="book-list-page">
    <!-- 搜索和筛选区域 -->
    <div class="page-card search-area">
      <el-row :gutter="16" align="middle">
        <el-col :span="6">
          <el-input v-model="searchForm.name" placeholder="搜索书名" clearable prefix-icon="Search" @keyup.enter="handleSearch" />
        </el-col>
        <el-col :span="6">
          <el-input v-model="searchForm.author" placeholder="搜索作者" clearable @keyup.enter="handleSearch" />
        </el-col>
        <el-col :span="6">
          <el-select v-model="searchForm.categoryId" placeholder="选择分类" clearable style="width: 100%">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-col>
      </el-row>
    </div>

    <!-- 图书列表 -->
    <div class="book-grid" v-loading="loading">
      <el-row :gutter="20" v-if="bookList.length > 0">
        <el-col :xs="12" :sm="8" :md="6" v-for="book in bookList" :key="book.id">
          <el-card shadow="hover" class="book-card" @click="goDetail(book.id)">
            <!-- 封面 -->
            <div class="book-cover">
              <el-image v-if="book.cover" :src="book.cover" fit="cover" class="cover-img" />
              <div v-else class="cover-placeholder">
                <el-icon :size="48"><Reading /></el-icon>
              </div>
            </div>
            <!-- 图书信息 -->
            <div class="book-info">
              <h4 class="book-title" :title="book.name">{{ book.name }}</h4>
              <p class="book-author">{{ book.author }}</p>
              <div class="book-meta">
                <el-tag size="small" v-if="book.categoryName">{{ book.categoryName }}</el-tag>
                <span class="stock" :class="{ 'out-of-stock': book.availableCount <= 0 }">
                  {{ book.availableCount > 0 ? `可借 ${book.availableCount} 本` : '暂无库存' }}
                </span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <!-- 空状态 -->
      <el-empty v-else-if="!loading" description="暂无图书数据" />
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[8, 12, 16, 24]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadBooks"
        @current-change="loadBooks"
      />
    </div>
  </div>
</template>

<script setup>
/**
 * BookList.vue - 用户端图书列表页面
 *
 * 展示可借阅的图书列表，支持按书名、作者、分类搜索筛选。
 * 图书以卡片形式展示，点击可查看详情。
 */
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getBookPage, getUserCategoryList } from '@/api'

const router = useRouter()
const route = useRoute()

// 搜索表单
const searchForm = ref({
  name: '',
  author: '',
  categoryId: ''
})

// 列表数据
const bookList = ref([])
const categoryList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

/** 加载图书列表 */
const loadBooks = async () => {
  loading.value = true
  try {
    const res = await getBookPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      name: searchForm.value.name || undefined,
      author: searchForm.value.author || undefined,
      categoryId: searchForm.value.categoryId || undefined
    })
    bookList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* 错误已在拦截器处理 */ }
  loading.value = false
}

/** 加载分类列表 */
const loadCategories = async () => {
  try {
    const res = await getUserCategoryList()
    categoryList.value = res.data || []
  } catch (e) { /* 忽略 */ }
}

/** 搜索 */
const handleSearch = () => {
  pageNum.value = 1
  loadBooks()
}

/** 重置搜索 */
const handleReset = () => {
  searchForm.value = { name: '', author: '', categoryId: '' }
  pageNum.value = 1
  loadBooks()
}

/** 跳转图书详情 */
const goDetail = (id) => {
  router.push(`/book/${id}`)
}

onMounted(() => {
  // 支持从首页搜索跳转过来时携带关键词
  if (route.query.keyword) {
    searchForm.value.name = route.query.keyword
  }
  loadCategories()
  loadBooks()
})
</script>

<style scoped>
.book-list-page {
  padding-bottom: 20px;
}
.search-area {
  margin-bottom: 20px;
}
.book-grid {
  min-height: 300px;
}
.book-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.2s;
  border-radius: 8px;
  overflow: hidden;
}
.book-card:hover {
  transform: translateY(-4px);
}
.book-card :deep(.el-card__body) {
  padding: 0;
}
.book-cover {
  height: 200px;
  overflow: hidden;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}
.cover-img {
  width: 100%;
  height: 100%;
}
.cover-placeholder {
  color: #c0c4cc;
  display: flex;
  align-items: center;
  justify-content: center;
}
.book-info {
  padding: 12px;
}
.book-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.book-author {
  font-size: 13px;
  color: #909399;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.book-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.stock {
  font-size: 12px;
  color: #67c23a;
}
.out-of-stock {
  color: #f56c6c;
}
</style>
