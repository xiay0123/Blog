<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const visible = ref(false)
const progress = ref(0)

function onScroll() {
  const scrollTop = window.scrollY || document.documentElement.scrollTop
  const scrollHeight = document.documentElement.scrollHeight - document.documentElement.clientHeight
  visible.value = scrollTop > 300
  progress.value = scrollHeight > 0 ? (scrollTop / scrollHeight) * 100 : 0
}
function scrollToTop() { window.scrollTo({ top: 0, behavior: 'smooth' }) }
onMounted(() => window.addEventListener('scroll', onScroll, { passive: true }))
onUnmounted(() => window.removeEventListener('scroll', onScroll))
</script>

<template>
  <Transition name="back-top">
    <button v-show="visible" class="back-top-button" type="button" title="返回顶部" @click="scrollToTop">
      <svg class="progress-ring" viewBox="0 0 48 48" aria-hidden="true">
        <circle cx="24" cy="24" r="20" fill="none" stroke="currentColor" class="track" stroke-width="2" />
        <circle cx="24" cy="24" r="20" fill="none" stroke="currentColor" class="meter" stroke-width="2" stroke-linecap="round" :stroke-dasharray="125.6" :stroke-dashoffset="125.6 - (progress / 100) * 125.6" />
      </svg>
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true"><path d="M12 19V5M5 12l7-7 7 7" /></svg>
    </button>
  </Transition>
</template>

<style scoped>
.back-top-button { position: fixed; right: 1.5rem; bottom: 1.5rem; z-index: 50; display: grid; width: 3.1rem; height: 3.1rem; place-items: center; border: 1px solid var(--border); border-radius: 999px; background: color-mix(in srgb, var(--bg-card) 88%, transparent); color: var(--fg); cursor: pointer; box-shadow: var(--shadow-panel); backdrop-filter: blur(12px); transition: transform 0.22s ease, border-color 0.22s ease; }
.back-top-button:hover { transform: translateY(-3px); border-color: var(--border-strong); }
.progress-ring { position: absolute; inset: 0; width: 100%; height: 100%; transform: rotate(-90deg); }
.track { color: var(--border); }
.meter { color: var(--accent-teal); transition: stroke-dashoffset 0.15s ease; }
.back-top-enter-active, .back-top-leave-active { transition: all 0.28s cubic-bezier(0.16, 1, 0.3, 1); }
.back-top-enter-from, .back-top-leave-to { opacity: 0; transform: translateY(14px) scale(0.9); }
</style>
