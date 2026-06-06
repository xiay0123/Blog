<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter, onBeforeRouteLeave } from 'vue-router'
import { NInput, NButton, NSpin } from 'naive-ui'
import { useDialog } from 'naive-ui'
import { publishArticle, getArticleDetail, updateArticle } from '@/api/admin/article'
import { uploadFile } from '@/api/admin/file'
import { showMessage } from '@/composables/util'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'

const route = useRoute()
const router = useRouter()
const dialog = useDialog()
const isEdit = computed(() => !!route.query.id)
const form = ref({ title: '', content: '', summary: '' })
const initialForm = ref(null)
const submitting = ref(false)
const loading = ref(true)

const summaryCount = computed(() => (form.value.summary || '').length)
const summaryExceeded = computed(() => summaryCount.value > 200)

const emptyForm = () => ({ title: '', content: '', summary: '' })

function resetForm() {
  form.value = emptyForm()
  initialForm.value = JSON.parse(JSON.stringify(form.value))
}

function hasFormChanged() {
  if (!initialForm.value) return false
  return (
    form.value.title !== initialForm.value.title ||
    form.value.content !== initialForm.value.content ||
    form.value.summary !== initialForm.value.summary
  )
}

onBeforeRouteLeave((to, from, next) => {
  if (!hasFormChanged()) { next(); return }
  dialog.warning({
    title: '提示',
    content: '有未保存的内容，确定要离开吗？',
    positiveText: '离开',
    negativeText: '取消',
    onPositiveClick: () => next(),
    onNegativeClick: () => next(false),
  })
})

async function load() {
  loading.value = true
  try {
    if (isEdit.value) {
      const res = await getArticleDetail(route.query.id)
      const a = res.data
      form.value = { title: a.title || '', content: a.content || '', summary: a.summary || '' }
    } else {
      form.value = emptyForm()
    }
    initialForm.value = JSON.parse(JSON.stringify(form.value))
  } catch (e) {
    showMessage(e?.response?.data?.message || '加载失败', 'error')
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!form.value.title.trim()) { showMessage('请输入标题', 'warning'); return }
  if (!form.value.content.trim()) { showMessage('请输入内容', 'warning'); return }
  if (summaryExceeded.value) { showMessage('摘要不能超过200个字符', 'warning'); return }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateArticle({ id: route.query.id, ...form.value })
      showMessage('更新成功', 'success')
    } else {
      await publishArticle(form.value)
      showMessage('发布成功', 'success')
    }
    initialForm.value = JSON.parse(JSON.stringify(form.value))
    if (!isEdit.value) resetForm()
    router.push('/admin/article/list')
  } catch (e) {
    showMessage(e?.response?.data?.message || e?.message || '操作失败', 'error')
  } finally {
    submitting.value = false
  }
}

async function onUploadImg(files, callback) {
  const urls = await Promise.all(files.map(async (f) => {
    const fd = new FormData()
    fd.append('file', f)
    try { const res = await uploadFile(fd); return res.data.url || res.data } catch { return null }
  }))
  callback(urls.filter(Boolean))
}

watch(() => route.query.id, () => load())

onMounted(load)
</script>

<template>
  <section class="admin-page publish-page">
    <n-spin :show="loading">
      <header class="admin-toolbar publish-toolbar">
        <div>
          <p class="ui-page-kicker">Writer room</p>
          <h1 class="ui-page-title">{{ isEdit ? '编辑文章' : '发布文章' }}</h1>
          <p class="ui-meta">标题、正文与摘要分区处理，避免写作界面被工具噪音打断。</p>
        </div>
        <div class="toolbar-actions">
          <n-button @click="router.push('/admin/article/list')">返回列表</n-button>
          <n-button type="primary" :loading="submitting" @click="submit">{{ isEdit ? '更新文章' : '发布文章' }}</n-button>
        </div>
      </header>

      <div class="publish-grid">
        <section class="editor-panel">
          <input v-model="form.title" class="title-input" placeholder="输入文章标题..." maxlength="40" />
          <div class="editor-frame">
            <MdEditor v-model="form.content" style="height: 560px; width: 100%;" @onUploadImg="onUploadImg" />
          </div>
        </section>

        <aside class="publish-aside">
          <section class="aside-card">
            <p>Summary</p>
            <h2>文章摘要</h2>
            <n-input v-model:value="form.summary" type="textarea" :rows="7" placeholder="写给列表页和搜索结果看的短说明..." :status="summaryExceeded ? 'error' : undefined" />
            <div class="summary-count" :class="{ danger: summaryExceeded }">
              <span>{{ summaryExceeded ? '摘要超出限制' : '最多 200 个字符' }}</span>
              <strong>{{ summaryCount }}/200</strong>
            </div>
          </section>

          <section class="aside-card muted">
            <p>Checks</p>
            <ul>
              <li :class="{ done: form.title.trim() }">标题已填写</li>
              <li :class="{ done: form.content.trim() }">正文已填写</li>
              <li :class="{ done: !summaryExceeded }">摘要长度正常</li>
            </ul>
          </section>
        </aside>
      </div>
    </n-spin>
  </section>
</template>

<style scoped>
.publish-page { display: grid; gap: 1rem; }
.publish-toolbar { align-items: flex-end; }
.toolbar-actions { display: flex; gap: 0.55rem; }
.publish-grid { display: grid; grid-template-columns: minmax(0, 1fr) 320px; gap: 1rem; }
.editor-panel, .aside-card { border: 1px solid var(--border); border-radius: 1.35rem; background: var(--bg-card); box-shadow: var(--shadow-soft); }
.editor-panel { overflow: hidden; padding: 1rem; }
.title-input { width: 100%; border: 0; border-bottom: 1px solid var(--border); background: transparent; color: var(--fg); padding: 0.4rem 0 1rem; font-family: 'Noto Serif SC', serif; font-size: clamp(1.6rem, 3vw, 2.65rem); font-weight: 900; letter-spacing: -0.06em; outline: none; }
.editor-frame { margin-top: 1rem; overflow: hidden; border: 1px solid var(--border); border-radius: 1rem; }
.publish-aside { display: grid; align-content: start; gap: 1rem; }
.aside-card { padding: 1rem; }
.aside-card > p { color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.63rem; font-weight: 900; letter-spacing: 0.15em; text-transform: uppercase; }
.aside-card h2 { margin: 0.35rem 0 0.9rem; color: var(--fg); font-family: 'Noto Serif SC', serif; font-size: 1.05rem; font-weight: 900; }
.summary-count { display: flex; justify-content: space-between; margin-top: 0.55rem; color: var(--fg-muted); font-size: 0.72rem; font-weight: 900; }
.summary-count.danger { color: var(--danger); }
.aside-card.muted { background: var(--bg-panel); }
.aside-card ul { display: grid; gap: 0.65rem; margin-top: 0.8rem; color: var(--fg-muted); font-size: 0.82rem; }
.aside-card li::before { content: '○'; margin-right: 0.45rem; color: var(--fg-faint); }
.aside-card li.done { color: var(--fg); }
.aside-card li.done::before { content: '●'; color: var(--success); }
@media (max-width: 1080px) { .publish-grid { grid-template-columns: 1fr; } }
@media (max-width: 720px) { .publish-toolbar { align-items: flex-start; flex-direction: column; } }
</style>
