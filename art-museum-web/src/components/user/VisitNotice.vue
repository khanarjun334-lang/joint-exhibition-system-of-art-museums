<template>
  <div class="bg-museum-50 border-l-4 border-museum-gold p-6">
    <h4 class="font-serif font-bold text-lg mb-4 text-museum-900 flex items-center gap-2">
      <Info class="w-5 h-5 text-museum-gold" />
      参观须知
    </h4>
    
    <div v-if="notice" class="prose prose-sm text-gray-700 leading-relaxed">
      <div class="whitespace-pre-line">{{ notice }}</div>
    </div>
    
    <div v-else class="text-gray-500 italic text-sm">
      暂无参观须知
    </div>
  </div>
</template>

<script setup>
import { Info } from 'lucide-vue-next'

defineProps({
  notice: {
    type: String,
    default: ''
  }
})
</script>
