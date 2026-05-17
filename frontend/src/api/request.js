/**
 * Axios 请求封装
 *
 * 统一配置请求拦截器和响应拦截器：
 * - 请求拦截器：自动在请求头中添加 JWT Token
 * - 响应拦截器：统一处理错误信息和登录过期跳转
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建 axios 实例，配置基础URL和超时时间
const request = axios.create({
  baseURL: '',      // 使用 vite 代理，无需配置 baseURL
  timeout: 10000    // 请求超时时间：10秒
})

/**
 * 请求拦截器
 * 在每个请求发送前，自动从 localStorage 获取 token 并添加到请求头
 */
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 统一处理响应数据和错误：
 * - 状态码200：正常返回数据
 * - 状态码401：Token过期或未登录，清除登录信息并跳转到登录页
 * - 其他错误：弹出错误提示
 */
request.interceptors.response.use(
  response => {
    const res = response.data
    // 后端返回的业务状态码不是200，说明业务处理出错
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      // 401 表示未登录或 token 过期
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        // 根据当前路径判断跳转到管理端还是用户端登录页
        const currentPath = router.currentRoute.value.path
        if (currentPath.startsWith('/admin')) {
          router.push('/admin/login')
        } else {
          router.push('/login')
        }
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    // 网络错误或服务器错误
    ElMessage.error(error.message || '网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
