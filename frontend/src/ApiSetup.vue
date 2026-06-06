<script setup>
import { onMounted } from 'vue'
import { useMessage, useDialog, useNotification, useLoadingBar } from 'naive-ui'
import { setMessageApi } from '@/composables/util'

const message = useMessage()
const dialog = useDialog()
const notification = useNotification()
const loadingBar = useLoadingBar()

onMounted(() => {
  setMessageApi(message)
})

// Expose to window for use outside setup (e.g., in permission.js, axios.js)
window.$message = message
window.$dialog = dialog
window.$notification = notification
window.$loadingBar = loadingBar
</script>

<template>
  <slot />
</template>
