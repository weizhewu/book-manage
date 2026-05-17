/**
 * Pinia 用户状态管理
 *
 * 管理当前登录用户的信息和Token，
 * 数据持久化存储在 localStorage 中，页面刷新后自动恢复。
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 用户Token
  const token = ref(localStorage.getItem('token') || '')
  // 用户信息（从localStorage恢复时需要解析JSON）
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  /** 是否已登录 */
  const isLoggedIn = computed(() => !!token.value)

  /** 当前用户角色 */
  const role = computed(() => userInfo.value.role || '')

  /**
   * 设置登录信息
   * @param {string} newToken - JWT Token
   * @param {object} info - 用户信息对象
   */
  function setLogin(newToken, info) {
    token.value = newToken
    userInfo.value = info
    localStorage.setItem('token', newToken)
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  /**
   * 更新用户信息（不更新token）
   * @param {object} info - 新的用户信息
   */
  function setUserInfo(info) {
    userInfo.value = { ...userInfo.value, ...info }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  /**
   * 退出登录，清除所有登录状态
   */
  function logout() {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { token, userInfo, isLoggedIn, role, setLogin, setUserInfo, logout }
})
