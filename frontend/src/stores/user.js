import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const defaultUser = {
    id: 1,
    username: 'conductor',
    realName: '张指挥',
    role: 'CONDUCTOR',
    sectionId: null
  }

  const user = ref({ ...defaultUser })
  const token = ref(localStorage.getItem('token') || '')

  const isLoggedIn = computed(() => !!token.value)
  const isConductor = computed(() => user.value.role === 'CONDUCTOR')
  const isMember = computed(() => user.value.role === 'MEMBER')
  const isAdmin = computed(() => user.value.role === 'ADMIN')

  function setUser(userData) {
    user.value = { ...user.value, ...userData }
  }

  function setToken(newToken) {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }

  function logout() {
    user.value = { ...defaultUser }
    setToken('')
  }

  function hasPermission(requiredRole) {
    const roleHierarchy = {
      ADMIN: 3,
      CONDUCTOR: 2,
      MEMBER: 1
    }
    const userLevel = roleHierarchy[user.value.role] || 0
    const requiredLevel = roleHierarchy[requiredRole] || 0
    return userLevel >= requiredLevel
  }

  return {
    user,
    token,
    isLoggedIn,
    isConductor,
    isMember,
    isAdmin,
    setUser,
    setToken,
    logout,
    hasPermission
  }
})
