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
      <!-- 轮播图 -->
      <HomeBanner v-if="banners.length > 0" :banners="banners" />
      
      <!-- Hero区域（如果没有轮播图则显示） -->
      <UserHero 
        v-else
        :featured-exhibition="featuredExhibition"
        @view-details="handleViewDetails"
      />
      
      <!-- 新闻区域 -->
      <section v-if="featuredNews.length > 0" class="py-16 px-4 bg-white">
        <div class="max-w-7xl mx-auto">
          <div class="flex justify-between items-center mb-8">
            <h2 class="text-3xl font-bold text-gray-900">最新资讯</h2>
            <router-link 
              to="/news" 
              class="text-museum-900 hover:text-museum-gold transition-colors flex items-center gap-2"
            >
              查看更多
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
              </svg>
            </router-link>
          </div>
          <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            <NewsCard 
              v-for="news in featuredNews" 
              :key="news.id" 
              :news="news" 
            />
          </div>
        </div>
      </section>
      
      <!-- 展览列表 -->
      <UserExhibitionList 
        :exhibitions="exhibitions"
        @select-exhibition="handleViewDetails"
      />
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserExhibitionStore } from '@/stores/userExhibition'
import { getActiveBanners } from '@/api/banner'
import { getFeaturedNews } from '@/api/news'
import UserHero from '@/components/user/UserHero.vue'
import UserExhibitionList from '@/components/user/UserExhibitionList.vue'
import HomeBanner from '@/components/common/HomeBanner.vue'
import NewsCard from '@/components/common/NewsCard.vue'

const router = useRouter()
const exhibitionStore = useUserExhibitionStore()

const banners = ref([])
const featuredNews = ref([])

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

const loadBanners = async () => {
  try {
    console.log('开始加载轮播图...')
    // 尝试获取用户首页的轮播图，如果没有则获取首页的
    let res = await getActiveBanners('user')
    console.log('用户首页轮播图API响应:', res)
    
    if (!res.data || res.data.length === 0) {
      console.log('用户首页没有轮播图，尝试获取首页轮播图...')
      res = await getActiveBanners('home')
      console.log('首页轮播图API响应:', res)
    }
    
    banners.value = res.data || []
    console.log('最终轮播图数据:', banners.value)
  } catch (err) {
    console.error('Failed to load banners:', err)
  }
}

const loadFeaturedNews = async () => {
  try {
    const res = await getFeaturedNews(4)
    featuredNews.value = res.data || []
  } catch (err) {
    console.error('Failed to load featured news:', err)
  }
}

onMounted(() => {
  exhibitionStore.fetchExhibitions()
  loadBanners()
  loadFeaturedNews()
})
</script>

<style scoped>
/* 页面特定样式 */
</style>
