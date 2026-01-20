<template>
  <div class="timeline-editor">
    <div class="timeline-items">
      <div v-for="(item, index) in items" :key="index" class="timeline-item">
        <div class="item-header">
          <span class="item-number">{{ index + 1 }}</span>
          <el-button
            type="danger"
            size="small"
            link
            @click="removeItem(index)"
            :disabled="items.length === 1"
          >
            删除
          </el-button>
        </div>
        <el-form label-width="80px" size="small">
          <el-form-item label="时间">
            <el-input v-model="item.time" placeholder="如：1889年" @input="updateValue" />
          </el-form-item>
          <el-form-item label="标题">
            <el-input v-model="item.title" placeholder="事件标题" @input="updateValue" />
          </el-form-item>
          <el-form-item label="描述">
            <el-input
              v-model="item.desc"
              type="textarea"
              :rows="2"
              placeholder="事件描述"
              @input="updateValue"
            />
          </el-form-item>
        </el-form>
      </div>
    </div>
    <el-button type="primary" size="small" @click="addItem" style="width: 100%">
      <el-icon><Plus /></el-icon> 添加时间节点
    </el-button>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Plus } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue'])

const items = ref([{ time: '', title: '', desc: '' }])

// 初始化
watch(() => props.modelValue, (newVal) => {
  if (newVal) {
    try {
      const parsed = JSON.parse(newVal)
      if (Array.isArray(parsed) && parsed.length > 0) {
        items.value = parsed
      }
    } catch (e) {
      // 保持默认值
    }
  }
}, { immediate: true })

function addItem() {
  items.value.push({ time: '', title: '', desc: '' })
  updateValue()
}

function removeItem(index) {
  if (items.value.length > 1) {
    items.value.splice(index, 1)
    updateValue()
  }
}

function updateValue() {
  emit('update:modelValue', JSON.stringify(items.value))
}
</script>

<style scoped>
.timeline-editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 16px;
  background: #fafafa;
}

.timeline-items {
  margin-bottom: 12px;
}

.timeline-item {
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
</style>
