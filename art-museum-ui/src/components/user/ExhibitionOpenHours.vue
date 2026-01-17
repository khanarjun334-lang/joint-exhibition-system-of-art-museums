<template>
  <div class="bg-white border border-gray-100 p-6 shadow-sm">
    <h4 class="font-serif font-bold text-lg mb-4 text-museum-900 flex items-center gap-2">
      <Clock class="w-5 h-5 text-museum-gold" />
      开放时间
    </h4>
    
    <div class="space-y-3 text-sm">
      <!-- 每日开放时间 -->
      <div v-if="openTime" class="flex items-start">
        <span class="w-20 text-gray-500 font-medium">开放时间</span>
        <span class="flex-1 text-gray-700">{{ openTime }}</span>
      </div>
      
      <!-- 休息日 -->
      <div v-if="closedDays" class="flex items-start">
        <span class="w-20 text-gray-500 font-medium">休息日</span>
        <span class="flex-1 text-gray-700">{{ closedDays }}</span>
      </div>
      
      <!-- 默认提示 -->
      <div v-if="!openTime && !closedDays" class="text-gray-500 italic">
        暂无开放时间信息
      </div>
    </div>
  </div>
</template>

<script setup>
import { Clock } from 'lucide-vue-next'

defineProps({
  openTime: {
    type: String,
    default: ''
  },
  closedDays: {
    type: String,
    default: ''
  }
})
</script>
