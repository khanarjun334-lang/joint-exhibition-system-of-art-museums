<template>
  <div class="min-h-screen bg-museum-50">
    <!-- 页面标题 -->
    <div class="bg-white border-b border-gray-200">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <h1 class="text-4xl md:text-5xl font-serif font-bold text-museum-900 mb-4">馆藏艺术</h1>
        <p class="text-lg text-gray-600 max-w-2xl">探索珍贵艺术品，感受文化魅力</p>
      </div>
    </div>

    <!-- 搜索和筛选 -->
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div class="flex flex-col sm:flex-row gap-4 items-center justify-between">
        <div class="relative w-full sm:w-96">
          <input
            v-model="searchKeyword"
            @keyup.enter="handleSearch"
            type="text"
            placeholder="搜索艺术品名称或作者..."
            class="w-full px-4 py-3 pl-12 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
          />
          <Search class="absolute left-4 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
        </div>
        <button
          @click="handleSearch"
          class="w-full sm:w-auto px-8 py-3 bg-museum-900 text-white font-sans text-xs font-bold uppercase tracking-widest hover:bg-museum-gold transition-colors duration-300 rounded-sm"
        >
          搜索
        </button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading && artworks.length === 0" class="flex items-center justify-center py-20">
      <div class="text-center">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-museum-900 mx-auto mb-4"></div>
        <p class="text-gray-600">加载中...</p>
      </div>
    </div>

    <!-- 艺术品网格 -->
    <div v-else class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div v-if="artworks.length > 0" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-8">
        <div
          v-for="artwork in artworks"
          :key="artwork.id"
          @click="viewArtworkDetail(artwork.id)"
          class="group cursor-pointer bg-white rounded-sm overflow-hidden shadow-sm hover:shadow-xl transition-all duration-500"
        >
          <div class="relative h-64 overflow-hidden bg-gray-100">
            <img
              :src="artwork.coverImage || '/placeholder.jpg'"
              :alt="artwork.name"
              class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-700"
            />
            <div class="absolute inset-0 bg-black opacity-0 group-hover:opacity-20 transition-opacity duration-300"></div>
          </div>
          <div class="p-6">
            <h3 class="text-lg font-serif font-semibold text-museum-900 mb-2 line-clamp-1">
              {{ artwork.name }}
            </h3>
            <p class="text-sm text-gray-600 mb-3">{{ artwork.author || '佚名' }}</p>
            <div class="flex items-center justify-between text-xs text-gray-500">
              <span v-if="artwork.categoryName" class="px-3 py-1 bg-gray-100 rounded-full">
                {{ artwork.categoryName }}
              </span>
              <span class="flex items-center gap-1">
                <Eye class="w-4 h-4" />
                {{ artwork.viewCount || 0 }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="text-center py-20">
        <p class="text-gray-500 text-lg">暂无艺术品</p>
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
import { searchArtworks } from '@/api/artwork'
import { Search, Eye } from 'lucide-vue-next'

const router = useRouter()

const artworks = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const loadArtworks = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: searchKeyword.value
    }
    const res = await searchArtworks(params)
    artworks.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载艺术品失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadArtworks()
}

const changePage = (newPage) => {
  if (newPage >= 1 && newPage <= totalPages.value) {
    pageNum.value = newPage
    loadArtworks()
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

const viewArtworkDetail = (id) => {
  router.push(`/artworks/${id}`)
}

onMounted(() => {
  loadArtworks()
})
</script>
