<template>
  <section class="py-20 bg-museum-50 px-4 sm:px-6 lg:px-8 max-w-7xl mx-auto">
    <!-- 标题区域 -->
    <div class="mb-16 text-center">
      <span class="text-museum-gold font-sans text-sm font-bold uppercase tracking-widest">全球博物馆联展</span>
      <h2 class="mt-3 font-serif text-4xl font-bold text-museum-900">当期联合展览</h2>
      <div class="w-16 h-1 bg-museum-900 mx-auto mt-6"></div>
    </div>

    <!-- 展览卡片网格 -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-10">
      <UserExhibitionCard
        v-for="exhibition in exhibitions"
        :key="exhibition.id"
        :exhibition="exhibition"
        @click="handleSelectExhibition"
      />
    </div>

    <!-- 空状态 -->
    <div v-if="exhibitions.length === 0" class="text-center py-20">
      <p class="text-gray-500 text-lg">暂无展览信息</p>
    </div>
  </section>
</template>

<script setup>
import UserExhibitionCard from './UserExhibitionCard.vue'

const props = defineProps({
  exhibitions: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['select-exhibition'])

const handleSelectExhibition = (exhibition) => {
  emit('select-exhibition', exhibition)
}
</script>

<style scoped>
/* 响应式网格布局已通过Tailwind类实现 */
</style>
