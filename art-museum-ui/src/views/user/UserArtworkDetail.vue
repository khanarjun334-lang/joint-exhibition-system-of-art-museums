<template>
  <div class="min-h-screen bg-museum-50">
    <!-- 加载状态 -->
    <div v-if="loading" class="flex items-center justify-center min-h-screen">
      <div class="text-center">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-museum-900 mx-auto mb-4"></div>
        <p class="text-gray-600">加载中...</p>
      </div>
    </div>

    <!-- 艺术品详情 -->
    <div v-else-if="artwork" class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <!-- 返回按钮 -->
      <button
        @click="$router.back()"
        class="flex items-center gap-2 text-gray-600 hover:text-museum-gold transition-colors mb-8"
      >
        <ArrowLeft class="w-5 h-5" />
        <span class="text-sm uppercase tracking-wider">返回</span>
      </button>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-12">
        <!-- 左侧：图片 -->
        <div class="space-y-6">
          <div class="aspect-square bg-white rounded-sm overflow-hidden shadow-lg">
            <img
              :src="artwork.coverImage || '/placeholder.jpg'"
              :alt="artwork.name"
              class="w-full h-full object-contain"
            />
          </div>
        </div>

        <!-- 右侧：信息 -->
        <div class="space-y-8">
          <div>
            <h1 class="text-4xl md:text-5xl font-serif font-bold text-museum-900 mb-4">
              {{ artwork.name }}
            </h1>
            <p class="text-xl text-gray-600 mb-2">{{ artwork.author || '佚名' }}</p>
            <p v-if="artwork.creationYear" class="text-lg text-gray-500">
              {{ artwork.creationYear }}
            </p>
          </div>

          <!-- 基本信息 -->
          <div class="border-t border-b border-gray-200 py-6 space-y-4">
            <div v-if="artwork.categoryName" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">类别</span>
              <span class="flex-1 text-museum-900">{{ artwork.categoryName }}</span>
            </div>
            <div v-if="artwork.material" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">材质</span>
              <span class="flex-1 text-museum-900">{{ artwork.material }}</span>
            </div>
            <div v-if="artwork.dimensions" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">尺寸</span>
              <span class="flex-1 text-museum-900">{{ artwork.dimensions }}</span>
            </div>
            <div v-if="artwork.museumName" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">收藏</span>
              <span class="flex-1 text-museum-900">{{ artwork.museumName }}</span>
            </div>
          </div>

          <!-- 描述 -->
          <div v-if="artwork.description" class="space-y-4">
            <h2 class="text-2xl font-serif font-semibold text-museum-900">作品介绍</h2>
            <p class="text-gray-700 leading-relaxed whitespace-pre-line">
              {{ artwork.description }}
            </p>
          </div>

          <!-- 统计信息 -->
          <div class="flex items-center gap-6 text-sm text-gray-500">
            <div class="flex items-center gap-2">
              <Eye class="w-5 h-5" />
              <span>{{ artwork.viewCount || 0 }} 次浏览</span>
            </div>
            <div v-if="artwork.createTime" class="flex items-center gap-2">
              <Calendar class="w-5 h-5" />
              <span>收录于 {{ formatDate(artwork.createTime) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else class="flex items-center justify-center min-h-screen">
      <div class="text-center">
        <p class="text-gray-600 mb-4">艺术品不存在</p>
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
import { getArtworkById } from '@/api/artwork'
import { ArrowLeft, Eye, Calendar } from 'lucide-vue-next'

const route = useRoute()
const artwork = ref(null)
const loading = ref(false)

const loadArtwork = async () => {
  loading.value = true
  try {
    const res = await getArtworkById(route.params.id)
    artwork.value = res.data
  } catch (error) {
    console.error('加载艺术品详情失败:', error)
  } finally {
    loading.value = false
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
}

onMounted(() => {
  loadArtwork()
})
</script>
