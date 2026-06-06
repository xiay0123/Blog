<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import Header from './components/Header.vue'
import Footer from './components/Footer.vue'
import BackToTop from '@/components/BackToTop.vue'
import KeyboardHelp from '@/components/KeyboardHelp.vue'
import { useKeyboardShortcuts } from '@/composables/useKeyboardShortcuts'

const router = useRouter()
const keyboardHelpRef = ref(null)

useKeyboardShortcuts({
  '/': () => document.dispatchEvent(new CustomEvent('open-search')),
  't': () => window.scrollTo({ top: 0, behavior: 'smooth' }),
  'h': () => router.push('/'),
  '?': () => keyboardHelpRef.value?.toggle(),
})
</script>

<template>
  <div class="frontend-shell">
    <Header />
    <main class="frontend-main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
    <Footer />
    <BackToTop />
    <KeyboardHelp ref="keyboardHelpRef" />
  </div>
</template>

<style scoped>
.frontend-shell {
  position: relative;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background:
    linear-gradient(90deg, color-mix(in srgb, var(--border) 24%, transparent) 1px, transparent 1px),
    var(--bg);
  background-size: 72px 72px;
}

.frontend-shell::before {
  content: '';
  position: fixed;
  inset: 0;
  pointer-events: none;
  background: radial-gradient(circle at 76% 8%, color-mix(in srgb, var(--accent-teal) 8%, transparent), transparent 26rem);
  z-index: 0;
}

.frontend-main {
  position: relative;
  z-index: 1;
  width: min(100% - 2rem, 1180px);
  margin: 0 auto;
  flex: 1;
  padding: clamp(1.5rem, 4vw, 3.5rem) 0;
}

@media (max-width: 640px) {
  .frontend-main {
    width: min(100% - 1rem, 1180px);
    padding-top: 1rem;
  }
}
</style>
