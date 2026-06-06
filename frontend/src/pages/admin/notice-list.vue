<script setup>
import { ref, onMounted } from 'vue'
import { NInput, NSelect, NButton, NPagination, NModal, NSwitch, NSpin, NEmpty } from 'naive-ui'
import { useDialog } from 'naive-ui'
import { getNoticePageList, addNotice, updateNotice, deleteNotice, updateNoticeIsShow } from '@/api/admin/notice'
import { showMessage } from '@/composables/util'

const dialog = useDialog()
const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const modalOpen = ref(false)
const modalTitle = ref('')
const formLoading = ref(false)
const form = ref({ id: null, content: '', isShow: true })
const originalIsShow = ref(true)
const searchContent = ref('')
const searchIsShow = ref(null)

async function load() {
  loading.value = true
  try {
    const r = await getNoticePageList({ current: page.value, size: pageSize.value, content: searchContent.value, isShow: searchIsShow.value })
    list.value = r.data || []
    total.value = r.total || 0
  } catch (e) {
    showMessage(e.message || '加载失败', 'error')
  } finally {
    loading.value = false
  }
}

function resetSearch() {
  searchContent.value = ''
  searchIsShow.value = null
  page.value = 1
  load()
}

function openAdd() {
  form.value = { id: null, content: '', isShow: true }
  modalTitle.value = '添加公告'
  modalOpen.value = true
}

function openEdit(row) {
  form.value = { id: row.id, content: row.content || '', isShow: !!row.isShow }
  originalIsShow.value = !!row.isShow
  modalTitle.value = '编辑公告'
  modalOpen.value = true
}

async function submit() {
  if (!form.value.content.trim()) { showMessage('请输入内容', 'warning'); return }
  formLoading.value = true
  try {
    if (form.value.id) {
      await updateNotice({ id: form.value.id, content: form.value.content })
      if (form.value.isShow !== originalIsShow.value) await updateNoticeIsShow({ id: form.value.id, isShow: form.value.isShow })
    } else {
      await addNotice({ content: form.value.content, isShow: form.value.isShow })
    }
    showMessage(form.value.id ? '更新成功' : '添加成功', 'success')
    modalOpen.value = false
    load()
  } catch (e) {
    showMessage(e.message || '操作失败', 'error')
  } finally {
    formLoading.value = false
  }
}

function openDelete(id) {
  dialog.warning({
    title: '删除公告',
    content: '此操作将永久删除该公告。',
    positiveText: '确认删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      try { await deleteNotice(id); showMessage('已删除', 'success'); load() }
      catch (e) { showMessage(e.message || '删除失败', 'error') }
    },
  })
}

async function toggleShow(row) {
  const newVal = !row.isShow
  try {
    await updateNoticeIsShow({ id: row.id, isShow: newVal })
    row.isShow = newVal
    showMessage(newVal ? '已显示' : '已隐藏', 'success')
  } catch (e) {
    showMessage(e.message || '操作失败', 'error')
  }
}

function truncateContent(c, max = 120) {
  return c?.length > max ? c.slice(0, max) + '...' : c || ''
}

onMounted(load)
</script>

<template>
  <section class="admin-page notice-page">
    <header class="admin-toolbar notice-toolbar">
      <div>
        <p class="ui-page-kicker">Broadcast</p>
        <h1 class="ui-page-title">公告管理</h1>
        <p class="ui-meta">共 {{ total }} 条公告，控制前台展示与站点提示。</p>
      </div>
      <n-button type="primary" @click="openAdd()">添加公告</n-button>
    </header>

    <section class="filter-panel">
      <label>
        <span>内容</span>
        <n-input v-model:value="searchContent" placeholder="搜索公告..." clearable @keyup.enter="page = 1; load()" />
      </label>
      <label>
        <span>状态</span>
        <n-select v-model:value="searchIsShow" :options="[{ label: '显示中', value: true }, { label: '已隐藏', value: false }]" placeholder="全部" clearable />
      </label>
      <div class="filter-actions">
        <n-button type="primary" @click="page = 1; load()">搜索</n-button>
        <n-button @click="resetSearch()">重置</n-button>
      </div>
    </section>

    <n-spin :show="loading">
      <div class="notice-list">
        <article v-for="notice in list" :key="notice.id" class="notice-row">
          <p>{{ truncateContent(notice.content) }}</p>
          <footer>
            <span>{{ notice.createTime }}</span>
            <button class="status-chip" :class="{ show: notice.isShow }" type="button" @click="toggleShow(notice)">
              <i />{{ notice.isShow ? '显示中' : '已隐藏' }}
            </button>
            <div class="row-actions">
              <n-button text size="small" @click="openEdit(notice)">编辑</n-button>
              <n-button text size="small" type="error" @click="openDelete(notice.id)">删除</n-button>
            </div>
          </footer>
        </article>

        <n-empty v-if="!loading && list.length === 0" description="暂无公告" class="empty-state" />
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

    <n-modal v-model:show="modalOpen" preset="card" :title="modalTitle" style="width: min(92vw, 520px)" :bordered="false">
      <div class="modal-form">
        <label>
          <span>公告内容</span>
          <n-input v-model:value="form.content" type="textarea" :rows="6" placeholder="输入公告内容..." maxlength="460" show-count />
        </label>
        <div class="switch-row">
          <span>是否在前台显示</span>
          <n-switch v-model:value="form.isShow" />
        </div>
      </div>
      <template #footer>
        <div class="modal-actions">
          <n-button @click="modalOpen = false">取消</n-button>
          <n-button type="primary" :loading="formLoading" @click="submit">确定</n-button>
        </div>
      </template>
    </n-modal>
  </section>
</template>

<style scoped>
.notice-page { display: grid; gap: 1rem; }
.notice-toolbar { align-items: flex-end; }
.filter-panel { display: grid; grid-template-columns: minmax(240px, 1fr) 180px auto; align-items: end; gap: 0.8rem; border: 1px solid var(--border); border-radius: 1.25rem; background: var(--bg-card); padding: 1rem; box-shadow: var(--shadow-soft); }
.filter-panel label > span, .modal-form label > span { display: block; margin-bottom: 0.42rem; color: var(--fg-muted); font-size: 0.72rem; font-weight: 900; letter-spacing: 0.08em; text-transform: uppercase; }
.filter-actions { display: flex; gap: 0.5rem; }
.notice-list { display: grid; gap: 0.72rem; }
.notice-row { border: 1px solid var(--border); border-radius: 1.25rem; background: var(--bg-card); padding: 1rem; box-shadow: var(--shadow-soft); }
.notice-row > p { color: var(--fg); font-size: 0.92rem; line-height: 1.8; }
.notice-row footer { display: flex; flex-wrap: wrap; align-items: center; gap: 0.75rem; margin-top: 0.9rem; color: var(--fg-muted); font-size: 0.74rem; }
.status-chip { display: inline-flex; align-items: center; gap: 0.35rem; border: 1px solid var(--border); border-radius: 999px; background: var(--bg-panel); color: var(--fg-muted); padding: 0.25rem 0.55rem; font-size: 0.72rem; font-weight: 900; }
.status-chip i { width: 0.4rem; height: 0.4rem; border-radius: 50%; background: var(--fg-faint); }
.status-chip.show { color: var(--success); }
.status-chip.show i { background: var(--success); }
.row-actions { display: flex; gap: 0.25rem; margin-left: auto; }
.empty-state { border: 1px dashed var(--border); border-radius: 1.25rem; background: var(--bg-card); padding: 4rem 1rem; }
.pagination-row { display: flex; justify-content: flex-end; }
.modal-form { display: grid; gap: 1rem; }
.switch-row { display: flex; align-items: center; justify-content: space-between; color: var(--fg-muted); font-size: 0.85rem; font-weight: 900; }
.modal-actions { display: flex; justify-content: flex-end; gap: 0.6rem; }
@media (max-width: 760px) { .filter-panel { grid-template-columns: 1fr; } .notice-toolbar { align-items: flex-start; flex-direction: column; } .row-actions { margin-left: 0; } }
</style>
