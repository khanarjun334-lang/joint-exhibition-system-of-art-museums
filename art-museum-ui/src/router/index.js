import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'

const routes = [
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
        component: () => import('@/views/portal/Home.vue')
      },
      {
        path: 'exhibitions',
        name: 'ExhibitionList',
        component: () => import('@/views/portal/ExhibitionList.vue')
      },
      {
        path: 'exhibitions/:id',
        name: 'ExhibitionDetail',
        component: () => import('@/views/portal/ExhibitionDetail.vue')
      },
      {
        path: 'artworks',
        name: 'ArtworkList',
        component: () => import('@/views/portal/ArtworkList.vue')
      },
      {
        path: 'artworks/:id',
        name: 'ArtworkDetail',
        component: () => import('@/views/portal/ArtworkDetail.vue')
      },
      {
        path: 'artists',
        name: 'ArtistList',
        component: () => import('@/views/portal/ArtistList.vue')
      },
      {
        path: 'artists/:id',
        name: 'ArtistDetail',
        component: () => import('@/views/portal/ArtistDetail.vue')
      },
      {
        path: 'museums',
        name: 'MuseumList',
        component: () => import('@/views/portal/MuseumList.vue')
      },
      {
        path: 'museums/:id',
        name: 'MuseumDetail',
        component: () => import('@/views/portal/MuseumDetail.vue')
      },
      {
        path: 'my-reservation',
        name: 'MyReservation',
        component: () => import('@/views/portal/MyReservation.vue'),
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
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
