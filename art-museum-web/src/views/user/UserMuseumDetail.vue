<template>
  <div class="min-h-screen bg-museum-50">
    <!-- 加载状态 -->
    <div v-if="loading" class="flex items-center justify-center min-h-screen">
      <div class="text-center">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-museum-900 mx-auto mb-4"></div>
        <p class="text-gray-600">加载中...</p>
      </div>
    </div>

    <!-- 美术馆详情 -->
    <div v-else-if="museum" class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <!-- 返回按钮 -->
      <button
        @click="$router.back()"
        class="flex items-center gap-2 text-gray-600 hover:text-museum-gold transition-colors mb-8"
      >
        <ArrowLeft class="w-5 h-5" />
        <span class="text-sm uppercase tracking-wider">返回</span>
      </button>

      <!-- 封面图 -->
      <div class="relative h-96 rounded-sm overflow-hidden mb-12 shadow-lg">
        <img
          :src="museum.coverImage || '/placeholder.jpg'"
          :alt="museum.name"
          class="w-full h-full object-cover"
        />
        <div class="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent"></div>
        <div class="absolute bottom-0 left-0 right-0 p-8">
          <div class="flex items-center gap-4 mb-4">
            <span
              :class="[
                'px-4 py-2 text-sm font-bold uppercase tracking-wider rounded-sm',
                museum.status === 1
                  ? 'bg-green-500 text-white'
                  : 'bg-gray-500 text-white'
              ]"
            >
              {{ museum.status === 1 ? '开放中' : '已关闭' }}
            </span>
          </div>
          <h1 class="text-4xl md:text-5xl font-serif font-bold text-white">
            {{ museum.name }}
          </h1>
        </div>
      </div>
      
      <!-- 图片轮播 -->
      <div v-if="museum.imagesList && museum.imagesList.length > 0" class="mb-12">
        <h2 class="text-2xl font-serif font-semibold text-museum-900 mb-6">美术馆图集</h2>
        <div class="grid grid-cols-2 md:grid-cols-3 gap-4">
          <div 
            v-for="(image, index) in museum.imagesList" 
            :key="index"
            class="aspect-video rounded-sm overflow-hidden shadow-md hover:shadow-lg transition-shadow"
          >
            <img 
              :src="image" 
              :alt="`${museum.name} - 图片 ${index + 1}`"
              class="w-full h-full object-cover hover:scale-105 transition-transform duration-300"
            />
          </div>
        </div>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-3 gap-12">
        <!-- 左侧：详细信息 -->
        <div class="lg:col-span-2 space-y-8">
          <!-- 简介 -->
          <div v-if="museum.description" class="bg-white rounded-sm p-8 shadow-sm">
            <h2 class="text-2xl font-serif font-semibold text-museum-900 mb-4">关于美术馆</h2>
            <p class="text-gray-700 leading-relaxed whitespace-pre-line">
              {{ museum.description }}
            </p>
          </div>

          <!-- 展厅信息 -->
          <div v-if="halls.length > 0" class="bg-white rounded-sm p-8 shadow-sm">
            <h2 class="text-2xl font-serif font-semibold text-museum-900 mb-6">展厅信息</h2>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div
                v-for="hall in halls"
                :key="hall.id"
                class="p-4 border border-gray-200 rounded-sm hover:border-museum-gold transition-colors"
              >
                <h3 class="font-semibold text-museum-900 mb-2">{{ hall.name }}</h3>
                <p v-if="hall.description" class="text-sm text-gray-600">{{ hall.description }}</p>
              </div>
            </div>
          </div>
          
          <!-- 交通指南 -->
          <TransportationGuide 
            :address="museum.address"
            :guide="museum.transportation"
            :parking="museum.parkingInfo"
          />
          
          <!-- 设施服务 -->
          <MuseumFacilities 
            v-if="museum.facilitiesList && museum.facilitiesList.length > 0"
            :facilities-list="museum.facilitiesList"
          />
        </div>

        <!-- 右侧：联系信息 -->
        <div class="space-y-6">
          <!-- 开放时间 -->
          <MuseumOpenHours 
            :weekday="museum.weekdayOpenTime"
            :weekend="museum.weekendOpenTime"
            :closed-days="museum.closedDays"
          />
          
          <div class="bg-white rounded-sm p-6 shadow-sm space-y-4">
            <h3 class="text-xl font-serif font-semibold text-museum-900 mb-4">联系方式</h3>
            
            <div class="space-y-4 text-sm">
              <div class="flex items-start gap-3">
                <MapPin class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="font-medium text-museum-900 mb-1">地址</p>
                  <p class="text-gray-600">{{ museum.address || '暂无地址' }}</p>
                </div>
              </div>

              <div v-if="museum.phone" class="flex items-start gap-3">
                <Phone class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="font-medium text-museum-900 mb-1">联系电话</p>
                  <p class="text-gray-600">{{ museum.phone }}</p>
                </div>
              </div>

              <div v-if="museum.email" class="flex items-start gap-3">
                <Globe class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="font-medium text-museum-900 mb-1">邮箱</p>
                  <p class="text-gray-600">{{ museum.email }}</p>
                </div>
              </div>

              <div v-if="museum.website" class="flex items-start gap-3">
                <Globe class="w-5 h-5 text-museum-gold flex-shrink-0 mt-0.5" />
                <div>
                  <p class="font-medium text-museum-900 mb-1">官方网站</p>
                  <a
                    :href="museum.website"
                    target="_blank"
                    class="text-museum-gold hover:underline"
                  >
                    访问网站
                  </a>
                </div>
              </div>
            </div>
          </div>

          <!-- 票价信息 -->
          <div v-if="museum.ticketPrice" class="bg-museum-900 text-white rounded-sm p-6 shadow-sm">
            <h3 class="text-lg font-serif font-semibold mb-2">门票价格</h3>
            <p class="text-3xl font-bold text-museum-gold">¥{{ museum.ticketPrice }}</p>
            <p class="text-sm text-gray-300 mt-2">每人</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else class="flex items-center justify-center min-h-screen">
      <div class="text-center">
        <p class="text-gray-600 mb-4">美术馆不存在</p>
        <button
          @click="$router.back()"
          class="px-6 py-2 bg-museum-900 text-white hover:bg-museum-gold transition-colors rounded-sm"
        >
          返回
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getMuseumById, getMuseumHalls } from '@/api/museum'
import { ArrowLeft, MapPin, Phone, Clock, Globe } from 'lucide-vue-next'
import MuseumOpenHours from '@/components/user/MuseumOpenHours.vue'
import MuseumFacilities from '@/components/user/MuseumFacilities.vue'
import TransportationGuide from '@/components/user/TransportationGuide.vue'

const route = useRoute()
const museum = ref(null)
const halls = ref([])
const loading = ref(false)

const loadMuseum = async () => {
  loading.value = true
  try {
    const res = await getMuseumById(route.params.id)
    museum.value = res.data
    
    // 加载展厅信息
    try {
      const hallsRes = await getMuseumHalls(route.params.id)
      halls.value = hallsRes.data || []
    } catch (error) {
      console.error('加载展厅信息失败:', error)
    }
  } catch (error) {
    console.error('加载美术馆详情失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadMuseum()
})
</script>
