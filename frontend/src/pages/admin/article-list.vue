<script setup>
import { ref, onActivated, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { NInput, NDatePicker, NPagination, NButton, NTag, NEmpty, NSpin } from 'naive-ui'
import { useDialog } from 'naive-ui'
import { getArticlePageList, deleteArticle, updateArticleIsTop, updateArticleIsPublish } from '@/api/admin/article'
import { showMessage } from '@/composables/util'

const router = useRouter()
const dialog = useDialog()
const articles = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const search = ref({ title: '', startDate: '', endDate: '' })
const dateRange = ref(null)
let mounted = false

async function load() {
  loading.value = true
  try {
    const res = await getArticlePageList({ ...search.value, current: page.value, size: pageSize.value })
    articles.value = res.data || []
    total.value = res.total || 0
  } catch {} finally {
    loading.value = false
  }
}

function openDelete(id) {
  dialog.warning({
    title: '删除文章',
    content: '此操作将永久删除该文章，删除后无法恢复。',
    positiveText: '确认删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      try { await deleteArticle(id); showMessage('已删除', 'success'); load() }
      catch (e) { showMessage(e.message || '删除失败', 'error') }
    },
  })
}

async function toggleTop(row) {
  const newVal = !row.isTop
  try {
    await updateArticleIsTop({ id: row.id, isTop: newVal })
    row.isTop = newVal
    showMessage(newVal ? '已置顶' : '已取消置顶', 'success')
  } catch { showMessage('操作失败', 'error') }
}

async function togglePublish(row) {
  const newVal = !row.isPublish
  try {
    await updateArticleIsPublish({ id: row.id, isPublish: newVal })
    row.isPublish = newVal
    showMessage(newVal ? '已发布' : '已取消发布', 'success')
    load()
  } catch { showMessage('操作失败', 'error') }
}

function onDateChange(val) {
  if (val) { search.value.startDate = val[0]; search.value.endDate = val[1] }
  else { search.value.startDate = ''; search.value.endDate = '' }
}

function resetSearch() {
  search.value = { title: '', startDate: '', endDate: '' }
  dateRange.value = null
  page.value = 1
  load()
}

onMounted(() => {
  mounted = true
  load()
})

onActivated(() => {
  if (mounted) load()
})
</script>

<template>
  <section class="admin-page article-admin">
    <header class="admin-toolbar article-toolbar">
      <div>
        <p class="ui-page-kicker">Article desk</p>
        <h1 class="ui-page-title">文章管理</h1>
        <p class="ui-meta">共 {{ total }} 篇文章，控制发布、置顶与草稿状态。</p>
      </div>
      <n-button type="primary" @click="router.push('/admin/article/publish')">发布文章</n-button>
    </header>

    <section class="filter-panel">
      <label>
        <span>标题</span>
        <n-input v-model:value="search.title" placeholder="搜索标题..." clearable @keyup.enter="page = 1; load()" />
      </label>
      <label>
        <span>日期范围</span>
        <n-date-picker v-model:value="dateRange" type="daterange" @update:value="onDateChange" />
      </label>
      <div class="filter-actions">
        <n-button type="primary" @click="page = 1; load()">搜索</n-button>
        <n-button @click="resetSearch()">重置</n-button>
      </div>
    </section>

    <n-spin :show="loading">
      <div class="article-list">
        <article v-for="article in articles" :key="article.id" class="article-row">
          <div class="row-index">#{{ article.id }}</div>
          <div class="row-main">
            <div class="row-title-line">
              <h2>{{ article.title }}</h2>
              <n-tag v-if="article.isTop" size="small" :bordered="false" type="warning">置顶</n-tag>
              <n-tag size="small" :bordered="false" :type="article.isPublish ? 'success' : 'warning'">{{ article.isPublish ? '已发布' : '草稿' }}</n-tag>
            </div>
            <p>{{ article.summary || '这篇文章还没有摘要。' }}</p>
            <div class="row-meta">
              <span>{{ article.readNum }} 阅读</span>
              <span>{{ article.createTime }}</span>
            </div>
          </div>
          <div class="row-actions">
            <n-button text size="small" @click="router.push({ path: `/article/${article.id}`, query: { from: 'admin-preview' } })">预览</n-button>
            <n-button text size="small" @click="router.push({ path: '/admin/article/publish', query: { id: article.id } })">编辑</n-button>
            <n-button text size="small" @click="togglePublish(article)">{{ article.isPublish ? '取消发布' : '发布' }}</n-button>
            <n-button text size="small" @click="toggleTop(article)">{{ article.isTop ? '取消置顶' : '置顶' }}</n-button>
            <n-button text size="small" type="error" @click="openDelete(article.id)">删除</n-button>
          </div>
        </article>

        <n-empty v-if="!loading && articles.length === 0" description="暂无文章" class="empty-state" />
      </div>
    </n-spin>

    <div v-if="total > 0" class="pagination-row">
      <n-pagination
        v-model:page="page"
        :page-size="pageSize"
        :item-count="total"
        :page-sizes="[10, 20, 50]"
        show-size-picker
        @update:page="load"
        @update:page-size="(s) => { pageSize = s; page = 1; load() }"
      />
    </div>
  </section>
</template>

<style scoped>
.article-admin { display: grid; gap: 1rem; }
.article-toolbar { align-items: flex-end; }
.filter-panel { display: grid; grid-template-columns: minmax(220px, 1fr) minmax(280px, 0.8fr) auto; align-items: end; gap: 0.8rem; border: 1px solid var(--border); border-radius: 1.25rem; background: var(--bg-card); padding: 1rem; box-shadow: var(--shadow-soft); }
.filter-panel label > span { display: block; margin-bottom: 0.42rem; color: var(--fg-muted); font-size: 0.72rem; font-weight: 900; letter-spacing: 0.08em; text-transform: uppercase; }
.filter-actions { display: flex; gap: 0.5rem; }
.article-list { display: grid; gap: 0.72rem; }
.article-row { display: grid; grid-template-columns: 4.2rem minmax(0, 1fr) auto; gap: 1rem; align-items: center; border: 1px solid var(--border); border-radius: 1.25rem; background: var(--bg-card); padding: 1rem; box-shadow: var(--shadow-soft); transition: transform 0.18s ease, border-color 0.18s ease; }
.article-row:hover { transform: translateY(-1px); border-color: var(--border-strong); }
.row-index { color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.76rem; font-weight: 900; }
.row-title-line { display: flex; align-items: center; gap: 0.45rem; min-width: 0; }
.row-title-line h2 { overflow: hidden; color: var(--fg); font-size: 1rem; font-weight: 900; text-overflow: ellipsis; white-space: nowrap; }
.row-main p { display: -webkit-box; margin-top: 0.35rem; overflow: hidden; color: var(--fg-muted); font-size: 0.82rem; line-height: 1.65; -webkit-box-orient: vertical; -webkit-line-clamp: 1; }
.row-meta { display: flex; flex-wrap: wrap; gap: 0.8rem; margin-top: 0.55rem; color: var(--fg-faint); font-size: 0.72rem; font-weight: 800; }
.row-actions { display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 0.2rem; }
.empty-state { border: 1px dashed var(--border); border-radius: 1.25rem; background: var(--bg-card); padding: 4rem 1rem; }
.pagination-row { display: flex; justify-content: flex-end; }
@media (max-width: 1020px) { .article-row { grid-template-columns: 1fr; } .row-actions { justify-content: flex-start; } .row-index { display: none; } }
@media (max-width: 760px) { .filter-panel { grid-template-columns: 1fr; } .article-toolbar { align-items: flex-start; flex-direction: column; } }
</style>
