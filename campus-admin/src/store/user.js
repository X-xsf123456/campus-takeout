import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('campus_admin_user') || 'null')
  } catch (e) {
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('campus_admin_token') || '')
  const user = ref(readUser())

  const isLogin = computed(() => !!token.value)
  const role = computed(() => user.value?.role || 0)
  const merchantId = computed(() => user.value?.merchantId || null)

  function setLogin(data) {
    token.value = data.token
    user.value = {
      id: data.id,
      userName: data.userName,
      name: data.name,
      avatar: data.avatar,
      role: data.role,
      merchantId: data.merchantId,
      merchantName: data.merchantName
    }
    localStorage.setItem('campus_admin_token', data.token)
    localStorage.setItem('campus_admin_user', JSON.stringify(user.value))
  }

  function setAvatar(avatar) {
    if (!user.value) return
    user.value = { ...user.value, avatar }
    localStorage.setItem('campus_admin_user', JSON.stringify(user.value))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('campus_admin_token')
    localStorage.removeItem('campus_admin_user')
  }

  return { token, user, isLogin, role, merchantId, setLogin, setAvatar, logout }
})
