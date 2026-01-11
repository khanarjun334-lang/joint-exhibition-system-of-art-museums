<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-left">
        <div class="brand">
          <icon-palette :size="48" />
          <h1>艺术展览</h1>
          <p>探索艺术之美，感受文化魅力</p>
        </div>
      </div>
      <div class="login-right">
        <a-card class="login-card">
          <h2>欢迎登录</h2>
          <a-form ref="formRef" :model="form" :rules="rules" layout="vertical" size="large">
            <a-form-item field="username" label="用户名">
              <a-input v-model="form.username" placeholder="请输入用户名">
                <template #prefix><icon-user /></template>
              </a-input>
            </a-form-item>
            <a-form-item field="password" label="密码">
              <a-input-password v-model="form.password" placeholder="请输入密码">
                <template #prefix><icon-lock /></template>
              </a-input-password>
            </a-form-item>
            <a-form-item>
              <a-button type="primary" long size="large" :loading="loading" @click="handleLogin">
                登录
              </a-button>
            </a-form-item>
          </a-form>
          <div class="login-footer">
            <a-link @click="$router.push('/register')">没有账号？立即注册</a-link>
            <a-link @click="$router.push('/')">返回首页</a-link>
          </div>
        </a-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Message } from '@arco-design/web-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名' }],
  password: [{ required: true, message: '请输入密码' }]
}

async function handleLogin() {
  const valid = await formRef.value?.validate()
  if (valid) return
  
  loading.value = true
  try {
    await userStore.login(form)
    Message.success('登录成功')
    router.push('/')
  } catch (e) {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-page {
  min-height: 100vh;
  background: #f7f8fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-container {
  display: flex;
  width: 900px;
  min-height: 500px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.08);
}

.login-left {
  width: 400px;
  background: #1d2129;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;

  .brand {
    text-align: center;
    color: #fff;

    h1 {
      font-size: 32px;
      font-weight: 700;
      margin: 16px 0 8px;
    }

    p {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.7);
    }
  }
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.login-card {
  width: 100%;
  max-width: 360px;
  border: none;
  box-shadow: none;

  h2 {
    font-size: 24px;
    font-weight: 600;
    color: #1d2129;
    margin-bottom: 32px;
    text-align: center;
  }
}

.login-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
}
</style>
