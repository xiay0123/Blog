<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const visible = ref(false)
const currentImage = ref('')
const currentAlt = ref('')

function open(src, alt) {
  currentImage.value = src
  currentAlt.value = alt || ''
  visible.value = true
  document.body.style.overflow = 'hidden'
}

function close() {
  visible.value = false
  document.body.style.overflow = ''
}

function handleKeydown(e) {
  if (e.key === 'Escape') close()
}

onMounted(() => {
  document.addEventListener('keydown', handleKeydown)
  document.addEventListener('click', handleImageClick)
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleKeydown)
  document.removeEventListener('click', handleImageClick)
})

function handleImageClick(e) {
  const img = e.target.closest('.article-body img')
  if (img && img.src) {
    e.preventDefault()
    open(img.src, img.alt)
  }
}
</script>

<template>
  <Teleport to="body">
    <Transition name="lightbox">
      <div v-if="visible" class="fixed inset-0 z-[1000] flex items-center justify-center" @click.self="close">
        <div class="absolute inset-0 bg-black/85 backdrop-blur-md" @click="close" />
        <div class="relative z-10 max-w-[90vw] max-h-[90vh] cursor-zoom-out" @click="close">
          <img
            :src="currentImage"
            :alt="currentAlt"
            class="max-w-[90vw] max-h-[90vh] object-contain rounded-xl shadow-elevated"
            style="animation: lightboxZoomIn 0.3s cubic-bezier(0.16, 1, 0.3, 1)"
          />
        </div>
        <button
          class="fixed top-5 right-5 z-20 w-11 h-11 rounded-full bg-white/10 border border-white/20 text-white flex items-center justify-center hover:bg-white/20 transition-all"
          @click="close"
          title="关闭 (ESC)"
        >
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 6L6 18M6 6l12 12"/></svg>
        </button>
        <div class="fixed bottom-5 left-1/2 -translate-x-1/2 z-20 text-xs text-white/50 px-4 py-1.5 rounded-full bg-black/30">
          按 ESC 关闭 · 点击空白处关闭
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
@keyframes lightboxZoomIn {
  from { transform: scale(0.9); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}
.lightbox-enter-active { transition: opacity 0.3s ease; }
.lightbox-leave-active { transition: opacity 0.2s ease; }
.lightbox-enter-from, .lightbox-leave-to { opacity: 0; }
</style>
