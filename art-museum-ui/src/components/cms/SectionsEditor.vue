<template>
  <div class="sections-editor">
    <div class="sections-items">
      <div v-for="(section, index) in sections" :key="index" class="section-item">
        <div class="item-header">
          <span class="item-number">章节 {{ index + 1 }}</span>
          <el-button
            type="danger"
            size="small"
            link
            @click="removeSection(index)"
            :disabled="sections.length === 1"
          >
            删除
          </el-button>
        </div>
        <el-form label-width="80px" size="small">
          <el-form-item label="标题">
            <el-input v-model="section.title" placeholder="章节标题" @input="updateValue" />
          </el-form-item>
          <el-form-item label="内容">
            <el-input
              v-model="section.content"
              type="textarea"
              :rows="3"
              placeholder="章节内容"
              @input="updateValue"
            />
          </el-form-item>
          <el-form-item label="配图">
            <div class="image-input-group">
              <el-input v-model="section.image" placeholder="图片URL" @input="updateValue" />
              <el-upload
                :action="uploadUrl"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="(res) => handleUploadSuccess(res, index)"
                accept="image/*"
              >
                <el-button type="primary" size="small">上传</el-button>
              </el-upload>
            </div>
            <img v-if="section.image" :src="section.image" class="preview-img" />
          </el-form-item>
        </el-form>
      </div>
    </div>
    <el-button type="primary" size="small" @click="addSection" style="width: 100%">
      <el-icon><Plus /></el-icon> 添加章节
    </el-button>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue'])

const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${getToken()}` }))

const sections = ref([{ title: '', content: '', image: '' }])

// 初始化
watch(() => props.modelValue, (newVal) => {
  if (newVal) {
    try {
      const parsed = JSON.parse(newVal)
      if (Array.isArray(parsed) && parsed.length > 0) {
        sections.value = parsed
      }
    } catch (e) {
      // 保持默认值
    }
  }
}, { immediate: true })

function addSection() {
  sections.value.push({ title: '', content: '', image: '' })
  updateValue()
}

function removeSection(index) {
  if (sections.value.length > 1) {
    sections.value.splice(index, 1)
    updateValue()
  }
}

function handleUploadSuccess(res, index) {
  if (res.code === 200 && res.data) {
    sections.value[index].image = res.data
    ElMessage.success('上传成功')
    updateValue()
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

function updateValue() {
  emit('update:modelValue', JSON.stringify(sections.value))
}
</script>

<style scoped>
.sections-editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 16px;
  background: #fafafa;
}

.sections-items {
  margin-bottom: 12px;
}

.section-item {
  background: white;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 12px;
  margin-bottom: 12px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.item-number {
  font-weight: 600;
  color: #165dff;
}

.image-input-group {
  display: flex;
  gap: 8px;
  width: 100%;
}

.preview-img {
  max-width: 200px;
  max-height: 120px;
  margin-top: 8px;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}
</style>
