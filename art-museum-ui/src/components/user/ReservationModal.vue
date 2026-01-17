<template>
  <Modal
    :model-value="isOpen"
    @update:model-value="handleUpdateModelValue"
    title="预约参观"
    size="md"
    @close="closeModal"
  >
    <!-- 表单内容 -->
    <form @submit.prevent="handleSubmit" class="space-y-6">
      <!-- 展览信息 -->
      <div class="bg-museum-50 p-6 rounded-sm">
        <h3 class="font-serif font-semibold text-lg text-museum-900 mb-2">
          {{ exhibition?.name || exhibition?.title }}
        </h3>
        <p class="text-sm text-gray-600">
          {{ exhibition?.startDate }} — {{ exhibition?.endDate }}
        </p>
      </div>

      <!-- 参观日期 -->
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">
          参观日期 <span class="text-red-500">*</span>
        </label>
        <input
          v-model="formData.visitDate"
          type="date"
          :min="minDate"
          :max="maxDate"
          required
          class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
        />
      </div>

      <!-- 参观时段 -->
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">
          参观时段 <span class="text-red-500">*</span>
        </label>
        <select
          v-model="formData.visitTime"
          required
          class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
        >
          <option value="">请选择时段</option>
          <option value="10:00-12:00">上午 10:00-12:00</option>
          <option value="12:00-14:00">中午 12:00-14:00</option>
          <option value="14:00-16:00">下午 14:00-16:00</option>
          <option value="16:00-18:00">下午 16:00-18:00</option>
        </select>
      </div>

      <!-- 参观人数 -->
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">
          参观人数 <span class="text-red-500">*</span>
        </label>
        <input
          v-model.number="formData.visitorCount"
          type="number"
          min="1"
          max="10"
          required
          class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
        />
        <p class="text-xs text-gray-500 mt-1">最多可预约10人</p>
      </div>

      <!-- 联系电话 -->
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">
          联系电话 <span class="text-red-500">*</span>
        </label>
        <input
          v-model="formData.contactPhone"
          type="tel"
          pattern="[0-9]{11}"
          required
          placeholder="请输入11位手机号码"
          class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
        />
      </div>

      <!-- 备注 -->
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">
          备注（选填）
        </label>
        <textarea
          v-model="formData.remarks"
          rows="3"
          placeholder="如有特殊需求，请在此说明"
          class="w-full px-4 py-3 border border-gray-300 rounded-sm focus:outline-none focus:border-museum-gold transition-colors resize-none"
        ></textarea>
      </div>
    </form>

    <!-- 底部按钮 -->
    <template #footer>
      <div class="flex gap-4">
        <button
          type="button"
          @click="closeModal"
          class="flex-1 px-6 py-3 border border-gray-300 text-gray-700 rounded-sm hover:bg-gray-50 transition-colors font-medium"
        >
          取消
        </button>
        <button
          type="button"
          @click="handleSubmit"
          :disabled="submitting"
          class="flex-1 px-6 py-3 bg-museum-900 text-white rounded-sm hover:bg-museum-gold transition-colors font-bold uppercase tracking-widest text-sm disabled:opacity-50 disabled:cursor-not-allowed"
        >
          {{ submitting ? '提交中...' : '确认预约' }}
        </button>
      </div>
    </template>
  </Modal>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { createReservation } from '@/api/reservation'
import Modal from '@/components/common/Modal.vue'
import { toast } from '@/utils/dialog'

const props = defineProps({
  isOpen: {
    type: Boolean,
    default: false
  },
  exhibition: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['close', 'success'])

const submitting = ref(false)
const formData = ref({
  visitDate: '',
  visitTime: '',
  visitorCount: 1,
  contactPhone: '',
  remarks: ''
})

// 计算最小和最大日期
const minDate = computed(() => {
  const today = new Date()
  return today.toISOString().split('T')[0]
})

const maxDate = computed(() => {
  if (!props.exhibition?.endDate) return ''
  return props.exhibition.endDate
})

// 重置表单
const resetForm = () => {
  formData.value = {
    visitDate: '',
    visitTime: '',
    visitorCount: 1,
    contactPhone: '',
    remarks: ''
  }
}

// 关闭模态框
const closeModal = () => {
  emit('close')
  resetForm()
}

// 处理模态框关闭
const handleUpdateModelValue = (value) => {
  if (!value) {
    closeModal()
  }
}

// 提交预约
const handleSubmit = async () => {
  if (!props.exhibition?.id) return

  submitting.value = true
  try {
    const data = {
      exhibitionId: props.exhibition.id,
      visitDate: formData.value.visitDate,
      visitTime: formData.value.visitTime,
      visitorCount: formData.value.visitorCount,
      contactPhone: formData.value.contactPhone,
      remarks: formData.value.remarks
    }

    await createReservation(data)
    toast.success('预约成功！您可以在"我的预约"中查看详情。')
    emit('success')
    closeModal()
  } catch (error) {
    console.error('预约失败:', error)
    toast.error('预约失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// 监听模态框打开，重置表单
watch(() => props.isOpen, (newVal) => {
  if (newVal) {
    resetForm()
  }
})
</script>
