<script setup>
import { computed } from 'vue'
import { useMenuStore } from '@/stores/menu'
import { useRouter, useRoute } from 'vue-router'
import { useBlogSettingsStore } from '@/stores/blogsettings'

const menuStore = useMenuStore()
const router = useRouter()
const route = useRoute()
const blogSettingsStore = useBlogSettingsStore()
const blogName = computed(() => blogSettingsStore.blogSettings.name || 'Blog')

const items = [
  { title: '仪表盘', path: '/admin/index', icon: 'M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6' },
  { title: '文章', path: '/admin/article/list', icon: 'M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z' },
  { title: '时间轴', path: '/admin/timeline/list', icon: 'M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z' },
  { title: '公告', path: '/admin/notice/list', icon: 'M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9' },
  { title: '设置', path: '/admin/blog/settings', icon: 'M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.066 2.573c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.573 1.066c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.066-2.573c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z M15 12a3 3 0 11-6 0 3 3 0 016 0z' },
]

const expanded = computed(() => menuStore.menuWidth === '250px')

function isActive(p) {
  return route.path === p || route.path.startsWith(p + '/')
}
</script>

<template>
  <aside class="admin-sidebar" :class="{ collapsed: !expanded }" :style="{ width: menuStore.menuWidth }">
    <router-link to="/admin/index" class="admin-brand" :aria-label="blogName">
      <span class="brand-sigil">{{ blogName.slice(0, 1).toUpperCase() }}</span>
      <span v-if="expanded" class="brand-copy">
        <strong>{{ blogName }}</strong>
        <em>Content Atelier</em>
      </span>
    </router-link>

    <nav class="admin-nav" aria-label="后台导航">
      <button
        v-for="item in items"
        :key="item.path"
        class="admin-nav-item"
        :class="{ active: isActive(item.path) }"
        type="button"
        @click="router.push(item.path)"
      >
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.65" stroke-linecap="round" stroke-linejoin="round"><path :d="item.icon"/></svg>
        <span v-if="expanded">{{ item.title }}</span>
      </button>
    </nav>

    <div v-if="expanded" class="sidebar-note">
      <span>Studio mode</span>
      <strong>写作、归档与发布控制台</strong>
    </div>
  </aside>
</template>

<style scoped>
.admin-sidebar {
  position: fixed;
  inset: 0 auto 0 0;
  z-index: 50;
  display: flex;
  flex-direction: column;
  border-right: 1px solid var(--border);
  background: color-mix(in srgb, var(--bg-card) 92%, transparent);
  box-shadow: 18px 0 60px color-mix(in srgb, #000 8%, transparent);
  backdrop-filter: blur(18px);
  transition: width 0.28s ease;
}

.admin-brand {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  min-height: 4.6rem;
  padding: 0 1rem;
  border-bottom: 1px solid var(--border);
}

.brand-sigil {
  display: grid;
  width: 2.35rem;
  height: 2.35rem;
  place-items: center;
  flex: 0 0 auto;
  border-radius: 50%;
  background: var(--fg);
  color: var(--bg);
  font-family: 'DM Serif Display', serif;
  font-size: 1.2rem;
}

.brand-copy { display: grid; min-width: 0; line-height: 1.08; }
.brand-copy strong { overflow: hidden; color: var(--fg); font-family: 'Noto Serif SC', serif; font-size: 1rem; text-overflow: ellipsis; white-space: nowrap; }
.brand-copy em { margin-top: 0.24rem; color: var(--fg-muted); font-size: 0.62rem; font-style: normal; font-weight: 900; letter-spacing: 0.18em; text-transform: uppercase; }
.admin-nav { display: grid; gap: 0.38rem; padding: 0.85rem; }
.admin-nav-item { display: flex; align-items: center; gap: 0.78rem; width: 100%; min-height: 2.9rem; border: 1px solid transparent; border-radius: 1rem; background: transparent; color: var(--fg-muted); padding: 0 0.78rem; font-size: 0.9rem; font-weight: 900; text-align: left; transition: background 0.18s ease, border-color 0.18s ease, color 0.18s ease, transform 0.18s ease; }
.admin-nav-item:hover { transform: translateX(2px); border-color: var(--border); background: var(--accent-soft); color: var(--fg); }
.admin-nav-item.active { border-color: var(--border-strong); background: var(--fg); color: var(--bg); box-shadow: var(--shadow-soft); }
.collapsed .admin-brand { justify-content: center; padding: 0; }
.collapsed .admin-nav { padding-inline: 0.55rem; }
.collapsed .admin-nav-item { justify-content: center; padding: 0; }
.sidebar-note { margin: auto 0.85rem 0.85rem; border: 1px solid var(--border); border-radius: 1.2rem; background: var(--bg-panel); padding: 1rem; }
.sidebar-note span { color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.66rem; font-weight: 900; letter-spacing: 0.13em; text-transform: uppercase; }
.sidebar-note strong { display: block; margin-top: 0.45rem; color: var(--fg); font-size: 0.85rem; line-height: 1.55; }
</style>
