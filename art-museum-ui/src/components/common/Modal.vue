<template>
  <Teleport to="body">
    <Transition name="modal">
      <div
        v-if="modelValue"
        class="fixed inset-0 z-50 flex items-center justify-center p-4"
        @click.self="handleClose"
      >
        <!-- 背景遮罩 -->
        <div class="absolute inset-0 bg-black/60 backdrop-blur-sm"></div>
        
        <!-- 模态框内容 -->
        <div
          class="relative bg-white rounded-sm shadow-2xl w-full max-h-[90vh] overflow-hidden"
          :class="sizeClasses"
        >
          <!-- 头部 -->
          <div class="sticky top-0 bg-white border-b border-gray-200 px-6 sm:px-8 py-5 sm:py-6 flex items-center justify-between z-10">
            <h2 class="text-xl sm:text-2xl font-serif font-bold text-museum-900">
              {{ title }}
            </h2>
            <button
              @click="handleClose"
              class="text-gray-400 hover:text-museum-900 transition-colors p-1"
              aria-label="关闭"
            >
              <X class="w-6 h-6" />
            </button>
          </div>

          <!-- 内容区域 -->
          <div 
            class="overflow-y-auto px-6 sm:px-8 py-6 sm:py-8"
            :class="$slots.footer ? 'max-h-[calc(90vh-180px)]' : 'max-h-[calc(90vh-100px)]'"
          >
            <slot></slot>
          </div>

          <!-- 底部操作栏（可选） -->
          <div v-if="$slots.footer" class="sticky bottom-0 bg-white border-t border-gray-200 px-6 sm:px-8 py-4 sm:py-5">
            <slot name="footer"></slot>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, watch } from 'vue'
import { X } from 'lucide-vue-next'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    required: true
  },
  size: {
    type: String,
    default: 'md',
    validator: (value) => ['sm', 'md', 'lg', 'xl'].includes(value)
  },
  closeOnClickOutside: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['update:modelValue', 'close'])

const sizeClasses = computed(() => {
  const sizes = {
    sm: 'max-w-md',
    md: 'max-w-2xl',
    lg: 'max-w-4xl',
    xl: 'max-w-6xl'
  }
  return sizes[props.size]
})

const handleClose = () => {
  if (props.closeOnClickOutside) {
    emit('update:modelValue', false)
    emit('close')
  }
}

// 监听modelValue变化，控制body滚动
watch(() => props.modelValue, (newVal) => {
  if (newVal) {
    document.body.style.overflow = 'hidden'
  } else {
    document.body.style.overflow = ''
  }
})

// 组件卸载时恢复body滚动
import { onUnmounted } from 'vue'
onUnmounted(() => {
  document.body.style.overflow = ''
})
</script>

<style scoped>
/* 模态框动画 */
.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.3s ease;
}

.modal-enter-active > div:last-child,
.modal-leave-active > div:last-child {
  transition: transform 0.3s ease, opacity 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-from > div:last-child,
.modal-leave-to > div:last-child {
  transform: scale(0.95);
  opacity: 0;
}
</style>
