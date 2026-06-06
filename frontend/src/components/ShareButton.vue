<script setup>
import { ref } from 'vue'
import { NPopover, NButton, NIcon } from 'naive-ui'
import { showMessage } from '@/composables/util'

const props = defineProps({
  title: { type: String, default: '' },
  url: { type: String, default: '' },
})

const showMenu = ref(false)

async function copyLink() {
  try {
    await navigator.clipboard.writeText(props.url || window.location.href)
    showMessage('链接已复制', 'success')
  } catch {
    showMessage('复制失败', 'error')
  }
  showMenu.value = false
}

function shareToTwitter() {
  const text = encodeURIComponent(props.title)
  const url = encodeURIComponent(props.url || window.location.href)
  window.open(`https://twitter.com/intent/tweet?text=${text}&url=${url}`, '_blank')
  showMenu.value = false
}

function shareToWeibo() {
  const text = encodeURIComponent(props.title)
  const url = encodeURIComponent(props.url || window.location.href)
  window.open(`https://service.weibo.com/share/share.php?title=${text}&url=${url}`, '_blank')
  showMenu.value = false
}

async function nativeShare() {
  if (navigator.share) {
    try {
      await navigator.share({ title: props.title, url: props.url || window.location.href })
    } catch {}
  } else {
    copyLink()
  }
  showMenu.value = false
}
</script>

<template>
  <n-popover trigger="click" placement="top" :show="showMenu" @update:show="showMenu = $event">
    <template #trigger>
      <n-button quaternary round size="small" @click="showMenu = !showMenu">
        <template #icon>
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/>
            <line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/>
          </svg>
        </template>
        分享
      </n-button>
    </template>
    <div class="w-44 py-1">
      <button @click="copyLink" class="share-item">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1"/></svg>
        <span>复制链接</span>
      </button>
      <button @click="nativeShare" class="share-item">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 12v8a2 2 0 002 2h12a2 2 0 002-2v-8"/><polyline points="16 6 12 2 8 6"/><line x1="12" y1="2" x2="12" y2="15"/></svg>
        <span>发送给朋友</span>
      </button>
      <button @click="shareToTwitter" class="share-item">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor"><path d="M18.244 2.25h3.308l-7.227 8.26 8.502 11.24H16.17l-5.214-6.817L4.99 21.75H1.68l7.73-8.835L1.254 2.25H8.08l4.713 6.231zm-1.161 17.52h1.833L7.084 4.126H5.117z"/></svg>
        <span>Twitter</span>
      </button>
      <button @click="shareToWeibo" class="share-item">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor"><path d="M10.098 20.323c-3.977.391-7.414-1.406-7.672-4.02-.259-2.609 2.759-5.047 6.74-5.441 3.979-.394 7.413 1.404 7.671 4.018.259 2.6-2.759 5.049-6.739 5.443zM20.196 9.4c-.212-.782-1.048-1.182-1.87-.893-.822.288-1.28 1.134-1.065 1.916.214.782 1.05 1.182 1.872.893.821-.288 1.278-1.134 1.063-1.916z"/></svg>
        <span>微博</span>
      </button>
    </div>
  </n-popover>
</template>

<style scoped>
.share-item {
  display: flex; align-items: center; gap: 10px;
  width: 100%; padding: 8px 14px;
  font-size: 13px; color: var(--fg);
  background: none; border: none; cursor: pointer;
  border-radius: 8px; transition: all 0.15s;
}
.share-item:hover { background: var(--bg-subtle); color: var(--accent); }
.share-item svg { color: var(--fg-muted); transition: color 0.15s; }
.share-item:hover svg { color: var(--accent); }
</style>
