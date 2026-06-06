<script setup>
import { ref, onMounted, nextTick, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NDrawer, NDrawerContent } from 'naive-ui'
import { getArticleDetail } from '@/api/frontend/article'
import ReadingProgress from '@/components/ReadingProgress.vue'
import ShareButton from '@/components/ShareButton.vue'
import ImageLightbox from '@/components/ImageLightbox.vue'
import { renderContent, addCopyButtons, addLazyLoading, useToc } from '@/composables/useArticleRenderer'

const route = useRoute()
const router = useRouter()
const article = ref(null)
const loading = ref(true)
const articleId = computed(() => route.params.articleId)
const currentUrl = computed(() => window.location.href)
const isAdminPreview = computed(() => route.query.from === 'admin-preview')
const { headings, activeHeading, scrollTo, startListening } = useToc()
const mobileTocOpen = ref(false)
const tocNavRef = ref(null)
const skeletonWidths = ['72%', '91%', '64%', '84%', '58%', '77%']

watch(activeHeading, (id) => {
  if (!id || !tocNavRef.value) return
  nextTick(() => {
    const el = tocNavRef.value.querySelector(`[data-heading-id="${id}"]`)
    if (el) el.scrollIntoView({ block: 'nearest', behavior: 'smooth' })
  })
})

async function load() {
  loading.value = true
  try {
    const res = await getArticleDetail(articleId.value)
    article.value = res.data
    nextTick(() => { addCopyButtons(); addLazyLoading(); startListening() })
  } catch {} finally { loading.value = false }
}

onMounted(load)
</script>

<template>
  <div class="article-page">
    <ReadingProgress />

    <div v-if="loading" class="article-skeleton">
      <span />
      <strong />
      <i />
      <p v-for="w in skeletonWidths" :key="w" :style="{ width: w }" />
    </div>

    <template v-else-if="article">
      <header class="article-masthead">
        <button class="back-link" type="button" @click="router.push(isAdminPreview ? '/admin/article/list' : '/')">
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M19 12H5M12 19l-7-7 7-7"/></svg>
          {{ isAdminPreview ? '返回文章管理' : '返回首页' }}
        </button>
        <p class="ui-page-kicker">Field note</p>
        <h1>{{ article.title }}</h1>
        <div class="article-meta">
          <span>{{ article.createTime }}</span>
          <span>{{ article.readNum }} 阅读</span>
          <span v-if="article.totalWords">{{ article.totalWords }} 字</span>
          <span v-if="article.readTime">{{ article.readTime }}</span>
        </div>
      </header>

      <div class="reading-grid">
        <aside class="article-actions">
          <ShareButton :title="article.title" :url="currentUrl" />
        </aside>

        <article class="article-main">
          <div class="article-body prose" v-html="renderContent(article.content)" />
          <div class="mobile-actions"><ShareButton :title="article.title" :url="currentUrl" /></div>
          <div class="next-grid">
            <button v-if="article.preArticle" class="next-card" type="button" @click="router.push(`/article/${article.preArticle.articleId || article.preArticle.id}`)">
              <span>上一篇</span><strong>{{ article.preArticle.articleTitle || article.preArticle.title }}</strong>
            </button>
            <button v-if="article.nextArticle" class="next-card align-right" type="button" @click="router.push(`/article/${article.nextArticle.articleId || article.nextArticle.id}`)">
              <span>下一篇</span><strong>{{ article.nextArticle.articleTitle || article.nextArticle.title }}</strong>
            </button>
          </div>
        </article>

        <aside v-if="headings.length > 0" class="toc-panel">
          <div class="toc-inner">
            <p>目录</p>
            <nav ref="tocNavRef">
              <a v-for="h in headings" :key="h.id" :data-heading-id="h.id" :class="{ active: activeHeading === h.id, indent: h.level >= 3 }" @click.prevent="scrollTo(h.id)">{{ h.text }}</a>
            </nav>
          </div>
        </aside>
      </div>
    </template>

    <button v-if="headings.length > 0" class="mobile-toc" type="button" @click="mobileTocOpen = true">
      <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 6h16M4 12h16M4 18h10" /></svg>
    </button>
    <n-drawer v-model:show="mobileTocOpen" placement="right" :width="280">
      <n-drawer-content closable>
        <template #header><span class="font-serif text-sm">目录</span></template>
        <nav class="drawer-toc">
          <a v-for="h in headings" :key="h.id" :class="{ active: activeHeading === h.id, indent: h.level >= 3 }" @click.prevent="scrollTo(h.id); mobileTocOpen = false">{{ h.text }}</a>
        </nav>
      </n-drawer-content>
    </n-drawer>
    <ImageLightbox />
  </div>
</template>

<style scoped>
.article-page { max-width: 1180px; margin: 0 auto; padding: clamp(2rem, 5vw, 4rem) 0 5rem; }
.article-masthead { max-width: 860px; margin: 0 auto clamp(2rem, 5vw, 4rem); }
.back-link { display: inline-flex; align-items: center; gap: 0.45rem; border: 1px solid var(--border); border-radius: 999px; background: color-mix(in srgb, var(--bg-card) 76%, transparent); color: var(--fg-muted); padding: 0.55rem 0.85rem; font-size: 0.82rem; font-weight: 800; transition: transform 0.2s, border-color 0.2s; }
.back-link:hover { transform: translateY(-2px); border-color: var(--border-strong); color: var(--fg); }
.article-masthead .ui-page-kicker { margin-top: 2rem; }
.article-masthead h1 { margin-top: 0.75rem; color: var(--fg); font-family: 'Noto Serif SC', Georgia, serif; font-size: clamp(2.5rem, 7vw, 5.8rem); font-weight: 700; letter-spacing: -0.075em; line-height: 1.03; }
.article-meta { display: flex; flex-wrap: wrap; gap: 0.55rem; margin-top: 1.35rem; }
.article-meta span { border: 1px solid var(--border); border-radius: 999px; background: var(--accent-soft); color: var(--fg-muted); padding: 0.35rem 0.65rem; font-family: 'JetBrains Mono', monospace; font-size: 0.72rem; }
.reading-grid { display: grid; grid-template-columns: 5rem minmax(0, 760px) 15rem; gap: clamp(1rem, 3vw, 2rem); align-items: start; justify-content: center; }
.article-main { min-width: 0; border: 1px solid var(--border); border-radius: var(--radius-xl); background: color-mix(in srgb, var(--bg-card) 86%, transparent); padding: clamp(1.25rem, 4vw, 2.6rem); box-shadow: var(--shadow-soft); }
.article-actions { position: sticky; top: 6rem; display: grid; gap: 0.75rem; justify-items: center; }
.mobile-actions { display: none; justify-content: center; gap: 0.75rem; margin-top: 2rem; }
.toc-panel { position: sticky; top: 6rem; }
.toc-inner { max-height: calc(100vh - 8rem); overflow: auto; border: 1px solid var(--border); border-radius: var(--radius-lg); background: color-mix(in srgb, var(--bg-card) 76%, transparent); padding: 1rem; box-shadow: var(--shadow-soft); }
.toc-inner p { color: var(--fg-muted); font-family: 'JetBrains Mono', monospace; font-size: 0.68rem; font-weight: 900; letter-spacing: 0.16em; text-transform: uppercase; margin-bottom: 0.7rem; }
.toc-inner nav, .drawer-toc { display: grid; gap: 0.12rem; }
.toc-inner a, .drawer-toc a { cursor: pointer; border-radius: var(--radius-sm); color: var(--fg-muted); padding: 0.45rem 0.55rem; font-size: 0.78rem; line-height: 1.45; transition: background 0.2s, color 0.2s; }
.toc-inner a.indent, .drawer-toc a.indent { padding-left: 1.2rem; }
.toc-inner a.active, .drawer-toc a.active, .toc-inner a:hover { background: var(--accent-soft); color: var(--fg); }
.next-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 1rem; margin-top: 3rem; padding-top: 2rem; border-top: 1px solid var(--border); }
.next-card { border: 1px solid var(--border); border-radius: var(--radius-lg); background: var(--bg-panel); padding: 1rem; text-align: left; transition: transform 0.2s, border-color 0.2s; }
.next-card:hover { transform: translateY(-3px); border-color: var(--border-strong); }
.next-card span { color: var(--fg-muted); font-size: 0.75rem; font-weight: 800; }
.next-card strong { display: block; margin-top: 0.45rem; color: var(--fg); line-height: 1.45; }
.align-right { text-align: right; }
.mobile-toc { display: none; position: fixed; right: 1.25rem; bottom: 5.2rem; z-index: 50; width: 2.8rem; height: 2.8rem; place-items: center; border: 1px solid var(--border); border-radius: 999px; background: var(--bg-card); color: var(--fg); box-shadow: var(--shadow-panel); }
.article-skeleton { max-width: 760px; margin: 4rem auto; border: 1px solid var(--border); border-radius: var(--radius-xl); background: var(--bg-card); padding: 2rem; }
.article-skeleton span, .article-skeleton strong, .article-skeleton i, .article-skeleton p { display: block; border-radius: 999px; background: linear-gradient(90deg, var(--border), var(--accent-soft), var(--border)); background-size: 200% 100%; animation: shimmer 1.6s ease-in-out infinite; }
.article-skeleton span { width: 8rem; height: 0.8rem; } .article-skeleton strong { width: 80%; height: 2.6rem; margin-top: 1.5rem; } .article-skeleton i { width: 40%; height: 0.8rem; margin-top: 1rem; } .article-skeleton p { height: 0.82rem; margin-top: 1rem; }
@media (max-width: 1020px) { .reading-grid { grid-template-columns: minmax(0, 760px); } .article-actions, .toc-panel { display: none; } .mobile-actions { display: flex; } .mobile-toc { display: grid; } }
@media (max-width: 640px) { .article-main { border-radius: var(--radius-lg); padding: 1.15rem; } .next-grid { grid-template-columns: 1fr; } .align-right { text-align: left; } }
</style>
