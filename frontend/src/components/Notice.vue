<script setup>
import { ref, onMounted, computed } from 'vue'
import { getNoticeInfo } from '@/api/frontend/notice'

const STORAGE_KEY = 'dismissed_notices'

const notices = ref([])
const dismissedIds = ref(new Set())

function loadDismissedIds() {
  try {
    const stored = localStorage.getItem(STORAGE_KEY)
    if (stored) dismissedIds.value = new Set(JSON.parse(stored))
  } catch { dismissedIds.value = new Set() }
}
function saveDismissedIds() { try { localStorage.setItem(STORAGE_KEY, JSON.stringify([...dismissedIds.value])) } catch {} }
const visibleNotices = computed(() => notices.value.filter(n => !dismissedIds.value.has(n.id)))

async function load() {
  try {
    const res = await getNoticeInfo()
    const nd = res.data
    if (nd?.content && nd?.id) notices.value = [nd]
    else if (nd?.records?.length) notices.value = nd.records.filter(n => n?.id && n?.content)
    else if (nd?.content) notices.value = [{ id: `hash_${hashString(nd.content)}`, content: nd.content }]
  } catch {}
}
function hashString(str) {
  let hash = 0
  for (let i = 0; i < str.length; i++) { hash = ((hash << 5) - hash) + str.charCodeAt(i); hash = hash & hash }
  return Math.abs(hash).toString(36)
}
function dismiss(noticeId) { dismissedIds.value.add(noticeId); saveDismissedIds() }
onMounted(() => { loadDismissedIds(); load() })
</script>

<template>
  <div v-if="visibleNotices.length > 0" class="notice-stack">
    <article v-for="notice in visibleNotices" :key="notice.id" class="notice-line">
      <span class="notice-kicker">Notice</span>
      <p>{{ notice.content }}</p>
      <button type="button" aria-label="关闭公告" @click="dismiss(notice.id)">×</button>
    </article>
  </div>
</template>

<style scoped>
.notice-stack { display: grid; gap: 0.65rem; margin: 0 0 1.25rem; }
.notice-line { display: grid; grid-template-columns: auto minmax(0, 1fr) auto; align-items: center; gap: 0.9rem; border: 1px solid var(--border); border-radius: var(--radius-lg); background: color-mix(in srgb, var(--bg-card) 82%, transparent); padding: 0.85rem 1rem; box-shadow: var(--shadow-soft); }
.notice-kicker { color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.68rem; font-weight: 900; letter-spacing: 0.16em; text-transform: uppercase; }
.notice-line p { color: var(--fg-secondary); line-height: 1.75; }
.notice-line button { display: grid; width: 1.7rem; height: 1.7rem; place-items: center; border: 1px solid var(--border); border-radius: 50%; background: transparent; color: var(--fg-muted); font-size: 1rem; transition: background 0.2s, color 0.2s; }
.notice-line button:hover { background: var(--accent-soft); color: var(--fg); }
@media (max-width: 640px) { .notice-line { grid-template-columns: 1fr auto; } .notice-kicker { grid-column: 1 / -1; } }
</style>
