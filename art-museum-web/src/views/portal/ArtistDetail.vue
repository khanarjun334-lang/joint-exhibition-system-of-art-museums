<template>
  <div class="artist-detail-page">
    <a-spin :loading="loading" style="width: 100%">
      <template v-if="artist">
        <div class="artist-header">
          <div class="avatar-wrap">
            <a-avatar :size="140" :image-url="artist.avatar">
              <span v-if="!artist.avatar">{{ artist.name?.charAt(0) }}</span>
            </a-avatar>
          </div>
          <div class="header-info">
            <h1>{{ artist.name }}</h1>
            <div class="meta-row">
              <span v-if="artist.nationality"><icon-location /> {{ artist.nationality }}</span>
              <span v-if="artist.birthYear">
                <icon-calendar />
                {{ artist.birthYear }}{{ artist.deathYear ? ' - ' + artist.deathYear : ' 至今' }}
              </span>
            </div>
            <div class="style-tag" v-if="artist.artStyle">{{ artist.artStyle }}</div>
          </div>
        </div>

        <div class="content-section">
          <div class="section-block" v-if="artist.biography">
            <h2>艺术家简介</h2>
            <div class="bio-content" v-html="formatBio(artist.biography)"></div>
          </div>

          <div class="section-block" v-if="artworks.length > 0">
            <h2>代表作品</h2>
            <div class="artwork-grid">
              <div v-for="artwork in artworks" :key="artwork.id" class="artwork-item" @click="goArtwork(artwork.id)">
                <div class="artwork-cover">
                  <img :src="artwork.coverImage || '/placeholder.jpg'" :alt="artwork.name" />
                </div>
                <div class="artwork-info">
                  <h4>{{ artwork.name }}</h4>
                  <p>{{ artwork.era }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </template>

      <a-empty v-if="!loading && !artist" description="艺术家不存在" />
    </a-spin>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getArtistById } from '@/api/artist'
import { getArtworkList } from '@/api/artwork'
import { IconLocation, IconCalendar } from '@arco-design/web-vue/es/icon'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const artist = ref(null)
const artworks = ref([])

onMounted(async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getArtistById(id)
    artist.value = res.data

    // 获取该艺术家的作品
    if (artist.value) {
      const artRes = await getArtworkList({ pageNum: 1, pageSize: 20, author: artist.value.name })
      artworks.value = artRes.data.records || []
    }
  } finally {
    loading.value = false
  }
})

function formatBio(text) {
  if (!text) return ''
  return text.replace(/\n/g, '<br/>')
}

function goArtwork(id) {
  router.push(`/artworks/${id}`)
}
</script>

<style scoped lang="scss">
.artist-detail-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px 20px;
}

.artist-header {
  display: flex;
  gap: 32px;
  padding: 32px;
  background: #fff;
  border-radius: 16px;
  margin-bottom: 32px;

  .avatar-wrap {
    flex-shrink: 0;
  }

  .header-info {
    flex: 1;

    h1 {
      font-size: 28px;
      font-weight: 600;
      color: #1d2129;
      margin-bottom: 12px;
    }

    .meta-row {
      display: flex;
      gap: 20px;
      color: #86909c;
      font-size: 14px;
      margin-bottom: 16px;

      span {
        display: flex;
        align-items: center;
        gap: 6px;
      }
    }

    .style-tag {
      display: inline-block;
      padding: 6px 16px;
      background: #f2f3f5;
      border-radius: 16px;
      font-size: 14px;
      color: #4e5969;
    }
  }
}

.content-section {
  .section-block {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    margin-bottom: 24px;

    h2 {
      font-size: 18px;
      font-weight: 600;
      color: #1d2129;
      margin-bottom: 16px;
      padding-bottom: 12px;
      border-bottom: 1px solid #e5e6eb;
    }

    .bio-content {
      font-size: 15px;
      line-height: 1.8;
      color: #4e5969;
    }
  }
}

.artwork-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.artwork-item {
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
  background: #f7f8fa;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
  }

  .artwork-cover {
    aspect-ratio: 4/3;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .artwork-info {
    padding: 12px;

    h4 {
      font-size: 14px;
      font-weight: 500;
      color: #1d2129;
      margin-bottom: 4px;
    }

    p {
      font-size: 12px;
      color: #86909c;
    }
  }
}
</style>
