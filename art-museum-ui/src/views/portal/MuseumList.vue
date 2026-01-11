<template>
  <div class="museum-list-page">
    <div class="page-header">
      <h1>美术馆</h1>
      <p>探索全国优质美术馆，发现艺术之旅</p>
    </div>

    <a-spin :loading="loading" style="width: 100%">
      <div class="museum-grid" v-if="list.length">
        <div 
          v-for="item in list" 
          :key="item.id" 
          class="museum-card"
          @click="$router.push(`/museums/${item.id}`)"
        >
          <div class="card-cover">
            <img :src="item.coverImage || '/placeholder.jpg'" :alt="item.name" />
            <div class="card-status">
              <a-tag :color="item.status === 1 ? 'green' : 'gray'">
                {{ item.status === 1 ? '开放中' : '已关闭' }}
              </a-tag>
            </div>
          </div>
          <div class="card-body">
            <h3 class="card-title">{{ item.name }}</h3>
            <div class="card-info">
              <p><icon-location /> {{ item.address || '暂无地址' }}</p>
              <p><icon-phone /> {{ item.phone || '暂无电话' }}</p>
              <p><icon-clock-circle /> {{ item.openTime || '暂无开放时间' }}</p>
            </div>
            <a-button type="text" long>
              查看详情 <icon-right />
            </a-button>
          </div>
        </div>
      </div>
      <a-empty v-else description="暂无美术馆" />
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
import { getMuseumList } from '@/api/museum'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(6)
const loading = ref(false)

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getMuseumList({ pageNum: pageNum.value, pageSize: pageSize.value })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.museum-list-page {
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

  .museum-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 24px;

    @media (max-width: 1200px) {
      grid-template-columns: repeat(2, 1fr);
    }

    @media (max-width: 768px) {
      grid-template-columns: 1fr;
    }
  }

  .museum-card {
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

      .card-status {
        position: absolute;
        top: 12px;
        right: 12px;
      }
    }

    &:hover .card-cover img {
      transform: scale(1.05);
    }

    .card-body {
      padding: 20px;

      .card-title {
        font-size: 20px;
        font-weight: 600;
        color: #1d2129;
        margin-bottom: 16px;
      }

      .card-info {
        margin-bottom: 16px;

        p {
          font-size: 14px;
          color: #86909c;
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 8px;

          &:last-child {
            margin-bottom: 0;
          }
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
