<template>
  <div class="exhibition-list-page">
    <div class="page-header">
      <h1>展览列表</h1>
      <p>发现精彩展览，预约参观体验</p>
    </div>

    <div class="filter-bar">
      <a-input-search
        v-model="keyword"
        placeholder="搜索展览名称"
        style="width: 300px"
        @search="handleSearch"
        @press-enter="handleSearch"
      />
    </div>

    <a-spin :loading="loading" style="width: 100%">
      <div class="exhibition-grid" v-if="list.length">
        <div 
          v-for="item in list" 
          :key="item.id" 
          class="exhibition-card"
          @click="$router.push(`/exhibitions/${item.id}`)"
        >
          <div class="card-cover">
            <img :src="item.coverImage || '/placeholder.jpg'" :alt="item.name" />
            <div class="card-badge">
              <a-tag :color="getStatusColor(item.status)">{{ item.statusText }}</a-tag>
            </div>
          </div>
          <div class="card-body">
            <h3 class="card-title">{{ item.name }}</h3>
            <div class="card-info">
              <p><icon-location /> {{ item.museumName }}</p>
              <p><icon-calendar /> {{ item.startDate }} ~ {{ item.endDate }}</p>
              <p v-if="item.ticketPrice"><icon-bookmark /> ¥{{ item.ticketPrice }}</p>
              <p v-else><icon-bookmark /> 免费</p>
            </div>
            <a-button type="primary" long @click.stop="$router.push(`/exhibitions/${item.id}`)">
              查看详情
            </a-button>
          </div>
        </div>
      </div>
      <a-empty v-else description="暂无展览" />
    </a-spin>

    <div class="pagination-wrap" v-if="total > 0">
      <a-pagination
        v-model:current="pageNum"
        :total="total"
        :page-size="pageSize"
        show-total
        @change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPublishedExhibitions } from '@/api/exhibition'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(8)
const loading = ref(false)
const keyword = ref('')

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getPublishedExhibitions({ 
      pageNum: pageNum.value, 
      pageSize: pageSize.value,
      keyword: keyword.value 
    })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function getStatusColor(status) {
  const colors = { 0: 'gray', 1: 'blue', 2: 'green', 3: 'red' }
  return colors[status] || 'gray'
}
</script>

<style scoped lang="scss">
.exhibition-list-page {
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

  .exhibition-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 24px;

    @media (max-width: 1200px) {
      grid-template-columns: repeat(2, 1fr);
    }

    @media (max-width: 768px) {
      grid-template-columns: 1fr;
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
      box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);
    }

    .card-cover {
      position: relative;
      height: 200px;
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
      padding: 20px;

      .card-title {
        font-size: 18px;
        font-weight: 600;
        color: #1d2129;
        margin-bottom: 12px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .card-info {
        margin-bottom: 16px;

        p {
          font-size: 14px;
          color: #86909c;
          display: flex;
          align-items: center;
          gap: 6px;
          margin-bottom: 6px;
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
