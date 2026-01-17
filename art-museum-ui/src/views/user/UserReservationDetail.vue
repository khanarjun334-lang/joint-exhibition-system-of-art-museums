<template>
  <div class="min-h-screen bg-museum-50">
    <!-- 加载状态 -->
    <div v-if="loading" class="flex items-center justify-center min-h-screen">
      <div class="text-center">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-museum-900 mx-auto mb-4"></div>
        <p class="text-gray-600">加载中...</p>
      </div>
    </div>

    <!-- 预约详情 -->
    <div v-else-if="reservation" class="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <!-- 返回按钮 -->
      <button
        @click="$router.back()"
        class="flex items-center gap-2 text-gray-600 hover:text-museum-gold transition-colors mb-8"
      >
        <ArrowLeft class="w-5 h-5" />
        <span class="text-sm uppercase tracking-wider">返回</span>
      </button>

      <!-- 预约信息卡片 -->
      <div class="bg-white rounded-sm shadow-lg overflow-hidden mb-8">
        <!-- 头部 -->
        <div class="bg-museum-900 text-white p-8">
          <div class="flex items-center justify-between mb-4">
            <h1 class="text-3xl font-serif font-bold">预约详情</h1>
            <span
              :class="[
                'px-4 py-2 text-sm font-bold uppercase tracking-wider rounded-sm',
                getStatusClass(reservation.status)
              ]"
            >
              {{ getStatusText(reservation.status) }}
            </span>
          </div>
          <p class="text-museum-gold text-lg">预约编号：{{ reservation.reservationNo || reservation.id }}</p>
        </div>

        <!-- 内容 -->
        <div class="p-8">
          <!-- 展览信息 -->
          <div class="mb-8">
            <h2 class="text-xl font-serif font-semibold text-museum-900 mb-4">展览信息</h2>
            <div class="space-y-3">
              <div class="flex items-start">
                <span class="w-24 text-sm text-gray-500">展览名称</span>
                <span class="flex-1 text-museum-900 font-medium">{{ reservation.exhibitionName }}</span>
              </div>
              <div v-if="reservation.museumName" class="flex items-start">
                <span class="w-24 text-sm text-gray-500">美术馆</span>
                <span class="flex-1 text-museum-900">{{ reservation.museumName }}</span>
              </div>
            </div>
          </div>

          <!-- 参观信息 -->
          <div class="mb-8">
            <h2 class="text-xl font-serif font-semibold text-museum-900 mb-4">参观信息</h2>
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div class="flex items-start gap-3">
                <Calendar class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="text-xs text-gray-500 uppercase tracking-wider mb-1">参观日期</p>
                  <p class="text-sm font-medium text-museum-900">{{ formatDate(reservation.visitDate) }}</p>
                </div>
              </div>

              <div class="flex items-start gap-3">
                <Clock class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="text-xs text-gray-500 uppercase tracking-wider mb-1">参观时段</p>
                  <p class="text-sm font-medium text-museum-900">{{ reservation.visitTime || '全天' }}</p>
                </div>
              </div>

              <div class="flex items-start gap-3">
                <Users class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="text-xs text-gray-500 uppercase tracking-wider mb-1">参观人数</p>
                  <p class="text-sm font-medium text-museum-900">{{ reservation.visitorCount || 1 }} 人</p>
                </div>
              </div>

              <div class="flex items-start gap-3">
                <User class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="text-xs text-gray-500 uppercase tracking-wider mb-1">联系人</p>
                  <p class="text-sm font-medium text-museum-900">{{ reservation.visitorName || '-' }}</p>
                </div>
              </div>

              <div class="flex items-start gap-3">
                <Phone class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="text-xs text-gray-500 uppercase tracking-wider mb-1">联系电话</p>
                  <p class="text-sm font-medium text-museum-900">{{ reservation.visitorPhone || '-' }}</p>
                </div>
              </div>
            </div>
          </div>

          <!-- 备注 -->
          <div v-if="reservation.remarks" class="mb-8">
            <h2 class="text-xl font-serif font-semibold text-museum-900 mb-4">备注信息</h2>
            <div class="p-4 bg-gray-50 rounded-sm">
              <p class="text-sm text-gray-700">{{ reservation.remarks }}</p>
            </div>
          </div>

          <!-- 二维码 -->
          <div v-if="showQRCode" class="mb-8">
            <h2 class="text-xl font-serif font-semibold text-museum-900 mb-4">入场二维码</h2>
            <div class="flex flex-col items-center p-6 bg-gray-50 rounded-sm">
              <div class="bg-white p-4 rounded-sm shadow-sm mb-4">
                <img :src="qrCodeUrl" alt="预约二维码" class="w-48 h-48" />
              </div>
              <p class="text-sm text-gray-600 text-center">请在参观当日出示此二维码</p>
            </div>
          </div>

          <!-- 预约时间 -->
          <div class="text-sm text-gray-500 border-t border-gray-100 pt-4">
            <p>预约时间：{{ formatDateTime(reservation.createTime) }}</p>
            <p v-if="reservation.updateTime">更新时间：{{ formatDateTime(reservation.updateTime) }}</p>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="bg-gray-50 px-8 py-6 flex items-center justify-between">
          <button
            @click="viewExhibition"
            class="px-6 py-3 text-sm bg-museum-900 text-white hover:bg-museum-gold transition-colors rounded-sm"
          >
            查看展览详情
          </button>
          <button
            v-if="canCancel"
            @click="handleCancel"
            class="px-6 py-3 text-sm border-2 border-red-600 text-red-600 hover:bg-red-600 hover:text-white transition-colors rounded-sm"
          >
            取消预约
          </button>
        </div>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else class="flex items-center justify-center min-h-screen">
      <div class="text-center">
        <p class="text-gray-600 mb-4">预约不存在</p>
        <button
          @click="$router.push('/reservations')"
          class="px-6 py-2 bg-museum-900 text-white hover:bg-museum-gold transition-colors rounded-sm"
        >
          返回预约列表
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getReservationById, cancelReservation } from '@/api/reservation'
import { ArrowLeft, Calendar, Clock, Users, User, Phone } from 'lucide-vue-next'
import { confirm, toast } from '@/utils/dialog'

const route = useRoute()
const router = useRouter()

const reservation = ref(null)
const loading = ref(false)
const qrCodeUrl = ref('')

const showQRCode = computed(() => {
  return reservation.value && 
         (reservation.value.status === 'CONFIRMED' || reservation.value.status === 'PENDING')
})

const canCancel = computed(() => {
  return reservation.value && 
         (reservation.value.status === 'PENDING' || reservation.value.status === 'CONFIRMED')
})

const loadReservation = async () => {
  loading.value = true
  try {
    const res = await getReservationById(route.params.id)
    reservation.value = res.data
    
    // 生成二维码
    if (showQRCode.value) {
      generateQRCode()
    }
  } catch (error) {
    console.error('加载预约详情失败:', error)
  } finally {
    loading.value = false
  }
}

const generateQRCode = () => {
  // 使用简单的二维码生成方案
  const qrData = `RESERVATION:${reservation.value.reservationNo || reservation.value.id}`
  qrCodeUrl.value = `https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=${encodeURIComponent(qrData)}`
}

const getStatusText = (status) => {
  const statusMap = {
    PENDING: '待确认',
    CONFIRMED: '已确认',
    CANCELLED: '已取消',
    COMPLETED: '已完成',
    EXPIRED: '已过期'
  }
  return statusMap[status] || status
}

const getStatusClass = (status) => {
  const classMap = {
    PENDING: 'bg-yellow-500 text-white',
    CONFIRMED: 'bg-green-500 text-white',
    CANCELLED: 'bg-gray-500 text-white',
    COMPLETED: 'bg-blue-500 text-white',
    EXPIRED: 'bg-red-500 text-white'
  }
  return classMap[status] || 'bg-gray-500 text-white'
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
}

const formatDateTime = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const handleCancel = async () => {
  const result = await confirm('确定要取消这个预约吗？取消后将无法恢复。', '取消预约')
  if (!result) return
  
  try {
    await cancelReservation(reservation.value.id)
    toast.success('预约已取消')
    router.push('/reservations')
  } catch (error) {
    console.error('取消预约失败:', error)
    toast.error('取消预约失败，请稍后重试')
  }
}

const viewExhibition = () => {
  if (reservation.value.exhibitionId) {
    router.push(`/exhibitions/${reservation.value.exhibitionId}`)
  }
}

onMounted(() => {
  loadReservation()
})
</script>
