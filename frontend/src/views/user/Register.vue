<template>
  <!-- 用户注册页面 -->
  <div class="register-container">
    <!-- 注册卡片 -->
    <el-card class="register-card" shadow="always">
      <!-- 标题 -->
      <h2 class="register-title">图书管理系统</h2>
      <p class="register-subtitle">用户注册</p>

      <!-- 注册表单 -->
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
            placeholder="请输入密码（至少6位）"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <!-- 确认密码 -->
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <!-- 真实姓名 -->
        <el-form-item prop="realName">
          <el-input
            v-model="form.realName"
            placeholder="请输入真实姓名（选填）"
            clearable
          />
        </el-form-item>

        <!-- 手机号 -->
        <el-form-item prop="phone">
          <el-input
            v-model="form.phone"
            placeholder="请输入手机号（选填）"
            clearable
          />
        </el-form-item>

        <!-- 邮箱 -->
        <el-form-item prop="email">
          <el-input
            v-model="form.email"
            placeholder="请输入邮箱（选填）"
            clearable
          />
        </el-form-item>

        <!-- 注册按钮 -->
        <el-form-item>
          <el-button
            type="primary"
            class="register-btn"
            :loading="loading"
            @click="handleRegister"
          >
            注 册
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 底部链接 -->
      <div class="register-footer">
        <span>已有账号？<router-link to="/login">去登录</router-link></span>
      </div>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 用户注册页面
 *
 * 功能：用户填写注册信息，提交后调用注册接口，
 * 注册成功后提示并跳转到登录页面。
 */
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { userRegister } from '@/api'

const router = useRouter()

// 表单引用
const formRef = ref(null)
// 加载状态
const loading = ref(false)

// 表单数据
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: '',
  email: ''
})

/**
 * 确认密码校验器
 * 验证两次输入的密码是否一致
 */
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

/**
 * 处理注册
 * 验证表单后调用注册接口，成功则提示并跳转到登录页
 */
const handleRegister = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      // 提交时排除确认密码字段
      const { confirmPassword, ...submitData } = form
      await userRegister(submitData)
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (err) {
      ElMessage.error(err.response?.data?.message || '注册失败，请稍后重试')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
/* 注册页面容器：全屏居中，渐变背景 */
.register-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #e8f4f8 0%, #ffffff 100%);
}

/* 注册卡片样式 */
.register-card {
  width: 400px;
  border-radius: 12px;
  padding: 20px 10px;
}

/* 标题样式 */
.register-title {
  text-align: center;
  font-size: 24px;
  color: #303133;
  margin: 0 0 4px 0;
  font-weight: 700;
}

/* 副标题 */
.register-subtitle {
  text-align: center;
  font-size: 14px;
  color: #909399;
  margin: 0 0 30px 0;
}

/* 注册按钮全宽 */
.register-btn {
  width: 100%;
}

/* 底部链接区域 */
.register-footer {
  text-align: center;
  font-size: 13px;
  color: #909399;
}

.register-footer a {
  color: #409eff;
  text-decoration: none;
}

.register-footer a:hover {
  text-decoration: underline;
}
</style>
