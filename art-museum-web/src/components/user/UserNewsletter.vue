<template>
  <section class="bg-museum-900 text-white py-20 px-4">
    <div class="max-w-4xl mx-auto text-center">
      <h2 class="font-serif text-3xl font-bold mb-4">加入艺联会员</h2>
      <p class="text-gray-400 mb-8 font-light">获取优先购票权及独家策展人讲座邀请</p>
      
      <!-- 订阅表单 -->
      <div class="flex flex-col sm:flex-row gap-4 justify-center max-w-md mx-auto">
        <input 
          v-model="email"
          type="email" 
          placeholder="输入您的电子邮箱" 
          class="px-6 py-3 bg-white/10 border border-white/20 text-white placeholder-gray-500 outline-none focus:border-museum-gold transition-colors w-full"
          :disabled="loading"
        />
        <button 
          @click="handleSubscribe"
          :disabled="loading || !isValidEmail"
          class="px-8 py-3 bg-museum-gold text-museum-900 font-bold uppercase tracking-widest hover:bg-white transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
        >
          {{ loading ? '提交中...' : '订阅' }}
        </button>
      </div>

      <!-- 成功消息 -->
      <div v-if="successMessage" class="mt-4 text-green-400">
        {{ successMessage }}
      </div>

      <!-- 错误消息 -->
      <div v-if="errorMessage" class="mt-4 text-red-400">
        {{ errorMessage }}
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref, computed } from 'vue'
import { subscribe } from '@/api/newsletter'

const email = ref('')
const loading = ref(false)
const successMessage = ref('')
const errorMessage = ref('')

const isValidEmail = computed(() => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return emailRegex.test(email.value)
})

const handleSubscribe = async () => {
  if (!isValidEmail.value) {
    errorMessage.value = '请输入有效的电子邮箱地址'
    return
  }

  loading.value = true
  successMessage.value = ''
  errorMessage.value = ''

  try {
    await subscribe({ email: email.value })
    successMessage.value = '订阅成功！感谢您的关注'
    email.value = ''
  } catch (error) {
    errorMessage.value = error.message || '订阅失败，请稍后重试'
    console.error('订阅失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* 组件特定样式 */
</style>
