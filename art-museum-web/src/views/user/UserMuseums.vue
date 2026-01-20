<template>
  <div class="min-h-screen bg-museum-50">
    <!-- 页面标题 -->
    <div class="bg-white border-b border-gray-200">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <h1 class="text-4xl md:text-5xl font-serif font-bold text-museum-900 mb-4">美术馆</h1>
        <p class="text-lg text-gray-600 max-w-2xl">探索全国优质美术馆，开启艺术之旅</p>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading && museums.length === 0" class="flex items-center justify-center py-20">
      <div class="text-center">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-museum-900 mx-auto mb-4"></div>
        <p class="text-gray-600">加载中...</p>
      </div>
    </div>

    <!-- 美术馆列表 -->
    <div v-else class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div v-if="museums.length > 0" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
        <div
          v-for="museum in museums"
          :key="museum.id"
          @click="viewMuseumDetail(museum.id)"
          class="group cursor-pointer bg-white rounded-sm overflow-hidden shadow-sm hover:shadow-xl transition-all duration-500"
        >
          <div class="relative h-56 overflow-hidden bg-gray-100">
            <img
              :src="museum.coverImage || '/placeholder.jpg'"
              :alt="museum.name"
              class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-700"
            />
            <div class="absolute top-4 right-4">
              <span
                :class="[
                  'px-3 py-1 text-xs font-bold uppercase tracking-wider rounded-sm',
                  museum.status === 1
                    ? 'bg-green-500 text-white'
                    : 'bg-gray-500 text-white'
                ]"
              >
                {{ museum.status === 1 ? '开放中' : '已关闭' }}
              </span>
            </div>
          </div>
          <div class="p-6 space-y-4">
            <h3 class="text-xl font-serif font-semibold text-museum-900 line-clamp-1">
              {{ museum.name }}
            </h3>
            <div class="space-y-2 text-sm text-gray-600">
              <div class="flex items-start gap-2">
                <MapPin class="w-4 h-4 mt-0.5 flex-shrink-0" />
                <span class="line-clamp-2">{{ museum.address || '暂无地址' }}</span>
              </div>
              <div v-if="museum.phone" class="flex items-center gap-2">
                <Phone class="w-4 h-4 flex-shrink-0" />
                <span>{{ museum.phone }}</span>
              </div>
              <div v-if="museum.openTime" class="flex items-center gap-2">
                <Clock class="w-4 h-4 flex-shrink-0" />
                <span>{{ museum.openTime }}</span>
              </div>
            </div>
            <div class="pt-4 border-t border-gray-100">
              <span class="text-xs text-museum-gold uppercase tracking-widest font-bold flex items-center gap-2 group-hover:gap-3 transition-all">
                查看详情
                <ArrowRight class="w-4 h-4" />
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="text-center py-20">
        <p class="text-gray-500 text-lg">暂无美术馆</p>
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
import { getMuseumList } from '@/api/museum'
import { MapPin, Phone, Clock, ArrowRight } from 'lucide-vue-next'

const router = useRouter()

const museums = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(6)
const total = ref(0)

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const loadMuseums = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    const res = await getMuseumList(params)
    museums.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载美术馆失败:', error)
  } finally {
    loading.value = false
  }
}

const changePage = (newPage) => {
  if (newPage >= 1 && newPage <= totalPages.value) {
    pageNum.value = newPage
    loadMuseums()
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

const viewMuseumDetail = (id) => {
  router.push(`/museums/${id}`)
}

onMounted(() => {
  loadMuseums()
})
</script>
