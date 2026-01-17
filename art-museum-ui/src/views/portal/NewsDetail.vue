<template>
  <div class="news-detail-page">
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
    </div>

    <div v-else-if="news" class="news-container">
      <!-- 返回按钮 -->
      <div class="back-button" @click="$router.back()">
        <i class="icon-arrow-left"></i> 返回列表
      </div>

      <!-- 新闻头部 -->
      <div class="news-header">
        <div class="category-badge" :class="`category-${getCategoryClass(news.category)}`">
          {{ news.category }}
        </div>
        <h1 class="news-title">{{ news.title }}</h1>
        <p v-if="news.subtitle" class="news-subtitle">{{ news.subtitle }}</p>
        
        <div class="news-meta">
          <span class="meta-item">
            <i class="icon-calendar"></i>
            {{ formatDate(news.publishTime) }}
          </span>
          <span class="meta-item">
            <i class="icon-eye"></i>
            {{ news.viewCount || 0 }} 次浏览
          </span>
          <span v-if="news.author" class="meta-item">
            <i class="icon-user"></i>
            {{ news.author }}
          </span>
        </div>
      </div>

      <!-- 封面图片 -->
      <div v-if="news.coverImage" class="news-cover">
        <img :src="news.coverImage" :alt="news.title" />
      </div>

      <!-- 新闻内容 -->
      <div class="news-content" v-html="news.content"></div>

      <!-- 标签 -->
      <div v-if="news.tags" class="news-tags">
        <span 
          v-for="tag in getTags(news.tags)" 
          :key="tag"
          class="tag"
        >
          #{{ tag }}
        </span>
      </div>

      <!-- 关联信息 -->
      <div v-if="hasRelatedInfo" class="related-info">
        <h3>相关信息</h3>
        <div class="related-links">
          <a v-if="news.museumName" @click="$router.push(`/museums/${news.museumId}`)" class="related-link">
            <i class="icon-home"></i> {{ news.museumName }}
          </a>
          <a v-if="news.exhibitionName" @click="$router.push(`/exhibitions/${news.exhibitionId}`)" class="related-link">
            <i class="icon-calendar"></i> {{ news.exhibitionName }}
          </a>
          <a v-if="news.artworkName" @click="$router.push(`/artworks/${news.artworkId}`)" class="related-link">
            <i class="icon-image"></i> {{ news.artworkName }}
          </a>
        </div>
      </div>

      <!-- 分享按钮 -->
      <div class="share-section">
        <h3>分享到</h3>
        <div class="share-buttons">
          <button class="share-btn" @click="shareToWeChat">微信</button>
          <button class="share-btn" @click="shareToWeibo">微博</button>
          <button class="share-btn" @click="copyLink">复制链接</button>
        </div>
      </div>
    </div>

    <div v-else class="error-state">
      <p>新闻不存在或已被删除</p>
      <button @click="$router.push('/news')">返回列表</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { getNewsById } from '@/api/news'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(true)
const news = ref(null)

const hasRelatedInfo = computed(() => {
  return news.value && (news.value.museumName || news.value.exhibitionName || news.value.artworkName)
})

onMounted(async () => {
  await loadNews()
})

async function loadNews() {
  loading.value = true
  try {
    const res = await getNewsById(route.params.id)
    news.value = res.data
  } catch (error) {
    console.error('Failed to load news:', error)
  } finally {
    loading.value = false
  }
}

const getCategoryClass = (category) => {
  const map = {
    '新品上线': 'new',
    '展览预告': 'exhibition',
    '活动通知': 'activity',
    '馆内动态': 'news'
  }
  return map[category] || 'default'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
}

const getTags = (tagsStr) => {
  if (!tagsStr) return []
  return tagsStr.split(',')
}

const shareToWeChat = () => {
  ElMessage.info('请使用微信扫一扫分享')
}

const shareToWeibo = () => {
  const url = encodeURIComponent(window.location.href)
  const title = encodeURIComponent(news.value.title)
  window.open(`https://service.weibo.com/share/share.php?url=${url}&title=${title}`)
}

const copyLink = () => {
  navigator.clipboard.writeText(window.location.href)
  ElMessage.success('链接已复制到剪贴板')
}
</script>

<style scoped lang="scss">
.news-detail-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px;
}

.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
  
  .loading-spinner {
    width: 40px;
    height: 40px;
    border: 4px solid #f3f3f3;
    border-top: 4px solid #165dff;
    border-radius: 50%;
    animation: spin 1s linear infinite;
  }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.back-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #4e5969;
  cursor: pointer;
  margin-bottom: 24px;
  transition: color 0.3s ease;
  
  &:hover {
    color: #165dff;
  }
}

.news-header {
  margin-bottom: 32px;
  
  .category-badge {
    display: inline-block;
    padding: 4px 12px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 16px;
    
    &.category-new {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    }
    &.category-exhibition {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }
    &.category-activity {
      background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
    }
    &.category-news {
      background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
    }
  }
  
  .news-title {
    font-size: 32px;
    font-weight: 700;
    color: #1d2129;
    line-height: 1.4;
    margin-bottom: 12px;
  }
  
  .news-subtitle {
    font-size: 18px;
    color: #4e5969;
    margin-bottom: 16px;
  }
  
  .news-meta {
    display: flex;
    gap: 24px;
    font-size: 14px;
    color: #86909c;
    
    .meta-item {
      display: flex;
      align-items: center;
      gap: 6px;
    }
  }
}

.news-cover {
  margin-bottom: 32px;
  border-radius: 12px;
  overflow: hidden;
  
  img {
    width: 100%;
    height: auto;
    display: block;
  }
}

.news-content {
  font-size: 16px;
  line-height: 1.8;
  color: #1d2129;
  margin-bottom: 32px;
  
  :deep(h2) {
    font-size: 24px;
    font-weight: 600;
    margin: 32px 0 16px;
  }
  
  :deep(h3) {
    font-size: 20px;
    font-weight: 600;
    margin: 24px 0 12px;
  }
  
  :deep(p) {
    margin-bottom: 16px;
  }
  
  :deep(img) {
    max-width: 100%;
    height: auto;
    border-radius: 8px;
    margin: 16px 0;
  }
  
  :deep(blockquote) {
    border-left: 4px solid #165dff;
    padding-left: 16px;
    margin: 24px 0;
    color: #4e5969;
    font-style: italic;
  }
}

.news-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 32px;
  padding-top: 32px;
  border-top: 1px solid #e5e6eb;
  
  .tag {
    font-size: 14px;
    color: #165dff;
    background: #e8f3ff;
    padding: 6px 16px;
    border-radius: 16px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      background: #165dff;
      color: #fff;
    }
  }
}

.related-info {
  margin-bottom: 32px;
  padding: 24px;
  background: #f7f8fa;
  border-radius: 12px;
  
  h3 {
    font-size: 18px;
    font-weight: 600;
    color: #1d2129;
    margin-bottom: 16px;
  }
  
  .related-links {
    display: flex;
    flex-direction: column;
    gap: 12px;
    
    .related-link {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #165dff;
      cursor: pointer;
      transition: color 0.3s ease;
      
      &:hover {
        color: #0e42d2;
      }
    }
  }
}

.share-section {
  padding: 24px;
  background: #f7f8fa;
  border-radius: 12px;
  
  h3 {
    font-size: 16px;
    font-weight: 600;
    color: #1d2129;
    margin-bottom: 16px;
  }
  
  .share-buttons {
    display: flex;
    gap: 12px;
    
    .share-btn {
      padding: 8px 20px;
      border: 1px solid #e5e6eb;
      background: #fff;
      border-radius: 20px;
      color: #4e5969;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        border-color: #165dff;
        color: #165dff;
      }
    }
  }
}

.error-state {
  text-align: center;
  padding: 80px 0;
  
  p {
    font-size: 16px;
    color: #86909c;
    margin-bottom: 24px;
  }
  
  button {
    padding: 10px 24px;
    background: #165dff;
    color: #fff;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    
    &:hover {
      background: #0e42d2;
    }
  }
}
</style>
