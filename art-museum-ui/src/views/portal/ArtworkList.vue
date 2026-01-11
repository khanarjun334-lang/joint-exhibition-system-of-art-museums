<template>
  <div class="artwork-list-page">
    <div class="page-header">
      <h1>艺术品鉴赏</h1>
      <p>探索艺术珍品，感受文化魅力</p>
    </div>

    <div class="filter-bar">
      <a-input-search
        v-model="queryParams.keyword"
        placeholder="搜索艺术品名称或作者"
        style="width: 320px"
        @search="handleSearch"
        @press-enter="handleSearch"
      />
    </div>

    <a-spin :loading="loading" style="width: 100%">
      <div class="artwork-grid" v-if="list.length">
        <div 
          v-for="item in list" 
          :key="item.id" 
          class="artwork-card"
          @click="$router.push(`/artworks/${item.id}`)"
        >
          <div class="card-cover">
            <img :src="item.coverImage || '/placeholder.jpg'" :alt="item.name" />
            <div class="card-overlay">
              <a-button type="primary" size="small">查看详情</a-button>
            </div>
          </div>
          <div class="card-body">
            <h3 class="card-title">{{ item.name }}</h3>
            <p class="card-author">{{ item.author || '佚名' }}</p>
            <div class="card-meta">
              <span class="category" v-if="item.categoryName">{{ item.categoryName }}</span>
              <span class="views"><icon-eye /> {{ item.viewCount }}</span>
            </div>
          </div>
        </div>
      </div>
      <a-empty v-else description="暂无艺术品" />
    </a-spin>

    <div class="pagination-wrap" v-if="total > 0">
      <a-pagination
        v-model:current="queryParams.pageNum"
        :total="total"
        :page-size="queryParams.pageSize"
        show-total
        @change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { searchArtworks } from '@/api/artwork'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const queryParams = reactive({ pageNum: 1, pageSize: 12, keyword: '' })

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await searchArtworks(queryParams)
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}
</script>

<style scoped lang="scss">
.artwork-list-page {
  .page-header {
    text-align: center;
    margin-bottom: 32px;

    h1 {
      font-size: 32px;
      font-weight: 700;
      color: #1d2129;
      margin-bottom: 8px;
    }

    p {
      font-size: 16px;
      color: #86909c;
    }
  }

  .filter-bar {
    margin-bottom: 24px;
    display: flex;
    justify-content: center;
  }

  .artwork-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 24px;

    @media (max-width: 1200px) {
      grid-template-columns: repeat(3, 1fr);
    }

    @media (max-width: 768px) {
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
      box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);

      .card-overlay {
        opacity: 1;
      }
    }

    .card-cover {
      position: relative;
      height: 240px;
      overflow: hidden;
      background: #f7f8fa;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        transition: transform 0.3s ease;
      }

      .card-overlay {
        position: absolute;
        inset: 0;
        background: rgba(0, 0, 0, 0.4);
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.3s ease;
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
        margin-bottom: 4px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .card-author {
        font-size: 14px;
        color: #86909c;
        margin-bottom: 12px;
      }

      .card-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-size: 12px;

        .category {
          background: #f2f3f5;
          color: #4e5969;
          padding: 2px 8px;
          border-radius: 4px;
        }

        .views {
          color: #c9cdd4;
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }
  }

  .pagination-wrap {
    margin-top: 40px;
    display: flex;
    justify-content: center;
  }
}
</style>
