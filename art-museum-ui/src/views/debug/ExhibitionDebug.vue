<template>
  <div class="p-8">
    <h1 class="text-2xl font-bold mb-4">Exhibition Data Debug</h1>
    
    <div class="mb-4">
      <button 
        @click="fetchData" 
        class="px-4 py-2 bg-blue-500 text-white rounded"
      >
        Fetch Exhibitions
      </button>
    </div>

    <div v-if="loading" class="text-gray-600">Loading...</div>
    <div v-if="error" class="text-red-600">Error: {{ error }}</div>

    <div v-if="exhibitions.length > 0" class="space-y-4">
      <h2 class="text-xl font-semibold">Exhibitions ({{ exhibitions.length }})</h2>
      <div 
        v-for="exhibition in exhibitions" 
        :key="exhibition.id"
        class="border p-4 rounded"
      >
        <pre class="text-xs overflow-auto">{{ JSON.stringify(exhibition, null, 2) }}</pre>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { getExhibitions } from '@/api/exhibition'

const exhibitions = ref([])
const loading = ref(false)
const error = ref(null)

const fetchData = async () => {
  loading.value = true
  error.value = null
  try {
    const response = await getExhibitions()
    console.log('Full response:', response)
    
    if (response.data && response.data.records) {
      exhibitions.value = response.data.records
    } else if (Array.isArray(response.data)) {
      exhibitions.value = response.data
    } else {
      exhibitions.value = []
    }
  } catch (err) {
    error.value = err.message
    console.error('Error:', err)
  } finally {
    loading.value = false
  }
}
</script>
