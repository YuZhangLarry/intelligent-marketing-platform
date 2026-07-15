import type { App } from 'vue'

// 扩展 ComponentCustomProperties 以支持全局属性
declare module '@vue/runtime-core' {
  export interface ComponentCustomProperties {
    $VERSION: string
  }
}

export {}
