<template>
  <div class="portal-layout">
    <!-- 顶部导航 -->
    <header class="portal-header">
      <div class="header-container">
        <div class="logo" @click="router.push('/')">
          <icon-palette :size="28" />
          <span>艺术展览</span>
        </div>
        <nav class="nav-menu">
          <a-menu mode="horizontal" :selected-keys="[currentPath]">
            <a-menu-item key="/" @click="router.push('/')">首页</a-menu-item>
            <a-menu-item key="/exhibitions" @click="router.push('/exhibitions')">展览</a-menu-item>
            <a-menu-item key="/artworks" @click="router.push('/artworks')">艺术品</a-menu-item>
            <a-menu-item key="/museums" @click="router.push('/museums')">美术馆</a-menu-item>
          </a-menu>
        </nav>
        <div class="header-actions">
          <template v-if="userStore.token">
            <a-dropdown trigger="hover">
              <a-button type="text" class="user-btn">
                <icon-user />
                <span>{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
                <icon-down />
              </a-button>
              <template #content>
                <a-doption @click="router.push('/my-reservation')">
                  <icon-calendar /> 我的预约
                </a-doption>
                <a-doption v-if="isAdmin" @click="router.push('/admin/dashboard')">
                  <icon-settings /> 管理后台
                </a-doption>
                <a-divider style="margin: 4px 0" />
                <a-doption @click="handleLogout">
                  <icon-export /> 退出登录
                </a-doption>
              </template>
            </a-dropdown>
          </template>
          <template v-else>
            <a-button type="primary" @click="router.push('/login')">登录</a-button>
            <a-button @click="router.push('/register')">注册</a-button>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="portal-main">
      <router-view />
    </main>

    <!-- 底部 -->
    <footer class="portal-footer">
      <div class="footer-content">
        <div class="footer-info">
          <p>© 2024 美术馆联合展览系统</p>
          <p>探索艺术之美，感受文化魅力</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Message } from '@arco-design/web-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const currentPath = computed(() => {
  const path = route.path
  if (path.startsWith('/exhibitions')) return '/exhibitions'
  if (path.startsWith('/artworks')) return '/artworks'
  if (path.startsWith('/museums')) return '/museums'
  return path
})

const isAdmin = computed(() => {
  const role = userStore.userInfo?.role
  return role === 'ADMIN' || role === 'MUSEUM_ADMIN'
})

function handleLogout() {
  userStore.logout()
  Message.success('已退出登录')
  router.push('/')
}
</script>

<style scoped lang="scss">
.portal-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7f8fa;
}

.portal-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);

  .header-container {
    max-width: 1400px;
    margin: 0 auto;
    padding: 0 24px;
    height: 64px;
    display: flex;
    align-items: center;
    gap: 40px;
  }

  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 20px;
    font-weight: 600;
    color: #1d2129;
    cursor: pointer;
    white-space: nowrap;

    &:hover {
      color: #165dff;
    }
  }

  .nav-menu {
    flex: 1;
    :deep(.arco-menu-horizontal) {
      background: transparent;
      border: none;
    }
    :deep(.arco-menu-item) {
      font-size: 15px;
    }
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 12px;

    .user-btn {
      display: flex;
      align-items: center;
      gap: 6px;
      color: #1d2129;
    }
  }
}

.portal-main {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 24px;
}

.portal-footer {
  background: #1d2129;
  color: #fff;
  padding: 40px 24px;
  margin-top: auto;

  .footer-content {
    max-width: 1400px;
    margin: 0 auto;
    text-align: center;
  }

  .footer-info {
    p {
      margin: 8px 0;
      color: rgba(255, 255, 255, 0.7);
      font-size: 14px;

      &:first-child {
        font-size: 16px;
        color: #fff;
      }
    }
  }
}
</style>
