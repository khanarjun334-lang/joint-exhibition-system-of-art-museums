<template>
  <div class="flex items-center justify-center" :class="containerClass">
    <div class="text-center">
      <div class="animate-spin rounded-full border-b-2 border-museum-900 mx-auto mb-4" :class="spinnerSize"></div>
      <p v-if="message" class="text-gray-600">{{ message }}</p>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  message: {
    type: String,
    default: '加载中...'
  },
  size: {
    type: String,
    default: 'medium',
    validator: (value) => ['small', 'medium', 'large'].includes(value)
  },
  fullHeight: {
    type: Boolean,
    default: true
  }
})

const spinnerSize = computed(() => {
  const sizes = {
    small: 'h-8 w-8',
    medium: 'h-12 w-12',
    large: 'h-16 w-16'
  }
  return sizes[props.size]
})

const containerClass = computed(() => {
  return props.fullHeight ? 'min-h-screen' : 'min-h-[40vh]'
})
</script>

<script>
import { computed } from 'vue'
</script>

<style scoped>
/* 组件特定样式 */
</style>
