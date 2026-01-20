<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 页面头部 -->
    <div class="bg-museum-900 text-white py-16">
      <div class="max-w-7xl mx-auto px-4">
        <h1 class="text-4xl md:text-5xl font-bold mb-4">新闻资讯</h1>
        <p class="text-lg text-gray-300">了解最新的展览动态和艺术资讯</p>
      </div>
    </div>

    <!-- 筛选区域 -->
    <div class="bg-white border-b sticky top-0 z-10 shadow-sm">
      <div class="max-w-7xl mx-auto px-4 py-4">
        <div class="flex flex-wrap gap-3">
          <button
            v-for="cat in categories"
            :key="cat.value"
            @click="selectedCategory = cat.value"
            :class="[
              'px-4 py-2 rounded-full text-sm font-medium transition-all',
              selectedCategory === cat.value
                ? 'bg-museum-900 text-white'
                : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
            ]"
          >
            {{ cat.label }}
          </button>
        </div>
      </div>
    </div>

    <!-- 新闻列表 -->
    <div class="max-w-7xl mx-auto px-4 py-12">
      <!-- 加载状态 -->
      <div v-if="loading" class="flex justify-center py-20">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-museum-900"></div>
      </div>

      <!-- 新闻网格 -->
      <div v-else-if="newsList.length > 0" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <NewsCard 
          v-for="news in newsList" 
          :key="news.id" 
          :news="news" 
        />
      </div>

      <!-- 空状态 -->
      <div v-else class="text-center py-20">
        <svg class="w-24 h-24 mx-auto text-gray-300 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
        </svg>
        <p class="text-gray-500 text-lg">暂无新闻</p>
      </div>

      <!-- 分页 -->
      <div v-if="total > pageSize" class="flex justify-center mt-12">
        <div class="flex gap-2">
          <button
            @click="changePage(pageNum - 1)"
            :disabled="pageNum === 1"
            :class="[
              'px-4 py-2 rounded-lg border transition-colors',
              pageNum === 1
                ? 'bg-gray-100 text-gray-400 cursor-not-allowed'
                : 'bg-white text-gray-700 hover:bg-gray-50'
            ]"
          >
            上一页
          </button>
          <div class="flex gap-1">
            <button
              v-for="page in visiblePages"
              :key="page"
              @click="changePage(page)"
              :class="[
                'px-4 py-2 rounded-lg border transition-colors',
                page === pageNum
                  ? 'bg-museum-900 text-white border-museum-900'
                  : 'bg-white text-gray-700 hover:bg-gray-50'
              ]"
            >
              {{ page }}
            </button>
          </div>
          <button
            @click="changePage(pageNum + 1)"
            :disabled="pageNum >= totalPages"
            :class="[
              'px-4 py-2 rounded-lg border transition-colors',
              pageNum >= totalPages
                ? 'bg-gray-100 text-gray-400 cursor-not-allowed'
                : 'bg-white text-gray-700 hover:bg-gray-50'
            ]"
          >
            下一页
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { getPublishedNews } from '@/api/news'
import NewsCard from '@/components/common/NewsCard.vue'

const categories = [
  { label: '全部', value: null },
  { label: '新品上线', value: '新品上线' },
  { label: '展览预告', value: '展览预告' },
  { label: '活动通知', value: '活动通知' },
  { label: '馆内动态', value: '馆内动态' }
]

const loading = ref(false)
const newsList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const selectedCategory = ref(null)

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const visiblePages = computed(() => {
  const pages = []
  const maxVisible = 5
  let start = Math.max(1, pageNum.value - Math.floor(maxVisible / 2))
  let end = Math.min(totalPages.value, start + maxVisible - 1)
  
  if (end - start < maxVisible - 1) {
    start = Math.max(1, end - maxVisible + 1)
  }
  
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  
  return pages
})

const loadNews = async () => {
  loading.value = true
  try {
    const res = await getPublishedNews({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      category: selectedCategory.value
    })
    newsList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error('Failed to load news:', err)
  } finally {
    loading.value = false
  }
}

const changePage = (page) => {
  if (page < 1 || page > totalPages.value) return
  pageNum.value = page
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

watch(selectedCategory, () => {
  pageNum.value = 1
  loadNews()
})

onMounted(() => {
  loadNews()
})
</script>

<style scoped>
/* 页面特定样式 */
</style>
