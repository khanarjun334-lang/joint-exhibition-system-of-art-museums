<template>
  <div class="space-y-4">
    <!-- 加载状态 -->
    <div v-if="loading" class="text-center py-8">
      <div class="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-museum-900"></div>
      <p class="text-sm text-gray-500 mt-2">加载时段信息...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="text-center py-8">
      <p class="text-sm text-red-600">{{ error }}</p>
      <button
        @click="fetchSlots"
        class="mt-2 text-sm text-museum-900 hover:text-museum-gold transition-colors"
      >
        重新加载
      </button>
    </div>

    <!-- 时段列表 -->
    <div v-else-if="slots.length > 0" class="grid grid-cols-1 sm:grid-cols-2 gap-3">
      <button
        v-for="slot in slots"
        :key="slot.time"
        type="button"
        @click="handleSelectSlot(slot)"
        :disabled="!slot.available"
        class="relative p-4 border-2 rounded-sm transition-all duration-200"
        :class="getSlotClasses(slot)"
      >
        <!-- 时段时间 -->
        <div class="flex items-center justify-between mb-2">
          <span class="font-medium text-base">{{ slot.time }}</span>
          <span
            v-if="isSelected(slot)"
            class="flex items-center justify-center w-6 h-6 bg-museum-900 text-white rounded-full"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
            </svg>
          </span>
        </div>

        <!-- 剩余名额 -->
        <div class="flex items-center justify-between text-sm">
          <span class="text-gray-600">剩余名额</span>
          <span
            class="font-semibold"
            :class="getQuotaColorClass(slot)"
          >
            {{ slot.available ? `${getAvailableCount(slot)}/${slot.maxCapacity || 0}` : '已满' }}
          </span>
        </div>

        <!-- 已满标签 -->
        <div
          v-if="!slot.available"
          class="absolute top-2 right-2 bg-gray-500 text-white text-xs px-2 py-1 rounded"
        >
          已满
        </div>
      </button>
    </div>

    <!-- 无可用时段 -->
    <div v-else class="text-center py-8">
      <p class="text-sm text-gray-500">该日期暂无可用时段</p>
    </div>

    <!-- 提示信息 -->
    <div v-if="slots.length > 0" class="text-xs text-gray-500 mt-4">
      <p>* 请选择合适的参观时段，每个时段名额有限，先到先得</p>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { getAvailableSlots } from '@/api/reservation'

const props = defineProps({
  exhibitionId: {
    type: Number,
    required: true
  },
  visitDate: {
    type: String,
    required: true
  },
  selectedSlot: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['select', 'error'])

const loading = ref(false)
const error = ref('')
const slots = ref([])

// 获取可用时段
const fetchSlots = async () => {
  if (!props.exhibitionId || !props.visitDate) {
    slots.value = []
    return
  }

  loading.value = true
  error.value = ''

  try {
    const response = await getAvailableSlots({
      exhibitionId: props.exhibitionId,
      visitDate: props.visitDate
    })
    
    slots.value = response.data || []
    
    // 如果没有可用时段，显示提示
    if (slots.value.length === 0) {
      error.value = '该日期暂无可用时段'
    }
  } catch (err) {
    console.error('获取时段失败:', err)
    
    // 根据错误类型显示不同的提示信息
    if (err.message) {
      error.value = err.message
    } else if (err.response && err.response.data && err.response.data.message) {
      error.value = err.response.data.message
    } else {
      error.value = '获取时段信息失败，请稍后重试'
    }
    
    emit('error', err)
  } finally {
    loading.value = false
  }
}

// 计算可用名额
const getAvailableCount = (slot) => {
  const maxCapacity = slot.maxCapacity || 0
  const currentCount = slot.currentCount || 0
  return Math.max(0, maxCapacity - currentCount)
}

// 选择时段
const handleSelectSlot = (slot) => {
  if (!slot.available) return
  emit('select', slot.time)
}

// 判断是否选中
const isSelected = (slot) => {
  return props.selectedSlot === slot.time
}

// 获取时段样式类
const getSlotClasses = (slot) => {
  if (!slot.available) {
    return 'border-gray-300 bg-gray-50 text-gray-400 cursor-not-allowed opacity-60'
  }
  
  if (isSelected(slot)) {
    return 'border-museum-900 bg-museum-50 text-museum-900 shadow-md'
  }
  
  return 'border-gray-300 hover:border-museum-gold hover:shadow-md cursor-pointer'
}

// 获取名额颜色类
const getQuotaColorClass = (slot) => {
  if (!slot.available) {
    return 'text-gray-400'
  }
  
  const availableCount = getAvailableCount(slot)
  const maxCapacity = slot.maxCapacity || 1
  const percentage = (availableCount / maxCapacity) * 100
  
  if (percentage <= 20) {
    return 'text-red-600'
  } else if (percentage <= 50) {
    return 'text-orange-600'
  } else {
    return 'text-green-600'
  }
}

// 监听日期变化，重新获取时段
watch(
  () => [props.exhibitionId, props.visitDate],
  () => {
    fetchSlots()
  },
  { immediate: true }
)
</script>
