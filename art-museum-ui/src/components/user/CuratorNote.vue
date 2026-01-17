<template>
  <div class="bg-white border border-gray-100 p-8 shadow-sm">
    <h4 class="font-serif font-bold text-lg mb-2 text-museum-900">策展人寄语</h4>
    <p v-if="curator" class="text-sm text-gray-500 mb-4">{{ curator }}</p>
    
    <div v-if="note" class="text-gray-600 italic leading-relaxed text-sm">
      <span class="text-4xl text-museum-gold leading-none">"</span>
      <p class="pl-6">{{ note }}</p>
      <span class="text-4xl text-museum-gold leading-none float-right">"</span>
    </div>
    
    <div v-else class="text-gray-500 italic text-sm">
      暂无策展人寄语
    </div>
  </div>
</template>

<script setup>
defineProps({
  curator: {
    type: String,
    default: ''
  },
  note: {
    type: String,
    default: ''
  }
})
</script>
