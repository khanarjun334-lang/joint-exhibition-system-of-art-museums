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
          @blur="validateVisitDate"
          class="w-full px-4 py-3 border rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
          :class="errors.visitDate ? 'border-red-500' : 'border-gray-300'"
        />
        <p v-if="errors.visitDate" class="text-xs text-red-600 mt-1">{{ errors.visitDate }}</p>
      </div>

      <!-- 参观时段 -->
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-3">
          参观时段 <span class="text-red-500">*</span>
        </label>
        <TimeSlotSelector
          v-if="formData.visitDate"
          :exhibition-id="exhibition?.id"
          :visit-date="formData.visitDate"
          :selected-slot="formData.visitTime"
          @select="handleSelectSlot"
          @error="handleSlotError"
        />
        <p v-else class="text-sm text-gray-500 py-4 text-center bg-gray-50 rounded-sm">
          请先选择参观日期
        </p>
        <p v-if="errors.visitTime" class="text-xs text-red-600 mt-1">{{ errors.visitTime }}</p>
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
          @blur="validateVisitorCount"
          class="w-full px-4 py-3 border rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
          :class="errors.visitorCount ? 'border-red-500' : 'border-gray-300'"
        />
        <p v-if="errors.visitorCount" class="text-xs text-red-600 mt-1">{{ errors.visitorCount }}</p>
        <p v-else class="text-xs text-gray-500 mt-1">最多可预约10人</p>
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
          @blur="validateContactPhone"
          class="w-full px-4 py-3 border rounded-sm focus:outline-none focus:border-museum-gold transition-colors"
          :class="errors.contactPhone ? 'border-red-500' : 'border-gray-300'"
        />
        <p v-if="errors.contactPhone" class="text-xs text-red-600 mt-1">{{ errors.contactPhone }}</p>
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
import TimeSlotSelector from './TimeSlotSelector.vue'
import { toast } from '@/utils/dialog'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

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

// 表单验证错误
const errors = ref({
  visitDate: '',
  visitTime: '',
  visitorCount: '',
  contactPhone: ''
})

// 验证参观日期
const validateVisitDate = () => {
  if (!formData.value.visitDate) {
    errors.value.visitDate = '请选择参观日期'
    return false
  }
  
  const visitDate = new Date(formData.value.visitDate)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  
  if (visitDate < today) {
    errors.value.visitDate = '参观日期不能早于今天'
    return false
  }
  
  // 检查展览开始日期
  if (props.exhibition?.startDate) {
    const startDate = new Date(props.exhibition.startDate)
    startDate.setHours(0, 0, 0, 0)
    if (visitDate < startDate) {
      errors.value.visitDate = `参观日期不能早于展览开始日期（${props.exhibition.startDate}）`
      return false
    }
  }
  
  // 检查展览结束日期
  if (props.exhibition?.endDate) {
    const endDate = new Date(props.exhibition.endDate)
    endDate.setHours(0, 0, 0, 0)
    if (visitDate > endDate) {
      errors.value.visitDate = `参观日期不能晚于展览结束日期（${props.exhibition.endDate}）`
      return false
    }
  }
  
  errors.value.visitDate = ''
  return true
}

// 验证参观时段
const validateVisitTime = () => {
  if (!formData.value.visitTime) {
    errors.value.visitTime = '请选择参观时段'
    return false
  }
  errors.value.visitTime = ''
  return true
}

// 验证参观人数
const validateVisitorCount = () => {
  if (!formData.value.visitorCount || formData.value.visitorCount < 1) {
    errors.value.visitorCount = '参观人数至少为1人'
    return false
  }
  if (formData.value.visitorCount > 10) {
    errors.value.visitorCount = '参观人数最多为10人'
    return false
  }
  errors.value.visitorCount = ''
  return true
}

// 验证联系电话
const validateContactPhone = () => {
  if (!formData.value.contactPhone) {
    errors.value.contactPhone = '请输入联系电话'
    return false
  }
  
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(formData.value.contactPhone)) {
    errors.value.contactPhone = '请输入正确的11位手机号码'
    return false
  }
  
  errors.value.contactPhone = ''
  return true
}

// 验证整个表单
const validateForm = () => {
  const isDateValid = validateVisitDate()
  const isTimeValid = validateVisitTime()
  const isCountValid = validateVisitorCount()
  const isPhoneValid = validateContactPhone()
  
  return isDateValid && isTimeValid && isCountValid && isPhoneValid
}

// 计算最小和最大日期
const minDate = computed(() => {
  const today = new Date()
  const todayStr = today.toISOString().split('T')[0]
  
  // 如果展览还未开始，最小日期为展览开始日期
  if (props.exhibition?.startDate) {
    const startDate = new Date(props.exhibition.startDate)
    const start = props.exhibition.startDate
    
    // 返回今天和展览开始日期中较晚的那个
    return start > todayStr ? start : todayStr
  }
  
  return todayStr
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
  errors.value = {
    visitDate: '',
    visitTime: '',
    visitorCount: '',
    contactPhone: ''
  }
}

// 关闭模态框
const closeModal = () => {
  emit('close')
  resetForm()
}

// 处理时段选择
const handleSelectSlot = (time) => {
  formData.value.visitTime = time
  errors.value.visitTime = ''
}

// 处理时段加载错误
const handleSlotError = (error) => {
  console.error('时段加载错误:', error)
}

// 处理模态框关闭
const handleUpdateModelValue = (value) => {
  if (!value) {
    closeModal()
  }
}

// 提交预约
const handleSubmit = async () => {
  // 验证表单
  if (!validateForm()) {
    toast.error('请检查表单填写是否正确')
    return
  }

  if (!props.exhibition?.id) return

  submitting.value = true
  try {
    // 使用当前登录用户的用户名作为参观人姓名
    const visitorName = userStore.userInfo?.username || userStore.userInfo?.name || '游客'
    
    const data = {
      exhibitionId: props.exhibition.id,
      visitDate: formData.value.visitDate,
      visitTime: formData.value.visitTime,
      visitorCount: formData.value.visitorCount,
      visitorName: visitorName, // 后端需要的字段
      visitorPhone: formData.value.contactPhone, // 映射到后端字段
      remarks: formData.value.remarks
    }

    await createReservation(data)
    toast.success('预约成功！您可以在"我的预约"中查看详情。', 4000)
    emit('success')
    closeModal()
  } catch (error) {
    console.error('预约失败:', error)
    const errorMsg = error.response?.data?.message || '预约失败，请稍后重试'
    toast.error(errorMsg)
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
