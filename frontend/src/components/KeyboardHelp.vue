<script setup>
import { ref } from 'vue'
import { NModal } from 'naive-ui'

const visible = ref(false)

const shortcuts = [
  { key: '/', desc: '打开搜索' },
  { key: 'T', desc: '回到顶部' },
  { key: 'H', desc: '返回首页' },
  { key: '?', desc: '显示快捷键帮助' },
  { key: 'ESC', desc: '关闭弹窗' },
]

function toggle() {
  visible.value = !visible.value
}

defineExpose({ toggle })
</script>

<template>
  <n-modal v-model:show="visible" :mask-closable="true" transform-origin="center">
    <div class="w-80 rounded-2xl overflow-hidden bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-800 shadow-elevated">
      <div class="px-6 py-4 border-b border-gray-100 dark:border-gray-800 flex items-center justify-between">
        <h3 class="text-sm font-semibold text-gray-900 dark:text-gray-100">键盘快捷键</h3>
        <button @click="visible = false" class="w-7 h-7 rounded-lg flex items-center justify-center text-gray-400 hover:text-gray-600 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 6L6 18M6 6l12 12"/></svg>
        </button>
      </div>
      <div class="px-6 py-4 space-y-3">
        <div v-for="s in shortcuts" :key="s.key" class="flex items-center justify-between">
          <span class="text-sm text-gray-700 dark:text-gray-300">{{ s.desc }}</span>
          <kbd class="px-2 py-0.5 text-xs rounded-md font-mono bg-gray-100 dark:bg-gray-800 text-gray-500 dark:text-gray-400 border border-gray-200 dark:border-gray-700">{{ s.key }}</kbd>
        </div>
      </div>
      <div class="px-6 py-3 border-t border-gray-100 dark:border-gray-800 text-center">
        <p class="text-xs text-gray-400">在输入框中时快捷键不会生效</p>
      </div>
    </div>
  </n-modal>
</template>
