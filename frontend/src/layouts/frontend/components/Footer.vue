<script setup>
import { computed } from 'vue'
import { useBlogSettingsStore } from '@/stores/blogsettings'

const blogSettings = computed(() => useBlogSettingsStore().blogSettings)
</script>

<template>
  <footer class="site-footer">
    <div class="footer-card">
      <section class="footer-identity">
        <p class="ui-page-kicker">Site dossier</p>
        <h2>{{ blogSettings.name || 'Blog' }}</h2>
        <p>{{ blogSettings.introduction || '一处用于沉淀写作、工程记录与长期复盘的私人归档。' }}</p>
      </section>

      <nav class="footer-links" aria-label="页脚导航">
        <div>
          <span>Navigate</span>
          <router-link to="/">首页</router-link>
          <router-link to="/archive/list">归档</router-link>
          <router-link to="/timeline">时间轴</router-link>
        </div>
        <div>
          <span>Connect</span>
          <a v-if="blogSettings.githubHomepage" :href="blogSettings.githubHomepage" target="_blank" rel="noreferrer">GitHub</a>
          <a v-if="blogSettings.giteeHomepage" :href="blogSettings.giteeHomepage" target="_blank" rel="noreferrer">Gitee</a>
          <a v-if="blogSettings.mail" :href="`mailto:${blogSettings.mail}`">Email</a>
        </div>
      </nav>
    </div>
    <div class="footer-bottom">
      <span>© {{ new Date().getFullYear() }} {{ blogSettings.author || blogSettings.name || 'Author' }}</span>
      <span>Built as an archive, maintained as a desk.</span>
    </div>
  </footer>
</template>

<style scoped>
.site-footer {
  position: relative;
  z-index: 1;
  width: min(100% - 2rem, 1180px);
  margin: 5rem auto 0;
  padding-bottom: 2rem;
}
.footer-card {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 2rem;
  border: 1px solid var(--border);
  border-radius: var(--radius-xl);
  background: color-mix(in srgb, var(--bg-card) 82%, transparent);
  padding: clamp(1.25rem, 3vw, 2rem);
  box-shadow: var(--shadow-soft);
}
.footer-identity h2 {
  margin-top: 0.65rem;
  color: var(--fg);
  font-family: 'Noto Serif SC', Georgia, serif;
  font-size: clamp(1.8rem, 4vw, 3rem);
  letter-spacing: -0.055em;
  line-height: 1;
}
.footer-identity p:last-child {
  max-width: 36rem;
  margin-top: 0.9rem;
  color: var(--fg-muted);
  line-height: 1.85;
}
.footer-links {
  display: flex;
  gap: clamp(2rem, 5vw, 4rem);
}
.footer-links div {
  display: grid;
  align-content: start;
  gap: 0.65rem;
  min-width: 7rem;
}
.footer-links span {
  color: var(--fg-muted);
  font-family: 'JetBrains Mono', monospace;
  font-size: 0.68rem;
  font-weight: 900;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}
.footer-links a {
  color: var(--fg-secondary);
  font-size: 0.88rem;
  font-weight: 700;
  transition: color 0.2s, transform 0.2s;
}
.footer-links a:hover {
  color: var(--accent-teal);
  transform: translateX(2px);
}
.footer-bottom {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  padding: 1rem 0.25rem 0;
  color: var(--fg-muted);
  font-family: 'JetBrains Mono', monospace;
  font-size: 0.68rem;
}
@media (max-width: 760px) {
  .site-footer { width: min(100% - 1rem, 1180px); }
  .footer-card, .footer-bottom { grid-template-columns: 1fr; flex-direction: column; }
  .footer-links { width: 100%; justify-content: space-between; }
}
</style>
