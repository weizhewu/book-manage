<template>
  <!-- 用户端 - 个人中心页面 -->
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- 左侧：个人信息 -->
      <el-col :span="14">
        <div class="page-card">
          <h3 class="section-title">个人信息</h3>
          <el-form
            :model="userForm"
            :rules="formRules"
            ref="formRef"
            label-width="80px"
            style="max-width: 500px"
          >
            <el-form-item label="用户名">
              <el-input :model-value="userForm.username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="userForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="userForm.gender">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="userForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="userForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSave" :loading="saving">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <!-- 右侧：修改密码 -->
      <el-col :span="10">
        <div class="page-card">
          <h3 class="section-title">修改密码</h3>
          <el-form
            :model="pwdForm"
            :rules="pwdRules"
            ref="pwdFormRef"
            label-width="80px"
          >
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入旧密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdatePwd" :loading="updatingPwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * Profile.vue - 用户端个人中心页面
 *
 * 包含两个功能区域：
 * 1. 个人信息修改（真实姓名、性别、手机、邮箱）
 * 2. 修改密码
 */
import { ref, onMounted } from 'vue'
import { getUserInfo, updateUserInfo, updateUserPassword } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

// ==================== 个人信息表单 ====================
const formRef = ref(null)
const saving = ref(false)
const userForm = ref({
  username: '',
  realName: '',
  gender: '男',
  phone: '',
  email: ''
})

const formRules = {
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

/** 加载用户信息 */
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    const data = res.data
    userForm.value = {
      username: data.username || '',
      realName: data.realName || '',
      gender: data.gender || '男',
      phone: data.phone || '',
      email: data.email || ''
    }
  } catch (e) { /* 错误已在拦截器处理 */ }
}

/** 保存个人信息 */
const handleSave = async () => {
  try {
    await formRef.value.validate()
    saving.value = true
    await updateUserInfo({
      realName: userForm.value.realName,
      gender: userForm.value.gender,
      phone: userForm.value.phone,
      email: userForm.value.email
    })
    ElMessage.success('个人信息更新成功')
    // 同步更新Pinia中的用户信息
    userStore.setUserInfo({
      realName: userForm.value.realName
    })
  } catch (e) { /* 错误已在拦截器处理 */ }
  saving.value = false
}

// ==================== 修改密码表单 ====================
const pwdFormRef = ref(null)
const updatingPwd = ref(false)
const pwdForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/** 确认密码一致性校验 */
const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

/** 提交修改密码 */
const handleUpdatePwd = async () => {
  try {
    await pwdFormRef.value.validate()
    updatingPwd.value = true
    await updateUserPassword({
      oldPassword: pwdForm.value.oldPassword,
      newPassword: pwdForm.value.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    // 清除登录状态，跳转到登录页
    userStore.logout()
    window.location.href = '/login'
  } catch (e) { /* 错误已在拦截器处理 */ }
  updatingPwd.value = false
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 24px;
  padding-bottom: 12px;
  border-bottom: 2px solid #409eff;
}
</style>
