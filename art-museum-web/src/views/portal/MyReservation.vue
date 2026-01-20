<template>
  <div class="my-reservation-page">
    <div class="page-header">
      <h1>我的预约</h1>
      <p>管理您的展览预约记录</p>
    </div>

    <a-card class="reservation-card">
      <a-spin :loading="loading">
        <a-table :data="list" :pagination="false" :bordered="false">
          <template #columns>
            <a-table-column title="预约编号" data-index="reservationNo" />
            <a-table-column title="展览名称" data-index="exhibitionName">
              <template #cell="{ record }">
                <a-link @click="$router.push(`/exhibitions/${record.exhibitionId}`)">
                  {{ record.exhibitionName }}
                </a-link>
              </template>
            </a-table-column>
            <a-table-column title="美术馆" data-index="museumName" />
            <a-table-column title="参观日期" data-index="visitDate" />
            <a-table-column title="参观时段" data-index="visitTime">
              <template #cell="{ record }">
                {{ record.visitTime || '全天' }}
              </template>
            </a-table-column>
            <a-table-column title="参观人" data-index="visitorName" />
            <a-table-column title="人数" data-index="visitorCount" :width="80" />
            <a-table-column title="状态" :width="100">
              <template #cell="{ record }">
                <a-tag :color="getStatusColor(record.status)">{{ record.statusText }}</a-tag>
              </template>
            </a-table-column>
            <a-table-column title="操作" :width="100">
              <template #cell="{ record }">
                <a-popconfirm 
                  v-if="record.status === 1" 
                  content="确定要取消该预约吗？"
                  @ok="handleCancel(record)"
                >
                  <a-button type="text" status="danger" size="small">取消预约</a-button>
                </a-popconfirm>
                <span v-else class="text-gray">-</span>
              </template>
            </a-table-column>
          </template>
        </a-table>

        <a-empty v-if="!loading && !list.length" description="暂无预约记录" />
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
    </a-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyReservations, cancelReservation } from '@/api/reservation'
import { Message } from '@arco-design/web-vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getMyReservations({ pageNum: pageNum.value, pageSize: pageSize.value })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function handleCancel(row) {
  await cancelReservation(row.id)
  Message.success('取消成功')
  loadData()
}

function getStatusColor(status) {
  const colors = { 1: 'green', 2: 'blue', 3: 'red' }
  return colors[status] || 'gray'
}
</script>

<style scoped lang="scss">
.my-reservation-page {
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

  .reservation-card {
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  }

  .pagination-wrap {
    margin-top: 24px;
    display: flex;
    justify-content: flex-end;
  }

  .text-gray {
    color: #c9cdd4;
  }
}
</style>
