<template>
  <div class="image-uploader">
    <el-upload
      :action="uploadUrl"
      :headers="uploadHeaders"
      :on-success="handleSuccess"
      :on-remove="handleRemove"
      :file-list="fileList"
      :limit="limit"
      list-type="picture-card"
      accept="image/*"
      :multiple="multiple"
      drag
    >
      <el-icon class="upload-icon"><Plus /></el-icon>
      <div class="upload-text">拖拽或点击上传</div>
    </el-upload>
    <div v-if="tip" class="upload-tip">{{ tip }}</div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: { type: [String, Array], default: '' },
  multiple: { type: Boolean, default: false },
  limit: { type: Number, default: 10 },
  tip: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue'])

const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${getToken()}` }))
const fileList = ref([])

// 初始化 fileList
watch(() => props.modelValue, (newVal) => {
  if (props.multiple) {
    const urls = Array.isArray(newVal) ? newVal : (newVal ? newVal.split('\n').filter(u => u) : [])
    fileList.value = urls.map((url, index) => ({
      name: `image-${index}`,
      url: url,
      uid: Date.now() + index
    }))
  } else {
    fileList.value = newVal ? [{ name: 'image', url: newVal, uid: Date.now() }] : []
  }
}, { immediate: true })

function handleSuccess(res, file, fileListParam) {
  if (res.code === 200 && res.data) {
    ElMessage.success('上传成功')
    updateValue(fileListParam)
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

function handleRemove(file, fileListParam) {
  updateValue(fileListParam)
}

function updateValue(fileListParam) {
  const urls = fileListParam.map(f => {
    // 优先使用服务器返回的URL
    if (f.response && f.response.data) {
      return f.response.data
    }
    // 如果是已有的URL（编辑时），使用url属性
    if (f.url && !f.url.startsWith('blob:')) {
      return f.url
    }
    return null
  }).filter(u => u)
  
  console.log('ImageUploader updateValue:', urls)
  
  if (props.multiple) {
    emit('update:modelValue', urls)
  } else {
    emit('update:modelValue', urls[0] || '')
  }
}
</script>

<style scoped>
.image-uploader {
  width: 100%;
}

.upload-icon {
  font-size: 28px;
  color: #8c939d;
}

.upload-text {
  margin-top: 8px;
  font-size: 12px;
  color: #8c939d;
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

:deep(.el-upload-dragger) {
  padding: 20px;
}
</style>
