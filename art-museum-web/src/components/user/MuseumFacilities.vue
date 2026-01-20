<template>
  <div class="bg-white rounded-sm p-6 shadow-sm">
    <h3 class="text-xl font-serif font-semibold text-museum-900 mb-4 flex items-center gap-2">
      <Building class="w-5 h-5 text-museum-gold" />
      设施服务
    </h3>
    
    <div v-if="facilitiesList && facilitiesList.length > 0" class="grid grid-cols-2 gap-3">
      <div 
        v-for="(facility, index) in facilitiesList" 
        :key="index"
        class="flex items-center gap-2 text-sm text-gray-700"
      >
        <div class="w-2 h-2 bg-museum-gold rounded-full"></div>
        <span>{{ facility }}</span>
      </div>
    </div>
    
    <div v-else class="text-gray-500 italic text-sm">
      暂无设施信息
    </div>
  </div>
</template>

<script setup>
import { Building } from 'lucide-vue-next'

defineProps({
  facilitiesList: {
    type: Array,
    default: () => []
  }
})
</script>
