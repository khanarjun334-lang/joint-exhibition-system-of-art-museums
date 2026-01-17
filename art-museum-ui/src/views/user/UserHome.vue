<template>
  <div class="min-h-screen bg-museum-50">
    <!-- 加载状态 -->
    <div v-if="loading && exhibitions.length === 0" class="flex items-center justify-center min-h-screen">
      <div class="text-center">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-museum-900 mx-auto mb-4"></div>
        <p class="text-gray-600">加载中...</p>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="flex items-center justify-center min-h-screen">
      <div class="text-center max-w-md mx-auto px-4">
        <p class="text-red-600 mb-4">{{ error }}</p>
        <button 
          @click="retryFetch"
          class="px-6 py-2 bg-museum-900 text-white hover:bg-museum-gold transition-colors"
        >
          重试
        </button>
      </div>
    </div>

    <!-- 主内容 -->
    <main v-else>
      <!-- Hero区域 -->
      <UserHero 
        :featured-exhibition="featuredExhibition"
        @view-details="handleViewDetails"
      />
      
      <!-- 展览列表 -->
      <UserExhibitionList 
        :exhibitions="exhibitions"
        @select-exhibition="handleViewDetails"
      />
    </main>
  </div>
</template>

<script setup>
import { onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserExhibitionStore } from '@/stores/userExhibition'
import UserHero from '@/components/user/UserHero.vue'
import UserExhibitionList from '@/components/user/UserExhibitionList.vue'

const router = useRouter()
const exhibitionStore = useUserExhibitionStore()

const exhibitions = computed(() => exhibitionStore.exhibitions)
const featuredExhibition = computed(() => exhibitionStore.featuredExhibition)
const loading = computed(() => exhibitionStore.loading)
const error = computed(() => exhibitionStore.error)

const handleViewDetails = (exhibition) => {
  console.log('Exhibition object:', exhibition)
  // 兼容不同的ID字段名
  const exhibitionId = exhibition.id || exhibition.exhibitionId || exhibition.ID
  if (exhibitionId) {
    router.push(`/exhibitions/${exhibitionId}`)
  } else {
    console.error('Exhibition ID not found:', exhibition)
  }
}

const retryFetch = () => {
  exhibitionStore.clearError()
  exhibitionStore.fetchExhibitions()
}

onMounted(() => {
  exhibitionStore.fetchExhibitions()
})
</script>

<style scoped>
/* 页面特定样式 */
</style>
