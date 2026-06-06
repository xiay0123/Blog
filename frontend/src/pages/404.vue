<script setup>
import { useRouter } from 'vue-router'
import { NButton } from 'naive-ui'

const router = useRouter()
</script>

<template>
  <div class="min-h-screen flex items-center justify-center" style="background: var(--bg);">
    <div class="text-center px-5">
      <div
        class="font-serif font-bold leading-none mb-4"
        style="color: var(--border); font-size: clamp(6rem, 15vw, 10rem); letter-spacing: -0.06em;"
      >404</div>
      <p class="text-sm mb-8" style="color: var(--fg-muted);">页面走丢了</p>
      <n-button type="primary" @click="router.push('/')">回到首页</n-button>
    </div>
  </div>
</template>
