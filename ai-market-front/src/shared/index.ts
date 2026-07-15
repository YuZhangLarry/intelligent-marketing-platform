import type { App } from 'vue'

// 插件配置入口文件
// 这里可以注册全局插件、指令、组件等

export function setupPlugins(app: App): void {
  // 注册全局属性
  app.config.globalProperties.$VERSION = '1.0.0'

  // 其他插件初始化可以在这里添加
  // 例如：setupElementPlus(app)
  //       setupDirectives(app)
}

// 导出API
export * from './api'

// 导出composables
export * from './composables'

// 导出directives
export * from './directives'

// 导出components
export * from './components'

// 导出config
export * from './config'

// 导出utils
export * from './utils/request'
