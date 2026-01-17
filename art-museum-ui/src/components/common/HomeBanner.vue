<template>
  <div class="home-banner">
    <el-carousel 
      v-if="banners.length > 0"
      :interval="5000" 
      height="400px"
      arrow="hover"
      indicator-position="outside"
    >
      <el-carousel-item 
        v-for="banner in banners" 
        :key="banner.id"
      >
        <div 
          class="banner-slide"
          :style="{ backgroundColor: banner.backgroundColor || '#f5f5f5' }"
          @click="handleBannerClick(banner)"
        >
          <!-- 左侧文字内容 -->
          <div class="banner-content-left">
            <div class="content-wrapper">
              <h1 class="banner-title" :style="{ color: banner.textColor || '#1a1a2e' }">
                {{ banner.title }}
              </h1>
              <p v-if="banner.subtitle" class="banner-subtitle" :style="{ color: banner.textColor || '#4e5969' }">
                {{ banner.subtitle }}
              </p>
            </div>
          </div>
          
          <!-- 右侧图片 -->
          <div class="banner-image-right">
            <img :src="banner.image" :alt="banner.title" />
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { recordBannerClick } from '@/api/banner'

const props = defineProps({
  banners: {
    type: Array,
    default: () => []
  }
})

const router = useRouter()

const handleBannerClick = async (banner) => {
  // 记录点击统计
  try {
    await recordBannerClick(banner.id)
  } catch (err) {
    console.error('Failed to record banner click:', err)
  }
  
  // 根据链接类型跳转
  if (banner.linkType === 'news') {
    router.push(`/news/${banner.linkId}`)
  } else if (banner.linkType === 'exhibition') {
    router.push(`/exhibitions/${banner.linkId}`)
  } else if (banner.linkType === 'artwork') {
    router.push(`/artworks/${banner.linkId}`)
  } else if (banner.linkType === 'museum') {
    router.push(`/museums/${banner.linkId}`)
  } else if (banner.linkType === 'external' && banner.linkUrl) {
    window.open(banner.linkUrl, '_blank')
  }
}
</script>

<style scoped lang="scss">
.home-banner {
  width: 100%;
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 60px;
  
  @media (max-width: 768px) {
    padding: 0 16px;
  }
  
  :deep(.el-carousel__container) {
    height: 600px;
    border-radius: 12px;
    overflow: hidden;
    
    @media (max-width: 768px) {
      height: 600px;
      border-radius: 8px;
    }
  }
  
  :deep(.el-carousel__arrow) {
    background-color: rgba(0, 0, 0, 0.3);
    
    &:hover {
      background-color: rgba(0, 0, 0, 0.5);
    }
  }
  
  :deep(.el-carousel__indicator) {
    button {
      background-color: rgba(0, 0, 0, 0.3);
    }
    
    &.is-active button {
      background-color: #1a1a2e;
    }
  }
}

.banner-slide {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  cursor: pointer;
  overflow: hidden;
  
  @media (max-width: 768px) {
    flex-direction: column;
  }
}

.banner-content-left {
  flex: 0 0 45%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 60px;
  z-index: 2;
  
  @media (max-width: 768px) {
    flex: 1;
    padding: 30px 20px;
  }
}

.content-wrapper {
  max-width: 500px;
  text-align: left;
  
  @media (max-width: 768px) {
    text-align: center;
  }
}

.banner-title {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 16px;
  line-height: 1.2;

  @media (max-width: 768px) {
    font-size: 28px;
    margin-bottom: 12px;
  }
}

.banner-subtitle {
  font-size: 18px;
  margin-bottom: 0;
  line-height: 1.6;
  opacity: 0.85;

  @media (max-width: 768px) {
    font-size: 14px;
  }
}

.banner-image-right {
  flex: 0 0 55%;
  position: relative;
  overflow: hidden;
  
  @media (max-width: 768px) {
    flex: 1;
  }

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    object-position: center;
  }
}
</style>
