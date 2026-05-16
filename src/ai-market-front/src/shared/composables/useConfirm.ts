import { reactive } from 'vue'

type ConfirmType = 'danger' | 'warning' | 'info'

interface ConfirmOptions {
  title?: string
  message: string
  confirmText?: string
  cancelText?: string
  type?: ConfirmType
}

interface ConfirmState {
  show: boolean
  title: string
  message: string
  confirmText: string
  cancelText: string
  type: ConfirmType
}

const state = reactive<ConfirmState>({
  show: false,
  title: '提示',
  message: '',
  confirmText: '确定',
  cancelText: '取消',
  type: 'info'
})

let resolvePromise: ((value: boolean) => void) | null = null

export function useConfirm() {
  function confirm(options: ConfirmOptions | string): Promise<boolean> {
    if (typeof options === 'string') {
      options = { message: options }
    }
    state.title = options.title || '提示'
    state.message = options.message
    state.confirmText = options.confirmText || '确定'
    state.cancelText = options.cancelText || '取消'
    state.type = options.type || 'info'
    state.show = true

    return new Promise(resolve => {
      resolvePromise = resolve
    })
  }

  function onConfirm() {
    state.show = false
    resolvePromise?.(true)
    resolvePromise = null
  }

  function onCancel() {
    state.show = false
    resolvePromise?.(false)
    resolvePromise = null
  }

  return { state, confirm, onConfirm, onCancel }
}
