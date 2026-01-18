import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getToken, setToken, removeToken, getUser, setUser } from '@/utils/auth'
import { login as loginApi, getUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const userInfo = ref(getUser())

  // 计算属性：判断用户角色
  const isSuperAdmin = computed(() => {
    const role = userInfo.value?.role
    return role === 'SUPER_ADMIN' || role === 'ADMIN'
  })

  const isMuseumAdmin = computed(() => {
    return userInfo.value?.role === 'MUSEUM_ADMIN'
  })

  const isMuseumStaff = computed(() => {
    return userInfo.value?.role === 'MUSEUM_STAFF'
  })

  const isUser = computed(() => {
    return userInfo.value?.role === 'USER'
  })

  // 是否有管理后台权限（超级管理员、美术馆管理员、美术馆员工）
  const hasAdminAccess = computed(() => {
    return isSuperAdmin.value || isMuseumAdmin.value || isMuseumStaff.value
  })

  // 是否有平台管理权限（仅超级管理员）
  const hasPlatformAccess = computed(() => {
    return isSuperAdmin.value
  })

  async function login(loginForm) {
    const res = await loginApi(loginForm)
    token.value = res.data.token
    userInfo.value = res.data.user
    setToken(res.data.token)
    setUser(res.data.user)
    return res
  }

  async function fetchUserInfo() {
    const res = await getUserInfo()
    userInfo.value = res.data
    setUser(res.data)
    return res.data
  }

  function logout() {
    token.value = null
    userInfo.value = null
    removeToken()
  }

  return {
    token,
    userInfo,
    isSuperAdmin,
    isMuseumAdmin,
    isMuseumStaff,
    isUser,
    hasAdminAccess,
    hasPlatformAccess,
    login,
    fetchUserInfo,
    logout
  }
})
