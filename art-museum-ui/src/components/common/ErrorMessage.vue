<template>
  <div class="flex items-center justify-center min-h-[40vh]">
    <div class="text-center max-w-md mx-auto px-4">
      <div class="mb-4">
        <svg class="w-16 h-16 text-red-500 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
        </svg>
      </div>
      <p class="text-red-600 mb-4 text-lg">{{ message }}</p>
      <button 
        v-if="showRetry"
        @click="$emit('retry')"
        class="px-6 py-2 bg-museum-900 text-white hover:bg-museum-gold transition-colors rounded-sm"
      >
        重试
      </button>
    </div>
  </div>
</template>

<script setup>
defineProps({
  message: {
    type: String,
    default: '加载失败，请稍后重试'
  },
  showRetry: {
    type: Boolean,
    default: true
  }
})

defineEmits(['retry'])
</script>

<style scoped>
/* 组件特定样式 */
</style>
