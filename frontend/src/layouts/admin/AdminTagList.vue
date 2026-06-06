<script setup>
import { watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NDropdown } from 'naive-ui'
import { useTagList } from '@/composables/useTagList'

const route = useRoute()
const router = useRouter()
const { tabList, addTab, removeTab, closeOthers, closeAll } = useTagList()

watch(
  () => route.path,
  (p) => {
    if (p.startsWith('/admin')) addTab({ title: route.meta.title || '', path: p })
  },
  { immediate: true }
)

const opts = [
  { label: '关闭其他', key: 'others' },
  { label: '关闭全部', key: 'all' },
]

function handleSelect(k) {
  if (k === 'others') closeOthers(route.path)
  else if (k === 'all') { closeAll(); router.push('/admin/index') }
}

function closeTab(tab) {
  removeTab(tab)
  if (route.path === tab.path) router.push(tabList[tabList.length - 1]?.path || '/admin/index')
}
</script>

<template>
  <div class="admin-tabs">
    <div class="tab-strip">
      <button
        v-for="tab in tabList"
        :key="tab.path"
        class="admin-tab"
        :class="{ active: route.path === tab.path }"
        type="button"
        @click="router.push(tab.path)"
      >
        <span>{{ tab.title || '未命名' }}</span>
        <button v-if="tab.path !== '/admin/index'" class="tab-close" type="button" aria-label="关闭标签" @click.stop="closeTab(tab)">×</button>
      </button>
    </div>

    <n-dropdown trigger="click" :options="opts" @select="handleSelect">
      <button class="tabs-more" type="button" aria-label="标签操作">
        <svg width="12" height="12" viewBox="0 0 10 10"><path d="M2 3l3 3 3-3" fill="none" stroke="currentColor" stroke-width="1.5"/></svg>
      </button>
    </n-dropdown>
  </div>
</template>

<style scoped>
.admin-tabs { display: flex; align-items: center; gap: 0.65rem; border-bottom: 1px solid var(--border); background: color-mix(in srgb, var(--bg-card) 54%, transparent); padding: 0.6rem 1.25rem; }
.tab-strip { display: flex; min-width: 0; flex: 1; gap: 0.45rem; overflow-x: auto; scrollbar-width: none; }
.tab-strip::-webkit-scrollbar { display: none; }
.admin-tab { display: inline-flex; align-items: center; gap: 0.5rem; flex: 0 0 auto; border: 1px solid var(--border); border-radius: 999px; background: var(--bg-panel); color: var(--fg-muted); padding: 0.4rem 0.72rem; font-size: 0.75rem; font-weight: 900; transition: background 0.18s ease, color 0.18s ease, border-color 0.18s ease; }
.admin-tab.active { border-color: var(--border-strong); background: var(--fg); color: var(--bg); }
.tab-close { display: grid; width: 1rem; height: 1rem; place-items: center; border: 0; border-radius: 50%; background: color-mix(in srgb, currentColor 12%, transparent); color: inherit; line-height: 1; }
.tabs-more { display: grid; width: 2rem; height: 2rem; place-items: center; border: 1px solid var(--border); border-radius: 999px; background: var(--bg-card); color: var(--fg-muted); }
@media (max-width: 720px) { .admin-tabs { padding-inline: 0.8rem; } }
</style>
