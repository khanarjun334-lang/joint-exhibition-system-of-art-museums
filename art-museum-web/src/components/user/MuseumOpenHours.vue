<template>
  <div class="bg-white rounded-sm p-6 shadow-sm">
    <h3 class="text-xl font-serif font-semibold text-museum-900 mb-4 flex items-center gap-2">
      <Clock class="w-5 h-5 text-museum-gold" />
      开放时间
    </h3>
    
    <div class="space-y-3 text-sm">
      <!-- 工作日开放时间 -->
      <div v-if="weekday" class="flex items-start">
        <span class="w-24 text-gray-500 font-medium">工作日</span>
        <span class="flex-1 text-gray-700">{{ weekday }}</span>
      </div>
      
      <!-- 周末开放时间 -->
      <div v-if="weekend" class="flex items-start">
        <span class="w-24 text-gray-500 font-medium">周末</span>
        <span class="flex-1 text-gray-700">{{ weekend }}</span>
      </div>
      
      <!-- 休息日 -->
      <div v-if="closedDays" class="flex items-start">
        <span class="w-24 text-gray-500 font-medium">休息日</span>
        <span class="flex-1 text-red-600">{{ closedDays }}</span>
      </div>
      
      <!-- 默认提示 -->
      <div v-if="!weekday && !weekend && !closedDays" class="text-gray-500 italic">
        暂无开放时间信息
      </div>
    </div>
  </div>
</template>

<script setup>
import { Clock } from 'lucide-vue-next'

defineProps({
  weekday: {
    type: String,
    default: ''
  },
  weekend: {
    type: String,
    default: ''
  },
  closedDays: {
    type: String,
    default: ''
  }
})
</script>
