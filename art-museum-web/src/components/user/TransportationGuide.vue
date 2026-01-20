<template>
  <div class="bg-white rounded-sm p-6 shadow-sm">
    <h3 class="text-xl font-serif font-semibold text-museum-900 mb-4 flex items-center gap-2">
      <Navigation class="w-5 h-5 text-museum-gold" />
      交通指南
    </h3>
    
    <div class="space-y-4 text-sm">
      <!-- 地址 -->
      <div v-if="address" class="flex items-start gap-3">
        <MapPin class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
        <div>
          <p class="font-medium text-museum-900 mb-1">地址</p>
          <p class="text-gray-600">{{ address }}</p>
        </div>
      </div>
      
      <!-- 交通指南 -->
      <div v-if="guide" class="flex items-start gap-3">
        <Bus class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
        <div>
          <p class="font-medium text-museum-900 mb-1">公共交通</p>
          <p class="text-gray-600 whitespace-pre-line">{{ guide }}</p>
        </div>
      </div>
      
      <!-- 停车信息 -->
      <div v-if="parking" class="flex items-start gap-3">
        <Car class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
        <div>
          <p class="font-medium text-museum-900 mb-1">停车信息</p>
          <p class="text-gray-600">{{ parking }}</p>
        </div>
      </div>
      
      <!-- 默认提示 -->
      <div v-if="!address && !guide && !parking" class="text-gray-500 italic">
        暂无交通信息
      </div>
    </div>
  </div>
</template>

<script setup>
import { Navigation, MapPin, Bus, Car } from 'lucide-vue-next'

defineProps({
  address: {
    type: String,
    default: ''
  },
  guide: {
    type: String,
    default: ''
  },
  parking: {
    type: String,
    default: ''
  }
})
</script>
