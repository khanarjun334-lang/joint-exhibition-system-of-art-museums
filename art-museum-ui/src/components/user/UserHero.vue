<template>
  <div class="relative h-[85vh] w-full overflow-hidden flex items-center justify-center">
    <!-- 背景图片和遮罩 -->
    <div class="absolute inset-0">
      <img 
        :src="featuredExhibition?.coverImage || featuredExhibition?.imageUrl || '/placeholder-exhibition.jpg'" 
        :alt="featuredExhibition?.name || featuredExhibition?.title" 
        class="w-full h-full object-cover object-center"
      />
      <div class="absolute inset-0 bg-gradient-to-t from-black/80 via-black/40 to-transparent"></div>
    </div>

    <!-- 内容 -->
    <div class="relative z-10 text-center text-white px-4 max-w-4xl mx-auto">
      <!-- 参展博物馆 -->
      <div v-if="featuredExhibition?.museumName" class="flex items-center justify-center space-x-4 mb-6 flex-wrap">
        <span class="font-sans text-sm uppercase tracking-[0.2em]">{{ featuredExhibition.museumName }}</span>
      </div>
      
      <!-- 标题 -->
      <h1 class="font-serif text-5xl md:text-7xl lg:text-8xl font-bold mb-6 leading-tight">
        {{ featuredExhibition?.name || featuredExhibition?.title || '加载中...' }}
      </h1>
      
      <!-- 副标题 -->
      <p class="font-sans text-lg md:text-xl text-gray-200 mb-10 max-w-2xl mx-auto font-light leading-relaxed">
        {{ featuredExhibition?.description?.substring(0, 100) || '' }}{{ featuredExhibition?.description?.length > 100 ? '...' : '' }}
      </p>

      <!-- 探索按钮 -->
      <button 
        v-if="featuredExhibition"
        @click="handleViewDetails"
        class="group inline-flex items-center border border-white px-8 py-4 hover:bg-white hover:text-museum-900 transition-all duration-300"
      >
        <span class="font-sans uppercase tracking-widest text-sm font-bold">探索展览</span>
        <ArrowRight class="ml-3 w-4 h-4 transform group-hover:translate-x-1 transition-transform" />
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ArrowRight } from 'lucide-vue-next'

const props = defineProps({
  featuredExhibition: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['view-details'])



const handleViewDetails = () => {
  if (props.featuredExhibition) {
    emit('view-details', props.featuredExhibition)
  }
}
</script>

<style scoped>
/* 响应式字体大小调整 */
@media (max-width: 768px) {
  h1 {
    font-size: 3rem;
  }
  
  p {
    font-size: 1rem;
  }
}
</style>
