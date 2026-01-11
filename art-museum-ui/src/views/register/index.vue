<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-left">
        <div class="brand">
          <icon-palette :size="48" />
          <h1>艺术展览</h1>
          <p>加入我们，开启艺术之旅</p>
        </div>
      </div>
      <div class="register-right">
        <a-card class="register-card">
          <h2>用户注册</h2>
          <a-form ref="formRef" :model="form" :rules="rules" layout="vertical" size="large">
            <a-form-item field="username" label="用户名">
              <a-input v-model="form.username" placeholder="请输入用户名">
                <template #prefix><icon-user /></template>
              </a-input>
            </a-form-item>
            <a-form-item field="password" label="密码">
              <a-input-password v-model="form.password" placeholder="请输入密码（至少6位）">
                <template #prefix><icon-lock /></template>
              </a-input-password>
            </a-form-item>
            <a-form-item field="confirmPassword" label="确认密码">
              <a-input-password v-model="form.confirmPassword" placeholder="请再次输入密码">
                <template #prefix><icon-lock /></template>
              </a-input-password>
            </a-form-item>
            <a-form-item field="nickname" label="昵称">
              <a-input v-model="form.nickname" placeholder="请输入昵称">
                <template #prefix><icon-idcard /></template>
              </a-input>
            </a-form-item>
            <a-row :gutter="16">
              <a-col :span="12">
                <a-form-item field="email" label="邮箱">
                  <a-input v-model="form.email" placeholder="请输入邮箱" />
                </a-form-item>
              </a-col>
              <a-col :span="12">
                <a-form-item field="phone" label="手机号">
                  <a-input v-model="form.phone" placeholder="请输入手机号" />
                </a-form-item>
              </a-col>
            </a-row>
            <a-form-item>
              <a-button type="primary" long size="large" :loading="loading" @click="handleRegister">
                注册
              </a-button>
            </a-form-item>
          </a-form>
          <div class="register-footer">
            <a-link @click="$router.push('/login')">已有账号？立即登录</a-link>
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
import { register } from '@/api/auth'
import { Message } from '@arco-design/web-vue'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: '',
  phone: ''
})

const validateConfirmPassword = (value, callback) => {
  if (value !== form.password) {
    callback('两次输入的密码不一致')
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名' }],
  password: [
    { required: true, message: '请输入密码' },
    { minLength: 6, message: '密码长度不能少于6位' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码' },
    { validator: validateConfirmPassword }
  ],
  nickname: [{ required: true, message: '请输入昵称' }]
}

async function handleRegister() {
  const valid = await formRef.value?.validate()
  if (valid) return
  
  loading.value = true
  try {
    await register(form)
    Message.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.register-page {
  min-height: 100vh;
  background: #f7f8fa;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
}

.register-container {
  display: flex;
  width: 900px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.08);
}

.register-left {
  width: 360px;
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

.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.register-card {
  width: 100%;
  max-width: 400px;
  border: none;
  box-shadow: none;

  h2 {
    font-size: 24px;
    font-weight: 600;
    color: #1d2129;
    margin-bottom: 24px;
    text-align: center;
  }
}

.register-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
}
</style>
