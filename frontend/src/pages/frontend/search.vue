<script setup>
import { computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NButton, NEmpty, NPagination } from 'naive-ui'
import { useSearchHistory } from '@/composables/useSearchHistory'
import { useArticleSearch } from '@/composables/useArticleSearch'

const route = useRoute()
const router = useRouter()
const { addHistory } = useSearchHistory()

const pageSize = 10
const search = useArticleSearch({ keyword: String(route.query.word || ''), current: Number(route.query.page || 1) || 1, size: pageSize })

const keyword = search.keyword
const page = search.current
const total = search.total
const results = search.results
const loading = search.loading
const error = search.error
const hasKeyword = search.hasKeyword
const pageCount = search.pageCount

const searchHint = computed(() => {
  if (!hasKeyword.value) return '输入标题、摘要、正文里的关键词，系统会优先展示标题命中的文章。'
  if (loading.value) return '正在穿过索引与正文片段，为你定位最相关的记录。'
  if (total.value > 0) return `已定位 ${total.value} 条相关记录，标题命中会排在更前面。`
  return '暂时没有命中，试试更短的词，例如 OpenClaw、启动步骤。'
})

onMounted(() => {
  if (hasKeyword.value) search.searchNow({ current: page.value, size: pageSize })
})

watch(
  () => route.query.word,
  (word) => {
    const next = String(word || '')
    if (next !== keyword.value) {
      keyword.value = next
      page.value = 1
      search.scheduleSearch({ current: 1, size: pageSize })
    }
  }
)

watch(
  () => route.query.page,
  (p) => {
    const next = Number(p || 1) || 1
    if (next !== page.value) {
      page.value = next
      if (hasKeyword.value) search.searchNow({ current: page.value, size: pageSize })
    }
  }
)

function syncRoute() {
  const word = keyword.value.trim()
  router.replace({ path: '/search', query: word ? { word, page: String(page.value) } : {} })
}

function scheduleSearch() {
  page.value = 1
  search.scheduleSearch({ current: 1, size: pageSize })
  syncRoute()
}

function onSubmit() {
  page.value = 1
  addHistory(keyword.value.trim())
  syncRoute()
  search.searchNow({ current: 1, size: pageSize })
}

function goArticle(item) {
  addHistory(keyword.value.trim())
  router.push(`/article/${item.id}`)
}

function updatePage(p) {
  page.value = p
  syncRoute()
  search.searchNow({ current: p, size: pageSize })
}

function matchLabel(field) {
  if (field === 'TITLE') return '标题命中'
  if (field === 'SUMMARY') return '摘要命中'
  if (field === 'CONTENT') return '正文命中'
  return '相关结果'
}
</script>

<template>
  <section class="search-page">
    <header class="search-hero">
      <div class="hero-orbit" aria-hidden="true"></div>
      <div class="hero-content">
        <p class="ui-page-kicker">Knowledge retrieval</p>
        <h1>像翻索引卡一样，找到那篇文章。</h1>
        <p>{{ searchHint }}</p>

        <form class="search-console" @submit.prevent="onSubmit">
          <div class="console-icon">
            <svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          </div>
          <label class="sr-only" for="archive-search-input">搜索文章</label>
          <input id="archive-search-input" v-model="keyword" placeholder="搜索 OpenClaw启动步骤、部署、Vue..." @input="scheduleSearch" />
          <n-button type="primary" native-type="submit" :disabled="!hasKeyword">检索</n-button>
        </form>

        <div class="search-tags" aria-label="搜索能力">
          <span>标题优先</span>
          <span>摘要匹配</span>
          <span>正文片段</span>
          <span>中英文混合</span>
        </div>
      </div>
      <aside class="hero-panel">
        <span class="panel-label">Query</span>
        <strong>{{ hasKeyword ? keyword.trim() : '等待输入' }}</strong>
        <em>{{ loading ? 'Indexing...' : `${total} results` }}</em>
      </aside>
    </header>

    <div v-if="hasKeyword" class="search-summary">
      <div>
        <span>{{ loading ? '检索中' : `找到 ${total} 条结果` }}</span>
        <em>“{{ keyword.trim() }}”</em>
      </div>
      <p>结果按标题、摘要、正文命中权重排序。</p>
    </div>

    <div v-if="loading" class="result-stack">
      <div v-for="i in 4" :key="i" class="result-skeleton">
        <span></span><div></div><p></p>
      </div>
    </div>

    <div v-else-if="error" class="search-error">
      <strong>搜索服务暂时不可用</strong>
      <p>{{ error }}</p>
      <n-button @click="search.searchNow({ current: page, size: pageSize })">重试</n-button>
    </div>

    <n-empty v-else-if="hasKeyword && results.length === 0" class="empty-search" description="没有找到相关文章">
      <template #extra>
        <p>试试拆开关键词，比如 “OpenClaw” 或 “启动步骤”。</p>
      </template>
    </n-empty>

    <div v-else-if="results.length" class="result-stack">
      <article v-for="(item, index) in results" :key="item.id" class="result-card" @click="goArticle(item)">
        <div class="result-rank">
          <span>{{ String((page - 1) * pageSize + index + 1).padStart(2, '0') }}</span>
          <i></i>
        </div>
        <div v-if="item.cover" class="result-cover"><img :src="item.cover" alt="" /></div>
        <div class="result-body">
          <div class="result-meta">
            <span>{{ matchLabel(item.matchedField) }}</span>
            <time>{{ item.createDate }}</time>
          </div>
          <h2 v-html="item.title"></h2>
          <p v-if="item.contentSnippet" class="snippet" v-html="item.contentSnippet"></p>
          <p v-else-if="item.summary" class="snippet" v-html="item.summary"></p>
        </div>
        <div class="open-indicator">阅读</div>
      </article>
    </div>

    <div v-if="total > pageSize" class="pagination-wrap">
      <n-pagination :page="page" :page-count="pageCount" @update:page="updatePage" />
    </div>
  </section>
</template>

<style scoped>
.search-page { width: min(100%, 1080px); margin: 0 auto; padding: 1.2rem 0 4rem; }
.search-hero { position: relative; display: grid; grid-template-columns: minmax(0, 1fr) 17rem; gap: 1.2rem; overflow: hidden; border: 1px solid var(--border); border-radius: 2rem; background: linear-gradient(135deg, color-mix(in srgb, var(--bg-card) 92%, white), var(--bg-panel)); padding: clamp(1.2rem, 4vw, 2.5rem); box-shadow: var(--shadow-soft); }
.hero-orbit { position: absolute; right: -9rem; top: -11rem; width: 28rem; height: 28rem; border-radius: 50%; background: radial-gradient(circle, color-mix(in srgb, var(--accent-teal) 22%, transparent), transparent 64%); }
.hero-content { position: relative; z-index: 1; }
.search-hero h1 { max-width: 46rem; margin-top: 0.65rem; color: var(--fg); font-family: 'Noto Serif SC', serif; font-size: clamp(2.25rem, 5vw, 4.9rem); font-weight: 900; line-height: 0.98; letter-spacing: -0.075em; }
.search-hero p { max-width: 38rem; margin-top: 1rem; color: var(--fg-muted); line-height: 1.85; }
.search-console { display: flex; align-items: center; gap: 0.75rem; margin-top: 1.6rem; border: 1px solid var(--border-strong); border-radius: 1.25rem; background: color-mix(in srgb, var(--bg-card) 78%, transparent); padding: 0.55rem; box-shadow: inset 0 1px 0 color-mix(in srgb, white 45%, transparent); }
.console-icon { display: grid; flex: 0 0 2.7rem; height: 2.7rem; place-items: center; border-radius: 0.9rem; background: var(--fg); color: var(--bg); }
.search-console input { min-width: 0; flex: 1; border: 0; background: transparent; color: var(--fg); font-size: 1rem; outline: none; }
.search-tags { display: flex; flex-wrap: wrap; gap: 0.5rem; margin-top: 1rem; }
.search-tags span, .result-meta span { border: 1px solid var(--border); border-radius: 999px; background: var(--accent-soft); color: var(--accent-teal); padding: 0.3rem 0.62rem; font-size: 0.72rem; font-weight: 900; }
.hero-panel { position: relative; z-index: 1; align-self: end; border: 1px solid var(--border); border-radius: 1.35rem; background: color-mix(in srgb, var(--bg-card) 84%, transparent); padding: 1rem; box-shadow: var(--shadow-soft); }
.panel-label { color: var(--fg-faint); font-family: 'JetBrains Mono', monospace; font-size: 0.68rem; text-transform: uppercase; }
.hero-panel strong { display: block; margin-top: 1.4rem; overflow: hidden; color: var(--fg); font-size: 1.05rem; text-overflow: ellipsis; white-space: nowrap; }
.hero-panel em { display: block; margin-top: 0.45rem; color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.78rem; font-style: normal; font-weight: 900; }
.search-summary { display: flex; align-items: center; justify-content: space-between; gap: 1rem; margin: 1rem 0; color: var(--fg-muted); font-size: 0.82rem; font-weight: 900; }
.search-summary div { display: flex; align-items: center; gap: 0.65rem; }
.search-summary em { color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-style: normal; }
.search-summary p { color: var(--fg-faint); font-weight: 700; }
.result-stack { display: grid; gap: 0.85rem; }
.result-card { position: relative; display: grid; grid-template-columns: 3.4rem 8rem minmax(0, 1fr) auto; gap: 1rem; cursor: pointer; border: 1px solid var(--border); border-radius: 1.45rem; background: var(--bg-card); padding: 1rem; box-shadow: var(--shadow-soft); transition: transform 0.18s ease, border-color 0.18s ease, box-shadow 0.18s ease; }
.result-card:hover { transform: translateY(-3px); border-color: var(--border-strong); box-shadow: var(--shadow-panel); }
.result-rank { display: grid; grid-template-rows: auto 1fr; justify-items: center; gap: 0.55rem; color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.78rem; font-weight: 900; }
.result-rank i { width: 1px; min-height: 3rem; background: linear-gradient(var(--accent-teal), transparent); }
.result-cover { overflow: hidden; border-radius: 1rem; background: var(--bg-panel); aspect-ratio: 4 / 3; }
.result-cover img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s ease; }
.result-card:hover .result-cover img { transform: scale(1.05); }
.result-meta { display: flex; flex-wrap: wrap; align-items: center; gap: 0.55rem; color: var(--fg-faint); font-size: 0.72rem; font-weight: 900; }
.result-body h2 { margin-top: 0.45rem; color: var(--fg); font-size: 1.18rem; font-weight: 900; line-height: 1.45; }
.snippet { display: -webkit-box; margin-top: 0.5rem; overflow: hidden; color: var(--fg-muted); font-size: 0.9rem; line-height: 1.78; -webkit-box-orient: vertical; -webkit-line-clamp: 2; }
.open-indicator { align-self: center; border: 1px solid var(--border); border-radius: 999px; color: var(--fg-muted); padding: 0.46rem 0.7rem; font-size: 0.75rem; font-weight: 900; }
.result-card:hover .open-indicator { background: var(--fg); color: var(--bg); }
:deep(mark) { border-radius: 0.22em; background: color-mix(in srgb, var(--accent-amber) 36%, transparent); color: var(--fg); padding: 0 0.12em; }
.result-skeleton { height: 8.6rem; border: 1px solid var(--border); border-radius: 1.45rem; background: linear-gradient(90deg, var(--bg-card), var(--bg-panel), var(--bg-card)); background-size: 220% 100%; animation: shimmer 1.4s infinite linear; }
.search-error, .empty-search { border: 1px dashed var(--border); border-radius: 1.45rem; background: var(--bg-card); padding: 3rem 1rem; text-align: center; }
.search-error strong { color: var(--fg); font-size: 1rem; }
.search-error p, .empty-search p { margin: 0.5rem 0 1rem; color: var(--fg-muted); }
.pagination-wrap { display: flex; justify-content: center; margin-top: 1.5rem; }
.sr-only { position: absolute; width: 1px; height: 1px; overflow: hidden; clip: rect(0, 0, 0, 0); white-space: nowrap; }
@keyframes shimmer { from { background-position: 220% 0; } to { background-position: -220% 0; } }
@media (max-width: 860px) { .search-hero { grid-template-columns: 1fr; } .hero-panel { display: none; } .search-summary { align-items: flex-start; flex-direction: column; } .result-card { grid-template-columns: 2.4rem minmax(0, 1fr); } .result-cover, .open-indicator { display: none; } }
@media (max-width: 640px) { .search-console { border-radius: 1.1rem; flex-wrap: wrap; } .search-console input { flex-basis: calc(100% - 3.6rem); } .search-console :deep(.n-button) { width: 100%; } }
</style>
