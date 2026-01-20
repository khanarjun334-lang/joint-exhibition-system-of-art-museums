<template>
  <div class="home-page">
    <!-- Hero 区域 -->
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">探索艺术之美</h1>
        <p class="hero-subtitle">汇聚全国优质美术馆，发现精彩展览与艺术珍品</p>
        <div class="hero-actions">
          <a-button type="primary" size="large" @click="$router.push('/exhibitions')">
            <icon-calendar /> 浏览展览
          </a-button>
          <a-button size="large" @click="$router.push('/artworks')">
            <icon-image /> 探索艺术品
          </a-button>
        </div>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-num">{{ stats.museumCount || 0 }}</span>
            <span class="stat-label">合作美术馆</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">{{ stats.exhibitionCount || 0 }}</span>
            <span class="stat-label">精彩展览</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">{{ stats.artworkCount || 0 }}</span>
            <span class="stat-label">艺术珍品</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 热门展览 -->
    <section class="section">
      <div class="section-header">
        <h2 class="section-title">
          <icon-fire /> 热门展览
        </h2>
        <a-link @click="$router.push('/exhibitions')">查看全部 <icon-right /></a-link>
      </div>
      <div class="exhibition-grid">
        <div 
          v-for="item in exhibitions" 
          :key="item.id" 
          class="exhibition-card"
          @click="$router.push(`/exhibitions/${item.id}`)"
        >
          <div class="card-cover">
            <img :src="item.coverImage || '/placeholder.jpg'" :alt="item.name" />
            <div class="card-badge">
              <a-tag :color="item.status === 2 ? 'green' : 'blue'">
                {{ item.status === 2 ? '进行中' : '即将开始' }}
              </a-tag>
            </div>
          </div>
          <div class="card-body">
            <h3 class="card-title">{{ item.name }}</h3>
            <p class="card-museum">
              <icon-location /> {{ item.museumName }}
            </p>
            <p class="card-date">
              <icon-calendar /> {{ item.startDate }} ~ {{ item.endDate }}
            </p>
          </div>
        </div>
      </div>
    </section>

    <!-- 热门艺术品 -->
    <section class="section">
      <div class="section-header">
        <h2 class="section-title">
          <icon-star /> 热门艺术品
        </h2>
        <a-link @click="$router.push('/artworks')">查看全部 <icon-right /></a-link>
      </div>
      <div class="artwork-grid">
        <div 
          v-for="item in artworks" 
          :key="item.id" 
          class="artwork-card"
          @click="$router.push(`/artworks/${item.id}`)"
        >
          <div class="card-cover">
            <img :src="item.coverImage || '/placeholder.jpg'" :alt="item.name" />
          </div>
          <div class="card-body">
            <h3 class="card-title">{{ item.name }}</h3>
            <p class="card-author">{{ item.author || '佚名' }}</p>
            <div class="card-meta">
              <span><icon-eye /> {{ item.viewCount }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 特色美术馆 -->
    <section class="section museum-section">
      <div class="section-header">
        <h2 class="section-title">
          <icon-home /> 特色美术馆
        </h2>
        <a-link @click="$router.push('/museums')">查看全部 <icon-right /></a-link>
      </div>
      <div class="museum-grid">
        <div 
          v-for="item in museums" 
          :key="item.id" 
          class="museum-card"
          @click="$router.push(`/museums/${item.id}`)"
        >
          <div class="museum-cover">
            <img :src="item.coverImage || '/placeholder.jpg'" :alt="item.name" />
          </div>
          <div class="museum-info">
            <h3>{{ item.name }}</h3>
            <p><icon-location /> {{ item.address }}</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPublishedExhibitions } from '@/api/exhibition'
import { getArtworkRanking } from '@/api/artwork'
import { getMuseumList } from '@/api/museum'
import { getDashboard } from '@/api/statistics'

const exhibitions = ref([])
const artworks = ref([])
const museums = ref([])
const stats = ref({})

onMounted(async () => {
  const [exRes, artRes, museumRes, statsRes] = await Promise.all([
    getPublishedExhibitions({ pageNum: 1, pageSize: 4 }),
    getArtworkRanking(4),
    getMuseumList({ pageNum: 1, pageSize: 3 }),
    getDashboard().catch(() => ({ data: {} }))
  ])
  exhibitions.value = exRes.data.records || []
  artworks.value = artRes.data || []
  museums.value = museumRes.data.records || []
  stats.value = statsRes.data || {}
})
</script>

<style scoped lang="scss">
.home-page {
  margin: -24px;
}

// Hero 区域
.hero-section {
  background: #1d2129;
  color: #fff;
  padding: 80px 24px;
  text-align: center;

  .hero-content {
    max-width: 800px;
    margin: 0 auto;
  }

  .hero-title {
    font-size: 48px;
    font-weight: 700;
    margin-bottom: 16px;
    letter-spacing: 2px;
  }

  .hero-subtitle {
    font-size: 18px;
    color: rgba(255, 255, 255, 0.7);
    margin-bottom: 32px;
  }

  .hero-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    margin-bottom: 48px;
  }

  .hero-stats {
    display: flex;
    justify-content: center;
    gap: 60px;

    .stat-item {
      text-align: center;

      .stat-num {
        display: block;
        font-size: 36px;
        font-weight: 700;
        color: #165dff;
      }

      .stat-label {
        font-size: 14px;
        color: rgba(255, 255, 255, 0.6);
      }
    }
  }
}

// 通用 Section
.section {
  padding: 48px 24px;
  max-width: 1400px;
  margin: 0 auto;

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;

    .section-title {
      font-size: 24px;
      font-weight: 600;
      color: #1d2129;
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }
}

// 展览卡片
.exhibition-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;

  @media (max-width: 1200px) {
    grid-template-columns: repeat(2, 1fr);
  }
}

.exhibition-card {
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

  .card-cover {
    position: relative;
    height: 180px;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.3s ease;
    }

    .card-badge {
      position: absolute;
      top: 12px;
      left: 12px;
    }
  }

  &:hover .card-cover img {
    transform: scale(1.05);
  }

  .card-body {
    padding: 16px;

    .card-title {
      font-size: 16px;
      font-weight: 600;
      color: #1d2129;
      margin-bottom: 8px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .card-museum, .card-date {
      font-size: 13px;
      color: #86909c;
      display: flex;
      align-items: center;
      gap: 4px;
      margin-bottom: 4px;
    }
  }
}

// 艺术品卡片
.artwork-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;

  @media (max-width: 1200px) {
    grid-template-columns: repeat(2, 1fr);
  }
}

.artwork-card {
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

  .card-cover {
    height: 200px;
    overflow: hidden;
    background: #f7f8fa;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.3s ease;
    }
  }

  &:hover .card-cover img {
    transform: scale(1.05);
  }

  .card-body {
    padding: 16px;

    .card-title {
      font-size: 15px;
      font-weight: 600;
      color: #1d2129;
      margin-bottom: 4px;
    }

    .card-author {
      font-size: 13px;
      color: #86909c;
      margin-bottom: 8px;
    }

    .card-meta {
      font-size: 12px;
      color: #c9cdd4;
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}

// 美术馆区域
.museum-section {
  background: #f7f8fa;
  margin: 0;
  max-width: none;
  padding: 48px calc((100% - 1400px) / 2 + 24px);
}

.museum-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;

  @media (max-width: 1200px) {
    grid-template-columns: 1fr;
  }
}

.museum-card {
  display: flex;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  &:hover {
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }

  .museum-cover {
    width: 140px;
    height: 100px;
    flex-shrink: 0;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .museum-info {
    padding: 16px;
    display: flex;
    flex-direction: column;
    justify-content: center;

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #1d2129;
      margin-bottom: 8px;
    }

    p {
      font-size: 13px;
      color: #86909c;
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}
</style>
