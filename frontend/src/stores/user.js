import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/utils/api'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || null)

  const isLoggedIn = computed(() => !!user.value || !!token.value)

  async function login(username, password) {
    try {
      const response = await api.post('/user/login', { username, password })
      if (response.data.code === 200) {
        user.value = response.data.data
        token.value = response.data.data.id
        localStorage.setItem('token', token.value)
        localStorage.setItem('user', JSON.stringify(response.data.data))
        return { success: true }
      }
      return { success: false, message: response.data.message }
    } catch (error) {
      return { success: false, message: '登录失败，请稍后重试' }
    }
  }

  async function register(username, password, nickname) {
    try {
      const response = await api.post('/user/register', { username, password, nickname })
      if (response.data.code === 200) {
        return { success: true }
      }
      return { success: false, message: response.data.message }
    } catch (error) {
      return { success: false, message: '注册失败，请稍后重试' }
    }
  }

  function logout() {
    user.value = null
    token.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  function loadUserFromStorage() {
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
      user.value = JSON.parse(storedUser)
    }
  }

  return {
    user,
    token,
    isLoggedIn,
    login,
    register,
    logout,
    loadUserFromStorage
  }
})
