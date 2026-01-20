<template>
  <div class="museum-detail-page" v-if="detail">
    <div class="detail-header">
      <a-breadcrumb>
        <a-breadcrumb-item @click="$router.push('/')">首页</a-breadcrumb-item>
        <a-breadcrumb-item @click="$router.push('/museums')">美术馆</a-breadcrumb-item>
        <a-breadcrumb-item>{{ detail.name }}</a-breadcrumb-item>
      </a-breadcrumb>
    </div>

    <a-card class="museum-card">
      <a-row :gutter="40">
        <a-col :span="10">
          <div class="museum-cover">
            <img :src="detail.coverImage || '/placeholder.jpg'" :alt="detail.name" />
          </div>
        </a-col>
        <a-col :span="14">
          <div class="museum-info">
            <div class="info-header">
              <h1>{{ detail.name }}</h1>
              <a-tag :color="detail.status === 1 ? 'green' : 'gray'" size="large">
                {{ detail.status === 1 ? '开放中' : '已关闭' }}
              </a-tag>
            </div>

            <div class="info-list">
              <div class="info-item">
                <div class="info-icon"><icon-location :size="20" /></div>
                <div class="info-content">
                  <span class="label">地址</span>
                  <span class="value">{{ detail.address || '暂无' }}</span>
                </div>
              </div>
              <div class="info-item">
                <div class="info-icon"><icon-phone :size="20" /></div>
                <div class="info-content">
                  <span class="label">联系电话</span>
                  <span class="value">{{ detail.phone || '暂无' }}</span>
                </div>
              </div>
              <div class="info-item">
                <div class="info-icon"><icon-clock-circle :size="20" /></div>
                <div class="info-content">
                  <span class="label">开放时间</span>
                  <span class="value">{{ detail.openTime || '暂无' }}</span>
                </div>
              </div>
            </div>

            <div class="museum-description" v-if="detail.description">
              <h3>简介</h3>
              <p>{{ detail.description }}</p>
            </div>

            <div class="museum-actions">
              <a-button type="outline" @click="$router.back()">
                <icon-left /> 返回列表
              </a-button>
              <a-button type="primary" @click="$router.push('/exhibitions')">
                <icon-calendar /> 查看展览
              </a-button>
            </div>
          </div>
        </a-col>
      </a-row>
    </a-card>
  </div>
  <a-spin v-else :loading="true" style="width: 100%; padding: 100px 0" />
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getMuseumById } from '@/api/museum'

const route = useRoute()
const detail = ref(null)

onMounted(async () => {
  const res = await getMuseumById(route.params.id)
  detail.value = res.data
})
</script>

<style scoped lang="scss">
.museum-detail-page {
  .detail-header {
    margin-bottom: 24px;
  }

  .museum-card {
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

    .museum-cover {
      border-radius: 8px;
      overflow: hidden;
      height: 320px;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }

    .museum-info {
      .info-header {
        display: flex;
        align-items: center;
        gap: 16px;
        margin-bottom: 24px;

        h1 {
          font-size: 28px;
          font-weight: 700;
          color: #1d2129;
          margin: 0;
        }
      }

      .info-list {
        display: flex;
        flex-direction: column;
        gap: 16px;
        margin-bottom: 24px;

        .info-item {
          display: flex;
          align-items: flex-start;
          gap: 12px;

          .info-icon {
            width: 40px;
            height: 40px;
            background: #f2f3f5;
            border-radius: 8px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #165dff;
            flex-shrink: 0;
          }

          .info-content {
            display: flex;
            flex-direction: column;
            gap: 2px;

            .label {
              font-size: 13px;
              color: #86909c;
            }

            .value {
              font-size: 15px;
              color: #1d2129;
            }
          }
        }
      }

      .museum-description {
        padding-top: 24px;
        border-top: 1px solid #e5e6eb;

        h3 {
          font-size: 16px;
          font-weight: 600;
          color: #1d2129;
          margin-bottom: 12px;
        }

        p {
          font-size: 15px;
          line-height: 1.8;
          color: #4e5969;
          white-space: pre-wrap;
        }
      }

      .museum-actions {
        margin-top: 32px;
        display: flex;
        gap: 12px;
      }
    }
  }
}
</style>
