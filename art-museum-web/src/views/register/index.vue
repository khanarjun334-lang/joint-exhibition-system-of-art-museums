<template>
  <div class="min-h-screen bg-museum-50 flex items-center justify-center p-4">
    <div class="w-full max-w-md">
      <!-- Logo和标题 -->
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-16 h-16 bg-museum-900 text-white text-3xl font-serif font-bold rounded-sm mb-4">
          M
        </div>
        <h1 class="text-3xl font-serif font-bold text-museum-900 mb-2">艺联</h1>
        <p class="text-gray-600">加入我们，开启艺术之旅</p>
      </div>

      <!-- 注册表单 -->
      <div class="bg-white rounded-sm shadow-lg p-8">
        <h2 class="text-2xl font-serif font-bold text-museum-900 mb-6 text-center">用户注册</h2>
        
        <form @submit.prevent="handleRegister" class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">用户名 *</label>
            <input
              v-model="form.username"
              type="text"
              required
              placeholder="请输入用户名"
              class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">密码 *</label>
            <input
              v-model="form.password"
              type="password"
              required
              minlength="6"
              placeholder="请输入密码（至少6位）"
              class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">确认密码 *</label>
            <input
              v-model="form.confirmPassword"
              type="password"
              required
              placeholder="请再次输入密码"
              class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">昵称 *</label>
            <input
              v-model="form.nickname"
              type="text"
              required
              placeholder="请输入昵称"
              class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
            />
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">邮箱</label>
              <input
                v-model="form.email"
                type="email"
                placeholder="请输入邮箱"
                class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
              />
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">手机号</label>
              <input
                v-model="form.phone"
                type="tel"
                placeholder="请输入手机号"
                class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
              />
            </div>
          </div>

          <button
            type="submit"
            :disabled="loading"
            class="w-full px-6 py-3 bg-museum-900 text-white rounded-sm hover:bg-museum-gold transition-colors font-bold uppercase tracking-widest text-sm disabled:opacity-50 disabled:cursor-not-allowed mt-6"
          >
            {{ loading ? '注册中...' : '注册' }}
          </button>
        </form>

        <div class="mt-6 flex items-center justify-between text-sm">
          <button
            @click="$router.push('/login')"
            class="text-museum-gold hover:text-museum-900 transition-colors"
          >
            已有账号？立即登录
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
import { register } from '@/api/auth'
import { toast } from '@/utils/dialog'

const router = useRouter()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: '',
  phone: ''
})

async function handleRegister() {
  // 验证
  if (!form.username || !form.password || !form.confirmPassword || !form.nickname) {
    toast.warning('请填写所有必填项')
    return
  }

  if (form.password.length < 6) {
    toast.warning('密码长度不能少于6位')
    return
  }

  if (form.password !== form.confirmPassword) {
    toast.error('两次输入的密码不一致')
    return
  }
  
  loading.value = true
  try {
    await register(form)
    toast.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
    toast.error('注册失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>
