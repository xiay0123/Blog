<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { NPagination, NEmpty } from 'naive-ui'
import { getArchivePageList } from '@/api/frontend/archive'

const router = useRouter()
const archives = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)

async function load() {
  loading.value = true
  try {
    const res = await getArchivePageList({ current: page.value, size: 30 })
    archives.value = (res.data || []).flatMap(g => (g.articles || []).map(a => ({ ...a, createMonth: a.createMonth || a.createDate?.slice(0, 7) || '' })))
    total.value = res.total || 0
  } catch {} finally { loading.value = false }
}

const grouped = computed(() => {
  const acc = {}
  archives.value.forEach(a => { const m = a.createMonth || ''; (acc[m] = acc[m] || []).push(a) })
  return acc
})

onMounted(load)
</script>

<template>
  <div class="archive-page">
    <header class="archive-hero">
      <p class="ui-page-kicker">Archive ledger</p>
      <h1 class="ui-page-title">归档</h1>
      <p>共 {{ total }} 篇文章，按月份归入一份可回访的阅读账本。</p>
    </header>

    <div v-if="loading" class="archive-loading">
      <div v-for="i in 4" :key="i" class="loading-month">
        <span />
        <p v-for="j in 3" :key="j" />
      </div>
    </div>

    <div v-else-if="archives.length === 0" class="empty-wrap"><n-empty description="暂无文章" /></div>

    <section v-else class="ledger">
      <article v-for="(group, month) in grouped" :key="month" class="ledger-month">
        <div class="month-head">
          <h2>{{ month || 'Unknown' }}</h2>
          <span>{{ group.length }} entries</span>
        </div>
        <button v-for="(article, index) in group" :key="article.id" type="button" class="ledger-row" @click="router.push(`/article/${article.id}`)">
          <span class="row-index">{{ String(index + 1).padStart(2, '0') }}</span>
          <time>{{ article.createDate?.slice(5) || '--' }}</time>
          <strong>{{ article.title }}</strong>
        </button>
      </article>
    </section>

    <div v-if="total > 30" class="pagination-wrap">
      <n-pagination v-model:page="page" :page-size="30" :item-count="total" @update:page="load" />
    </div>
  </div>
</template>

<style scoped>
.archive-page { max-width: 960px; margin: 0 auto; padding: clamp(2rem, 6vw, 5rem) 0; }
.archive-hero { margin-bottom: clamp(2rem, 5vw, 4rem); }
.archive-hero h1 { margin-top: 0.6rem; font-size: clamp(3rem, 9vw, 6rem); }
.archive-hero p:last-child { max-width: 38rem; margin-top: 1rem; color: var(--fg-muted); line-height: 1.9; }
.ledger { display: grid; gap: 1rem; }
.ledger-month { overflow: hidden; border: 1px solid var(--border); border-radius: var(--radius-xl); background: color-mix(in srgb, var(--bg-card) 86%, transparent); box-shadow: var(--shadow-soft); }
.month-head { display: flex; align-items: baseline; justify-content: space-between; gap: 1rem; border-bottom: 1px solid var(--border); padding: 1rem 1.1rem; }
.month-head h2 { color: var(--fg); font-family: 'DM Serif Display', 'Noto Serif SC', serif; font-size: 2rem; font-weight: 400; line-height: 1; }
.month-head span { color: var(--fg-muted); font-family: 'JetBrains Mono', monospace; font-size: 0.72rem; text-transform: uppercase; }
.ledger-row { display: grid; width: 100%; grid-template-columns: 3rem 4.5rem minmax(0, 1fr); gap: 1rem; align-items: center; border: 0; border-bottom: 1px solid var(--border); background: transparent; color: inherit; padding: 0.95rem 1.1rem; text-align: left; transition: background 0.2s, transform 0.2s; }
.ledger-row:last-child { border-bottom: 0; }
.ledger-row:hover { background: var(--accent-soft); transform: translateX(3px); }
.row-index { color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.72rem; font-weight: 900; }
time { color: var(--fg-muted); font-family: 'JetBrains Mono', monospace; font-size: 0.72rem; }
strong { overflow: hidden; color: var(--fg); font-size: 0.95rem; font-weight: 800; text-overflow: ellipsis; white-space: nowrap; }
.archive-loading { display: grid; gap: 1rem; }
.loading-month { border: 1px solid var(--border); border-radius: var(--radius-xl); padding: 1.2rem; background: var(--bg-card); }
.loading-month span, .loading-month p { display: block; border-radius: 999px; background: linear-gradient(90deg, var(--border), var(--accent-soft), var(--border)); background-size: 200% 100%; animation: shimmer 1.6s ease-in-out infinite; }
.loading-month span { width: 8rem; height: 1.4rem; }
.loading-month p { width: 70%; height: 0.8rem; margin-top: 1rem; }
.empty-wrap { padding: 4rem 0; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 2rem; }
@media (max-width: 640px) { .ledger-row { grid-template-columns: 2.5rem 1fr; } .ledger-row time { display: none; } }
</style>
