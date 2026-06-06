<script setup>
import { ref, onMounted } from 'vue'

const props = defineProps({
  articleId: { type: [String, Number], required: true },
})

const liked = ref(false)
const animating = ref(false)

onMounted(() => {
  const likedArticles = JSON.parse(localStorage.getItem('liked_articles') || '{}')
  liked.value = !!likedArticles[props.articleId]
})

function toggleLike() {
  animating.value = true
  setTimeout(() => animating.value = false, 600)

  const likedArticles = JSON.parse(localStorage.getItem('liked_articles') || '{}')
  if (liked.value) {
    delete likedArticles[props.articleId]
    liked.value = false
  } else {
    likedArticles[props.articleId] = Date.now()
    liked.value = true
  }
  localStorage.setItem('liked_articles', JSON.stringify(likedArticles))
}
</script>

<template>
  <button
    @click="toggleLike"
    class="group flex items-center gap-2 px-4 py-2 rounded-full transition-all duration-200 hover:shadow-soft"
    :class="liked
      ? 'bg-blue-50 border border-blue-200 dark:bg-blue-900/20 dark:border-blue-800'
      : 'bg-gray-50 border border-gray-200 dark:bg-gray-800 dark:border-gray-700'"
  >
    <div class="relative">
      <svg
        width="18" height="18" viewBox="0 0 24 24"
        :fill="liked ? 'currentColor' : 'none'"
        stroke="currentColor"
        stroke-width="2"
        class="transition-all duration-300"
        :class="liked ? 'text-blue-500' : 'text-gray-400'"
        :style="{ transform: animating ? 'scale(1.3)' : 'scale(1)' }"
      >
        <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />
      </svg>
      <div v-if="animating" class="absolute inset-0 pointer-events-none">
        <div v-for="i in 6" :key="i"
          class="absolute w-1 h-1 rounded-full bg-blue-500"
          :style="{
            animation: `particle-${i} 0.6s ease-out forwards`,
            left: '50%', top: '50%',
          }"
        />
      </div>
    </div>
    <span class="text-sm" :class="liked ? 'text-blue-500' : 'text-gray-500'">
      {{ liked ? '已点赞' : '点赞' }}
    </span>
  </button>
</template>

<style scoped>
@keyframes particle-1 { 0% { transform: translate(-50%, -50%) scale(1); opacity: 1; } 100% { transform: translate(-20px, -20px) scale(0); opacity: 0; } }
@keyframes particle-2 { 0% { transform: translate(-50%, -50%) scale(1); opacity: 1; } 100% { transform: translate(15px, -25px) scale(0); opacity: 0; } }
@keyframes particle-3 { 0% { transform: translate(-50%, -50%) scale(1); opacity: 1; } 100% { transform: translate(20px, -10px) scale(0); opacity: 0; } }
@keyframes particle-4 { 0% { transform: translate(-50%, -50%) scale(1); opacity: 1; } 100% { transform: translate(-15px, 15px) scale(0); opacity: 0; } }
@keyframes particle-5 { 0% { transform: translate(-50%, -50%) scale(1); opacity: 1; } 100% { transform: translate(10px, 20px) scale(0); opacity: 0; } }
@keyframes particle-6 { 0% { transform: translate(-50%, -50%) scale(1); opacity: 1; } 100% { transform: translate(-25px, 5px) scale(0); opacity: 0; } }
</style>
