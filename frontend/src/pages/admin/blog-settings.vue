<script setup>
import { computed, ref, onMounted } from 'vue'
import { NInput, NButton, NSpin, NModal } from 'naive-ui'
import { getBlogSettingsDetail, updateBlogSettings } from '@/api/admin/blogsettings'
import { updateAdminPassword } from '@/api/admin/user'
import { uploadFile } from '@/api/admin/file'
import { showMessage } from '@/composables/util'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useUserStore } from '@/stores/user'
import { VueCropper } from 'vue-cropper/next'
import 'vue-cropper/next/dist/index.css'

const blogSettingsStore = useBlogSettingsStore()
const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const emptySettings = () => ({
  name: '', author: '', introduction: '', avatar: '',
  githubHomepage: '', csdnHomepage: '', giteeHomepage: '', zhihuHomepage: '', mail: '',
})

const form = ref(emptySettings())
const pwdLoading = ref(false)
const pwdForm = ref({ password: '', confirm: '' })
const cropperVisible = ref(false)
const cropperImg = ref('')
const cropperRef = ref(null)
const cropperTarget = ref('')
const cropperUploading = ref(false)

const avatarPreview = computed(() => normalizeMediaUrl(form.value.avatar))

function normalizeMediaUrl(value) {
  const raw = extractMediaUrl(value)
  if (!raw) return ''
  if (/^(https?:|data:|blob:)/i.test(raw)) return raw
  if (raw.startsWith('//')) return `${window.location.protocol}${raw}`
  if (raw.startsWith('/weblog/')) return `http://localhost:9000${raw}`
  if (raw.startsWith('weblog/')) return `http://localhost:9000/${raw}`
  return raw.startsWith('/') ? raw : `/${raw}`
}

function extractMediaUrl(value) {
  if (!value) return ''
  if (typeof value === 'string') return value.trim()
  if (typeof value === 'object') {
    const next = value.url || value.path || value.fullPath || ''
    return typeof next === 'string' ? next.trim() : String(next).trim()
  }
  return String(value).trim()
}

async function load() {
  loading.value = true
  try {
    const r = await getBlogSettingsDetail()
    form.value = { ...emptySettings(), ...(r.data || {}) }
    form.value.avatar = extractMediaUrl(form.value.avatar)
    delete form.value.logo
  } catch {} finally {
    loading.value = false
  }
}

async function save() {
  saving.value = true
  try {
    await updateBlogSettings(form.value)
    showMessage('保存成功', 'success')
    await blogSettingsStore.getBlogSettings()
  } catch {} finally {
    saving.value = false
  }
}

function openCropper(target, e) {
  const f = e.target.files[0]
  if (!f) return
  cropperTarget.value = target
  const reader = new FileReader()
  reader.onload = (ev) => { cropperImg.value = ev.target.result; cropperVisible.value = true }
  reader.readAsDataURL(f)
  e.target.value = ''
}

async function confirmCrop() {
  cropperUploading.value = true
  try {
    const blob = await new Promise(r => cropperRef.value.getCropBlob(r))
    const fd = new FormData()
    fd.append('file', new File([blob], 'avatar.png', { type: 'image/png' }))
    const r = await uploadFile(fd)
    form.value[cropperTarget.value] = extractMediaUrl(r.data)
    showMessage('上传成功', 'success')
    cropperVisible.value = false
  } catch { showMessage('上传失败', 'error') }
  finally { cropperUploading.value = false }
}

async function changePwd() {
  if (!pwdForm.value.password) { showMessage('请输入新密码', 'warning'); return }
  if (pwdForm.value.password !== pwdForm.value.confirm) { showMessage('两次密码不一致', 'warning'); return }
  pwdLoading.value = true
  try {
    await updateAdminPassword({ username: userStore.userInfo.username, password: pwdForm.value.password })
    showMessage('密码修改成功', 'success')
    pwdForm.value = { password: '', confirm: '' }
  } catch {} finally {
    pwdLoading.value = false
  }
}

onMounted(load)
</script>

<template>
  <section class="admin-page settings-page">
    <n-spin :show="loading">
      <header class="admin-toolbar settings-toolbar">
        <div>
          <p class="ui-page-kicker">Identity system</p>
          <h1 class="ui-page-title">博客设置</h1>
          <p class="ui-meta">管理站点身份、外部链接、头像与后台密码。</p>
        </div>
        <n-button type="primary" :loading="saving" @click="save">保存设置</n-button>
      </header>

      <div class="settings-grid">
        <div class="settings-main">
          <section class="settings-card">
            <p>Profile</p>
            <h2>基本信息</h2>
            <div class="form-grid one">
              <label><span>博客名称</span><n-input v-model:value="form.name" /></label>
              <label><span>作者</span><n-input v-model:value="form.author" /></label>
              <label><span>简介</span><n-input v-model:value="form.introduction" type="textarea" :rows="4" /></label>
            </div>
          </section>

          <section class="settings-card">
            <p>Links</p>
            <h2>社交链接</h2>
            <div class="form-grid two">
              <label><span>GitHub</span><n-input v-model:value="form.githubHomepage" placeholder="https://github.com/..." /></label>
              <label><span>Gitee</span><n-input v-model:value="form.giteeHomepage" placeholder="https://gitee.com/..." /></label>
              <label><span>知乎</span><n-input v-model:value="form.zhihuHomepage" placeholder="https://zhihu.com/..." /></label>
              <label><span>CSDN</span><n-input v-model:value="form.csdnHomepage" placeholder="https://blog.csdn.net/..." /></label>
              <label class="full"><span>邮箱</span><n-input v-model:value="form.mail" placeholder="your@email.com" /></label>
            </div>
          </section>

          <section class="settings-card password-card">
            <p>Security</p>
            <h2>修改密码</h2>
            <div class="password-row">
              <label><span>新密码</span><n-input v-model:value="pwdForm.password" type="password" placeholder="输入新密码" /></label>
              <label><span>确认密码</span><n-input v-model:value="pwdForm.confirm" type="password" placeholder="再次输入新密码" /></label>
              <n-button type="primary" :loading="pwdLoading" @click="changePwd">修改密码</n-button>
            </div>
          </section>
        </div>

        <aside class="media-column">
          <section class="media-card avatar-card">
            <p>Avatar</p>
            <h2>头像</h2>
            <div v-if="avatarPreview" class="avatar-preview">
              <img :src="avatarPreview" alt="头像" />
              <button type="button" @click="form.avatar = ''">×</button>
            </div>
            <label v-else class="upload-box square">
              <span>上传头像</span>
              <small>建议 1:1 正方形</small>
              <input type="file" accept="image/*" @change="openCropper('avatar', $event)" />
            </label>
          </section>
        </aside>
      </div>
    </n-spin>

    <n-modal v-model:show="cropperVisible" preset="card" title="裁剪头像" style="width: min(92vw, 540px)" :bordered="false">
      <div class="cropper-box">
        <VueCropper
          ref="cropperRef"
          :img="cropperImg"
          :auto-crop="true"
          :fixed-box="true"
          :fixed="true"
          :fixed-number="[1, 1]"
          :center-box="true"
          :output-size="1"
          output-type="png"
          style="height: 100%;"
        />
      </div>
      <template #footer>
        <div class="modal-actions">
          <n-button @click="cropperVisible = false">取消</n-button>
          <n-button type="primary" :loading="cropperUploading" @click="confirmCrop">确认裁剪</n-button>
        </div>
      </template>
    </n-modal>
  </section>
</template>

<style scoped>
.settings-page { display: grid; gap: 1rem; }
.settings-toolbar { align-items: flex-end; }
.settings-grid { display: grid; grid-template-columns: minmax(0, 1fr) 280px; gap: 1rem; }
.settings-main, .media-column { display: grid; align-content: start; gap: 1rem; }
.settings-card, .media-card { border: 1px solid var(--border); border-radius: 1.35rem; background: var(--bg-card); padding: 1rem; box-shadow: var(--shadow-soft); }
.settings-card > p, .media-card > p { color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.63rem; font-weight: 900; letter-spacing: 0.15em; text-transform: uppercase; }
.settings-card h2, .media-card h2 { margin: 0.35rem 0 1rem; color: var(--fg); font-family: 'Noto Serif SC', serif; font-size: 1.05rem; font-weight: 900; }
.form-grid { display: grid; gap: 0.85rem; }
.form-grid.two { grid-template-columns: repeat(2, minmax(0, 1fr)); }
.full { grid-column: 1 / -1; }
.form-grid label > span, .password-row label > span { display: block; margin-bottom: 0.42rem; color: var(--fg-muted); font-size: 0.72rem; font-weight: 900; letter-spacing: 0.08em; text-transform: uppercase; }
.password-row { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)) auto; align-items: end; gap: 0.8rem; }
.avatar-preview { position: relative; display: grid; width: 8.5rem; height: 8.5rem; place-items: center; overflow: hidden; border: 1px solid var(--border); border-radius: 50%; background: var(--bg-panel); margin: 0.6rem auto 0; }
.avatar-preview img { width: 100%; height: 100%; object-fit: cover; }
.avatar-preview button { position: absolute; top: 0.65rem; right: 0.65rem; display: grid; width: 1.55rem; height: 1.55rem; place-items: center; border: 0; border-radius: 50%; background: color-mix(in srgb, #000 58%, transparent); color: white; }
.upload-box { display: grid; min-height: 7rem; place-items: center; border: 1px dashed var(--border-strong); border-radius: 1rem; background: var(--bg-panel); color: var(--fg); cursor: pointer; text-align: center; }
.upload-box.square { min-height: 10rem; }
.upload-box span { font-weight: 900; }
.upload-box small { color: var(--fg-muted); font-size: 0.72rem; }
.upload-box input { display: none; }
.cropper-box { height: 360px; overflow: hidden; border-radius: 1rem; background: #111; }
.modal-actions { display: flex; justify-content: flex-end; gap: 0.6rem; }
@media (max-width: 1080px) { .settings-grid { grid-template-columns: 1fr; } .media-column { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
@media (max-width: 720px) { .settings-toolbar { align-items: flex-start; flex-direction: column; } .form-grid.two, .password-row, .media-column { grid-template-columns: 1fr; } }
</style>
