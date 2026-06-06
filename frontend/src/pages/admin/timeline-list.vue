<script setup>
import { ref, onMounted } from 'vue'
import { NInput, NButton, NPagination, NModal, NDatePicker, NSpin, NEmpty } from 'naive-ui'
import { useDialog } from 'naive-ui'
import { getTimelinePageList, publishTimeline, deleteTimeline } from '@/api/admin/timeline'
import { showMessage } from '@/composables/util'

const dialog = useDialog()
const items = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref(1)
const pageSize = 20
const modalVisible = ref(false)
const form = ref({ title: '', content: '', eventTime: null })
const submitting = ref(false)

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  return `${dt.getFullYear()}-${String(dt.getMonth() + 1).padStart(2, '0')}-${String(dt.getDate()).padStart(2, '0')} ${String(dt.getHours()).padStart(2, '0')}:${String(dt.getMinutes()).padStart(2, '0')}`
}

async function load() {
  loading.value = true
  try {
    const res = await getTimelinePageList({ current: page.value, size: pageSize })
    items.value = res.data || []
    total.value = res.total || 0
  } catch {} finally {
    loading.value = false
  }
}

function openModal() {
  form.value = { title: '', content: '', eventTime: null }
  modalVisible.value = true
}

async function handleSubmit() {
  if (!form.value.title.trim()) { showMessage('请输入标题', 'warning'); return }
  submitting.value = true
  try {
    await publishTimeline(form.value)
    showMessage('发布成功', 'success')
    modalVisible.value = false
    page.value = 1
    await load()
  } catch (err) {
    showMessage(err.message || '发布失败', 'error')
  } finally {
    submitting.value = false
  }
}

function handleDelete(id) {
  dialog.warning({
    title: '确认删除',
    content: '确定要删除这条时间轴记录吗？',
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      try { await deleteTimeline(id); showMessage('删除成功', 'success'); await load() }
      catch (err) { showMessage(err.message || '删除失败', 'error') }
    },
  })
}

onMounted(load)
</script>

<template>
  <section class="admin-page timeline-admin">
    <header class="admin-toolbar timeline-toolbar">
      <div>
        <p class="ui-page-kicker">Chronicle</p>
        <h1 class="ui-page-title">时间轴管理</h1>
        <p class="ui-meta">共 {{ total }} 条记录，维护站点事件与发布脉络。</p>
      </div>
      <n-button type="primary" @click="openModal">发布记录</n-button>
    </header>

    <n-spin :show="loading">
      <div v-if="items.length === 0 && !loading" class="empty-wrap">
        <n-empty description="暂无记录" />
      </div>
      <div v-else class="timeline-list">
        <article v-for="item in items" :key="item.id" class="timeline-row">
          <time>{{ formatDate(item.eventTime) }}</time>
          <div class="node" />
          <div class="timeline-card">
            <h2>{{ item.title }}</h2>
            <p v-if="item.content">{{ item.content }}</p>
          </div>
          <n-button text type="error" size="small" class="delete-btn" @click="handleDelete(item.id)">删除</n-button>
        </article>
      </div>
    </n-spin>

    <div v-if="total > pageSize" class="pagination-row">
      <n-pagination v-model:page="page" :page-size="pageSize" :item-count="total" @update:page="load" />
    </div>

    <n-modal v-model:show="modalVisible" preset="card" title="发布时间轴记录" style="width: min(92vw, 520px)" :bordered="false">
      <div class="modal-form">
        <label><span>标题</span><n-input v-model:value="form.title" placeholder="输入标题" /></label>
        <label><span>内容（可选）</span><n-input v-model:value="form.content" type="textarea" :rows="4" placeholder="输入内容" /></label>
        <label><span>事件时间</span><n-date-picker v-model:value="form.eventTime" type="datetime" placeholder="选择时间" style="width: 100%;" /></label>
      </div>
      <template #footer>
        <div class="modal-actions">
          <n-button @click="modalVisible = false">取消</n-button>
          <n-button type="primary" :loading="submitting" @click="handleSubmit">发布</n-button>
        </div>
      </template>
    </n-modal>
  </section>
</template>

<style scoped>
.timeline-admin { display: grid; gap: 1rem; }
.timeline-toolbar { align-items: flex-end; }
.timeline-list { position: relative; display: grid; gap: 0.75rem; }
.timeline-row { display: grid; grid-template-columns: 10rem 1.6rem minmax(0, 1fr) auto; gap: 0.8rem; align-items: start; }
.timeline-row time { margin-top: 0.85rem; color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.72rem; font-weight: 900; }
.node { position: relative; width: 0.72rem; height: 0.72rem; margin: 1rem auto 0; border: 2px solid var(--bg-card); border-radius: 50%; background: var(--fg); box-shadow: 0 0 0 1px var(--border-strong); }
.node::after { content: ''; position: absolute; top: 0.72rem; left: 50%; width: 1px; height: calc(100% + 4.1rem); background: var(--border); transform: translateX(-50%); }
.timeline-row:last-child .node::after { display: none; }
.timeline-card { border: 1px solid var(--border); border-radius: 1.25rem; background: var(--bg-card); padding: 1rem; box-shadow: var(--shadow-soft); }
.timeline-card h2 { color: var(--fg); font-size: 0.98rem; font-weight: 900; }
.timeline-card p { margin-top: 0.45rem; color: var(--fg-muted); font-size: 0.84rem; line-height: 1.75; }
.delete-btn { margin-top: 0.75rem; }
.empty-wrap { border: 1px dashed var(--border); border-radius: 1.25rem; background: var(--bg-card); padding: 4rem 1rem; }
.pagination-row { display: flex; justify-content: center; }
.modal-form { display: grid; gap: 1rem; }
.modal-form label > span { display: block; margin-bottom: 0.42rem; color: var(--fg-muted); font-size: 0.72rem; font-weight: 900; letter-spacing: 0.08em; text-transform: uppercase; }
.modal-actions { display: flex; justify-content: flex-end; gap: 0.6rem; }
@media (max-width: 860px) { .timeline-row { grid-template-columns: 1.2rem minmax(0, 1fr); } .timeline-row time { grid-column: 2; margin: 0; } .node { grid-column: 1; grid-row: 1 / span 2; } .timeline-card { grid-column: 2; } .delete-btn { grid-column: 2; justify-self: start; margin-top: 0; } .timeline-toolbar { align-items: flex-start; flex-direction: column; } }
</style>
