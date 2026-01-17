<template>
  <div 
    class="exhibition-card group cursor-pointer bg-white shadow-sm hover:shadow-xl transition-shadow duration-500 overflow-hidden"
    @click="handleClick"
  >
    <!-- 图片区域 -->
    <div class="relative h-64 overflow-hidden">
      <img 
        :src="exhibition.coverImage || exhibition.imageUrl || '/placeholder-exhibition.jpg'" 
        :alt="exhibition.name || exhibition.title" 
        class="w-full h-full object-cover transform group-hover:scale-105 transition-transform duration-700"
      />
      <!-- 标签徽章 -->
      <div v-if="exhibition.tags && exhibition.tags.length > 0" class="absolute top-4 left-4 bg-white/90 backdrop-blur-sm px-3 py-1">
        <span class="text-xs font-bold font-sans uppercase tracking-wider text-museum-900">
          {{ exhibition.tags[0] }}
        </span>
      </div>
    </div>
    
    <!-- 内容区域 -->
    <div class="p-8">
      <!-- 日期 -->
      <div class="flex items-center text-gray-500 mb-4 text-xs font-bold uppercase tracking-wide">
        <Calendar class="w-3 h-3 mr-2" />
        {{ exhibition.startDate }} — {{ exhibition.endDate }}
      </div>
      
      <!-- 标题 -->
      <h3 class="font-serif text-2xl font-bold text-museum-900 mb-3 group-hover:text-museum-gold transition-colors">
        {{ exhibition.name || exhibition.title }}
      </h3>
      
      <!-- 地点 -->
      <div class="flex items-center text-gray-600 mb-6 font-sans text-sm">
        <MapPin class="w-4 h-4 mr-2 text-museum-gold flex-shrink-0" />
        <span class="truncate">{{ museumsText }}</span>
      </div>

      <!-- 描述 -->
      <p class="text-gray-500 text-sm leading-relaxed line-clamp-3 mb-6">
        {{ exhibition.description }}
      </p>
      
      <!-- 查看详情链接 -->
      <span class="inline-block text-xs font-bold uppercase tracking-widest text-museum-900 border-b border-museum-900 pb-1 group-hover:text-museum-gold group-hover:border-museum-gold transition-colors">
        查看详情
      </span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Calendar, MapPin } from 'lucide-vue-next'

const props = defineProps({
  exhibition: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['click'])

const museumsText = computed(() => {
  // 后端返回的是 museumName 字符串，不是 museums 数组
  return props.exhibition.museumName || '未知地点'
})

const handleClick = () => {
  emit('click', props.exhibition)
}
</script>

<style scoped>
/* 卡片样式已在全局museum-theme.scss中定义 */
</style>
