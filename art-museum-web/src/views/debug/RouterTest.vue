<template>
  <div class="p-8">
    <h1 class="text-2xl font-bold mb-4">Router Test</h1>
    
    <div class="space-y-4">
      <button 
        @click="testRouterPush" 
        class="px-4 py-2 bg-blue-500 text-white rounded"
      >
        Test router.push('/login')
      </button>
      
      <button 
        @click="testWindowLocation" 
        class="px-4 py-2 bg-green-500 text-white rounded"
      >
        Test window.location.href = '/login'
      </button>
      
      <button 
        @click="testAlert" 
        class="px-4 py-2 bg-yellow-500 text-white rounded"
      >
        Test alert()
      </button>
      
      <div class="mt-4">
        <p>Current route: {{ currentRoute }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const currentRoute = computed(() => route.path)

const testRouterPush = () => {
  console.log('Testing router.push...')
  console.log('Router object:', router)
  router.push('/login').then(() => {
    console.log('Successfully pushed to /login')
  }).catch(err => {
    console.error('Router push failed:', err)
  })
}

const testWindowLocation = () => {
  console.log('Testing window.location.href...')
  window.location.href = '/login'
}

const testAlert = () => {
  alert('Test alert message')
}
</script>
