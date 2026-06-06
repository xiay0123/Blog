<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { NEmpty } from 'naive-ui'
import { getTimelineList } from '@/api/frontend/timeline'

const items = ref([])
const loading = ref(false)
const total = ref(0)
function fmtDay(d) { return d ? String(new Date(d).getDate()).padStart(2, '0') : '' }
function fmtWeek(d) { return d ? ['日', '一', '二', '三', '四', '五', '六'][new Date(d).getDay()] : '' }
const grouped = computed(() => {
  const map = new Map()
  items.value.forEach(item => {
    const t = item.eventTime || item.createTime
    const d = t ? new Date(t) : new Date()
    const key = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
    if (!map.has(key)) map.set(key, { key, year: d.getFullYear(), month: d.getMonth() + 1, items: [] })
    map.get(key).items.push(item)
  })
  return Array.from(map.values()).sort((a, b) => b.key.localeCompare(a.key))
})
let observer = null
function initObserver() {
  observer = new IntersectionObserver(entries => entries.forEach(e => { if (e.isIntersecting) e.target.classList.add('visible') }), { threshold: 0.1 })
  nextTick(() => document.querySelectorAll('.tl-node').forEach(el => observer.observe(el)))
}
async function load() {
  loading.value = true
  try { const r = await getTimelineList({ current: 1, size: 100 }); items.value = r.data || []; total.value = r.total || 0 }
  catch {} finally { loading.value = false; nextTick(initObserver) }
}
onMounted(load)
onUnmounted(() => observer?.disconnect())
</script>

<template>
  <div class="timeline-page">
    <header class="timeline-hero">
      <p class="ui-page-kicker">Chronicle rail</p>
      <h1 class="ui-page-title">时间轴</h1>
      <p>共 {{ total }} 条记录。把事件、版本和阶段性想法按时间固定下来。</p>
    </header>

    <div v-if="loading" class="timeline-loading">加载记录中...</div>
    <div v-else-if="items.length === 0" class="empty-wrap"><n-empty description="暂无记录" /></div>

    <section v-else class="chronicle">
      <article v-for="group in grouped" :key="group.key" class="month-block">
        <aside class="month-label">
          <strong>{{ group.year }}</strong>
          <span>{{ String(group.month).padStart(2, '0') }}</span>
        </aside>
        <div class="event-list">
          <div v-for="(item, idx) in group.items" :key="item.id" class="tl-node event-row">
            <time>
              <strong>{{ fmtDay(item.eventTime || item.createTime) }}</strong>
              <span>周{{ fmtWeek(item.eventTime || item.createTime) }}</span>
            </time>
            <div class="event-dot"><span /><i v-if="idx < group.items.length - 1" /></div>
            <div class="event-card">
              <h3>{{ item.title }}</h3>
              <p v-if="item.content">{{ item.content }}</p>
            </div>
          </div>
        </div>
      </article>
    </section>
  </div>
</template>

<style scoped>
.timeline-page { max-width: 980px; margin: 0 auto; padding: clamp(2rem, 6vw, 5rem) 0; }
.timeline-hero { margin-bottom: clamp(2rem, 5vw, 4rem); }
.timeline-hero h1 { margin-top: 0.6rem; font-size: clamp(3rem, 9vw, 6rem); }
.timeline-hero p:last-child { max-width: 38rem; margin-top: 1rem; color: var(--fg-muted); line-height: 1.9; }
.chronicle { display: grid; gap: 2rem; }
.month-block { display: grid; grid-template-columns: 8rem minmax(0, 1fr); gap: 1.5rem; }
.month-label { position: sticky; top: 6rem; align-self: start; border: 1px solid var(--border); border-radius: var(--radius-lg); background: color-mix(in srgb, var(--bg-card) 78%, transparent); padding: 1rem; box-shadow: var(--shadow-soft); }
.month-label strong { display: block; color: var(--fg); font-family: 'DM Serif Display', serif; font-size: 2.4rem; font-weight: 400; line-height: 1; }
.month-label span { color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.76rem; font-weight: 900; }
.event-list { display: grid; }
.event-row { display: grid; grid-template-columns: 4rem 1.5rem minmax(0, 1fr); gap: 0.8rem; min-height: 5rem; opacity: 0; transform: translateY(14px); transition: opacity 0.42s cubic-bezier(0.16,1,0.3,1), transform 0.42s cubic-bezier(0.16,1,0.3,1); }
.event-row.visible { opacity: 1; transform: translateY(0); }
time { padding-top: 0.2rem; text-align: right; }
time strong { display: block; color: var(--fg); font-family: 'DM Serif Display', serif; font-size: 1.7rem; font-weight: 400; line-height: 1; }
time span { color: var(--fg-muted); font-size: 0.68rem; }
.event-dot { display: flex; flex-direction: column; align-items: center; padding-top: 0.65rem; }
.event-dot span { width: 0.65rem; height: 0.65rem; border-radius: 50%; background: var(--accent-teal); box-shadow: 0 0 0 5px color-mix(in srgb, var(--accent-teal) 14%, transparent); }
.event-dot i { flex: 1; width: 1px; margin-top: 0.6rem; background: var(--border); }
.event-card { margin-bottom: 1rem; border: 1px solid var(--border); border-radius: var(--radius-lg); background: color-mix(in srgb, var(--bg-card) 86%, transparent); padding: 1rem; box-shadow: var(--shadow-soft); transition: transform 0.2s, border-color 0.2s; }
.event-card:hover { transform: translateY(-2px); border-color: var(--border-strong); }
.event-card h3 { color: var(--fg); font-family: 'Noto Serif SC', serif; font-size: 1.05rem; font-weight: 700; }
.event-card p { margin-top: 0.5rem; color: var(--fg-secondary); font-size: 0.88rem; line-height: 1.75; white-space: pre-wrap; }
.timeline-loading, .empty-wrap { padding: 5rem 0; color: var(--fg-muted); text-align: center; }
@media (max-width: 720px) { .month-block { grid-template-columns: 1fr; gap: 1rem; } .month-label { position: static; display: flex; align-items: baseline; gap: 0.5rem; } .event-row { grid-template-columns: 3.2rem 1.2rem minmax(0, 1fr); } }
</style>
