<template>
  <div class="news-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1>新闻资讯</h1>
      <p>了解最新的展览动态、艺术活动和馆内资讯</p>
    </div>

    <!-- 分类筛选 -->
    <div class="category-filter">
      <div 
        class="category-item" 
        :class="{ active: selectedCategory === null }"
        @click="selectedCategory = null; loadData()"
      >
        全部
      </div>
      <div 
        v-for="cat in categories" 
        :key="cat"
        class="category-item"
        :class="{ active: selectedCategory === cat }"
        @click="selectedCategory = cat; loadData()"
      >
        {{ cat }}
      </div>
    </div>

    <!-- 精选新闻 -->
    <div v-if="featuredNews.length > 0 && !selectedCategory" class="featured-section">
      <h2 class="section-title">精选推荐</h2>
      <div class="featured-grid">
        <NewsCard 
          v-for="news in featuredNews" 
          :key="news.id"
          :news="news"
          class="featured-card"
        />
      </div>
    </div>

    <!-- 新闻列表 -->
    <div class="news-section">
      <h2 v-if="!selectedCategory" class="section-title">最新资讯</h2>
      <div v-loading="loading" class="news-grid">
        <NewsCard 
          v-for="news in newsList" 
          :key="news.id"
          :news="news"
        />
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && newsList.length === 0" class="empty-state">
        <p>暂无新闻</p>
      </div>

      <!-- 分页 -->
      <div v-if="total > pageSize" class="pagination">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[12, 24, 48]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPublishedNews, getFeaturedNews } from '@/api/news'
import NewsCard from '@/components/common/NewsCard.vue'

const loading = ref(false)
const newsList = ref([])
const featuredNews = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const selectedCategory = ref(null)

const categories = ['新品上线', '展览预告', '活动通知', '馆内动态']

onMounted(async () => {
  loadFeaturedNews()
  loadData()
})

async function loadFeaturedNews() {
  try {
    const res = await getFeaturedNews(4)
    featuredNews.value = res.data || []
  } catch (error) {
    console.error('Failed to load featured news:', error)
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await getPublishedNews({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      category: selectedCategory.value
    })
    newsList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('Failed to load news:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.news-list-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  text-align: center;
  padding: 48px 0;
  
  h1 {
    font-size: 36px;
    font-weight: 700;
    color: #1d2129;
    margin-bottom: 12px;
  }
  
  p {
    font-size: 16px;
    color: #86909c;
  }
}

.category-filter {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 48px;
  flex-wrap: wrap;
  
  .category-item {
    padding: 8px 24px;
    border-radius: 20px;
    background: #f7f8fa;
    color: #4e5969;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      background: #e8f3ff;
      color: #165dff;
    }
    
    &.active {
      background: #165dff;
      color: #fff;
    }
  }
}

.featured-section {
  margin-bottom: 64px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 24px;
  padding-left: 12px;
  border-left: 4px solid #165dff;
}

.featured-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
  
  .featured-card {
    height: 100%;
  }
}

.news-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  min-height: 400px;
  
  @media (max-width: 1200px) {
    grid-template-columns: repeat(2, 1fr);
  }
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
}

.empty-state {
  text-align: center;
  padding: 80px 0;
  color: #86909c;
  font-size: 16px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 48px;
}
</style>
