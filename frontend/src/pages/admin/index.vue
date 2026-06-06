<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { NButton } from 'naive-ui'
import { getBaseStatisticsInfo, getPublishArticleStatisticsInfo, getArticlePVStatisticsInfo } from '@/api/admin/dashboard'
import CountTo from '@/components/CountTo.vue'
import ArticlePublishCalendar from '@/components/ArticlePublishCalendar.vue'
import ArticlePVLineChart from '@/components/ArticlePVLineChart.vue'

const router = useRouter()
const stats = ref({ articleTotalCount: 0, pvTotalCount: 0 })
const publishData = ref([])
const pvData = ref({ pvDates: [], pvCounts: [] })
const loaded = ref(false)
const loading = ref(false)

const cards = [
  { key: 'articleTotalCount', label: '文章库存', hint: '已创建内容', path: '/admin/article/list', icon: 'M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z' },
  { key: 'pvTotalCount', label: '访问读数', hint: '页面浏览总量', path: '/admin/article/list', icon: 'M15 12a3 3 0 11-6 0 3 3 0 016 0z M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z' },
]

async function load() {
  loading.value = true
  try {
    const [s, p, pv] = await Promise.all([
      getBaseStatisticsInfo(),
      getPublishArticleStatisticsInfo(),
      getArticlePVStatisticsInfo(),
    ])
    stats.value = s.data || stats.value
    publishData.value = p.data || []
    pvData.value = pv.data || { pvDates: [], pvCounts: [] }
  } catch {} finally {
    loaded.value = true
    loading.value = false
  }
}

const now = new Date()
const greeting = now.getHours() < 12 ? '早上好' : now.getHours() < 18 ? '下午好' : '晚上好'

onMounted(load)
</script>

<template>
  <section class="admin-page dashboard-page">
    <div class="dashboard-hero">
      <div>
        <p class="ui-page-kicker">Editorial operations</p>
        <h1>{{ greeting }}，今天从内容质量开始。</h1>
        <p>查看文章库存、发布节奏与访问趋势，保持站点像一份长期经营的刊物。</p>
      </div>
      <n-button :loading="loading" type="primary" @click="load">刷新数据</n-button>
    </div>

    <div class="metric-grid">
      <button v-for="card in cards" :key="card.key" class="metric-card" type="button" @click="router.push(card.path)">
        <span class="metric-icon"><svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path :d="card.icon"/></svg></span>
        <span class="metric-copy">
          <em>{{ card.label }}</em>
          <strong>
            <CountTo v-if="loaded" :end-val="stats[card.key]" :duration="1500" />
            <span v-else class="metric-skeleton" />
          </strong>
          <small>{{ card.hint }}</small>
        </span>
      </button>
    </div>

    <div class="dashboard-grid">
      <section class="chart-panel wide">
        <header>
          <div>
            <p>Publish cadence</p>
            <h2>发布热力图</h2>
          </div>
          <span>6 months</span>
        </header>
        <ArticlePublishCalendar :data="publishData" />
      </section>

      <section class="chart-panel">
        <header>
          <div>
            <p>Page views</p>
            <h2>访问趋势</h2>
          </div>
          <span>7 days</span>
        </header>
        <ArticlePVLineChart :dates="pvData.pvDates" :counts="pvData.pvCounts" />
      </section>
    </div>
  </section>
</template>

<style scoped>
.dashboard-page { display: grid; gap: 1.15rem; }
.dashboard-hero { display: flex; align-items: flex-end; justify-content: space-between; gap: 1rem; overflow: hidden; border: 1px solid var(--border); border-radius: 1.6rem; background: linear-gradient(135deg, var(--fg), color-mix(in srgb, var(--fg) 86%, var(--accent-teal))); color: var(--bg); padding: clamp(1.4rem, 3vw, 2.2rem); }
.dashboard-hero .ui-page-kicker { color: color-mix(in srgb, var(--bg) 62%, transparent); }
.dashboard-hero h1 { max-width: 45rem; margin-top: 0.65rem; font-family: 'Noto Serif SC', serif; font-size: clamp(2rem, 4vw, 3.7rem); font-weight: 900; line-height: 1.04; letter-spacing: -0.06em; }
.dashboard-hero p:not(.ui-page-kicker) { max-width: 34rem; margin-top: 0.9rem; color: color-mix(in srgb, var(--bg) 72%, transparent); line-height: 1.8; }
.metric-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 1rem; }
.metric-card { display: flex; align-items: center; gap: 1rem; border: 1px solid var(--border); border-radius: 1.35rem; background: var(--bg-card); padding: 1.2rem; text-align: left; box-shadow: var(--shadow-soft); transition: transform 0.18s ease, border-color 0.18s ease; }
.metric-card:hover { transform: translateY(-2px); border-color: var(--border-strong); }
.metric-icon { display: grid; width: 2.8rem; height: 2.8rem; place-items: center; border-radius: 50%; background: var(--accent-soft); color: var(--fg); }
.metric-copy { display: grid; }
.metric-copy em { color: var(--fg-muted); font-size: 0.72rem; font-style: normal; font-weight: 900; letter-spacing: 0.12em; text-transform: uppercase; }
.metric-copy strong { margin-top: 0.2rem; color: var(--fg); font-family: 'DM Serif Display', 'Noto Serif SC', serif; font-size: 2.3rem; line-height: 1; }
.metric-copy small { margin-top: 0.35rem; color: var(--fg-muted); font-size: 0.76rem; }
.metric-skeleton { display: inline-block; width: 4rem; height: 1.8rem; border-radius: 999px; background: var(--border); }
.dashboard-grid { display: grid; grid-template-columns: minmax(0, 1fr) minmax(320px, 0.85fr); gap: 1rem; }
.chart-panel { overflow: hidden; border: 1px solid var(--border); border-radius: 1.35rem; background: var(--bg-card); padding: 1rem; box-shadow: var(--shadow-soft); }
.chart-panel header { display: flex; align-items: flex-start; justify-content: space-between; gap: 1rem; margin-bottom: 0.8rem; }
.chart-panel header p { color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.63rem; font-weight: 900; letter-spacing: 0.15em; text-transform: uppercase; }
.chart-panel header h2 { margin-top: 0.25rem; color: var(--fg); font-family: 'Noto Serif SC', serif; font-size: 1.05rem; font-weight: 900; }
.chart-panel header span { border: 1px solid var(--border); border-radius: 999px; color: var(--fg-muted); padding: 0.28rem 0.55rem; font-size: 0.68rem; font-weight: 900; }
@media (max-width: 980px) { .dashboard-grid { grid-template-columns: 1fr; } }
@media (max-width: 680px) { .dashboard-hero, .metric-card { align-items: flex-start; flex-direction: column; } .metric-grid { grid-template-columns: 1fr; } }
</style>
