<template>
  <!-- 系统设置页面 -->
  <div class="page-card">
    <!-- 区域一：个人信息 -->
    <el-card shadow="never" class="setting-card">
      <template #header>
        <span class="card-title">个人信息</span>
      </template>
      <el-form
        ref="formRef"
        :model="formData"
        label-width="80px"
        style="max-width: 500px"
      >
        <el-form-item label="昵称">
          <el-input v-model="formData.realName" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 区域二：系统简介 -->
    <el-card shadow="never" class="setting-card">
      <template #header>
        <span class="card-title">系统简介</span>
      </template>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="系统名称">图书管理系统</el-descriptions-item>
        <el-descriptions-item label="版本">v1.0.0</el-descriptions-item>
        <el-descriptions-item label="技术栈">Spring Boot + Vue 3 + MySQL</el-descriptions-item>
        <el-descriptions-item label="开发者">毕业设计</el-descriptions-item>
        <el-descriptions-item label="描述">
          本系统是一个基于 Spring Boot 和 Vue 3 构建的图书管理系统，支持图书的借阅管理、用户管理、分类管理、公告发布等功能，旨在为图书馆提供高效便捷的数字化管理方案。
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 系统设置页面
 *
 * 功能：
 * 1. 查看和编辑管理员个人信息（昵称、手机、邮箱）
 * 2. 展示系统基本信息
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAuthInfo } from '@/api'

// ==================== 个人信息 ====================

// 表单引用
const formRef = ref(null)

// 表单数据
const formData = reactive({
  realName: '',
  phone: '',
  email: ''
})

/**
 * 加载当前管理员信息
 */
const loadAdminInfo = async () => {
  try {
    const res = await getAuthInfo()
    const info = res.data || {}
    formData.realName = info.realName || ''
    formData.phone = info.phone || ''
    formData.email = info.email || ''
  } catch (err) {
    ElMessage.error('获取管理员信息失败')
  }
}

/**
 * 保存个人信息（模拟）
 */
const handleSave = () => {
  ElMessage.success('信息更新成功')
}

// 页面加载时获取管理员信息
onMounted(() => {
  loadAdminInfo()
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

/* 设置卡片间距 */
.setting-card {
  margin-bottom: 20px;
}

/* 卡片标题样式 */
.card-title {
  font-size: 16px;
  font-weight: 600;
}
</style>
