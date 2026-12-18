import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import {
  loginByPassword as apiPasswordLogin,
  loginByEmailCode as apiEmailCodeLogin,
  register as apiRegister,
  getUserInfo
} from '@/api'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('campus_user_info') || 'null')
  } catch (e) {
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('campus_user_token') || '')
  const user = ref(readUser())

  const isLogin = computed(() => !!token.value)

  function setLogin(data) {
    token.value = data.token
    user.value = {
      id: data.id,
      name: data.name,
      phone: data.phone,
      email: data.email,
      avatar: data.avatar
    }
    localStorage.setItem('campus_user_token', data.token)
    localStorage.setItem('campus_user_info', JSON.stringify(user.value))
  }

  async function loginByPassword(account, password) {
    const data = await apiPasswordLogin({ account, password })
    setLogin(data)
    return data
  }

  async function loginByEmailCode(email, code) {
    const data = await apiEmailCodeLogin({ email, code })
    setLogin(data)
    return data
  }

  async function register(payload) {
    const data = await apiRegister(payload)
    setLogin(data)
    return data
  }

  async function refresh() {
    if (!token.value) return
    const info = await getUserInfo()
    user.value = { ...user.value, ...info }
    localStorage.setItem('campus_user_info', JSON.stringify(user.value))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('campus_user_token')
    localStorage.removeItem('campus_user_info')
  }

  return {
    token,
    user,
    isLogin,
    setLogin,
    loginByPassword,
    loginByEmailCode,
    register,
    refresh,
    logout
  }
})
