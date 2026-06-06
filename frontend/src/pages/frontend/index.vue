<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { NPagination } from 'naive-ui'
import { getArticlePageList } from '@/api/frontend/article'
import { getStatisticsInfo } from '@/api/frontend/statistics'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import CountTo from '@/components/CountTo.vue'
import Notice from '@/components/Notice.vue'

const router = useRouter()
const blogSettings = computed(() => useBlogSettingsStore().blogSettings)
const articles = ref([])
const loading = ref(false)
const stats = ref({ articleTotalCount: 0, pvTotalCount: 0 })
const page = ref(1)
const total = ref(0)

const displayName = computed(() => blogSettings.value.name || blogSettings.value.author || 'Signal Desk')
const authorName = computed(() => blogSettings.value.author || displayName.value)
const intro = computed(() => blogSettings.value.introduction || '记录技术现场、问题排查、阅读摘录与长期复盘。')
const leadArticle = computed(() => articles.value[0])
const queueArticles = computed(() => articles.value.slice(1))

async function load() {
  loading.value = true
  try {
    const [a, s] = await Promise.all([
      getArticlePageList({ current: page.value, size: 10 }),
      getStatisticsInfo(),
    ])
    articles.value = a.data || []
    total.value = a.total || 0
    stats.value = s.data || stats.value
  } catch {} finally {
    loading.value = false
  }
}

function go(id) { router.push(`/article/${id}`) }

function onPage(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function estimateReadTime(summary) {
  if (!summary) return '3 min'
  return `${Math.max(1, Math.ceil(summary.length / 400))} min`
}

function formatDate(date) { return date || 'No date' }
function compactDate(date) { return date ? date.slice(5).replace('-', '.') : '--.--' }
function issueNumber(index) { return `#${String(index + 1).padStart(3, '0')}` }

onMounted(load)
</script>

<template>
  <div class="signal-page">
    <section class="signal-hero" aria-labelledby="signal-title">
      <aside class="status-rail" aria-label="站点状态">
        <div class="rail-brand"><span class="pulse-dot" /><span>ONLINE</span></div>
        <div class="rail-metrics">
          <div><strong><CountTo :end-val="stats.articleTotalCount" /></strong><span>Articles</span></div>
          <div><strong><CountTo :end-val="stats.pvTotalCount" /></strong><span>Views</span></div>
        </div>
        <router-link class="rail-link" to="/archive/list">Archive</router-link>
      </aside>

      <div class="hero-console">
        <div class="console-topbar" aria-hidden="true"><span /><span /><span /><em>{{ authorName }}</em></div>
        <div class="console-body">
          <p class="system-line">~/notes/{{ displayName }}</p>
          <h1 id="signal-title">{{ intro }}</h1>
          <p class="hero-copy">这里不是瀑布流，而是一张可追踪的工作台：每一篇文章都像一次记录完成的任务，保留上下文、判断和下一步。</p>
          <div class="hero-actions">
            <button class="action-primary" type="button" :disabled="!leadArticle" @click="leadArticle && go(leadArticle.id)">打开最新记录</button>
            <router-link class="action-secondary" to="/timeline">时间轴</router-link>
          </div>
        </div>
      </div>
    </section>

    <section class="notice-strip" aria-label="公告"><Notice /></section>

    <section class="workspace" aria-labelledby="workspace-title">
      <div class="workspace-heading">
        <div>
          <p class="system-line">READING QUEUE</p>
          <h2 id="workspace-title">阅读队列</h2>
          <p>最新发布会自动进入队首，像任务看板一样快速定位下一篇要读的文章。</p>
        </div>
        <div class="queue-meter">
          <strong>{{ total }}</strong>
          <span>records</span>
        </div>
      </div>

      <div v-if="loading" class="loading-grid" aria-label="文章加载中">
        <article v-for="i in 6" :key="i" class="loading-card"><span /><strong /><p /></article>
      </div>

      <template v-else>
        <div v-if="articles.length" class="queue-board">
          <article v-if="leadArticle" class="queue-feature" role="button" tabindex="0" @click="go(leadArticle.id)" @keydown.enter="go(leadArticle.id)">
            <div class="feature-top">
              <span class="issue-badge">{{ issueNumber(0) }}</span>
              <time>{{ formatDate(leadArticle.createDate) }}</time>
            </div>
            <h3>{{ leadArticle.title }}</h3>
            <p>{{ leadArticle.summary || '这篇记录没有填写摘要，点击进入查看完整内容。' }}</p>
            <dl class="feature-stats">
              <div><dt>Read</dt><dd>{{ estimateReadTime(leadArticle.summary) }}</dd></div>
              <div><dt>Views</dt><dd>{{ leadArticle.readNum || 0 }}</dd></div>
              <div><dt>Status</dt><dd>{{ leadArticle.isTop ? 'TOP' : 'NEW' }}</dd></div>
            </dl>
          </article>

          <div class="queue-list">
            <article v-for="(article, index) in queueArticles" :key="article.id" class="queue-item" role="button" tabindex="0" @click="go(article.id)" @keydown.enter="go(article.id)">
              <span class="row-code">{{ issueNumber(index + 1) }}</span>
              <div class="row-main">
                <div class="row-line"><h3>{{ article.title }}</h3><time>{{ compactDate(article.createDate) }}</time></div>
                <p>{{ article.summary || '进入文章查看完整内容。' }}</p>
              </div>
              <div class="row-pill">{{ article.readNum || 0 }} views</div>
            </article>
          </div>
        </div>

        <div v-if="articles.length === 0" class="empty-state">
          <span class="pulse-dot" />
          <h3>阅读队列为空</h3>
          <p>发布第一篇文章后，首页会自动生成新的记录工作台。</p>
        </div>
      </template>

      <div v-if="total > 10" class="pagination-wrap">
        <n-pagination v-model:page="page" :page-size="10" :item-count="total" @update:page="onPage" />
      </div>
    </section>
  </div>
</template>

<style scoped>
.signal-page { --signal-panel: color-mix(in srgb, var(--bg-card) 86%, transparent); --signal-ink: var(--fg); --signal-muted: color-mix(in srgb, var(--fg-muted) 88%, transparent); --signal-line: color-mix(in srgb, var(--border) 74%, transparent); --signal-accent: #0f9f8f; padding: 1rem 0 2rem; }
.signal-hero { display: grid; grid-template-columns: 16rem minmax(0, 1fr); gap: 1rem; min-height: min(680px, calc(100vh - 8rem)); }
.status-rail, .hero-console, .notice-strip, .queue-feature, .queue-item, .empty-state, .loading-card { border: 1px solid var(--signal-line); background: var(--signal-panel); box-shadow: 0 24px 70px color-mix(in srgb, #000 8%, transparent); }
.status-rail { display: flex; flex-direction: column; justify-content: space-between; overflow: hidden; border-radius: 2rem; padding: 1rem; }
.status-rail::before { content: ''; display: block; height: 42%; border-radius: 1.35rem; background: linear-gradient(90deg, color-mix(in srgb, var(--signal-line) 70%, transparent) 1px, transparent 1px), linear-gradient(color-mix(in srgb, var(--signal-line) 70%, transparent) 1px, transparent 1px), radial-gradient(circle at 50% 45%, color-mix(in srgb, var(--signal-accent) 32%, transparent), transparent 54%); background-size: 1.4rem 1.4rem, 1.4rem 1.4rem, 100% 100%; }
.rail-brand { display: inline-flex; align-items: center; gap: 0.45rem; color: var(--signal-accent); font-size: 0.75rem; font-weight: 900; letter-spacing: 0.12em; }
.pulse-dot { width: 0.55rem; height: 0.55rem; border-radius: 50%; background: var(--signal-accent); box-shadow: 0 0 0 6px color-mix(in srgb, var(--signal-accent) 16%, transparent); }
.rail-metrics { display: grid; gap: 0.75rem; }
.rail-metrics div { border-top: 1px solid var(--signal-line); padding-top: 0.85rem; }
.rail-metrics strong { display: block; color: var(--signal-ink); font-family: 'JetBrains Mono', monospace; font-size: 2rem; }
.rail-metrics span { color: var(--signal-muted); font-size: 0.72rem; font-weight: 900; text-transform: uppercase; }
.rail-link, .action-primary, .action-secondary { display: inline-flex; align-items: center; justify-content: center; border-radius: 999px; font-weight: 900; transition: transform 0.2s, border-color 0.2s, background 0.2s; }
.rail-link { border: 1px solid var(--signal-line); color: var(--signal-ink); padding: 0.75rem 1rem; }
.hero-console { overflow: hidden; border-radius: 2rem; }
.console-topbar { display: flex; align-items: center; gap: 0.45rem; border-bottom: 1px solid var(--signal-line); padding: 0.85rem 1rem; }
.console-topbar span { width: 0.65rem; height: 0.65rem; border-radius: 50%; background: var(--signal-line); }
.console-topbar em { margin-left: auto; color: var(--signal-muted); font-style: normal; font-size: 0.72rem; font-weight: 900; }
.console-body { padding: clamp(1.4rem, 6vw, 4.5rem); }
.system-line { color: var(--signal-accent); font-family: 'JetBrains Mono', monospace; font-size: 0.72rem; font-weight: 900; letter-spacing: 0.12em; text-transform: uppercase; }
.hero-console h1 { max-width: 760px; margin-top: 1rem; color: var(--signal-ink); font-family: 'Noto Serif SC', Georgia, serif; font-size: clamp(2.4rem, 6vw, 6rem); font-weight: 800; letter-spacing: -0.08em; line-height: 0.98; }
.hero-copy { max-width: 600px; margin-top: 1.2rem; color: var(--signal-muted); font-size: 1rem; line-height: 1.9; }
.hero-actions { display: flex; flex-wrap: wrap; gap: 0.7rem; margin-top: 1.6rem; }
.action-primary { border: 0; background: var(--signal-ink); color: var(--bg); padding: 0.82rem 1.15rem; }
.action-secondary { border: 1px solid var(--signal-line); color: var(--signal-ink); padding: 0.78rem 1.1rem; }
.notice-strip { margin-top: 1rem; border-radius: 1.35rem; padding: 0.9rem 1rem; }
.workspace { margin-top: 1.2rem; }
.workspace-heading { display: flex; align-items: end; justify-content: space-between; gap: 1rem; padding: 1.6rem 0 1rem; }
.workspace-heading h2 { margin-top: 0.45rem; color: var(--signal-ink); font-family: 'Noto Serif SC', Georgia, serif; font-size: clamp(2.2rem, 5vw, 4.8rem); letter-spacing: -0.07em; line-height: 1; }
.workspace-heading p:not(.system-line) { margin-top: 0.5rem; color: var(--signal-muted); }
.queue-meter { display: grid; min-width: 8rem; place-items: center; border: 1px solid var(--signal-line); border-radius: 1.35rem; background: var(--signal-panel); padding: 1rem; }
.queue-meter strong { color: var(--signal-ink); font-family: 'JetBrains Mono', monospace; font-size: 2rem; }
.queue-meter span { color: var(--signal-muted); font-size: 0.68rem; font-weight: 900; text-transform: uppercase; }
.queue-board { display: grid; grid-template-columns: minmax(0, 0.95fr) minmax(0, 1.25fr); gap: 1rem; }
.queue-feature { position: sticky; top: 5.5rem; display: flex; min-height: 31rem; flex-direction: column; justify-content: space-between; overflow: hidden; border-radius: 2rem; padding: clamp(1.1rem, 3vw, 1.6rem); cursor: pointer; transition: transform 0.2s, border-color 0.2s, box-shadow 0.2s; }
.queue-feature::before { content: ''; position: absolute; inset: auto -6rem -7rem auto; width: 18rem; height: 18rem; border-radius: 50%; background: radial-gradient(circle, color-mix(in srgb, var(--signal-accent) 22%, transparent), transparent 65%); }
.feature-top { position: relative; display: flex; justify-content: space-between; gap: 1rem; color: var(--signal-muted); font-family: 'JetBrains Mono', monospace; font-size: 0.75rem; font-weight: 900; }
.issue-badge { display: inline-flex; border: 1px solid color-mix(in srgb, var(--signal-accent) 42%, transparent); border-radius: 999px; padding: 0.28rem 0.58rem; color: var(--signal-accent); font-size: 0.68rem; font-weight: 900; }
.queue-feature h3 { position: relative; margin-top: 2.2rem; color: var(--signal-ink); font-family: 'Noto Serif SC', Georgia, serif; font-size: clamp(2.15rem, 4vw, 4.4rem); font-weight: 800; letter-spacing: -0.075em; line-height: 1.04; }
.queue-feature p { position: relative; max-width: 680px; margin-top: 1rem; color: var(--signal-muted); line-height: 1.9; }
.feature-stats { position: relative; display: grid; grid-template-columns: repeat(3, 1fr); overflow: hidden; border: 1px solid var(--signal-line); border-radius: 1.15rem; }
.feature-stats div { padding: 0.85rem; }
.feature-stats div + div { border-left: 1px solid var(--signal-line); }
.feature-stats dt { color: var(--signal-muted); font-size: 0.68rem; font-weight: 900; text-transform: uppercase; }
.feature-stats dd { margin-top: 0.24rem; color: var(--signal-ink); font-family: 'JetBrains Mono', monospace; font-size: 0.86rem; }
.queue-list { display: grid; gap: 0.7rem; }
.queue-item { display: grid; grid-template-columns: 4.5rem minmax(0, 1fr) auto; gap: 1rem; align-items: center; border-radius: 1.35rem; padding: 1rem; cursor: pointer; transition: transform 0.2s, border-color 0.2s, background 0.2s; }
.row-code { color: var(--signal-accent); font-family: 'JetBrains Mono', monospace; font-size: 0.76rem; font-weight: 900; }
.row-line { display: flex; align-items: center; justify-content: space-between; gap: 1rem; }
.row-line h3 { overflow: hidden; color: var(--signal-ink); font-size: 1rem; font-weight: 900; line-height: 1.35; text-overflow: ellipsis; white-space: nowrap; }
.row-line time, .row-pill { color: var(--signal-muted); font-family: 'JetBrains Mono', monospace; font-size: 0.72rem; font-weight: 800; }
.queue-item p { display: -webkit-box; margin-top: 0.28rem; overflow: hidden; color: var(--signal-muted); font-size: 0.84rem; line-height: 1.65; -webkit-box-orient: vertical; -webkit-line-clamp: 1; }
.row-pill { border: 1px solid var(--signal-line); border-radius: 999px; padding: 0.38rem 0.58rem; white-space: nowrap; }
.queue-feature:hover, .queue-item:hover, .action-primary:hover, .action-secondary:hover, .rail-link:hover { transform: translateY(-3px); border-color: color-mix(in srgb, var(--signal-accent) 44%, var(--signal-line)); }
.loading-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 1rem; }
.loading-card { height: 11rem; border-radius: 1.35rem; padding: 1rem; }
.loading-card span, .loading-card strong, .loading-card p { display: block; border-radius: 999px; background: linear-gradient(90deg, var(--border), var(--accent-soft), var(--border)); background-size: 200% 100%; animation: shimmer 1.4s infinite; }
.loading-card span { width: 4rem; height: 0.7rem; } .loading-card strong { width: 80%; height: 1.2rem; margin-top: 2rem; } .loading-card p { width: 60%; height: 0.8rem; margin-top: 1rem; }
.empty-state { display: grid; place-items: center; border-radius: 1.55rem; padding: 4rem 1rem; text-align: center; }
.empty-state h3 { margin-top: 1rem; color: var(--signal-ink); font-size: 1.3rem; }
.empty-state p { margin-top: 0.45rem; color: var(--signal-muted); }
.pagination-wrap { display: flex; justify-content: center; margin-top: 1.25rem; }
@keyframes shimmer { to { background-position: -200% 0; } }
@media (max-width: 1080px) { .signal-hero, .queue-board { grid-template-columns: 1fr; } .status-rail { display: none; } .queue-feature { position: relative; top: auto; min-height: 24rem; } }
@media (max-width: 720px) { .workspace-heading { align-items: flex-start; flex-direction: column; } .queue-meter { width: 100%; } .queue-item { grid-template-columns: 3.6rem minmax(0, 1fr); } .row-pill { display: none; } .loading-grid { grid-template-columns: 1fr; } }
</style>
