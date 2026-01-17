<template>
  <div class="min-h-screen bg-white">
    <!-- 加载状态 -->
    <div v-if="loading" class="flex items-center justify-center min-h-screen">
      <div class="text-center">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-museum-900 mx-auto mb-4"></div>
        <p class="text-gray-600">加载中...</p>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="flex items-center justify-center min-h-screen">
      <div class="text-center max-w-md mx-auto px-4">
        <p class="text-red-600 mb-4">{{ error }}</p>
        <button 
          @click="retryFetch"
          class="px-6 py-2 bg-museum-900 text-white hover:bg-museum-gold transition-colors"
        >
          重试
        </button>
      </div>
    </div>

    <!-- 主内容 -->
    <div v-else-if="currentExhibition" class="animate-in fade-in duration-500">
      <!-- 头部大图 -->
      <div class="h-[60vh] w-full relative">
        <img 
          :src="currentExhibition.coverImage || currentExhibition.imageUrl || '/placeholder-exhibition.jpg'" 
          :alt="currentExhibition.name || currentExhibition.title" 
          class="w-full h-full object-cover"
        />
        <div class="absolute inset-0 bg-black/40"></div>
        
        <!-- 返回按钮 -->
        <button 
          @click="goBack"
          class="absolute top-24 left-4 sm:left-8 bg-white/10 backdrop-blur-md text-white px-4 py-2 rounded-sm hover:bg-white hover:text-black transition-all flex items-center font-sans uppercase tracking-widest text-xs font-bold"
        >
          <ArrowLeft class="w-4 h-4 mr-2" /> 返回
        </button>
        
        <!-- 标题 -->
        <div class="absolute bottom-10 left-4 sm:left-8 max-w-4xl">
          <h1 class="text-5xl sm:text-7xl font-serif font-bold text-white mb-4 shadow-black drop-shadow-lg">
            {{ currentExhibition.name || currentExhibition.title }}
          </h1>
          <p class="text-xl sm:text-2xl font-light text-gray-200 font-sans">
            {{ currentExhibition.museumName }}
          </p>
        </div>
      </div>

      <!-- 主内容区域 -->
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-16">
          
          <!-- 侧边栏信息 -->
          <div class="lg:col-span-4 space-y-8">
            <!-- 信息卡片 -->
            <div class="bg-museum-50 p-8 border-l-4 border-museum-gold">
              <h3 class="font-serif text-xl font-bold mb-6 text-museum-900">Info</h3>
              
              <div class="space-y-6 font-sans text-sm">
                <!-- 展期 -->
                <div class="flex items-start">
                  <Calendar class="w-5 h-5 text-museum-gold mr-4 mt-0.5 flex-shrink-0" />
                  <div>
                    <span class="block font-bold text-gray-900 uppercase tracking-wide text-xs">展期</span>
                    <span class="text-gray-600">{{ currentExhibition.startDate }} — {{ currentExhibition.endDate }}</span>
                  </div>
                </div>

                <!-- 参展机构 -->
                <div class="flex items-start">
                  <MapPin class="w-5 h-5 text-museum-gold mr-4 mt-0.5 flex-shrink-0" />
                  <div>
                    <span class="block font-bold text-gray-900 uppercase tracking-wide text-xs">参展机构</span>
                    <div class="text-gray-600">
                      {{ currentExhibition.museumName || '未知' }}
                    </div>
                  </div>
                </div>

                <!-- 开放时间 -->
                <div class="flex items-start">
                  <Clock class="w-5 h-5 text-museum-gold mr-4 mt-0.5 flex-shrink-0" />
                  <div>
                    <span class="block font-bold text-gray-900 uppercase tracking-wide text-xs">开放时间</span>
                    <span class="text-gray-600 whitespace-pre-line">每日 10:00 — 18:00\n周五延长至 21:00</span>
                  </div>
                </div>
              </div>
              
              <!-- 购票按钮 -->
              <button 
                @click="openReservationModal"
                class="w-full mt-8 bg-museum-900 text-white py-4 font-bold uppercase tracking-widest hover:bg-museum-gold transition-colors flex items-center justify-center"
              >
                <Ticket class="w-4 h-4 mr-2" /> 立即预约
              </button>
            </div>

            <!-- 策展人寄语 -->
            <CuratorNote 
              v-if="currentExhibition.curator || currentExhibition.curatorNote"
              :curator="currentExhibition.curator"
              :note="currentExhibition.curatorNote"
            />
            
            <!-- 开放时间 -->
            <ExhibitionOpenHours 
              :open-time="currentExhibition.dailyOpenTime"
              :closed-days="currentExhibition.closedDays"
            />
            
            <!-- 参观须知 -->
            <VisitNotice 
              v-if="currentExhibition.visitNotice"
              :notice="currentExhibition.visitNotice"
            />
          </div>

          <!-- 主内容 -->
          <div class="lg:col-span-8">
            <!-- 展览介绍 -->
            <section class="mb-16">
              <h2 class="font-sans font-bold text-sm uppercase tracking-widest text-museum-gold mb-4">展览介绍</h2>
              <div class="prose prose-lg text-gray-700 leading-relaxed font-serif">
                <p v-for="(paragraph, idx) in descriptionParagraphs" :key="idx" class="mb-4">
                  {{ paragraph }}
                </p>
              </div>
            </section>

            <!-- 精选展品 -->
            <section v-if="currentArtworks.length > 0">
              <h2 class="font-sans font-bold text-sm uppercase tracking-widest text-museum-gold mb-8">精选展品</h2>
              <div class="space-y-12">
                <div 
                  v-for="artwork in currentArtworks" 
                  :key="artwork.id" 
                  class="flex flex-col md:flex-row gap-8 items-start group"
                >
                  <!-- 展品图片 -->
                  <div class="w-full md:w-1/2 overflow-hidden bg-gray-100">
                    <img 
                      :src="artwork.imageUrl || '/placeholder-artwork.jpg'" 
                      :alt="artwork.title" 
                      class="w-full h-auto object-cover transform group-hover:scale-105 transition-transform duration-700"
                    />
                  </div>
                  
                  <!-- 展品信息 -->
                  <div class="w-full md:w-1/2 pt-2">
                    <h3 class="font-serif text-2xl font-bold text-museum-900 mb-1">{{ artwork.title }}</h3>
                    <p class="font-sans text-sm text-gray-500 mb-4 italic">{{ artwork.artist }}, {{ artwork.year }}</p>
                    <p class="text-sm font-sans font-bold text-gray-400 mb-4 uppercase tracking-wider text-[10px]">{{ artwork.medium }}</p>
                    <p class="text-gray-600 leading-relaxed">{{ artwork.description }}</p>
                  </div>
                </div>
              </div>
            </section>
          </div>
        </div>
      </div>
    </div>

    <!-- 预约模态框 -->
    <ReservationModal
      :is-open="showReservationModal"
      :exhibition="currentExhibition"
      @close="showReservationModal = false"
      @success="handleReservationSuccess"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserExhibitionStore } from '@/stores/userExhibition'
import { useUserStore } from '@/stores/user'
import { ArrowLeft, Calendar, MapPin, Clock, Ticket } from 'lucide-vue-next'
import ReservationModal from '@/components/user/ReservationModal.vue'
import ExhibitionOpenHours from '@/components/user/ExhibitionOpenHours.vue'
import VisitNotice from '@/components/user/VisitNotice.vue'
import CuratorNote from '@/components/user/CuratorNote.vue'
import { confirm } from '@/utils/dialog'

const route = useRoute()
const router = useRouter()
const exhibitionStore = useUserExhibitionStore()
const userStore = useUserStore()

const showReservationModal = ref(false)

const currentExhibition = computed(() => exhibitionStore.currentExhibition)
const currentArtworks = computed(() => exhibitionStore.currentArtworks)
const loading = computed(() => exhibitionStore.loading)
const error = computed(() => exhibitionStore.error)

const descriptionParagraphs = computed(() => {
  if (!currentExhibition.value?.description) return []
  return currentExhibition.value.description.split('\n').filter(p => p.trim())
})

const goBack = () => {
  router.push('/')
}

const retryFetch = () => {
  exhibitionStore.clearError()
  fetchData()
}

const openReservationModal = async () => {
  // 检查是否登录
  if (!userStore.token) {
    const result = await confirm('请先登录后再预约参观', '需要登录', {
      confirmText: '去登录',
      cancelText: '取消'
    })
    if (result) {
      router.push('/login')
    }
    return
  }
  showReservationModal.value = true
}

const handleReservationSuccess = () => {
  // 预约成功后的处理
  console.log('预约成功')
}

const fetchData = async () => {
  const exhibitionId = route.params.id
  await exhibitionStore.fetchExhibitionDetail(exhibitionId)
  await exhibitionStore.fetchExhibitionArtworks(exhibitionId)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
/* 页面特定样式 */
</style>
