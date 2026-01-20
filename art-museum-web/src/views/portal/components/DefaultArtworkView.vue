<template>
  <div class="default-artwork-view">
    <a-row :gutter="40">
      <a-col :span="12">
        <div class="artwork-image-gallery">
          <!-- 主图 -->
          <div class="main-image">
            <img :src="currentImage" :alt="detail.name" />
          </div>
          <!-- 缩略图 -->
          <div v-if="imagesList.length > 1" class="thumbnail-list">
            <div 
              v-for="(img, index) in imagesList" 
              :key="index"
              class="thumbnail-item"
              :class="{ active: currentImageIndex === index }"
              @click="currentImageIndex = index"
            >
              <img :src="img" :alt="`图片${index + 1}`" />
            </div>
          </div>
        </div>
      </a-col>
      <a-col :span="12">
        <div class="artwork-info">
          <a-breadcrumb>
            <a-breadcrumb-item @click="$router.push('/')">首页</a-breadcrumb-item>
            <a-breadcrumb-item @click="$router.push('/artworks')">艺术品</a-breadcrumb-item>
            <a-breadcrumb-item>{{ detail.name }}</a-breadcrumb-item>
          </a-breadcrumb>

          <h1 class="artwork-title">{{ detail.name }}</h1>
          
          <div class="artwork-author" v-if="detail.author">
            <span class="label">作者</span>
            <span class="value">{{ detail.author }}</span>
          </div>

          <a-divider />

          <div class="info-grid">
            <div class="info-item" v-if="detail.era">
              <span class="label">年代</span>
              <span class="value">{{ detail.era }}</span>
            </div>
            <div class="info-item" v-if="detail.material">
              <span class="label">材质</span>
              <span class="value">{{ detail.material }}</span>
            </div>
            <div class="info-item" v-if="detail.size">
              <span class="label">尺寸</span>
              <span class="value">{{ detail.size }}</span>
            </div>
            <div class="info-item" v-if="detail.categoryName">
              <span class="label">分类</span>
              <span class="value">{{ detail.categoryName }}</span>
            </div>
            <div class="info-item" v-if="detail.museumName">
              <span class="label">收藏馆</span>
              <span class="value">{{ detail.museumName }}</span>
            </div>
            <div class="info-item">
              <span class="label">浏览量</span>
              <span class="value">{{ detail.viewCount }} 次</span>
            </div>
          </div>

          <a-divider />

          <div class="artwork-description" v-if="detail.description">
            <h3>作品介绍</h3>
            <p>{{ detail.description }}</p>
          </div>

          <!-- 艺术家信息 -->
          <div class="artist-section" v-if="artist">
            <h3>艺术家</h3>
            <div class="artist-card">
              <a-avatar :size="48" :src="artist.avatar">{{ artist.name?.charAt(0) }}</a-avatar>
              <div class="artist-info">
                <div class="name">{{ artist.name }}</div>
                <div class="meta">{{ artist.nationality }} · {{ artist.artStyle }}</div>
              </div>
            </div>
          </div>
        </div>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  detail: { type: Object, required: true },
  artist: { type: Object, default: null }
})

// 解析图片列表
const imagesList = computed(() => {
  if (props.detail.images) {
    try {
      const parsed = JSON.parse(props.detail.images)
      return Array.isArray(parsed) ? parsed : []
    } catch (e) {
      return []
    }
  }
  // 如果没有 images 字段，至少显示封面图
  return props.detail.coverImage ? [props.detail.coverImage] : ['/placeholder.jpg']
})

// 当前显示的图片索引
const currentImageIndex = ref(0)

// 当前显示的图片
const currentImage = computed(() => {
  return imagesList.value[currentImageIndex.value] || '/placeholder.jpg'
})
</script>

<style scoped lang="scss">
.default-artwork-view {
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  margin-bottom: 80px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  .artwork-image-gallery {
    .main-image {
      border-radius: 12px;
      overflow: hidden;
      background: #f7f8fa;
      margin-bottom: 16px;
      img { 
        width: 100%; 
        max-height: 600px; 
        object-fit: contain; 
      }
    }
    
    .thumbnail-list {
      display: flex;
      gap: 12px;
      overflow-x: auto;
      padding: 4px 0;
      
      .thumbnail-item {
        flex-shrink: 0;
        width: 80px;
        height: 80px;
        border-radius: 8px;
        overflow: hidden;
        cursor: pointer;
        border: 2px solid transparent;
        transition: all 0.3s;
        
        &:hover {
          border-color: #165dff;
        }
        
        &.active {
          border-color: #165dff;
          box-shadow: 0 0 0 2px rgba(22, 93, 255, 0.2);
        }
        
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
      }
    }
  }

  .artwork-info {
    .artwork-title { font-size: 32px; font-weight: 700; color: #1d2129; margin: 24px 0 16px; }
    .artwork-author {
      display: flex; align-items: center; gap: 12px; font-size: 18px;
      .label { color: #86909c; }
      .value { color: #1d2129; font-weight: 500; }
    }
    .info-grid {
      display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px;
      .info-item {
        display: flex; flex-direction: column; gap: 4px;
        .label { font-size: 13px; color: #86909c; }
        .value { font-size: 15px; color: #1d2129; }
      }
    }
    .artwork-description {
      h3 { font-size: 16px; font-weight: 600; color: #1d2129; margin-bottom: 12px; }
      p { font-size: 15px; line-height: 1.8; color: #4e5969; white-space: pre-wrap; }
    }
    .artist-section {
      margin-top: 24px;
      h3 { font-size: 16px; font-weight: 600; margin-bottom: 12px; }
      .artist-card {
        display: flex; align-items: center; gap: 12px; padding: 16px; background: #f7f8fa; border-radius: 8px;
        .name { font-weight: 500; }
        .meta { font-size: 13px; color: #86909c; }
      }
    }
  }
}
</style>
