<template>
  <!-- 用户端 - 图书详情页面 -->
  <div class="book-detail-page" v-loading="loading">
    <div class="page-card" v-if="book">
      <el-row :gutter="30">
        <!-- 左侧封面 -->
        <el-col :span="8">
          <div class="cover-area">
            <el-image v-if="book.cover" :src="book.cover" fit="cover" class="cover-img" />
            <div v-else class="cover-placeholder">
              <el-icon :size="80"><Reading /></el-icon>
              <p>暂无封面</p>
            </div>
          </div>
        </el-col>

        <!-- 右侧详情 -->
        <el-col :span="16">
          <h1 class="book-name">{{ book.name }}</h1>
          <div class="book-detail-info">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="作者">{{ book.author || '未知' }}</el-descriptions-item>
              <el-descriptions-item label="出版社">{{ book.publisher || '未知' }}</el-descriptions-item>
              <el-descriptions-item label="ISBN">{{ book.isbn || '无' }}</el-descriptions-item>
              <el-descriptions-item label="分类">
                <el-tag>{{ book.categoryName || '未分类' }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="总库存">{{ book.totalCount }} 本</el-descriptions-item>
              <el-descriptions-item label="可借数量">
                <span :class="book.availableCount > 0 ? 'text-success' : 'text-danger'">
                  {{ book.availableCount }} 本
                </span>
              </el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="book.status === 1 ? 'success' : 'info'">
                  {{ book.status === 1 ? '可借阅' : '已下架' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>

            <!-- 操作按钮 -->
            <div class="action-area">
              <el-button
                type="primary"
                size="large"
                :disabled="book.availableCount <= 0 || book.status !== 1"
                @click="handleBorrow"
                :loading="borrowing"
              >
                <el-icon><Reading /></el-icon>
                {{ book.availableCount > 0 ? '申请借阅' : '暂无库存' }}
              </el-button>
              <el-button size="large" @click="router.back()">
                <el-icon><ArrowLeft /></el-icon> 返回列表
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 图书简介 -->
      <div class="book-desc" v-if="book.description">
        <h3>图书简介</h3>
        <p>{{ book.description }}</p>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-else-if="!loading" description="图书不存在">
      <el-button type="primary" @click="router.push('/books')">返回图书列表</el-button>
    </el-empty>
  </div>
</template>

<script setup>
/**
 * BookDetail.vue - 用户端图书详情页面
 *
 * 展示图书的完整信息，包括封面、基本信息、库存状态，
 * 提供申请借阅功能。
 */
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getBookDetail, applyBorrow } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()

const book = ref(null)
const loading = ref(false)
const borrowing = ref(false)

/** 加载图书详情 */
const loadBook = async () => {
  loading.value = true
  try {
    const res = await getBookDetail(route.params.id)
    book.value = res.data
  } catch (e) { /* 错误已在拦截器处理 */ }
  loading.value = false
}

/** 申请借阅 */
const handleBorrow = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要借阅《${book.value.name}》吗？借阅后需等待管理员审核。`,
      '确认借阅',
      { type: 'info', confirmButtonText: '确定借阅', cancelButtonText: '取消' }
    )
    borrowing.value = true
    await applyBorrow(book.value.id)
    ElMessage.success('借阅申请已提交，请等待管理员审核')
    // 重新加载图书详情（库存可能变化）
    await loadBook()
  } catch (e) {
    // 用户取消或请求失败
  }
  borrowing.value = false
}

onMounted(() => {
  loadBook()
})
</script>

<style scoped>
.book-detail-page {
  min-height: 400px;
}
.cover-area {
  border-radius: 8px;
  overflow: hidden;
  background: #f5f7fa;
  aspect-ratio: 3/4;
  display: flex;
  align-items: center;
  justify-content: center;
}
.cover-img {
  width: 100%;
  height: 100%;
}
.cover-placeholder {
  text-align: center;
  color: #c0c4cc;
}
.cover-placeholder p {
  margin-top: 12px;
  font-size: 14px;
}
.book-name {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin: 0 0 20px;
}
.book-detail-info {
  margin-bottom: 20px;
}
.text-success {
  color: #67c23a;
  font-weight: bold;
}
.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
.action-area {
  margin-top: 24px;
  display: flex;
  gap: 12px;
}
.book-desc {
  margin-top: 30px;
  border-top: 1px solid #ebeef5;
  padding-top: 20px;
}
.book-desc h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 12px;
}
.book-desc p {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  text-indent: 2em;
}
</style>
