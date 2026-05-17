<template>
  <!-- 用户首页 -->
  <div class="home-container">
    <!-- 顶部搜索区域 -->
    <div class="search-section">
      <h1 class="search-title">欢迎来到图书管理系统</h1>
      <div class="search-box">
        <el-input
          v-model="keyword"
          placeholder="搜索图书名称、作者..."
          size="large"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>
    </div>

    <!-- 公告区域 -->
    <div v-if="notices.length" class="notice-section">
      <el-carousel height="60px" direction="vertical" :autoplay="true" indicator-position="none">
        <el-carousel-item v-for="notice in notices" :key="notice.id">
          <div class="notice-item">
            <el-tag type="danger" size="small">公告</el-tag>
            <span class="notice-title">{{ notice.title }}</span>
            <span class="notice-date">{{ notice.createTime }}</span>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 推荐图书区域 -->
    <div class="book-section">
      <h2 class="section-title">推荐图书</h2>
      <el-row :gutter="20">
        <el-col :span="4" v-for="book in recommendBooks" :key="book.id">
          <el-card
            class="book-card"
            shadow="hover"
            :body-style="{ padding: '0' }"
            @click="goBookDetail(book.id)"
          >
            <!-- 封面图片 -->
            <div class="book-cover">
              <img v-if="book.cover" :src="book.cover" :alt="book.title" />
              <div v-else class="book-cover-placeholder">
                <el-icon :size="40" color="#c0c4cc"><Reading /></el-icon>
              </div>
            </div>
            <!-- 图书信息 -->
            <div class="book-info">
              <p class="book-name" :title="book.title">{{ book.title }}</p>
              <p class="book-author">{{ book.author || '未知作者' }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 最新上架区域 -->
    <div class="book-section">
      <h2 class="section-title">最新上架</h2>
      <el-row :gutter="20">
        <el-col :span="4" v-for="book in newBooks" :key="book.id">
          <el-card
            class="book-card"
            shadow="hover"
            :body-style="{ padding: '0' }"
            @click="goBookDetail(book.id)"
          >
            <!-- 封面图片 -->
            <div class="book-cover">
              <img v-if="book.cover" :src="book.cover" :alt="book.title" />
              <div v-else class="book-cover-placeholder">
                <el-icon :size="40" color="#c0c4cc"><Reading /></el-icon>
              </div>
            </div>
            <!-- 图书信息 -->
            <div class="book-info">
              <p class="book-name" :title="book.title">{{ book.title }}</p>
              <p class="book-author">{{ book.author || '未知作者' }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
/**
 * 用户首页
 *
 * 功能：展示搜索框、公告轮播、推荐图书和最新上架图书，
 * 点击图书卡片可跳转到图书详情页。
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Reading } from '@element-plus/icons-vue'
import { getRecommendBooks, getNewBooks, getPublishedNotices } from '@/api'

const router = useRouter()

// 搜索关键词
const keyword = ref('')
// 公告列表
const notices = ref([])
// 推荐图书列表
const recommendBooks = ref([])
// 最新图书列表
const newBooks = ref([])

/**
 * 搜索跳转
 * 将关键词作为查询参数跳转到图书列表页
 */
const handleSearch = () => {
  router.push({ path: '/books', query: { keyword: keyword.value } })
}

/**
 * 跳转到图书详情页
 * @param {number} id - 图书ID
 */
const goBookDetail = (id) => {
  router.push(`/book/${id}`)
}

/**
 * 加载公告数据
 */
const loadNotices = async () => {
  try {
    const res = await getPublishedNotices()
    notices.value = res.data || []
  } catch (err) {
    console.error('加载公告失败', err)
  }
}

/**
 * 加载推荐图书数据
 */
const loadRecommendBooks = async () => {
  try {
    const res = await getRecommendBooks()
    recommendBooks.value = (res.data || []).slice(0, 6)
  } catch (err) {
    console.error('加载推荐图书失败', err)
  }
}

/**
 * 加载最新图书数据
 */
const loadNewBooks = async () => {
  try {
    const res = await getNewBooks()
    newBooks.value = (res.data || []).slice(0, 6)
  } catch (err) {
    console.error('加载最新图书失败', err)
  }
}

// 页面挂载时加载数据
onMounted(() => {
  loadNotices()
  loadRecommendBooks()
  loadNewBooks()
})
</script>

<style scoped>
/* 首页容器 */
.home-container {
  padding: 0 20px 40px;
}

/* 搜索区域 */
.search-section {
  text-align: center;
  padding: 50px 0 30px;
}

.search-title {
  font-size: 28px;
  color: #303133;
  margin: 0 0 24px 0;
  font-weight: 700;
}

.search-box {
  max-width: 500px;
  margin: 0 auto;
}

/* 公告区域 */
.notice-section {
  max-width: 800px;
  margin: 0 auto 30px;
  background: #fdf6ec;
  border-radius: 8px;
  padding: 0 16px;
}

.notice-item {
  display: flex;
  align-items: center;
  height: 60px;
  gap: 10px;
}

.notice-title {
  flex: 1;
  font-size: 14px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-date {
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
}

/* 图书区域 */
.book-section {
  max-width: 1200px;
  margin: 0 auto 40px;
}

.section-title {
  font-size: 20px;
  color: #303133;
  margin: 0 0 20px 0;
  font-weight: 600;
  padding-left: 10px;
  border-left: 4px solid #409eff;
}

/* 图书卡片 */
.book-card {
  cursor: pointer;
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}

.book-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

/* 封面区域 */
.book-cover {
  height: 200px;
  overflow: hidden;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.book-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.book-cover-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

/* 图书信息 */
.book-info {
  padding: 12px;
}

.book-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-author {
  font-size: 12px;
  color: #909399;
  margin: 0;
}
</style>
