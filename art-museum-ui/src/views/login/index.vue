<template>
  <div class="min-h-screen bg-museum-50 flex items-center justify-center p-4">
    <div class="w-full max-w-md">
      <!-- Logo和标题 -->
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-16 h-16 bg-museum-900 text-white text-3xl font-serif font-bold rounded-sm mb-4">
          M
        </div>
        <h1 class="text-3xl font-serif font-bold text-museum-900 mb-2">艺联</h1>
        <p class="text-gray-600">探索艺术之美，感受文化魅力</p>
      </div>

      <!-- 登录表单 -->
      <div class="bg-white rounded-sm shadow-lg p-8">
        <h2 class="text-2xl font-serif font-bold text-museum-900 mb-6 text-center">欢迎登录</h2>
        
        <form @submit.prevent="handleLogin" class="space-y-6">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">用户名</label>
            <input
              v-model="form.username"
              type="text"
              required
              placeholder="请输入用户名"
              class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">密码</label>
            <input
              v-model="form.password"
              type="password"
              required
              placeholder="请输入密码"
              class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
            />
          </div>

          <button
            type="submit"
            :disabled="loading"
            class="w-full px-6 py-3 bg-museum-900 text-white rounded-sm hover:bg-museum-gold transition-colors font-bold uppercase tracking-widest text-sm disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {{ loading ? '登录中...' : '登录' }}
          </button>
        </form>

        <div class="mt-6 flex items-center justify-between text-sm">
          <button
            @click="$router.push('/register')"
            class="text-museum-gold hover:text-museum-900 transition-colors"
          >
            没有账号？立即注册
          </button>
          <button
            @click="$router.push('/')"
            class="text-gray-600 hover:text-museum-900 transition-colors"
          >
            返回首页
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { toast } from '@/utils/dialog'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

async function handleLogin() {
  if (!form.username || !form.password) {
    toast.warning('请输入用户名和密码')
    return
  }
  
  loading.value = true
  try {
    await userStore.login(form)
    toast.success('登录成功')
    
    // 根据用户角色跳转到不同页面
    const userRole = userStore.userInfo?.role
    console.log('User role:', userRole)
    
    if (userRole === 'SUPER_ADMIN' || userRole === 'ADMIN') {
      // 超级管理员跳转到平台管理后台
      router.push('/admin/dashboard')
    } else if (userRole === 'MUSEUM_ADMIN' || userRole === 'MUSEUM_STAFF') {
      // 美术馆管理员/员工跳转到美术馆管理后台
      router.push('/admin/dashboard')
    } else {
      // 普通用户跳转到前台首页
      router.push('/')
    }
  } catch (error) {
    console.error('登录失败:', error)
    toast.error('登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>
