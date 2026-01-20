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
        <!-- 左侧：图片画廊 -->
        <div class="space-y-6">
          <!-- 主图 -->
          <div class="aspect-square bg-white rounded-sm overflow-hidden shadow-lg">
            <img
              :src="currentImage"
              :alt="artwork.name"
              class="w-full h-full object-contain"
            />
          </div>
          
          <!-- 缩略图 -->
          <div v-if="imagesList.length > 1" class="flex gap-3 overflow-x-auto pb-2">
            <div
              v-for="(img, index) in imagesList"
              :key="index"
              @click="currentImageIndex = index"
              :class="[
                'flex-shrink-0 w-20 h-20 rounded-sm overflow-hidden cursor-pointer border-2 transition-all',
                currentImageIndex === index 
                  ? 'border-museum-gold shadow-md' 
                  : 'border-gray-200 hover:border-gray-400'
              ]"
            >
              <img
                :src="img"
                :alt="`图片${index + 1}`"
                class="w-full h-full object-cover"
              />
            </div>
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
            
            <!-- 状态标签 -->
            <div v-if="artwork.physicalStatus" class="mt-4">
              <span 
                :class="[
                  'inline-block px-4 py-2 text-sm font-bold uppercase tracking-wider rounded-sm',
                  artwork.physicalStatus === 1 ? 'bg-green-100 text-green-800' : 
                  artwork.physicalStatus === 2 ? 'bg-blue-100 text-blue-800' : 
                  'bg-gray-100 text-gray-800'
                ]"
              >
                {{ getStatusText(artwork.physicalStatus) }}
              </span>
            </div>
          </div>

          <!-- 基本信息 -->
          <div class="border-t border-b border-gray-200 py-6 space-y-4">
            <div v-if="artwork.categoryName" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">类别</span>
              <span class="flex-1 text-museum-900">{{ artwork.categoryName }}</span>
            </div>
            <div v-if="artwork.creationYear" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">创作年份</span>
              <span class="flex-1 text-museum-900">{{ artwork.creationYear }}</span>
            </div>
            <div v-if="artwork.artStyle" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">艺术流派</span>
              <span class="flex-1 text-museum-900">{{ artwork.artStyle }}</span>
            </div>
            <div v-if="artwork.material" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">材质</span>
              <span class="flex-1 text-museum-900">{{ artwork.material }}</span>
            </div>
            <div v-if="artwork.dimensions" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">尺寸</span>
              <span class="flex-1 text-museum-900">{{ artwork.dimensions }}</span>
            </div>
            <div v-if="artwork.collectionNo" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">收藏编号</span>
              <span class="flex-1 text-museum-900 font-mono">{{ artwork.collectionNo }}</span>
            </div>
            <div v-if="artwork.museumName" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">收藏</span>
              <span class="flex-1 text-museum-900">{{ artwork.museumName }}</span>
            </div>
            <div v-if="artwork.currentLocation" class="flex items-start">
              <span class="w-24 text-sm text-gray-500 uppercase tracking-wider">当前位置</span>
              <span class="flex-1 text-museum-900">{{ artwork.currentLocation }}</span>
            </div>
          </div>

          <!-- 描述 -->
          <div v-if="artwork.description" class="space-y-4">
            <h2 class="text-2xl font-serif font-semibold text-museum-900">作品介绍</h2>
            <p class="text-gray-700 leading-relaxed whitespace-pre-line">
              {{ artwork.description }}
            </p>
          </div>

          <!-- CMS 内容提示 -->
          <div v-if="hasCmsContent" class="bg-blue-50 border-l-4 border-blue-500 p-4 rounded">
            <p class="text-blue-800 font-medium">
              📖 此作品有详细的策展内容，请查看下方完整介绍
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
      
      <!-- CMS 策展内容 -->
      <div v-if="hasCmsContent" class="mt-16">
        <div class="mb-6">
          <h2 class="text-3xl font-serif font-bold text-museum-900">策展内容</h2>
          <p class="text-gray-600 mt-2">由专业策展人精心编排的深度解读</p>
        </div>
        
        <div class="grid grid-cols-1 lg:grid-cols-4 gap-8">
          <!-- 左侧导航 -->
          <div class="lg:col-span-1">
            <div class="sticky top-4 bg-white rounded-lg shadow-md p-6">
              <h3 class="text-lg font-semibold text-museum-900 mb-4">目录</h3>
              <nav class="space-y-2">
                <a
                  v-for="(value, key) in parsedCmsData"
                  :key="key"
                  :href="`#cms-${key}`"
                  @click.prevent="scrollToSection(key)"
                  class="block py-2 px-3 text-sm text-gray-700 hover:text-museum-gold hover:bg-gray-50 rounded transition-colors cursor-pointer"
                  :class="{ 'bg-museum-gold bg-opacity-10 text-museum-gold font-medium': activeSection === key }"
                >
                  {{ formatFieldName(key) }}
                </a>
              </nav>
            </div>
          </div>
          
          <!-- 右侧内容 -->
          <div class="lg:col-span-3">
            <div class="bg-white rounded-lg shadow-md p-8 space-y-12">
              <div
                v-for="(value, key) in parsedCmsData"
                :key="key"
                :id="`cms-${key}`"
                class="cms-section scroll-mt-4"
              >
                <h3 class="text-2xl font-serif font-bold text-museum-900 mb-4 pb-2 border-b-2 border-museum-gold">
                  {{ formatFieldName(key) }}
                </h3>
                
                <div class="cms-content">
                  <!-- 富文本内容 -->
                  <div v-if="isHtmlContent(value)" v-html="value" class="prose prose-lg max-w-none text-gray-700"></div>
                  
                  <!-- 单张图片 -->
                  <div v-else-if="isImageUrl(value)" class="my-6">
                    <img 
                      :src="value" 
                      :alt="formatFieldName(key)"
                      class="rounded-lg shadow-lg w-full max-w-3xl mx-auto"
                      @error="handleImageError"
                    />
                  </div>
                  
                  <!-- 图片列表 -->
                  <div v-else-if="isImageList(value)" class="grid grid-cols-1 md:grid-cols-2 gap-6 my-6">
                    <div v-for="(img, idx) in parseImageList(value)" :key="idx" class="overflow-hidden rounded-lg shadow-md bg-gray-100">
                      <img 
                        :src="img" 
                        :alt="`${formatFieldName(key)} ${idx + 1}`"
                        class="w-full h-64 object-contain hover:scale-105 transition-transform duration-300"
                        @error="handleImageError"
                      />
                    </div>
                  </div>
                  
                  <!-- 普通文本 -->
                  <p v-else class="text-gray-700 leading-relaxed text-lg whitespace-pre-line">{{ value }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 相关艺术品推荐 -->
      <div v-if="artwork.relatedArtworks && artwork.relatedArtworks.length > 0" class="mt-16">
        <h2 class="text-3xl font-serif font-bold text-museum-900 mb-8">相关推荐</h2>
        <div class="grid grid-cols-2 md:grid-cols-3 gap-6">
          <div 
            v-for="related in artwork.relatedArtworks" 
            :key="related.id"
            @click="$router.push(`/artworks/${related.id}`)"
            class="group cursor-pointer"
          >
            <div class="aspect-square bg-white rounded-sm overflow-hidden shadow-md mb-3">
              <img
                :src="related.coverImage || '/placeholder.jpg'"
                :alt="related.name"
                class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
              />
            </div>
            <h3 class="font-serif font-semibold text-museum-900 group-hover:text-museum-gold transition-colors">
              {{ related.name }}
            </h3>
            <p class="text-sm text-gray-600">{{ related.author || '佚名' }}</p>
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
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { getArtworkById } from '@/api/artwork'
import { getContentByArtworkId } from '@/api/artworkContent'
import { ArrowLeft, Eye, Calendar } from 'lucide-vue-next'

const route = useRoute()
const artwork = ref(null)
const loading = ref(false)
const currentImageIndex = ref(0)
const activeSection = ref('')

// CMS 相关
const cmsContent = ref(null)
const hasCmsContent = computed(() => cmsContent.value && cmsContent.value.published === 1)

// 解析图片列表
const imagesList = computed(() => {
  if (!artwork.value) return []
  
  if (artwork.value.images) {
    try {
      const parsed = JSON.parse(artwork.value.images)
      return Array.isArray(parsed) ? parsed : []
    } catch (e) {
      return []
    }
  }
  // 如果没有 images 字段，至少显示封面图
  return artwork.value.coverImage ? [artwork.value.coverImage] : ['/placeholder.jpg']
})

// 当前显示的图片
const currentImage = computed(() => {
  return imagesList.value[currentImageIndex.value] || '/placeholder.jpg'
})

// 解析 CMS 内容数据
const parsedCmsData = computed(() => {
  if (!cmsContent.value || !cmsContent.value.contentData) return {}
  try {
    const data = JSON.parse(cmsContent.value.contentData)
    console.log('Parsed CMS Data:', data)
    // 打印每个字段的类型和值
    Object.keys(data).forEach(key => {
      console.log(`Field "${key}":`, {
        type: typeof data[key],
        value: data[key],
        isImage: isImageUrl(data[key]),
        isImageList: isImageList(data[key])
      })
    })
    return data
  } catch (e) {
    console.error('Failed to parse CMS data:', e)
    return {}
  }
})

// 格式化字段名
const formatFieldName = (key) => {
  const nameMap = {
    'heroImage': '主图',
    'subtitle': '副标题',
    'story': '作品故事',
    'details': '作品细节',
    'artistIntro': '艺术家介绍',
    'quote': '引言',
    'background': '创作背景',
    'timeline': '创作历程',
    'sections': '章节内容'
  }
  return nameMap[key] || key
}

// 判断是否为HTML内容
const isHtmlContent = (value) => {
  return typeof value === 'string' && (value.includes('<p>') || value.includes('<div>') || value.includes('<h'))
}

// 判断是否为图片URL
const isImageUrl = (value) => {
  if (typeof value !== 'string' || !value) return false
  const trimmed = value.trim()
  // 排除 blob URL
  if (trimmed.startsWith('blob:')) return false
  // 检查是否为单个图片URL（不包含换行符）
  return !trimmed.includes('\n') && 
         (trimmed.startsWith('/uploads/') || 
          trimmed.startsWith('http://') || 
          trimmed.startsWith('https://')) &&
         /\.(jpg|jpeg|png|gif|webp|svg)$/i.test(trimmed)
}

// 判断是否为图片列表
const isImageList = (value) => {
  if (typeof value !== 'string' || !value) return false
  
  // 尝试多种分隔符：换行符、空格、逗号
  const separators = ['\n', ' ', ',']
  for (const sep of separators) {
    if (value.includes(sep)) {
      const parts = value.split(sep).map(s => s.trim()).filter(s => s)
      // 过滤掉 blob URL
      const validParts = parts.filter(part => 
        !part.startsWith('blob:') && 
        (part.startsWith('/uploads/') || part.startsWith('http'))
      )
      if (validParts.length >= 1) {
        return true
      }
    }
  }
  
  return false
}

// 解析图片列表
const parseImageList = (value) => {
  if (typeof value === 'string') {
    // 尝试多种分隔符
    let urls = []
    if (value.includes('\n')) {
      urls = value.split('\n')
    } else if (value.includes(',')) {
      urls = value.split(',')
    } else if (value.includes(' ')) {
      urls = value.split(' ')
    } else {
      urls = [value]
    }
    
    return urls
      .map(url => url.trim())
      .filter(url => url && !url.startsWith('blob:')) // 过滤掉空字符串和 blob URL
  }
  if (Array.isArray(value)) {
    return value.filter(url => url && !url.startsWith('blob:'))
  }
  return []
}

// 滚动到指定章节
const scrollToSection = (key) => {
  activeSection.value = key
  const element = document.getElementById(`cms-${key}`)
  if (element) {
    const offset = 80 // 顶部偏移量
    const elementPosition = element.getBoundingClientRect().top
    const offsetPosition = elementPosition + window.pageYOffset - offset
    
    window.scrollTo({
      top: offsetPosition,
      behavior: 'smooth'
    })
  }
}

// 处理图片加载错误
const handleImageError = (event) => {
  console.error('Image failed to load:', event.target.src)
  // 防止无限循环
  if (event.target.dataset.errorHandled) return
  event.target.dataset.errorHandled = 'true'
  
  // 使用 data URL 作为占位图，避免再次请求
  event.target.src = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="400" height="300"%3E%3Crect fill="%23f0f0f0" width="400" height="300"/%3E%3Ctext fill="%23999" x="50%25" y="50%25" dominant-baseline="middle" text-anchor="middle" font-family="sans-serif" font-size="18"%3E图片加载失败%3C/text%3E%3C/svg%3E'
  event.target.classList.add('error-image')
}

const loadArtwork = async () => {
  loading.value = true
  try {
    const res = await getArtworkById(route.params.id)
    artwork.value = res.data
    
    // 加载 CMS 内容
    try {
      const cmsRes = await getContentByArtworkId(route.params.id)
      if (cmsRes.data && cmsRes.data.published === 1) {
        cmsContent.value = cmsRes.data
        console.log('CMS Content Loaded:', cmsContent.value)
      } else {
        console.log('No published CMS content')
      }
    } catch (e) {
      console.log('No CMS content available')
    }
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

const getStatusText = (status) => {
  const statusMap = {
    1: '在库',
    2: '展出中',
    3: '借出',
    4: '修复中'
  }
  return statusMap[status] || '未知'
}

onMounted(() => {
  loadArtwork()
})
</script>
