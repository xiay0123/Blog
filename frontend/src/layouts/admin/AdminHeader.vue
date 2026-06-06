<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NButton, NModal } from 'naive-ui'
import { useMenuStore } from '@/stores/menu'
import { useUserStore } from '@/stores/user'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { showMessage } from '@/composables/util'

const router = useRouter()
const route = useRoute()
const menuStore = useMenuStore()
const userStore = useUserStore()
const blogSettings = computed(() => useBlogSettingsStore().blogSettings)
const logoutOpen = ref(false)
const logoutLoading = ref(false)

const routeTitle = computed(() => route.meta.title || '控制台')

async function confirmLogout() {
  logoutLoading.value = true
  try {
    userStore.logout()
    logoutOpen.value = false
    showMessage('已退出', 'success')
    window.location.href = '#/login'
    window.location.reload()
  } catch {} finally {
    logoutLoading.value = false
  }
}

function visitFrontend() {
  window.open(window.location.origin + router.resolve('/').href, '_blank')
}
</script>

<template>
  <header class="admin-header">
    <div class="header-left">
      <button class="header-icon" type="button" aria-label="折叠菜单" @click="menuStore.handleMenuWidth()">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/>
        </svg>
      </button>
      <div class="page-identity">
        <span>Workspace</span>
        <strong>{{ routeTitle }}</strong>
      </div>
    </div>

    <div class="header-actions">
      <button class="visit-link" type="button" @click="visitFrontend">
        <span>查看前台</span>
        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14"/></svg>
      </button>

      <button class="user-card" type="button" @click="router.push('/admin/blog/settings')">
        <img v-if="blogSettings.avatar" :src="blogSettings.avatar" alt="" />
        <span v-else class="avatar-fallback">{{ userStore.userInfo.username?.charAt(0)?.toUpperCase() || 'A' }}</span>
        <span class="user-copy">
          <strong>{{ userStore.userInfo.username || 'Admin' }}</strong>
          <em>Administrator</em>
        </span>
      </button>
      <n-button size="small" type="error" ghost @click="logoutOpen = true">退出</n-button>
    </div>
  </header>

  <n-modal
    v-model:show="logoutOpen"
    preset="dialog"
    type="warning"
    title="退出登录"
    content="退出后需要重新登录。"
    positive-text="确定"
    negative-text="取消"
    :loading="logoutLoading"
    @positive-click="confirmLogout"
  />
</template>

<style scoped>
.admin-header {
  position: sticky;
  top: 0;
  z-index: 40;
  display: flex;
  min-height: 4.1rem;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  border-bottom: 1px solid var(--border);
  background: color-mix(in srgb, var(--bg) 84%, transparent);
  padding: 0 1.25rem;
  backdrop-filter: blur(18px);
}
.header-left, .header-actions { display: flex; align-items: center; gap: 0.75rem; }
.header-icon, .visit-link, .user-card { border: 1px solid var(--border); background: var(--bg-card); color: var(--fg); }
.header-icon { display: grid; width: 2.35rem; height: 2.35rem; place-items: center; border-radius: 999px; color: var(--fg-muted); }
.page-identity { display: grid; line-height: 1.1; }
.page-identity span { color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.63rem; font-weight: 900; letter-spacing: 0.16em; text-transform: uppercase; }
.page-identity strong { margin-top: 0.25rem; color: var(--fg); font-family: 'Noto Serif SC', serif; font-size: 1.05rem; }
.visit-link { display: inline-flex; align-items: center; gap: 0.45rem; min-height: 2.35rem; border-radius: 999px; padding: 0 0.85rem; font-size: 0.78rem; font-weight: 900; }
.user-card { display: flex; align-items: center; gap: 0.6rem; border-radius: 999px; padding: 0.25rem 0.75rem 0.25rem 0.25rem; }
.user-card img, .avatar-fallback { width: 2rem; height: 2rem; border-radius: 50%; object-fit: cover; }
.avatar-fallback { display: grid; place-items: center; border: 1px solid var(--border); background: var(--accent-soft); color: var(--fg); font-size: 0.72rem; font-weight: 900; }
.user-copy { display: grid; line-height: 1.1; text-align: left; }
.user-copy strong { color: var(--fg); font-size: 0.78rem; }
.user-copy em { margin-top: 0.18rem; color: var(--fg-muted); font-size: 0.62rem; font-style: normal; }
.header-icon:hover, .visit-link:hover, .user-card:hover { border-color: var(--border-strong); }
@media (max-width: 720px) { .visit-link span, .user-copy { display: none; } .admin-header { padding-inline: 0.8rem; } }
</style>
