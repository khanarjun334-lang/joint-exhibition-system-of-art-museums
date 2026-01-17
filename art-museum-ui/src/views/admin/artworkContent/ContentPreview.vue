<template>
  <div class="content-preview" :class="'template-' + templateCode">
    <!-- 经典图文模板预览 -->
    <template v-if="templateCode === 'classic'">
      <div class="preview-classic">
        <div class="hero-section">
          <img :src="data.heroImage || artwork?.coverImage || '/placeholder.jpg'" class="hero-image" />
        </div>
        <div class="content-section">
          <h1 class="title">{{ artwork?.name || '作品名称' }}</h1>
          <p class="subtitle" v-if="data.subtitle">{{ data.subtitle }}</p>
          <div class="meta-info">
            <span v-if="artwork?.author">{{ artwork.author }}</span>
            <span v-if="artwork?.era">{{ artwork.era }}</span>
          </div>
          <el-divider />
          <div class="story" v-if="data.story" v-html="data.story"></div>
          <div class="details-gallery" v-if="data.details">
            <h3>作品细节</h3>
            <div class="gallery-grid">
              <img v-for="(img, idx) in parseImageList(data.details)" :key="idx" :src="img" />
            </div>
          </div>
          <div class="artist-intro" v-if="data.artistIntro || artist">
            <h3>艺术家介绍</h3>
            <div class="artist-card" v-if="artist">
              <el-avatar :size="48" :src="artist.avatar">{{ artist.name?.charAt(0) }}</el-avatar>
              <div class="artist-info">
                <div class="artist-name">{{ artist.name }}</div>
                <div class="artist-meta">{{ artist.nationality }} · {{ artist.artStyle }}</div>
              </div>
            </div>
            <div v-if="data.artistIntro" v-html="data.artistIntro"></div>
          </div>
        </div>
      </div>
    </template>

    <!-- 沉浸式大图模板预览 -->
    <template v-else-if="templateCode === 'immersive'">
      <div class="preview-immersive">
        <div class="fullscreen-hero">
          <img :src="data.fullImage || artwork?.coverImage || '/placeholder.jpg'" />
          <div class="hero-overlay">
            <h1>{{ artwork?.name || '作品名称' }}</h1>
            <p class="quote" v-if="data.quote">"{{ data.quote }}"</p>
          </div>
        </div>
        <div class="content-section">
          <p class="description">{{ artwork?.description }}</p>
          <div class="gallery" v-if="data.gallery">
            <img v-for="(img, idx) in parseImageList(data.gallery)" :key="idx" :src="img" />
          </div>
        </div>
      </div>
    </template>

    <!-- 时间线模板预览 -->
    <template v-else-if="templateCode === 'timeline'">
      <div class="preview-timeline">
        <div class="cover-section">
          <img :src="data.coverImage || artwork?.coverImage || '/placeholder.jpg'" />
          <div class="cover-info">
            <h1>{{ artwork?.name || '作品名称' }}</h1>
            <p>{{ artwork?.author }} · {{ artwork?.era }}</p>
          </div>
        </div>
        <div class="content-section">
          <div class="background" v-if="data.background">
            <h3>创作背景</h3>
            <div v-html="data.background"></div>
          </div>
          <div class="timeline-wrapper" v-if="data.timeline">
            <h3>创作历程</h3>
            <el-timeline>
              <el-timeline-item v-for="(item, idx) in parseTimeline(data.timeline)" :key="idx" :timestamp="item.time" placement="top">
                <h4>{{ item.title }}</h4>
                <p>{{ item.desc }}</p>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
      </div>
    </template>

    <!-- 图文叙事模板预览 -->
    <template v-else-if="templateCode === 'narrative'">
      <div class="preview-narrative">
        <div class="narrative-header">
          <h1>{{ artwork?.name || '作品名称' }}</h1>
          <p class="meta">{{ artwork?.author }} · {{ artwork?.era }}</p>
        </div>
        <div class="sections" v-if="data.sections">
          <div class="section-item" v-for="(section, idx) in parseSections(data.sections)" :key="idx" :class="{ reverse: idx % 2 === 1 }">
            <div class="section-image" v-if="section.image">
              <img :src="section.image" />
            </div>
            <div class="section-content">
              <h3>{{ section.title }}</h3>
              <p>{{ section.content }}</p>
            </div>
          </div>
        </div>
        <div class="conclusion" v-if="data.conclusion">
          <el-divider />
          <div v-html="data.conclusion"></div>
        </div>
      </div>
    </template>

    <!-- 简约展示模板预览 -->
    <template v-else-if="templateCode === 'minimal'">
      <div class="preview-minimal">
        <div class="minimal-layout">
          <div class="image-side">
            <img :src="data.mainImage || artwork?.coverImage || '/placeholder.jpg'" />
          </div>
          <div class="info-side">
            <h1>{{ artwork?.name || '作品名称' }}</h1>
            <div class="meta">
              <p v-if="artwork?.author">{{ artwork.author }}</p>
              <p v-if="artwork?.era">{{ artwork.era }}</p>
            </div>
            <el-divider />
            <p class="description">{{ data.description || artwork?.description }}</p>
          </div>
        </div>
      </div>
    </template>

    <!-- 默认/未选择模板 -->
    <template v-else>
      <div class="preview-empty">
        <el-empty description="请选择模板后预览" />
      </div>
    </template>
  </div>
</template>

<script setup>
const props = defineProps({
  templateCode: { type: String, default: '' },
  data: { type: Object, default: () => ({}) },
  artwork: { type: Object, default: null },
  artist: { type: Object, default: null }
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
.content-preview {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  min-height: 400px;
}

.preview-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 400px;
}

/* 经典模板预览 */
.preview-classic {
  .hero-section {
    .hero-image { width: 100%; max-height: 200px; object-fit: contain; background: #fafafa; }
  }
  .content-section {
    padding: 20px;
    .title { font-size: 24px; font-weight: 700; margin-bottom: 8px; }
    .subtitle { color: #86909c; margin-bottom: 12px; }
    .meta-info { display: flex; gap: 12px; color: #4e5969; font-size: 13px; }
    .story { line-height: 1.6; color: #4e5969; margin: 16px 0; font-size: 13px; }
    .details-gallery {
      h3 { font-size: 14px; margin-bottom: 8px; }
      .gallery-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; }
      img { width: 100%; height: auto; max-height: 120px; object-fit: contain; border-radius: 4px; border: 1px solid #e4e7ed; background: #fafafa; }
    }
    .artist-intro {
      margin-top: 16px;
      h3 { font-size: 14px; margin-bottom: 8px; }
      .artist-card { display: flex; gap: 12px; padding: 12px; background: #f5f7fa; border-radius: 8px; }
      .artist-name { font-weight: 500; font-size: 14px; }
      .artist-meta { font-size: 12px; color: #86909c; }
    }
  }
}

/* 沉浸式模板预览 */
.preview-immersive {
  .fullscreen-hero {
    position: relative;
    height: 200px;
    background: #fafafa;
    img { width: 100%; height: 100%; object-fit: contain; }
    .hero-overlay {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      padding: 20px;
      background: linear-gradient(transparent, rgba(0,0,0,0.7));
      color: #fff;
      h1 { font-size: 20px; }
      .quote { font-size: 12px; font-style: italic; margin-top: 4px; }
    }
  }
  .content-section {
    padding: 16px;
    .description { font-size: 13px; line-height: 1.6; color: #4e5969; }
    .gallery { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; margin-top: 12px; }
    .gallery img { width: 100%; height: auto; max-height: 100px; object-fit: contain; border-radius: 4px; background: #fafafa; border: 1px solid #e4e7ed; }
  }
}

/* 时间线模板预览 */
.preview-timeline {
  .cover-section {
    position: relative;
    height: 150px;
    background: #fafafa;
    img { width: 100%; height: 100%; object-fit: contain; }
    .cover-info {
      position: absolute;
      bottom: 16px;
      left: 16px;
      color: #fff;
      text-shadow: 0 1px 2px rgba(0,0,0,0.3);
      h1 { font-size: 18px; }
      p { font-size: 12px; }
    }
  }
  .content-section {
    padding: 16px;
    h3 { font-size: 14px; margin-bottom: 12px; }
    .background { margin-bottom: 16px; font-size: 13px; line-height: 1.6; }
    .timeline-wrapper {
      h4 { font-size: 13px; margin: 0; }
      p { font-size: 12px; color: #86909c; margin: 4px 0 0; }
    }
  }
}

/* 叙事模板预览 */
.preview-narrative {
  .narrative-header {
    text-align: center;
    padding: 24px 16px;
    background: #f5f7fa;
    h1 { font-size: 20px; }
    .meta { color: #86909c; font-size: 13px; margin-top: 8px; }
  }
  .sections {
    padding: 16px;
    .section-item {
      display: flex;
      gap: 16px;
      margin-bottom: 20px;
      &.reverse { flex-direction: row-reverse; }
      .section-image { flex: 1; img { width: 100%; height: auto; max-height: 120px; object-fit: contain; border-radius: 8px; background: #fafafa; border: 1px solid #e4e7ed; } }
      .section-content { flex: 1; h3 { font-size: 14px; margin-bottom: 8px; } p { font-size: 12px; line-height: 1.5; color: #4e5969; } }
    }
  }
  .conclusion { padding: 0 16px 16px; font-size: 13px; line-height: 1.6; }
}

/* 简约模板预览 */
.preview-minimal {
  .minimal-layout {
    display: flex;
    min-height: 300px;
    .image-side { flex: 1; background: #f5f7fa; display: flex; align-items: center; justify-content: center; padding: 16px; img { max-width: 100%; max-height: 200px; object-fit: contain; } }
    .info-side { flex: 1; padding: 20px; display: flex; flex-direction: column; justify-content: center; h1 { font-size: 18px; margin-bottom: 12px; } .meta { color: #86909c; font-size: 12px; p { margin: 2px 0; } } .description { font-size: 13px; line-height: 1.6; color: #4e5969; } }
  }
}
</style>
