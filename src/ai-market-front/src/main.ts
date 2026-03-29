import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import { registerPermissionDirectives } from './shared/directives/permission'
import App from './App.vue'
import router from './router'
import './style.css'

// 创建状态管理
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

const app = createApp(App)

app.use(router)
app.use(pinia)

// 注册权限指令
registerPermissionDirectives(app)

app.mount('#app')
