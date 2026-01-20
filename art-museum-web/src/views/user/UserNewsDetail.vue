<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 加载状态 -->
    <div v-if="loading" class="flex items-center justify-center min-h-screen">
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
          @click="loadNews"
          class="px-6 py-2 bg-museum-900 text-white hover:bg-museum-gold transition-colors rounded-lg"
        >
          重试
        </button>
      </div>
    </div>

    <!-- 新闻内容 -->
    <div v-else-if="news" class="max-w-4xl mx-auto px-4 py-12">
      <!-- 返回按钮 -->
      <button 
        @click="$router.back()"
        class="flex items-center gap-2 text-gray-600 hover:text-museum-900 mb-8 transition-colors"
      >
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
        </svg>
        返回
      </button>

      <!-- 文章头部 -->
      <article class="bg-white rounded-2xl shadow-sm overflow-hidden">
        <!-- 分类和标记 -->
        <div class="px-8 pt-8 flex items-center gap-3">
          <span class="px-3 py-1 bg-museum-900 text-white text-sm rounded-full">
            {{ news.category }}
          </span>
          <span v-if="news.isFeatured === 1" class="px-3 py-1 bg-gradient-to-r from-purple-500 to-pink-500 text-white text-sm rounded-full">
            精选
          </span>
          <span v-if="news.isTop === 1" class="px-3 py-1 bg-red-500 text-white text-sm rounded-full">
            置顶
          </span>
        </div>

        <!-- 标题 -->
        <div class="px-8 pt-6">
          <h1 class="text-4xl font-bold text-gray-900 mb-4">{{ news.title }}</h1>
          <p v-if="news.subtitle" class="text-xl text-gray-600 mb-6">{{ news.subtitle }}</p>
        </div>

        <!-- 元信息 -->
        <div class="px-8 pb-6 flex flex-wrap gap-6 text-sm text-gray-500 border-b">
          <div class="flex items-center gap-2">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
            </svg>
            {{ formatDate(news.publishTime) }}
          </div>
          <div class="flex items-center gap-2">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
            </svg>
            {{ news.viewCount || 0 }} 次浏览
          </div>
          <div v-if="news.author" class="flex items-center gap-2">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
            </svg>
            {{ news.author }}
          </div>
        </div>

        <!-- 封面图片 -->
        <div v-if="news.coverImage" class="w-full">
          <img 
            :src="news.coverImage" 
            :alt="news.title"
            class="w-full h-auto object-cover"
          />
        </div>

        <!-- 摘要 -->
        <div v-if="news.summary" class="px-8 py-6 bg-gray-50">
          <p class="text-lg text-gray-700 leading-relaxed italic">{{ news.summary }}</p>
        </div>

        <!-- 正文内容 -->
        <div class="px-8 py-8">
          <div 
            class="prose prose-lg max-w-none"
            v-html="news.content"
          ></div>
        </div>

        <!-- 标签 -->
        <div v-if="news.tags" class="px-8 pb-8">
          <div class="flex flex-wrap gap-2">
            <span 
              v-for="tag in getTags(news.tags)" 
              :key="tag"
              class="px-3 py-1 bg-blue-50 text-blue-600 text-sm rounded-full"
            >
              #{{ tag }}
            </span>
          </div>
        </div>

        <!-- 关联内容 -->
        <div v-if="hasRelatedContent" class="px-8 pb-8 border-t pt-8">
          <h3 class="text-xl font-bold text-gray-900 mb-4">相关内容</h3>
          <div class="space-y-3">
            <router-link 
              v-if="news.museumId && news.museumName"
              :to="`/museums/${news.museumId}`"
              class="flex items-center gap-3 p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors"
            >
              <svg class="w-6 h-6 text-museum-900" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
              </svg>
              <div>
                <p class="text-sm text-gray-500">相关美术馆</p>
                <p class="font-medium text-gray-900">{{ news.museumName }}</p>
              </div>
            </router-link>
            <router-link 
              v-if="news.exhibitionId && news.exhibitionName"
              :to="`/exhibitions/${news.exhibitionId}`"
              class="flex items-center gap-3 p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors"
            >
              <svg class="w-6 h-6 text-museum-900" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
              </svg>
              <div>
                <p class="text-sm text-gray-500">相关展览</p>
                <p class="font-medium text-gray-900">{{ news.exhibitionName }}</p>
              </div>
            </router-link>
            <router-link 
              v-if="news.artworkId && news.artworkName"
              :to="`/artworks/${news.artworkId}`"
              class="flex items-center gap-3 p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors"
            >
              <svg class="w-6 h-6 text-museum-900" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 21a4 4 0 01-4-4V5a2 2 0 012-2h4a2 2 0 012 2v12a4 4 0 01-4 4zm0 0h12a2 2 0 002-2v-4a2 2 0 00-2-2h-2.343M11 7.343l1.657-1.657a2 2 0 012.828 0l2.829 2.829a2 2 0 010 2.828l-8.486 8.485M7 17h.01" />
              </svg>
              <div>
                <p class="text-sm text-gray-500">相关艺术品</p>
                <p class="font-medium text-gray-900">{{ news.artworkName }}</p>
              </div>
            </router-link>
          </div>
        </div>
      </article>

      <!-- 更多新闻 -->
      <div v-if="relatedNews.length > 0" class="mt-12">
        <h2 class="text-2xl font-bold text-gray-900 mb-6">更多资讯</h2>
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <NewsCard 
            v-for="item in relatedNews" 
            :key="item.id" 
            :news="item" 
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getNewsById, getPublishedNews } from '@/api/news'
import NewsCard from '@/components/common/NewsCard.vue'

const route = useRoute()
const loading = ref(false)
const error = ref(null)
const news = ref(null)
const relatedNews = ref([])

const hasRelatedContent = computed(() => {
  return news.value && (
    news.value.museumId || 
    news.value.exhibitionId || 
    news.value.artworkId
  )
})

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
}

const getTags = (tagsStr) => {
  if (!tagsStr) return []
  return tagsStr.split(',').filter(t => t.trim())
}

const loadNews = async () => {
  loading.value = true
  error.value = null
  try {
    const res = await getNewsById(route.params.id)
    news.value = res.data
    
    // 加载相关新闻
    if (news.value?.category) {
      const relatedRes = await getPublishedNews({
        pageNum: 1,
        pageSize: 3,
        category: news.value.category
      })
      relatedNews.value = (relatedRes.data.records || []).filter(n => n.id !== news.value.id)
    }
  } catch (err) {
    console.error('Failed to load news:', err)
    error.value = '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadNews()
})
</script>

<style scoped>
.prose {
  color: #374151;
  line-height: 1.75;
}

.prose :deep(h2) {
  font-size: 1.5rem;
  font-weight: 700;
  margin-top: 2rem;
  margin-bottom: 1rem;
  color: #111827;
}

.prose :deep(h3) {
  font-size: 1.25rem;
  font-weight: 600;
  margin-top: 1.5rem;
  margin-bottom: 0.75rem;
  color: #111827;
}

.prose :deep(p) {
  margin-bottom: 1rem;
}

.prose :deep(img) {
  border-radius: 0.5rem;
  margin: 1.5rem 0;
}

.prose :deep(ul), .prose :deep(ol) {
  margin: 1rem 0;
  padding-left: 1.5rem;
}

.prose :deep(li) {
  margin: 0.5rem 0;
}

.prose :deep(blockquote) {
  border-left: 4px solid #1a1a2e;
  padding-left: 1rem;
  margin: 1.5rem 0;
  font-style: italic;
  color: #6b7280;
}
</style>
