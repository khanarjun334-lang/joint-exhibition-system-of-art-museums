<template>
  <div class="exhibition-detail-page" v-if="detail">
    <!-- 展览头部 -->
    <div class="detail-header">
      <div class="header-cover">
        <img :src="detail.coverImage || '/placeholder.jpg'" :alt="detail.name" />
      </div>
      <div class="header-info">
        <a-tag :color="getStatusColor(detail.status)" size="large">{{ detail.statusText }}</a-tag>
        <h1>{{ detail.name }}</h1>
        <div class="info-items">
          <div class="info-item">
            <icon-location :size="18" />
            <span>{{ detail.museumName }}</span>
          </div>
          <div class="info-item">
            <icon-calendar :size="18" />
            <span>{{ detail.startDate }} ~ {{ detail.endDate }}</span>
          </div>
          <div class="info-item">
            <icon-user-group :size="18" />
            <span>每日限额 {{ detail.dailyLimit }} 人</span>
          </div>
          <div class="info-item price">
            <icon-bookmark :size="18" />
            <span v-if="detail.ticketPrice">¥{{ detail.ticketPrice }}</span>
            <span v-else>免费参观</span>
          </div>
        </div>
      </div>
    </div>

    <div class="detail-content">
      <a-row :gutter="24">
        <!-- 左侧内容 -->
        <a-col :span="16">
          <!-- 展览介绍 -->
          <a-card class="content-card" v-if="detail.description">
            <template #title>
              <icon-file /> 展览介绍
            </template>
            <p class="description">{{ detail.description }}</p>
          </a-card>

          <!-- 开放时间 -->
          <a-card class="content-card">
            <template #title>
              <icon-clock-circle /> 开放时间
            </template>
            <div class="info-section">
              <div class="info-row">
                <span class="info-label">开放时间：</span>
                <span class="info-value">{{ detail.dailyOpenTime || '未设置' }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">休息日：</span>
                <span class="info-value">{{ detail.closedDays || '全周开放' }}</span>
              </div>
            </div>
          </a-card>

          <!-- 策展人 -->
          <a-card class="content-card" v-if="detail.curator">
            <template #title>
              <icon-user /> 策展人
            </template>
            <div class="info-section">
              <div class="curator-name">{{ detail.curator }}</div>
              <p class="curator-note" v-if="detail.curatorNote">{{ detail.curatorNote }}</p>
            </div>
          </a-card>

          <!-- 展览主题 -->
          <a-card class="content-card" v-if="detail.theme">
            <template #title>
              <icon-tags /> 展览主题
            </template>
            <p class="description">{{ detail.theme }}</p>
          </a-card>

          <!-- 展览亮点 -->
          <a-card class="content-card" v-if="detail.highlights">
            <template #title>
              <icon-star /> 展览亮点
            </template>
            <p class="description">{{ detail.highlights }}</p>
          </a-card>

          <!-- 参观须知 -->
          <a-card class="content-card" v-if="detail.visitNotice">
            <template #title>
              <icon-info-circle /> 参观须知
            </template>
            <p class="description">{{ detail.visitNotice }}</p>
          </a-card>

          <!-- 展出艺术品 -->
          <a-card class="content-card" v-if="detail.artworks?.length">
            <template #title>
              <icon-image /> 展出艺术品 ({{ detail.artworks.length }})
            </template>
            <div class="artwork-grid">
              <div 
                v-for="art in detail.artworks" 
                :key="art.id" 
                class="artwork-item"
                @click="$router.push(`/artworks/${art.id}`)"
              >
                <div class="artwork-cover">
                  <img :src="art.coverImage || '/placeholder.jpg'" :alt="art.name" />
                </div>
                <div class="artwork-name">{{ art.name }}</div>
                <div class="artwork-author">{{ art.author || '佚名' }}</div>
              </div>
            </div>
          </a-card>
        </a-col>

        <!-- 右侧预约 -->
        <a-col :span="8">
          <a-card class="reservation-card">
            <template #title>
              <icon-calendar-clock /> 预约参观
            </template>
            <template v-if="detail.status === 1 || detail.status === 2">
              <a-form :model="reserveForm" :rules="rules" ref="formRef" layout="vertical">
                <a-form-item field="visitDate" label="参观日期">
                  <a-date-picker 
                    v-model="reserveForm.visitDate" 
                    style="width: 100%"
                    :disabled-date="disabledDate"
                  />
                </a-form-item>
                <a-form-item field="visitTime" label="参观时段">
                  <a-select 
                    v-model="reserveForm.visitTime" 
                    placeholder="请先选择日期"
                    :loading="loadingSlots"
                    :disabled="!reserveForm.visitDate || loadingSlots"
                  >
                    <a-option 
                      v-for="slot in availableSlots" 
                      :key="slot.timeSlot" 
                      :value="slot.timeSlot"
                      :disabled="!slot.available"
                    >
                      {{ slot.timeSlot }} (剩余 {{ slot.availableCount }} 个名额)
                    </a-option>
                  </a-select>
                </a-form-item>
                <a-form-item field="visitorName" label="参观人姓名">
                  <a-input v-model="reserveForm.visitorName" placeholder="请输入姓名" />
                </a-form-item>
                <a-form-item field="visitorPhone" label="联系电话">
                  <a-input v-model="reserveForm.visitorPhone" placeholder="请输入电话" />
                </a-form-item>
                <a-form-item field="visitorCount" label="参观人数">
                  <a-input-number v-model="reserveForm.visitorCount" :min="1" :max="10" style="width: 100%" />
                </a-form-item>
                <a-form-item>
                  <a-button type="primary" long size="large" :loading="submitting" @click="handleReserve">
                    立即预约
                  </a-button>
                </a-form-item>
              </a-form>
            </template>
            <template v-else>
              <a-result status="info" title="暂不可预约">
                <template #subtitle>该展览当前状态不支持预约</template>
              </a-result>
            </template>
          </a-card>
        </a-col>
      </a-row>
    </div>
  </div>
  <a-spin v-else :loading="true" style="width: 100%; padding: 100px 0" />
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getExhibitionById, getAvailableTimeSlots } from '@/api/exhibition'
import { createReservation } from '@/api/reservation'
import { useUserStore } from '@/stores/user'
import { Message } from '@arco-design/web-vue'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const detail = ref(null)
const formRef = ref()
const submitting = ref(false)
const availableSlots = ref([])
const loadingSlots = ref(false)

const reserveForm = reactive({ 
  exhibitionId: null, 
  visitDate: '', 
  visitTime: '',
  visitorName: '', 
  visitorPhone: '', 
  visitorCount: 1 
})

const rules = { 
  visitDate: [{ required: true, message: '请选择参观日期' }],
  visitTime: [{ required: true, message: '请选择参观时段' }],
  visitorName: [{ required: true, message: '请输入姓名' }], 
  visitorPhone: [{ required: true, message: '请输入电话' }], 
  visitorCount: [{ required: true, message: '请输入人数' }] 
}

onMounted(async () => {
  const res = await getExhibitionById(route.params.id)
  detail.value = res.data
  reserveForm.exhibitionId = res.data.id
})

// Watch for visitDate changes and fetch available time slots
watch(() => reserveForm.visitDate, async (newDate) => {
  if (newDate && reserveForm.exhibitionId) {
    loadingSlots.value = true
    availableSlots.value = []
    reserveForm.visitTime = '' // Reset selected time slot
    
    try {
      const formattedDate = dayjs(newDate).format('YYYY-MM-DD')
      const res = await getAvailableTimeSlots(reserveForm.exhibitionId, formattedDate)
      availableSlots.value = res.data || []
      
      if (availableSlots.value.length === 0) {
        Message.warning('该日期没有可用时段')
      }
    } catch (error) {
      Message.error('获取时段失败，请重试')
      console.error('Failed to fetch time slots:', error)
    } finally {
      loadingSlots.value = false
    }
  } else {
    availableSlots.value = []
    reserveForm.visitTime = ''
  }
})

function disabledDate(current) {
  return current < dayjs().startOf('day')
}

async function handleReserve() {
  if (!userStore.token) { 
    Message.warning('请先登录')
    router.push('/login')
    return 
  }
  
  const valid = await formRef.value?.validate()
  if (valid) return

  submitting.value = true
  try {
    const submitData = {
      ...reserveForm,
      visitDate: dayjs(reserveForm.visitDate).format('YYYY-MM-DD')
    }
    await createReservation(submitData)
    Message.success('预约成功')
    router.push('/my-reservation')
  } finally {
    submitting.value = false
  }
}

function getStatusColor(status) {
  const colors = { 0: 'gray', 1: 'blue', 2: 'green', 3: 'red' }
  return colors[status] || 'gray'
}
</script>

<style scoped lang="scss">
.exhibition-detail-page {
  .detail-header {
    display: flex;
    gap: 32px;
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    margin-bottom: 24px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

    .header-cover {
      width: 400px;
      height: 280px;
      flex-shrink: 0;
      border-radius: 8px;
      overflow: hidden;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }

    .header-info {
      flex: 1;
      display: flex;
      flex-direction: column;

      h1 {
        font-size: 28px;
        font-weight: 700;
        color: #1d2129;
        margin: 16px 0;
      }

      .info-items {
        display: flex;
        flex-direction: column;
        gap: 12px;
        margin-top: auto;

        .info-item {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 15px;
          color: #4e5969;

          &.price {
            font-size: 20px;
            font-weight: 600;
            color: #165dff;
          }
        }
      }
    }
  }

  .detail-content {
    .content-card {
      margin-bottom: 24px;

      :deep(.arco-card-header-title) {
        display: flex;
        align-items: center;
        gap: 8px;
      }

      .description {
        line-height: 1.8;
        color: #4e5969;
        white-space: pre-wrap;
      }

      .info-section {
        .info-row {
          display: flex;
          align-items: center;
          margin-bottom: 12px;
          font-size: 15px;

          &:last-child {
            margin-bottom: 0;
          }

          .info-label {
            font-weight: 500;
            color: #4e5969;
            min-width: 80px;
          }

          .info-value {
            color: #1d2129;
          }
        }

        .curator-name {
          font-size: 16px;
          font-weight: 600;
          color: #1d2129;
          margin-bottom: 12px;
        }

        .curator-note {
          line-height: 1.8;
          color: #4e5969;
          white-space: pre-wrap;
          margin: 0;
        }
      }
    }

    .artwork-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 16px;

      .artwork-item {
        cursor: pointer;
        transition: transform 0.2s;

        &:hover {
          transform: translateY(-2px);
        }

        .artwork-cover {
          height: 120px;
          border-radius: 8px;
          overflow: hidden;
          background: #f7f8fa;

          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }
        }

        .artwork-name {
          font-size: 14px;
          font-weight: 500;
          color: #1d2129;
          margin-top: 8px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .artwork-author {
          font-size: 12px;
          color: #86909c;
        }
      }
    }

    .reservation-card {
      position: sticky;
      top: 88px;

      :deep(.arco-card-header-title) {
        display: flex;
        align-items: center;
        gap: 8px;
      }
    }
  }
}
</style>
