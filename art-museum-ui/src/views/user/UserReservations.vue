<template>
  <div class="min-h-screen bg-museum-50">
    <!-- 页面标题 -->
    <div class="bg-white border-b border-gray-200">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <h1 class="text-4xl md:text-5xl font-serif font-bold text-museum-900 mb-4">我的预约</h1>
        <p class="text-lg text-gray-600 max-w-2xl">管理您的展览预约记录</p>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading && reservations.length === 0" class="flex items-center justify-center py-20">
      <div class="text-center">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-museum-900 mx-auto mb-4"></div>
        <p class="text-gray-600">加载中...</p>
      </div>
    </div>

    <!-- 预约列表 -->
    <div v-else class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div v-if="reservations.length > 0" class="space-y-6">
        <div
          v-for="reservation in reservations"
          :key="reservation.id"
          class="bg-white rounded-sm shadow-sm hover:shadow-md transition-shadow duration-300 overflow-hidden"
        >
          <div class="p-6 sm:p-8">
            <div class="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-4 mb-6">
              <div class="flex-1">
                <div class="flex items-center gap-3 mb-2">
                  <h3 class="text-xl font-serif font-semibold text-museum-900">
                    {{ reservation.exhibitionName || '展览名称' }}
                  </h3>
                  <span
                    :class="[
                      'px-3 py-1 text-xs font-bold uppercase tracking-wider rounded-sm',
                      getStatusClass(reservation.status)
                    ]"
                  >
                    {{ getStatusText(reservation.status) }}
                  </span>
                </div>
                <p class="text-sm text-gray-600">预约编号：{{ reservation.id }}</p>
                <p v-if="reservation.museumName" class="text-sm text-gray-600">美术馆：{{ reservation.museumName }}</p>
              </div>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
              <div class="flex items-start gap-3">
                <Calendar class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="text-xs text-gray-500 uppercase tracking-wider mb-1">参观日期</p>
                  <p class="text-sm font-medium text-museum-900">
                    {{ formatDate(reservation.visitDate) }}
                  </p>
                </div>
              </div>

              <div class="flex items-start gap-3">
                <Clock class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="text-xs text-gray-500 uppercase tracking-wider mb-1">参观时段</p>
                  <p class="text-sm font-medium text-museum-900">
                    {{ reservation.visitTime || '全天' }}
                  </p>
                </div>
              </div>

              <div class="flex items-start gap-3">
                <Users class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="text-xs text-gray-500 uppercase tracking-wider mb-1">参观人数</p>
                  <p class="text-sm font-medium text-museum-900">
                    {{ reservation.visitorCount || 1 }} 人
                  </p>
                </div>
              </div>

              <div class="flex items-start gap-3">
                <Phone class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="text-xs text-gray-500 uppercase tracking-wider mb-1">联系电话</p>
                  <p class="text-sm font-medium text-museum-900">
                    {{ reservation.contactPhone || '-' }}
                  </p>
                </div>
              </div>
            </div>

            <div v-if="reservation.remarks" class="mb-6 p-4 bg-gray-50 rounded-sm">
              <p class="text-xs text-gray-500 uppercase tracking-wider mb-2">备注</p>
              <p class="text-sm text-gray-700">{{ reservation.remarks }}</p>
            </div>

            <div class="flex items-center justify-between pt-4 border-t border-gray-100">
              <p class="text-xs text-gray-500">
                预约时间：{{ formatDateTime(reservation.createTime) }}
              </p>
              <div class="flex items-center gap-3">
                <button
                  @click="viewDetail(reservation.id)"
                  class="px-4 py-2 text-sm text-museum-900 hover:text-museum-gold font-medium transition-colors"
                >
                  查看详情
                </button>
                <button
                  v-if="reservation.status === 'PENDING' || reservation.status === 'CONFIRMED'"
                  @click="handleCancel(reservation.id)"
                  class="px-4 py-2 text-sm text-red-600 hover:text-red-700 font-medium transition-colors"
                >
                  取消预约
                </button>
                <button
                  @click="viewExhibition(reservation.exhibitionId)"
                  class="px-4 py-2 text-sm bg-museum-900 text-white hover:bg-museum-gold transition-colors rounded-sm"
                >
                  查看展览
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="text-center py-20">
        <Calendar class="w-16 h-16 text-gray-300 mx-auto mb-4" />
        <p class="text-gray-500 text-lg mb-6">暂无预约记录</p>
        <button
          @click="$router.push('/exhibitions')"
          class="px-8 py-3 bg-museum-900 text-white font-sans text-xs font-bold uppercase tracking-widest hover:bg-museum-gold transition-colors duration-300 rounded-sm"
        >
          浏览展览
        </button>
      </div>

      <!-- 分页 -->
      <div v-if="total > pageSize" class="flex justify-center mt-12">
        <div class="flex items-center gap-2">
          <button
            @click="changePage(pageNum - 1)"
            :disabled="pageNum === 1"
            class="px-4 py-2 border border-gray-300 rounded-sm hover:border-museum-gold disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
          >
            上一页
          </button>
          <span class="px-4 py-2 text-sm text-gray-600">
            第 {{ pageNum }} / {{ totalPages }} 页
          </span>
          <button
            @click="changePage(pageNum + 1)"
            :disabled="pageNum >= totalPages"
            class="px-4 py-2 border border-gray-300 rounded-sm hover:border-museum-gold disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
          >
            下一页
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyReservations, cancelReservation } from '@/api/reservation'
import { Calendar, Clock, Users, Phone } from 'lucide-vue-next'
import { confirm, toast } from '@/utils/dialog'

const router = useRouter()

const reservations = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const loadReservations = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    const res = await getMyReservations(params)
    reservations.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载预约记录失败:', error)
  } finally {
    loading.value = false
  }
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

const handleCancel = async (id) => {
  const result = await confirm('确定要取消这个预约吗？', '取消预约')
  if (!result) return
  
  try {
    await cancelReservation(id)
    toast.success('预约已取消')
    loadReservations()
  } catch (error) {
    console.error('取消预约失败:', error)
    toast.error('取消预约失败，请稍后重试')
  }
}

const viewExhibition = (exhibitionId) => {
  if (exhibitionId) {
    router.push(`/exhibitions/${exhibitionId}`)
  }
}

const viewDetail = (reservationId) => {
  router.push(`/reservations/${reservationId}`)
}

const changePage = (newPage) => {
  if (newPage >= 1 && newPage <= totalPages.value) {
    pageNum.value = newPage
    loadReservations()
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

onMounted(() => {
  loadReservations()
})
</script>
