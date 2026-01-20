import { createRouter, createWebHistory } from 'vue-router'
import { getToken, getUser } from '@/utils/auth'

const routes = [
  {
    path: '/debug/router-test',
    name: 'RouterTest',
    component: () => import('@/views/debug/RouterTest.vue')
  },
  {
    path: '/debug/exhibitions',
    name: 'ExhibitionDebug',
    component: () => import('@/views/debug/ExhibitionDebug.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue')
  },
  {
    path: '/',
    component: () => import('@/layouts/PortalLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/user/UserHome.vue')
      },
      {
        path: 'exhibitions',
        name: 'ExhibitionList',
        component: () => import('@/views/user/UserExhibitions.vue')
      },
      {
        path: 'exhibitions/:id',
        name: 'ExhibitionDetail',
        component: () => import('@/views/user/UserExhibitionDetail.vue')
      },
      {
        path: 'artworks',
        name: 'ArtworkList',
        component: () => import('@/views/user/UserArtworks.vue')
      },
      {
        path: 'artworks/:id',
        name: 'ArtworkDetail',
        component: () => import('@/views/user/UserArtworkDetail.vue')
      },
      {
        path: 'museums',
        name: 'MuseumList',
        component: () => import('@/views/user/UserMuseums.vue')
      },
      {
        path: 'museums/:id',
        name: 'MuseumDetail',
        component: () => import('@/views/user/UserMuseumDetail.vue')
      },
      {
        path: 'news',
        name: 'NewsList',
        component: () => import('@/views/user/UserNewsList.vue')
      },
      {
        path: 'news/:id',
        name: 'NewsDetail',
        component: () => import('@/views/user/UserNewsDetail.vue')
      },
      {
        path: 'my-reservations',
        name: 'MyReservations',
        component: () => import('@/views/user/UserReservations.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'reservations/:id',
        name: 'ReservationDetail',
        component: () => import('@/views/user/UserReservationDetail.vue'),
        meta: { requiresAuth: true }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue')
      },
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('@/views/admin/user/index.vue')
      },
      {
        path: 'museum',
        name: 'MuseumManage',
        component: () => import('@/views/admin/museum/index.vue')
      },
      {
        path: 'category',
        name: 'CategoryManage',
        component: () => import('@/views/admin/category/index.vue')
      },
      {
        path: 'artwork',
        name: 'ArtworkManage',
        component: () => import('@/views/admin/artwork/index.vue')
      },
      {
        path: 'exhibition',
        name: 'ExhibitionManage',
        component: () => import('@/views/admin/exhibition/index.vue')
      },
      {
        path: 'joint-exhibition',
        name: 'JointExhibitionManage',
        component: () => import('@/views/admin/jointExhibition/index.vue')
      },
      {
        path: 'reservation',
        name: 'ReservationManage',
        component: () => import('@/views/admin/reservation/index.vue')
      },
      {
        path: 'log',
        name: 'LogManage',
        component: () => import('@/views/admin/log/index.vue')
      },
      {
        path: 'template',
        name: 'TemplateManage',
        component: () => import('@/views/admin/template/index.vue')
      },
      {
        path: 'artist',
        name: 'ArtistManage',
        component: () => import('@/views/admin/artist/index.vue')
      },
      {
        path: 'artwork-content',
        name: 'ArtworkContentManage',
        component: () => import('@/views/admin/artworkContent/index.vue')
      },
      {
        path: 'config',
        name: 'ConfigManage',
        component: () => import('@/views/admin/config/index.vue')
      },
      {
        path: 'banner',
        name: 'BannerManage',
        component: () => import('@/views/admin/banner/index.vue')
      },
      {
        path: 'news',
        name: 'NewsManage',
        component: () => import('@/views/admin/news/index.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = getToken()
  const user = getUser()
  
  // 检查是否需要登录
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  
  // 检查角色权限
  if (to.path.startsWith('/admin')) {
    // 访问后台管理系统，需要管理员权限
    if (!token) {
      next('/login')
      return
    }
    
    const role = user?.role
    
    // 检查是否有管理后台访问权限
    if (role !== 'SUPER_ADMIN' && role !== 'ADMIN' && role !== 'MUSEUM_ADMIN' && role !== 'MUSEUM_STAFF') {
      // 普通用户不能访问后台，跳转到前台首页
      console.warn('普通用户尝试访问后台，已拦截')
      next('/')
      return
    }
    
    // 检查平台管理功能的访问权限（仅超级管理员）
    const platformOnlyPaths = ['/admin/user', '/admin/museum', '/admin/config']
    if (platformOnlyPaths.includes(to.path)) {
      if (role !== 'SUPER_ADMIN' && role !== 'ADMIN') {
        console.warn('非超级管理员尝试访问平台管理功能，已拦截')
        next('/admin/dashboard')
        return
      }
    }
  }
  
  next()
})

// 导航后滚动到页面顶部
router.afterEach(() => {
  window.scrollTo(0, 0)
})

export default router
