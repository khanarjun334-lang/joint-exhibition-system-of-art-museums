<template>
  <nav class="sticky top-0 z-50 bg-museum-50/90 backdrop-blur-md border-b border-gray-200">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div class="flex justify-between items-center h-20">
        
        <!-- Logo和品牌名称 -->
        <div class="flex items-center cursor-pointer group flex-shrink-0" @click="navigateHome">
          <div class="w-8 h-8 bg-museum-900 text-white flex items-center justify-center font-serif text-xl font-bold rounded-sm group-hover:bg-museum-gold transition-colors duration-300">
            M
          </div>
          <span class="ml-3 text-2xl font-serif font-bold tracking-tight text-museum-900 group-hover:text-museum-gold transition-colors">
            艺联
          </span>
        </div>

        <!-- 导航链接 (桌面端) - 绝对居中 -->
        <div class="hidden md:flex space-x-12 absolute left-1/2 transform -translate-x-1/2">
          <button 
            @click="navigateHome" 
            class="text-museum-800 hover:text-museum-gold font-sans font-medium uppercase tracking-widest text-xs transition-colors"
          >
            首页
          </button>
          <button 
            @click="navigateExhibitions" 
            class="text-museum-800 hover:text-museum-gold font-sans font-medium uppercase tracking-widest text-xs transition-colors"
          >
            展览
          </button>
          <button 
            @click="navigateArtworks"
            class="text-museum-800 hover:text-museum-gold font-sans font-medium uppercase tracking-widest text-xs transition-colors"
          >
            馆藏
          </button>
          <button 
            @click="navigateMuseums"
            class="text-museum-800 hover:text-museum-gold font-sans font-medium uppercase tracking-widest text-xs transition-colors"
          >
            美术馆
          </button>
          <button 
            @click="navigateNews"
            class="text-museum-800 hover:text-museum-gold font-sans font-medium uppercase tracking-widest text-xs transition-colors"
          >
            资讯
          </button>
        </div>

        <!-- 右侧按钮 -->
        <div class="flex items-center space-x-4 sm:space-x-6">
          <!-- 未登录状态 -->
          <template v-if="!userStore.token">
            <button
              @click="navigateLogin"
              class="hidden sm:flex items-center px-5 py-2 border border-museum-900 text-museum-900 font-sans text-xs font-bold uppercase tracking-widest hover:bg-museum-900 hover:text-white transition-colors duration-300 rounded-sm"
            >
              登录
            </button>
            <button
              @click="navigateRegister"
              class="hidden sm:flex items-center px-5 py-2 bg-museum-900 text-white font-sans text-xs font-bold uppercase tracking-widest hover:bg-museum-gold transition-colors duration-300 rounded-sm"
            >
              注册
            </button>
          </template>
          
          <!-- 已登录状态 -->
          <template v-else>
            <button
              @click="navigateReservations"
              class="hidden sm:flex items-center px-5 py-2 bg-museum-900 text-white font-sans text-xs font-bold uppercase tracking-widest hover:bg-museum-gold transition-colors duration-300 rounded-sm"
            >
              <Ticket class="w-4 h-4 mr-2" />
              我的预约
            </button>
            <div class="relative hidden sm:block">
              <button
                @click="toggleUserMenu"
                class="flex items-center gap-2 text-museum-800 hover:text-museum-gold transition-colors"
              >
                <User class="w-5 h-5" />
                <span class="text-sm font-medium">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
                <ChevronDown class="w-4 h-4" />
              </button>
              
              <!-- 用户下拉菜单 -->
              <div
                v-if="showUserMenu"
                class="absolute right-0 mt-2 w-48 bg-white rounded-sm shadow-lg border border-gray-200 py-2 z-50"
              >
                <button
                  @click="handleLogout"
                  class="w-full px-4 py-2 text-left text-sm text-gray-700 hover:bg-gray-100 transition-colors"
                >
                  退出登录
                </button>
              </div>
            </div>
          </template>
          
          <button class="md:hidden text-museum-800" @click="toggleMobileMenu">
            <Menu class="w-6 h-6" />
          </button>
        </div>
      </div>

      <!-- 移动端菜单 -->
      <div v-if="showMobileMenu" class="md:hidden py-4 border-t border-gray-200">
        <div class="flex flex-col space-y-4">
          <button 
            @click="navigateHome" 
            class="text-museum-800 hover:text-museum-gold font-sans font-medium uppercase tracking-widest text-xs transition-colors text-left"
          >
            首页
          </button>
          <button 
            @click="navigateExhibitions" 
            class="text-museum-800 hover:text-museum-gold font-sans font-medium uppercase tracking-widest text-xs transition-colors text-left"
          >
            展览
          </button>
          <button 
            @click="navigateArtworks"
            class="text-museum-800 hover:text-museum-gold font-sans font-medium uppercase tracking-widest text-xs transition-colors text-left"
          >
            馆藏
          </button>
          <button 
            @click="navigateMuseums"
            class="text-museum-800 hover:text-museum-gold font-sans font-medium uppercase tracking-widest text-xs transition-colors text-left"
          >
            美术馆
          </button>
          <button 
            @click="navigateNews"
            class="text-museum-800 hover:text-museum-gold font-sans font-medium uppercase tracking-widest text-xs transition-colors text-left"
          >
            资讯
          </button>
          
          <!-- 移动端登录/注册 -->
          <div class="pt-4 border-t border-gray-200 space-y-2">
            <template v-if="!userStore.token">
              <button
                @click="navigateLogin"
                class="w-full px-4 py-2 border border-museum-900 text-museum-900 font-sans text-xs font-bold uppercase tracking-widest hover:bg-museum-900 hover:text-white transition-colors rounded-sm"
              >
                登录
              </button>
              <button
                @click="navigateRegister"
                class="w-full px-4 py-2 bg-museum-900 text-white font-sans text-xs font-bold uppercase tracking-widest hover:bg-museum-gold transition-colors rounded-sm"
              >
                注册
              </button>
            </template>
            <template v-else>
              <button
                @click="navigateReservations"
                class="w-full px-4 py-2 bg-museum-900 text-white font-sans text-xs font-bold uppercase tracking-widest hover:bg-museum-gold transition-colors rounded-sm text-left"
              >
                我的预约
              </button>
              <button
                @click="handleLogout"
                class="w-full px-4 py-2 text-left text-sm text-gray-700 hover:bg-gray-100 transition-colors rounded-sm"
              >
                退出登录
              </button>
            </template>
          </div>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Menu, Search, Ticket, User, ChevronDown } from 'lucide-vue-next'
import { confirm, toast } from '@/utils/dialog'

const router = useRouter()
const userStore = useUserStore()
const showMobileMenu = ref(false)
const showUserMenu = ref(false)

const navigateHome = () => {
  router.push('/')
  showMobileMenu.value = false
}

const navigateExhibitions = () => {
  router.push('/exhibitions')
  showMobileMenu.value = false
}

const navigateArtworks = () => {
  router.push('/artworks')
  showMobileMenu.value = false
}

const navigateMuseums = () => {
  router.push('/museums')
  showMobileMenu.value = false
}

const navigateNews = () => {
  router.push('/news')
  showMobileMenu.value = false
}

const navigateLogin = () => {
  router.push('/login')
  showMobileMenu.value = false
}

const navigateRegister = () => {
  router.push('/register')
  showMobileMenu.value = false
}

const navigateReservations = () => {
  router.push('/my-reservations')
  showMobileMenu.value = false
  showUserMenu.value = false
}

const toggleMobileMenu = () => {
  showMobileMenu.value = !showMobileMenu.value
}

const toggleUserMenu = () => {
  showUserMenu.value = !showUserMenu.value
}

const handleLogout = async () => {
  const result = await confirm('确定要退出登录吗？', '退出登录')
  if (result) {
    userStore.logout()
    showUserMenu.value = false
    showMobileMenu.value = false
    toast.success('已退出登录')
    router.push('/login')
  }
}

// 点击外部关闭用户菜单
if (typeof window !== 'undefined') {
  window.addEventListener('click', (e) => {
    if (!e.target.closest('.relative')) {
      showUserMenu.value = false
    }
  })
}
</script>

<style scoped>
/* 额外的样式可以在这里添加 */
</style>
