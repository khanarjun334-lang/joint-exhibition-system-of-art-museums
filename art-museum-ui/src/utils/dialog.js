import { createApp, h, ref } from 'vue'
import Toast from '@/components/common/Toast.vue'
import ConfirmDialog from '@/components/common/ConfirmDialog.vue'

// Toast提示
export const toast = {
  show(message, type = 'info', duration = 3000) {
    const container = document.createElement('div')
    document.body.appendChild(container)

    const app = createApp({
      setup() {
        const visible = ref(true)

        // 自动隐藏
        if (duration > 0) {
          setTimeout(() => {
            visible.value = false
            setTimeout(() => {
              app.unmount()
              if (document.body.contains(container)) {
                document.body.removeChild(container)
              }
            }, 300)
          }, duration)
        }

        return () => h(Toast, {
          message,
          type,
          duration: 0, // 由外部控制
          visible: visible.value
        })
      }
    })

    app.mount(container)
  },

  success(message, duration = 3000) {
    this.show(message, 'success', duration)
  },

  error(message, duration = 3000) {
    this.show(message, 'error', duration)
  },

  warning(message, duration = 3000) {
    this.show(message, 'warning', duration)
  },

  info(message, duration = 3000) {
    this.show(message, 'info', duration)
  }
}

// 确认对话框
export const confirm = (message, title = '确认', options = {}) => {
  return new Promise((resolve) => {
    const container = document.createElement('div')
    document.body.appendChild(container)

    const app = createApp({
      setup() {
        const isOpen = ref(true)

        const handleConfirm = () => {
          isOpen.value = false
          resolve(true)
          setTimeout(() => {
            app.unmount()
            if (document.body.contains(container)) {
              document.body.removeChild(container)
            }
          }, 300)
        }

        const handleCancel = () => {
          isOpen.value = false
          resolve(false)
          setTimeout(() => {
            app.unmount()
            if (document.body.contains(container)) {
              document.body.removeChild(container)
            }
          }, 300)
        }

        return () => h(ConfirmDialog, {
          modelValue: isOpen.value,
          'onUpdate:modelValue': (val) => { 
            if (!val) {
              handleCancel()
            }
          },
          message,
          title,
          confirmText: options.confirmText || '确定',
          cancelText: options.cancelText || '取消',
          onConfirm: handleConfirm,
          onCancel: handleCancel
        })
      }
    })

    app.mount(container)
  })
}
