<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="aside">
      <div class="logo">
        {{ isSuperAdmin ? '平台管理系统' : '美术馆管理系统' }}
      </div>
      <el-menu
        :default-active="route.path"
        router
        background-color="#1d2129"
        text-color="#c9cdd4"
        active-text-color="#fff"
        class="sidebar-menu"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        
        <!-- 平台管理功能（仅超级管理员可见） -->
        <template v-if="isSuperAdmin">
          <el-divider style="margin: 12px 16px; border-color: rgba(255,255,255,0.1);" />
          <div style="padding: 8px 20px; color: #86909c; font-size: 12px;">平台管理</div>
          <el-menu-item index="/admin/user">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/museum">
            <el-icon><OfficeBuilding /></el-icon>
            <span>美术馆管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/category">
            <el-icon><Menu /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
        </template>
        
        <!-- 基础管理功能 -->
        <el-divider style="margin: 12px 16px; border-color: rgba(255,255,255,0.1);" />
        <div style="padding: 8px 20px; color: #86909c; font-size: 12px;">业务管理</div>
        
        <el-menu-item index="/admin/artwork">
          <el-icon><Picture /></el-icon>
          <span>艺术品管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/exhibition">
          <el-icon><Calendar /></el-icon>
          <span>展览管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/joint-exhibition">
          <el-icon><Connection /></el-icon>
          <span>联合展览</span>
        </el-menu-item>
        <el-menu-item index="/admin/reservation">
          <el-icon><Tickets /></el-icon>
          <span>预约管理</span>
        </el-menu-item>
        <el-menu-item v-if="isSuperAdmin" index="/admin/artist">
          <el-icon><Avatar /></el-icon>
          <span>艺术家管理</span>
        </el-menu-item>
        
        <!-- CMS内容管理 -->
        <el-divider style="margin: 12px 16px; border-color: rgba(255,255,255,0.1);" />
        <div style="padding: 8px 20px; color: #86909c; font-size: 12px;">内容管理</div>
        
        <el-menu-item v-if="isSuperAdmin" index="/admin/banner">
          <el-icon><Picture /></el-icon>
          <span>轮播图管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/news">
          <el-icon><Document /></el-icon>
          <span>新闻管理</span>
        </el-menu-item>
        
        <el-menu-item v-if="isSuperAdmin" index="/admin/template">
          <el-icon><Files /></el-icon>
          <span>页面模板</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/artwork-content">
          <el-icon><EditPen /></el-icon>
          <span>内容编辑</span>
        </el-menu-item>
        
        <!-- 系统管理 -->
        <template v-if="isSuperAdmin || isMuseumAdmin">
          <el-divider style="margin: 12px 16px; border-color: rgba(255,255,255,0.1);" />
          <div style="padding: 8px 20px; color: #86909c; font-size: 12px;">系统管理</div>
          
          <!-- 操作日志 -->
          <el-menu-item index="/admin/log">
            <el-icon><Document /></el-icon>
            <span>操作日志</span>
          </el-menu-item>
          
          <!-- 系统配置（仅超级管理员可见） -->
          <el-menu-item v-if="isSuperAdmin" index="/admin/config">
            <el-icon><Setting /></el-icon>
            <span>系统配置</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <span class="page-title">{{ pageTitle }}</span>
          <!-- 显示当前用户的美术馆信息（美术馆管理员/员工） -->
          <span v-if="!isSuperAdmin && userStore.userInfo?.museumName" class="museum-badge">
            {{ userStore.userInfo.museumName }}
          </span>
        </div>
        <div class="header-right">
          <el-tag v-if="isSuperAdmin" type="danger" size="small" style="margin-right: 12px;">
            超级管理员
          </el-tag>
          <el-tag v-else-if="isMuseumAdmin" type="warning" size="small" style="margin-right: 12px;">
            美术馆管理员
          </el-tag>
          <el-tag v-else-if="isMuseumStaff" type="info" size="small" style="margin-right: 12px;">
            美术馆员工
          </el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              {{ userStore.userInfo?.nickname || userStore.userInfo?.username }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="portal">前台首页</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 使用store中的计算属性
const isSuperAdmin = computed(() => userStore.isSuperAdmin)
const isMuseumAdmin = computed(() => userStore.isMuseumAdmin)
const isMuseumStaff = computed(() => userStore.isMuseumStaff)

const pageTitles = {
  '/admin/dashboard': '仪表盘',
  '/admin/user': '用户管理',
  '/admin/museum': '美术馆管理',
  '/admin/category': '分类管理',
  '/admin/artwork': '艺术品管理',
  '/admin/exhibition': '展览管理',
  '/admin/joint-exhibition': '联合展览',
  '/admin/reservation': '预约管理',
  '/admin/log': '操作日志',
  '/admin/banner': '轮播图管理',
  '/admin/news': '新闻管理',
  '/admin/template': '页面模板',
  '/admin/artist': '艺术家管理',
  '/admin/artwork-content': '内容编辑',
  '/admin/config': '系统配置'
}

const pageTitle = computed(() => pageTitles[route.path] || '管理后台')

function handleCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'portal') {
    router.push('/')
  }
}
</script>

<style scoped lang="scss">
.admin-layout {
  height: 100vh;
}

.aside {
  background-color: #1d2129;
  overflow: hidden;
  display: flex;
  flex-direction: column;

  .logo {
    height: 64px;
    line-height: 64px;
    text-align: center;
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    flex-shrink: 0;
  }

  .sidebar-menu {
    flex: 1;
    overflow-y: auto;
    overflow-x: hidden;
    
    /* 自定义滚动条样式 - 更细更美观 */
    &::-webkit-scrollbar {
      width: 4px;
    }
    
    &::-webkit-scrollbar-track {
      background: transparent;
    }
    
    &::-webkit-scrollbar-thumb {
      background: rgba(255, 255, 255, 0.15);
      border-radius: 2px;
      
      &:hover {
        background: rgba(255, 255, 255, 0.25);
      }
    }
  }

  :deep(.el-menu) {
    border-right: none;
  }

  :deep(.el-menu-item) {
    &:hover {
      background-color: rgba(255, 255, 255, 0.05);
    }
    &.is-active {
      background-color: #165dff;
    }
  }
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;

  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .page-title {
      font-size: 16px;
      font-weight: 500;
      color: #1d2129;
    }
    
    .museum-badge {
      padding: 4px 12px;
      background: #f2f3f5;
      border-radius: 4px;
      font-size: 12px;
      color: #4e5969;
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    
    .user-info {
      cursor: pointer;
      display: flex;
      align-items: center;
      gap: 4px;
      color: #4e5969;

      &:hover {
        color: #165dff;
      }
    }
  }
}

.main {
  background: #f2f3f5;
  padding: 20px;
}
</style>
