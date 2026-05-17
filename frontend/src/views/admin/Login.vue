<template>
  <!-- 管理员登录页面 -->
  <div class="login-container">
    <!-- 登录卡片 -->
    <el-card class="login-card" shadow="always">
      <!-- 标题 -->
      <h2 class="login-title">图书管理系统</h2>
      <p class="login-subtitle">管理员登录</p>

      <!-- 登录表单 -->
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="0"
        size="large"
      >
        <!-- 用户名 -->
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>

        <!-- 密码 -->
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <!-- 登录按钮 -->
        <el-form-item>
          <el-button
            type="primary"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 管理员登录页面
 *
 * 功能：管理员输入用户名和密码进行登录，
 * 登录成功后将token和用户信息保存到store，跳转到管理后台首页。
 */
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { adminLogin } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 表单引用
const formRef = ref(null)
// 加载状态
const loading = ref(false)

// 表单数据
const form = reactive({
  username: '',
  password: ''
})

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

/**
 * 处理登录
 * 验证表单后调用登录接口，成功则保存登录状态并跳转
 */
const handleLogin = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const res = await adminLogin(form)
      // 保存登录信息到store（包含角色标识）
      userStore.setLogin(res.data.token, {
        ...res.data,
        role: 'admin'
      })
      ElMessage.success('登录成功')
      router.push('/admin/dashboard')
    } catch {
      // 错误提示已由 axios 响应拦截器统一处理，避免重复弹窗
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
/* 登录页面容器：全屏居中，渐变背景 */
.login-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #e0f0ff 0%, #ffffff 100%);
}

/* 登录卡片样式 */
.login-card {
  width: 400px;
  border-radius: 12px;
  padding: 20px 10px;
}

/* 标题样式 */
.login-title {
  text-align: center;
  font-size: 24px;
  color: #303133;
  margin: 0 0 4px 0;
  font-weight: 700;
}

/* 副标题 */
.login-subtitle {
  text-align: center;
  font-size: 14px;
  color: #909399;
  margin: 0 0 30px 0;
}

/* 登录按钮全宽 */
.login-btn {
  width: 100%;
}
</style>
