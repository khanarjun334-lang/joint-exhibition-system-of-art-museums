<template>
  <div class="artwork-detail-page" v-if="detail">
    <!-- CMS内容渲染区域 -->
    <template v-if="cmsContent && cmsContent.published">
      <!-- 经典图文模板 -->
      <div v-if="templateCode === 'classic'" class="template-classic">
        <div class="hero-section">
          <img :src="contentData.heroImage || detail.coverImage" :alt="detail.name" class="hero-image" />
        </div>
        <div class="content-section">
          <a-breadcrumb class="breadcrumb">
            <a-breadcrumb-item @click="$router.push('/')">首页</a-breadcrumb-item>
            <a-breadcrumb-item @click="$router.push('/artworks')">艺术品</a-breadcrumb-item>
            <a-breadcrumb-item>{{ detail.name }}</a-breadcrumb-item>
          </a-breadcrumb>
          <h1 class="title">{{ detail.name }}</h1>
          <p class="subtitle" v-if="contentData.subtitle">{{ contentData.subtitle }}</p>
          <div class="meta-info">
            <span v-if="detail.author">{{ detail.author }}</span>
            <span v-if="detail.era">{{ detail.era }}</span>
            <span v-if="detail.material">{{ detail.material }}</span>
          </div>
          <a-divider />
          <div class="story" v-if="contentData.story" v-html="contentData.story"></div>
          <div class="details-gallery" v-if="contentData.details">
            <h3>作品细节</h3>
            <div class="gallery-grid">
              <img v-for="(img, idx) in parseImageList(contentData.details)" :key="idx" :src="img" />
            </div>
          </div>
          <div class="artist-intro" v-if="contentData.artistIntro || artist">
            <h3>艺术家介绍</h3>
            <div class="artist-card" v-if="artist">
              <a-avatar :size="64" :src="artist.avatar">{{ artist.name?.charAt(0) }}</a-avatar>
              <div class="artist-info">
                <div class="artist-name">{{ artist.name }} <span v-if="artist.nameEn">({{ artist.nameEn }})</span></div>
                <div class="artist-meta">{{ artist.nationality }} · {{ artist.birthYear }}-{{ artist.deathYear }} · {{ artist.artStyle }}</div>
                <p>{{ artist.biography }}</p>
              </div>
            </div>
            <div v-if="contentData.artistIntro" v-html="contentData.artistIntro"></div>
          </div>
        </div>
      </div>

      <!-- 沉浸式大图模板 -->
      <div v-else-if="templateCode === 'immersive'" class="template-immersive">
        <div class="fullscreen-hero">
          <img :src="contentData.fullImage || detail.coverImage" :alt="detail.name" />
          <div class="hero-overlay">
            <h1>{{ detail.name }}</h1>
            <p class="quote" v-if="contentData.quote">"{{ contentData.quote }}"</p>
          </div>
        </div>
        <div class="content-section">
          <div class="artwork-meta">
            <span v-if="detail.author">{{ detail.author }}</span>
            <span v-if="detail.era">{{ detail.era }}</span>
          </div>
          <p class="description">{{ detail.description }}</p>
          <div class="gallery" v-if="contentData.gallery">
            <div class="gallery-item" v-for="(img, idx) in parseImageList(contentData.gallery)" :key="idx">
              <img :src="img" />
            </div>
          </div>
          <div class="video-section" v-if="contentData.video">
            <video :src="contentData.video" controls></video>
          </div>
        </div>
      </div>

      <!-- 时间线模板 -->
      <div v-else-if="templateCode === 'timeline'" class="template-timeline">
        <div class="cover-section">
          <img :src="contentData.coverImage || detail.coverImage" :alt="detail.name" />
          <div class="cover-info">
            <h1>{{ detail.name }}</h1>
            <p>{{ detail.author }} · {{ detail.era }}</p>
          </div>
        </div>
        <div class="content-section">
          <div class="background" v-if="contentData.background">
            <h3>创作背景</h3>
            <div v-html="contentData.background"></div>
          </div>
          <div class="timeline-wrapper" v-if="contentData.timeline">
            <h3>创作历程</h3>
            <a-timeline>
              <a-timeline-item v-for="(item, idx) in parseTimeline(contentData.timeline)" :key="idx">
                <template #dot><div class="timeline-dot"></div></template>
                <div class="timeline-content">
                  <div class="time">{{ item.time }}</div>
                  <div class="title">{{ item.title }}</div>
                  <div class="desc">{{ item.desc }}</div>
                </div>
              </a-timeline-item>
            </a-timeline>
          </div>
        </div>
      </div>

      <!-- 图文叙事模板 -->
      <div v-else-if="templateCode === 'narrative'" class="template-narrative">
        <div class="narrative-header">
          <h1>{{ detail.name }}</h1>
          <p class="meta">{{ detail.author }} · {{ detail.era }}</p>
        </div>
        <div class="sections" v-if="contentData.sections">
          <div class="section-item" v-for="(section, idx) in parseSections(contentData.sections)" :key="idx" :class="{ reverse: idx % 2 === 1 }">
            <div class="section-image" v-if="section.image">
              <img :src="section.image" />
            </div>
            <div class="section-content">
              <h3>{{ section.title }}</h3>
              <p>{{ section.content }}</p>
            </div>
          </div>
        </div>
        <div class="conclusion" v-if="contentData.conclusion">
          <a-divider />
          <div v-html="contentData.conclusion"></div>
        </div>
      </div>

      <!-- 简约展示模板 -->
      <div v-else-if="templateCode === 'minimal'" class="template-minimal">
        <div class="minimal-layout">
          <div class="image-side">
            <img :src="contentData.mainImage || detail.coverImage" :alt="detail.name" />
          </div>
          <div class="info-side">
            <h1>{{ detail.name }}</h1>
            <div class="meta">
              <p v-if="detail.author">{{ detail.author }}</p>
              <p v-if="detail.era">{{ detail.era }}</p>
              <p v-if="detail.material">{{ detail.material }}</p>
            </div>
            <a-divider />
            <p class="description">{{ contentData.description || detail.description }}</p>
          </div>
        </div>
      </div>

      <!-- 默认渲染 -->
      <div v-else class="template-default">
        <DefaultArtworkView :detail="detail" :artist="artist" />
      </div>
    </template>

    <!-- 无CMS内容时的默认展示 -->
    <template v-else>
      <DefaultArtworkView :detail="detail" :artist="artist" />
    </template>

    <!-- 底部操作栏 -->
    <div class="bottom-actions">
      <a-button @click="$router.back()"><icon-left /> 返回</a-button>
      <a-button type="primary" v-if="detail.museumId" @click="$router.push(`/museums/${detail.museumId}`)">
        <icon-home /> 查看美术馆并预约
      </a-button>
    </div>
  </div>
  <a-spin v-else :loading="true" style="width: 100%; padding: 100px 0" />
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { getArtworkById } from '@/api/artwork'
import { getContentByArtworkId } from '@/api/artworkContent'
import { getTemplateById } from '@/api/template'
import { getArtistById } from '@/api/artist'
import DefaultArtworkView from './components/DefaultArtworkView.vue'

const route = useRoute()
const detail = ref(null)
const cmsContent = ref(null)
const template = ref(null)
const artist = ref(null)
const contentData = ref({})

const templateCode = computed(() => template.value?.code || '')

onMounted(async () => {
  const res = await getArtworkById(route.params.id)
  detail.value = res.data
  
  console.log('=== CMS Debug Info ===')
  console.log('Artwork ID:', route.params.id)
  console.log('Artwork Detail:', detail.value)

  try {
    const contentRes = await getContentByArtworkId(route.params.id)
    console.log('CMS Content Response:', contentRes)
    console.log('CMS Content Data:', contentRes.data)
    
    if (contentRes.data) {
      cmsContent.value = contentRes.data
      console.log('Published Status:', contentRes.data.published)
      console.log('Template ID:', contentRes.data.templateId)
      
      try {
        contentData.value = JSON.parse(contentRes.data.contentData || '{}')
        console.log('Parsed Content Data:', contentData.value)
      } catch (e) {
        console.error('Failed to parse contentData:', e)
        contentData.value = {}
      }
      if (contentRes.data.templateId) {
        const tplRes = await getTemplateById(contentRes.data.templateId)
        template.value = tplRes.data
        console.log('Template:', template.value)
      }
      if (contentRes.data.artistId) {
        const artistRes = await getArtistById(contentRes.data.artistId)
        artist.value = artistRes.data
        console.log('Artist:', artist.value)
      }
    } else {
      console.log('No CMS content data returned')
    }
  } catch (e) {
    console.error('Error loading CMS content:', e)
  }
  console.log('=== End CMS Debug ===')
})

function parseImageList(data) {
  if (!data) return []
  if (typeof data === 'string') {
    return data.split('\n').filter(s => s.trim())
  }
  return Array.isArray(data) ? data : []
}

function parseTimeline(data) {
  if (!data) return []
  try {
    return typeof data === 'string' ? JSON.parse(data) : data
  } catch (e) {
    return []
  }
}

function parseSections(data) {
  if (!data) return []
  try {
    return typeof data === 'string' ? JSON.parse(data) : data
  } catch (e) {
    return []
  }
}
</script>

<style scoped lang="scss">
.artwork-detail-page {
  min-height: 100vh;
}

.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 16px 40px;
  display: flex;
  justify-content: space-between;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.06);
  z-index: 100;
}

/* 经典图文模板 */
.template-classic {
  .hero-section {
    .hero-image {
      width: 100%;
      max-height: 500px;
      object-fit: cover;
    }
  }
  .content-section {
    max-width: 900px;
    margin: 0 auto;
    padding: 40px 20px 100px;
    .breadcrumb { margin-bottom: 20px; }
    .title { font-size: 36px; font-weight: 700; color: #1d2129; margin-bottom: 8px; }
    .subtitle { font-size: 18px; color: #86909c; margin-bottom: 16px; }
    .meta-info { display: flex; gap: 16px; color: #4e5969; font-size: 14px; }
    .story { line-height: 1.8; color: #4e5969; margin: 24px 0; }
    .details-gallery {
      h3 { font-size: 18px; margin-bottom: 16px; }
      .gallery-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
      img { width: 100%; border-radius: 8px; }
    }
    .artist-intro {
      margin-top: 40px;
      h3 { font-size: 18px; margin-bottom: 16px; }
      .artist-card { display: flex; gap: 16px; padding: 20px; background: #f7f8fa; border-radius: 12px; margin-bottom: 16px; }
      .artist-info { flex: 1; }
      .artist-name { font-size: 18px; font-weight: 600; }
      .artist-meta { font-size: 13px; color: #86909c; margin: 4px 0 8px; }
    }
  }
}

/* 沉浸式大图模板 */
.template-immersive {
  .fullscreen-hero {
    position: relative;
    height: 80vh;
    img { width: 100%; height: 100%; object-fit: cover; }
    .hero-overlay {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      padding: 60px 40px;
      background: linear-gradient(transparent, rgba(0,0,0,0.7));
      color: #fff;
      h1 { font-size: 48px; font-weight: 700; }
      .quote { font-size: 20px; font-style: italic; margin-top: 12px; opacity: 0.9; }
    }
  }
  .content-section {
    max-width: 1000px;
    margin: 0 auto;
    padding: 40px 20px 100px;
    .artwork-meta { display: flex; gap: 16px; color: #86909c; margin-bottom: 16px; }
    .description { font-size: 16px; line-height: 1.8; color: #4e5969; }
    .gallery { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; margin-top: 32px; }
    .gallery-item img { width: 100%; border-radius: 8px; }
    .video-section { margin-top: 32px; video { width: 100%; border-radius: 8px; } }
  }
}

/* 时间线模板 */
.template-timeline {
  .cover-section {
    position: relative;
    height: 400px;
    img { width: 100%; height: 100%; object-fit: cover; }
    .cover-info {
      position: absolute;
      bottom: 40px;
      left: 40px;
      color: #fff;
      text-shadow: 0 2px 4px rgba(0,0,0,0.3);
      h1 { font-size: 36px; }
    }
  }
  .content-section {
    max-width: 800px;
    margin: 0 auto;
    padding: 40px 20px 100px;
    h3 { font-size: 20px; margin-bottom: 20px; }
    .background { margin-bottom: 40px; line-height: 1.8; }
    .timeline-wrapper {
      .timeline-dot { width: 12px; height: 12px; background: #165dff; border-radius: 50%; }
      .timeline-content { padding-left: 8px; }
      .time { font-size: 14px; color: #165dff; font-weight: 600; }
      .title { font-size: 16px; font-weight: 500; margin: 4px 0; }
      .desc { color: #86909c; }
    }
  }
}

/* 图文叙事模板 */
.template-narrative {
  .narrative-header {
    text-align: center;
    padding: 60px 20px;
    background: #f7f8fa;
    h1 { font-size: 36px; }
    .meta { color: #86909c; margin-top: 12px; }
  }
  .sections {
    max-width: 1100px;
    margin: 0 auto;
    padding: 40px 20px;
    .section-item {
      display: flex;
      gap: 40px;
      margin-bottom: 60px;
      align-items: center;
      &.reverse { flex-direction: row-reverse; }
      .section-image { flex: 1; img { width: 100%; border-radius: 12px; } }
      .section-content { flex: 1; h3 { font-size: 24px; margin-bottom: 16px; } p { line-height: 1.8; color: #4e5969; } }
    }
  }
  .conclusion { max-width: 800px; margin: 0 auto; padding: 0 20px 100px; line-height: 1.8; }
}

/* 简约展示模板 */
.template-minimal {
  .minimal-layout {
    display: flex;
    min-height: calc(100vh - 80px);
    .image-side { flex: 1; background: #f7f8fa; display: flex; align-items: center; justify-content: center; padding: 40px; img { max-width: 100%; max-height: 80vh; object-fit: contain; } }
    .info-side { flex: 1; padding: 60px 40px 100px; display: flex; flex-direction: column; justify-content: center; h1 { font-size: 32px; margin-bottom: 24px; } .meta { color: #86909c; p { margin: 4px 0; } } .description { line-height: 1.8; color: #4e5969; } }
  }
}
</style>
