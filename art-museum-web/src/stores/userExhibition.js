import { defineStore } from 'pinia'
import { getExhibitions, getExhibitionDetail, getExhibitionArtworks } from '@/api/exhibition'

export const useUserExhibitionStore = defineStore('userExhibition', {
  state: () => ({
    exhibitions: [],
    currentExhibition: null,
    currentArtworks: [],
    loading: false,
    error: null
  }),
  
  getters: {
    // 获取精选展览（第一个展览）
    featuredExhibition: (state) => state.exhibitions[0] || null,
    
    // 根据ID获取展览
    getExhibitionById: (state) => (id) => {
      return state.exhibitions.find(e => e.id === parseInt(id))
    }
  },
  
  actions: {
    // 获取展览列表
    async fetchExhibitions() {
      this.loading = true
      this.error = null
      try {
        const response = await getExhibitions()
        console.log('API Response:', response)
        
        // 后端返回的是分页数据 IPage<ExhibitionVO>
        // response.data 包含 records, total, size, current 等字段
        if (response.data && response.data.records) {
          this.exhibitions = response.data.records || []
        } else if (Array.isArray(response.data)) {
          // 如果直接返回数组
          this.exhibitions = response.data
        } else {
          this.exhibitions = []
        }
        
        // 打印第一个展览对象查看结构
        if (this.exhibitions.length > 0) {
          console.log('First exhibition:', this.exhibitions[0])
        }
      } catch (error) {
        this.error = error.message || '获取展览列表失败'
        console.error('获取展览列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    // 获取展览详情
    async fetchExhibitionDetail(id) {
      this.loading = true
      this.error = null
      try {
        const response = await getExhibitionDetail(id)
        this.currentExhibition = response.data || null
      } catch (error) {
        this.error = error.message || '获取展览详情失败'
        console.error('获取展览详情失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    // 获取展览的艺术作品列表
    async fetchExhibitionArtworks(exhibitionId) {
      this.loading = true
      this.error = null
      try {
        console.log('Fetching artworks for exhibition:', exhibitionId)
        const response = await getExhibitionArtworks(exhibitionId)
        console.log('Artworks API response:', response)
        this.currentArtworks = response.data || []
        console.log('Current artworks set to:', this.currentArtworks)
      } catch (error) {
        this.error = error.message || '获取艺术作品列表失败'
        console.error('获取艺术作品列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    // 清除错误
    clearError() {
      this.error = null
    },
    
    // 重置当前展览和艺术作品
    resetCurrent() {
      this.currentExhibition = null
      this.currentArtworks = []
    }
  }
})
