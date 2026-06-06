import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import router from './router'
import App from './App.vue'
import './style.css'
import './permission'

const app = createApp(App)

// 过滤 Naive UI 内部 transition 组件的 slot 警告（已知问题，不影响功能）
app.config.warnHandler = (msg, vm, trace) => {
  if (msg.includes('Slot "default" invoked outside of the render function')) return
  console.warn(`[Vue warn]: ${msg}${trace}`)
}
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

app.use(pinia)
app.use(router)
app.mount('#app')
