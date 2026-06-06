<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useDark, useToggle } from '@vueuse/core'
import { NPopover, NDrawer, NDrawerContent } from 'naive-ui'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useUserStore } from '@/stores/user'
import { useSearchHistory } from '@/composables/useSearchHistory'
import { useArticleSearch } from '@/composables/useArticleSearch'
import { showMessage } from '@/composables/util'

const router = useRouter()
const route = useRoute()
const blogSettingsStore = useBlogSettingsStore()
const userStore = useUserStore()
const isDark = useDark()
const toggleDark = useToggle(isDark)
const blogSettings = computed(() => blogSettingsStore.blogSettings)
const scrolled = ref(false)
const searchOpen = ref(false)
const quickSearch = useArticleSearch({ size: 6 })
const searchKeyword = quickSearch.keyword
const searchResults = quickSearch.results
const searchLoading = quickSearch.loading
const searchError = quickSearch.error
const searchInputRef = ref(null)
const mobileMenuOpen = ref(false)
const { history: searchHistory, addHistory, removeHistory: removeHistoryItem, clearHistory } = useSearchHistory()

const navItems = [
  { title: 'Writing', path: '/' },
  { title: 'Archive', path: '/archive/list' },
  { title: 'Timeline', path: '/timeline' },
]

const trimmedKeyword = quickSearch.trimmedKeyword

function onScroll() { scrolled.value = window.scrollY > 10 }

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true })
  document.addEventListener('keydown', onKey)
  document.addEventListener('open-search', openSearch)
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
  document.removeEventListener('keydown', onKey)
  document.removeEventListener('open-search', openSearch)
  quickSearch.abort()
})

function onKey(e) {
  if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
    e.preventDefault()
    openSearch()
  }
  if (e.key === 'Escape') searchOpen.value = false
}

function scheduleSearch() {
  quickSearch.scheduleSearch({ current: 1, size: 6 })
}

function doSearch() {
  quickSearch.searchNow({ current: 1, size: 6 })
}

function searchFromHistory(k) {
  searchKeyword.value = k
  doSearch()
}

function openSearch() {
  searchOpen.value = true
  searchKeyword.value = ''
  quickSearch.reset()
  nextTick(() => searchInputRef.value?.focus())
}

function goArticle(item) {
  addHistory(trimmedKeyword.value)
  searchOpen.value = false
  router.push(`/article/${item.id}`)
}

function goFullSearch() {
  const kw = trimmedKeyword.value
  if (!kw) return
  addHistory(kw)
  searchOpen.value = false
  router.push({ path: '/search', query: { word: kw } })
}

function onSearchEnter() {
  if (searchResults.value.length) {
    goArticle(searchResults.value[0])
    return
  }
  goFullSearch()
}

watch(searchOpen, (v) => {
  if (v) nextTick(() => searchInputRef.value?.focus())
  else quickSearch.abort()
})

function isActive(p) { return p === '/' ? route.path === '/' : route.path.startsWith(p) }

function logout() {
  userStore.logout()
  showMessage('已退出', 'success')
}
</script>

<template>
  <header class="site-header" :class="{ 'is-scrolled': scrolled }">
    <div class="header-inner">
      <router-link to="/" class="brand-lockup" aria-label="回到首页">
        <span class="brand-mark">{{ (blogSettings.name || 'B').slice(0, 1).toUpperCase() }}</span>
        <span class="brand-copy">
          <strong>{{ blogSettings.name || 'Blog' }}</strong>
          <em>{{ blogSettings.author || 'Editorial desk' }}</em>
        </span>
      </router-link>

      <nav class="desktop-nav" aria-label="主导航">
        <router-link v-for="item in navItems" :key="item.path" :to="item.path" :class="{ active: isActive(item.path) }">
          {{ item.title }}
        </router-link>
      </nav>

      <div class="header-actions">
        <button class="search-trigger" type="button" @click="openSearch">
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          <span>Search</span>
          <kbd>⌘K</kbd>
        </button>

        <button class="icon-action" type="button" :aria-label="isDark ? '切换浅色模式' : '切换深色模式'" @click="toggleDark()">
          <svg v-if="isDark" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/>
            <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/>
            <line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/>
            <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/>
          </svg>
          <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" /></svg>
        </button>

        <template v-if="userStore.isLoggedIn()">
          <n-popover trigger="click" placement="bottom-end" :show-arrow="false" raw>
            <template #trigger>
              <button class="user-chip" type="button">{{ (userStore.userInfo.username?.charAt(0) || 'A').toUpperCase() }}</button>
            </template>
            <div class="user-popover">
              <button @click="router.push('/admin/index')">后台控制台</button>
              <button @click="logout">退出登录</button>
            </div>
          </n-popover>
        </template>
        <button v-else class="admin-entry" type="button" @click="router.push('/login')">后台</button>

        <button class="mobile-menu-button" type="button" aria-label="打开菜单" @click="mobileMenuOpen = true">
          <svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/></svg>
        </button>
      </div>
    </div>
  </header>

  <n-drawer v-model:show="mobileMenuOpen" placement="right" :width="300">
    <n-drawer-content closable>
      <template #header><span class="font-serif">目录</span></template>
      <nav class="mobile-nav">
        <router-link v-for="item in navItems" :key="item.path" :to="item.path" :class="{ active: isActive(item.path) }" @click="mobileMenuOpen = false">
          {{ item.title }}
        </router-link>
        <button @click="mobileMenuOpen = false; openSearch()">搜索文章</button>
        <button @click="toggleDark()">{{ isDark ? '浅色模式' : '深色模式' }}</button>
        <template v-if="userStore.isLoggedIn()">
          <button @click="router.push('/admin/index'); mobileMenuOpen = false">后台控制台</button>
          <button @click="logout(); mobileMenuOpen = false">退出登录</button>
        </template>
        <button v-else @click="router.push('/login'); mobileMenuOpen = false">进入后台</button>
      </nav>
    </n-drawer-content>
  </n-drawer>

  <Teleport to="body">
    <Transition name="fade">
      <div v-if="searchOpen" class="command-overlay" @click.self="searchOpen = false">
        <div class="command-backdrop" @click="searchOpen = false" />
        <section class="command-palette" aria-label="搜索文章">
          <div class="command-input-row">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
            <input
              ref="searchInputRef"
              v-model="searchKeyword"
              placeholder="输入关键词，定位一篇记录..."
              @input="scheduleSearch"
              @keyup.enter="onSearchEnter"
            />
            <kbd>ESC</kbd>
          </div>

          <div class="command-content">
            <div v-if="searchLoading" class="command-loading">
              <span></span><span></span><span></span>
              <p>正在检索标题、摘要与正文...</p>
            </div>
            <div v-else-if="searchError" class="command-state">
              <p>搜索服务暂时不可用</p>
              <button type="button" @click="doSearch">重试</button>
            </div>
            <div v-else-if="searchResults.length === 0 && trimmedKeyword" class="command-state">
              <p>没有找到快速结果</p>
              <button type="button" @click="goFullSearch">进入完整搜索页</button>
            </div>
            <div v-else-if="!trimmedKeyword && searchHistory.length > 0" class="history-block">
              <div class="history-head">
                <span>最近搜索</span>
                <button @click="clearHistory">清除</button>
              </div>
              <div
                v-for="item in searchHistory"
                :key="item"
                class="history-item"
                role="button"
                tabindex="0"
                @click="searchFromHistory(item)"
                @keydown.enter="searchFromHistory(item)"
              >
                <span>{{ item }}</span>
                <button class="history-remove" type="button" aria-label="移除搜索记录" @click.stop="removeHistoryItem(item)">×</button>
              </div>
            </div>
            <div v-else-if="searchResults.length > 0" class="result-list">
              <article v-for="(item, index) in searchResults" :key="item.id" class="result-item" @click="goArticle(item)">
                <span>{{ String(index + 1).padStart(2, '0') }}</span>
                <div>
                  <small>{{ item.matchedField === 'TITLE' ? '标题命中' : item.matchedField === 'SUMMARY' ? '摘要命中' : '正文命中' }}</small>
                  <h3 v-html="item.title"></h3>
                  <p v-if="item.contentSnippet" v-html="item.contentSnippet"></p>
                  <p v-else-if="item.summary" v-html="item.summary"></p>
                </div>
              </article>
              <button class="view-all" type="button" @click="goFullSearch">查看全部结果</button>
            </div>
            <div v-else class="command-state">搜索标题、摘要或正文。快捷键 / 或 ⌘K。</div>
          </div>
        </section>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.site-header { position: sticky; top: 0; z-index: 50; padding: 0.8rem 0; transition: background 0.22s ease, border-color 0.22s ease; }
.site-header.is-scrolled { background: color-mix(in srgb, var(--bg) 82%, transparent); backdrop-filter: blur(18px); border-bottom: 1px solid var(--border); }
.header-inner { width: min(100% - 2rem, 1180px); margin: 0 auto; display: flex; align-items: center; gap: 1rem; }
.brand-lockup { display: inline-flex; align-items: center; gap: 0.75rem; min-width: 0; }
.brand-mark { display: grid; width: 2.35rem; height: 2.35rem; place-items: center; border: 1px solid var(--border); border-radius: 50%; background: var(--fg); color: var(--bg); font-family: 'DM Serif Display', serif; font-size: 1.2rem; }
.brand-copy { display: grid; line-height: 1.1; }
.brand-copy strong { color: var(--fg); font-family: 'Noto Serif SC', serif; font-size: 0.98rem; }
.brand-copy em { margin-top: 0.18rem; color: var(--fg-muted); font-size: 0.68rem; font-style: normal; letter-spacing: 0.12em; text-transform: uppercase; }
.desktop-nav { display: flex; align-items: center; gap: 0.25rem; margin-left: auto; border: 1px solid var(--border); border-radius: 999px; padding: 0.25rem; background: color-mix(in srgb, var(--bg-card) 72%, transparent); }
.desktop-nav a { border-radius: 999px; padding: 0.48rem 0.85rem; color: var(--fg-muted); font-size: 0.82rem; font-weight: 800; transition: background 0.2s, color 0.2s; }
.desktop-nav a.active, .desktop-nav a:hover { background: var(--fg); color: var(--bg); }
.header-actions { display: flex; align-items: center; gap: 0.45rem; }
.search-trigger, .icon-action, .mobile-menu-button, .user-chip, .admin-entry { border: 1px solid var(--border); background: color-mix(in srgb, var(--bg-card) 72%, transparent); color: var(--fg); }
.search-trigger { display: inline-flex; align-items: center; gap: 0.55rem; min-height: 2.45rem; border-radius: 999px; padding: 0 0.45rem 0 0.85rem; font-size: 0.78rem; font-weight: 800; }
.admin-entry { min-height: 2.45rem; border-radius: 999px; padding: 0 0.85rem; font-size: 0.78rem; font-weight: 900; }
.search-trigger kbd, .command-input-row kbd { border: 1px solid var(--border); border-radius: 999px; padding: 0.15rem 0.45rem; color: var(--fg-muted); font-family: 'JetBrains Mono', monospace; font-size: 0.64rem; }
.icon-action, .mobile-menu-button, .user-chip { display: grid; width: 2.45rem; height: 2.45rem; place-items: center; border-radius: 999px; transition: transform 0.2s, border-color 0.2s; }
.user-chip { font-size: 0.78rem; font-weight: 900; }
.mobile-menu-button { display: none; }
.user-popover { width: 10.5rem; overflow: hidden; border: 1px solid var(--border); border-radius: var(--radius-md); background: var(--bg-card); box-shadow: var(--shadow-panel); padding: 0.35rem; }
.user-popover button { width: 100%; border: 0; border-radius: var(--radius-sm); background: transparent; color: var(--fg); padding: 0.65rem 0.75rem; text-align: left; font-size: 0.84rem; }
.user-popover button:hover { background: var(--accent-soft); }
.mobile-nav { display: grid; gap: 0.45rem; }
.mobile-nav a, .mobile-nav button { border: 1px solid var(--border); border-radius: var(--radius-md); background: var(--bg-card); color: var(--fg); padding: 0.9rem 1rem; text-align: left; font-weight: 800; }
.mobile-nav .active { background: var(--fg); color: var(--bg); }
.command-overlay { position: fixed; inset: 0; z-index: 100; display: flex; align-items: flex-start; justify-content: center; padding-top: 15vh; }
.command-backdrop { position: absolute; inset: 0; background: color-mix(in srgb, #000 48%, transparent); backdrop-filter: blur(8px); }
.command-palette { position: relative; width: min(100% - 2rem, 760px); overflow: hidden; border: 1px solid var(--border); border-radius: 1.8rem; background: linear-gradient(145deg, var(--bg-card), var(--bg-panel)); box-shadow: 0 30px 100px color-mix(in srgb, #000 30%, transparent); }
.command-palette::before { content: ''; position: absolute; right: -5rem; top: -7rem; width: 16rem; height: 16rem; border-radius: 50%; background: radial-gradient(circle, color-mix(in srgb, var(--accent-teal) 22%, transparent), transparent 65%); pointer-events: none; }
.command-input-row { position: relative; display: flex; align-items: center; gap: 0.85rem; border-bottom: 1px solid var(--border); padding: 1rem 1.1rem; color: var(--fg-muted); }
.command-input-row input { flex: 1; min-width: 0; border: 0; background: transparent; color: var(--fg); font-size: 1.02rem; outline: none; }
.command-content { position: relative; max-height: 56vh; overflow-y: auto; padding: 0.75rem; }
.command-state, .command-loading { padding: 2.7rem 1rem; color: var(--fg-muted); text-align: center; font-size: 0.9rem; }
.command-loading span { display: inline-block; width: 0.55rem; height: 0.55rem; margin: 0 0.18rem; border-radius: 50%; background: var(--accent-teal); animation: pulse-dot 0.9s infinite ease-in-out; }
.command-loading span:nth-child(2) { animation-delay: 0.12s; }
.command-loading span:nth-child(3) { animation-delay: 0.24s; }
.command-loading p { margin-top: 0.8rem; }
.command-state button, .view-all { margin-top: 0.75rem; border: 1px solid var(--border); border-radius: 999px; background: var(--fg); color: var(--bg); padding: 0.58rem 0.9rem; font-size: 0.78rem; font-weight: 900; }
.history-head { display: flex; justify-content: space-between; padding: 0.35rem 0.45rem 0.65rem; color: var(--fg-muted); font-size: 0.72rem; font-weight: 900; letter-spacing: 0.12em; text-transform: uppercase; }
.history-head button, .history-item { border: 0; background: transparent; color: inherit; }
.history-item { display: flex; width: 100%; align-items: center; justify-content: space-between; border-radius: var(--radius-md); padding: 0.78rem 0.9rem; color: var(--fg); text-align: left; }
.history-item:hover, .result-item:hover { background: var(--accent-soft); }
.history-remove { border: 0; background: transparent; color: var(--fg-muted); font-size: 1rem; }
.result-list { display: grid; gap: 0.35rem; }
.result-item { display: grid; grid-template-columns: 2.55rem 1fr; gap: 0.85rem; cursor: pointer; border: 1px solid transparent; border-radius: 1rem; padding: 0.9rem; transition: background 0.18s, border-color 0.18s, transform 0.18s; }
.result-item > span { display: grid; width: 2.15rem; height: 2.15rem; place-items: center; border-radius: 0.8rem; background: var(--accent-soft); color: var(--accent-teal); font-family: 'JetBrains Mono', monospace; font-size: 0.72rem; font-weight: 900; }
.result-item small { color: var(--accent-teal); font-size: 0.68rem; font-weight: 900; }
.result-item h3 { margin-top: 0.18rem; color: var(--fg); font-size: 0.98rem; font-weight: 900; }
.result-item p { margin-top: 0.28rem; color: var(--fg-muted); font-size: 0.8rem; line-height: 1.65; display: -webkit-box; overflow: hidden; -webkit-line-clamp: 1; -webkit-box-orient: vertical; }
.result-item:hover { transform: translateY(-1px); border-color: var(--border); background: color-mix(in srgb, var(--accent-soft) 72%, transparent); }
.view-all { justify-self: center; margin-bottom: 0.45rem; }
:deep(mark) { border-radius: 0.22em; background: color-mix(in srgb, var(--accent-amber) 36%, transparent); color: var(--fg); padding: 0 0.12em; }
@keyframes pulse-dot { 0%, 80%, 100% { transform: scale(0.75); opacity: 0.45; } 40% { transform: scale(1); opacity: 1; } }
.search-trigger:hover, .icon-action:hover, .mobile-menu-button:hover, .user-chip:hover, .admin-entry:hover { transform: translateY(-1px); border-color: var(--border-strong); }
@media (max-width: 860px) { .desktop-nav, .search-trigger span, .search-trigger kbd, .brand-copy em, .admin-entry { display: none; } .mobile-menu-button { display: grid; } .header-inner { width: min(100% - 1rem, 1180px); } }
</style>
