<template>
  <div class="portal-layout">
    <!-- 顶部导航 - 使用博物馆主题导航 -->
    <UserNavbar />

    <!-- 主内容区 -->
    <main class="portal-main">
      <router-view />
    </main>

    <!-- 底部 - 使用博物馆主题底部 -->
    <UserFooter />
  </div>
</template>

<script setup>
import UserNavbar from '@/components/user/UserNavbar.vue'
import UserFooter from '@/components/user/UserFooter.vue'
</script>

<style scoped lang="scss">
.portal-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #faf9f7;
}

.portal-main {
  flex: 1;
  width: 100%;
}
</style>
