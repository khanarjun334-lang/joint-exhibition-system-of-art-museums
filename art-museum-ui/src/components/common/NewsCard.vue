<template>
  <div class="news-card" @click="handleClick">
    <!-- 封面图片 -->
    <div class="news-cover">
      <img :src="news.coverImage || '/placeholder.jpg'" :alt="news.title" />
      <div v-if="news.isFeatured" class="featured-badge">
        <span>精选</span>
      </div>
      <div class="category-badge" :class="`category-${getCategoryClass(news.category)}`">
        {{ news.category }}
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="news-body">
      <h3 class="news-title">{{ news.title }}</h3>
      <p v-if="news.subtitle" class="news-subtitle">{{ news.subtitle }}</p>
      <p class="news-summary">{{ news.summary }}</p>
      
      <!-- 元信息 -->
      <div class="news-meta">
        <span class="meta-item">
          <i class="icon-calendar"></i>
          {{ formatDate(news.publishTime) }}
        </span>
        <span class="meta-item">
          <i class="icon-eye"></i>
          {{ news.viewCount || 0 }}
        </span>
        <span v-if="news.author" class="meta-item">
          <i class="icon-user"></i>
          {{ news.author }}
        </span>
      </div>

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
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const props = defineProps({
  news: {
    type: Object,
    required: true
  }
})

const router = useRouter()

const handleClick = () => {
  router.push(`/news/${props.news.id}`)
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
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const getTags = (tagsStr) => {
  if (!tagsStr) return []
  return tagsStr.split(',').slice(0, 3)
}
</script>

<style scoped lang="scss">
.news-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
}

.news-cover {
  position: relative;
  height: 200px;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s ease;
  }

  .featured-badge {
    position: absolute;
    top: 12px;
    left: 12px;
    background: #722ed1;
    color: #fff;
    padding: 4px 12px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 600;
  }

  .category-badge {
    position: absolute;
    top: 12px;
    right: 12px;
    padding: 4px 12px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 600;
    color: #fff;

    &.category-new {
      background: #1a1a2e;
    }

    &.category-exhibition {
      background: #165dff;
    }

    &.category-activity {
      background: #00b42a;
    }

    &.category-news {
      background: #f77234;
    }

    &.category-default {
      background: #86909c;
    }
  }
}

.news-card:hover .news-cover img {
  transform: scale(1.05);
}

.news-body {
  padding: 20px;
}

.news-title {
  font-size: 18px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.news-subtitle {
  font-size: 14px;
  color: #4e5969;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.news-summary {
  font-size: 14px;
  color: #86909c;
  line-height: 1.6;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.news-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
  font-size: 13px;
  color: #86909c;

  .meta-item {
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.news-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;

  .tag {
    font-size: 12px;
    color: #165dff;
    background: #e8f3ff;
    padding: 2px 8px;
    border-radius: 4px;
  }
}
</style>
