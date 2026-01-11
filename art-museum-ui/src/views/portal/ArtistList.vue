<template>
  <div class="artist-list-page">
    <div class="page-header">
      <h1>艺术家</h1>
      <p>探索艺术大师的创作世界</p>
    </div>

    <div class="filter-section">
      <a-input-search v-model="keyword" placeholder="搜索艺术家" allow-clear @search="handleSearch" style="width: 300px" />
    </div>

    <a-spin :loading="loading" style="width: 100%">
      <div class="artist-grid">
        <div v-for="artist in artists" :key="artist.id" class="artist-card" @click="goDetail(artist.id)">
          <div class="avatar-section">
            <a-avatar :size="100" :image-url="artist.avatar">
              <span v-if="!artist.avatar">{{ artist.name?.charAt(0) }}</span>
            </a-avatar>
          </div>
          <div class="info-section">
            <h3 class="name">{{ artist.name }}</h3>
            <p class="meta">
              <span v-if="artist.nationality">{{ artist.nationality }}</span>
              <span v-if="artist.birthYear && artist.deathYear">{{ artist.birthYear }} - {{ artist.deathYear }}</span>
              <span v-else-if="artist.birthYear">{{ artist.birthYear }} 至今</span>
            </p>
            <p class="style" v-if="artist.artStyle">{{ artist.artStyle }}</p>
            <p class="bio">{{ truncate(artist.biography, 80) }}</p>
          </div>
        </div>
      </div>

      <a-empty v-if="!loading && artists.length === 0" description="暂无艺术家" />

      <div class="pagination-wrap" v-if="total > pageSize">
        <a-pagination :total="total" :current="pageNum" :page-size="pageSize" @change="handlePageChange" show-total />
      </div>
    </a-spin>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getArtistList } from '@/api/artist'

const router = useRouter()
const loading = ref(false)
const artists = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const keyword = ref('')

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getArtistList({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value })
    artists.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handlePageChange(page) {
  pageNum.value = page
  loadData()
}

function goDetail(id) {
  router.push(`/artists/${id}`)
}

function truncate(str, len) {
  if (!str) return ''
  return str.length > len ? str.slice(0, len) + '...' : str
}
</script>

<style scoped lang="scss">
.artist-list-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 40px;
  h1 { font-size: 32px; font-weight: 600; color: #1d2129; margin-bottom: 8px; }
  p { color: #86909c; font-size: 16px; }
}

.filter-section {
  display: flex;
  justify-content: center;
  margin-bottom: 32px;
}

.artist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.artist-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #e5e6eb;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  }

  .avatar-section {
    display: flex;
    justify-content: center;
    margin-bottom: 16px;
  }

  .info-section {
    text-align: center;

    .name {
      font-size: 18px;
      font-weight: 600;
      color: #1d2129;
      margin-bottom: 8px;
    }

    .meta {
      font-size: 13px;
      color: #86909c;
      margin-bottom: 8px;
      span { margin: 0 4px; }
    }

    .style {
      display: inline-block;
      padding: 4px 12px;
      background: #f2f3f5;
      border-radius: 12px;
      font-size: 12px;
      color: #4e5969;
      margin-bottom: 12px;
    }

    .bio {
      font-size: 14px;
      color: #4e5969;
      line-height: 1.6;
    }
  }
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}
</style>
