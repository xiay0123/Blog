<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { NInput, NButton } from 'naive-ui'
import { useUserStore } from '@/stores/user'
import { showMessage } from '@/composables/util'
import { useDark, useToggle } from '@vueuse/core'

const router = useRouter()
const userStore = useUserStore()
const isDark = useDark()
const toggleDark = useToggle(isDark)
const form = ref({ username: '', password: '' })
const loading = ref(false)
const visible = ref(false)

onMounted(() => {
  requestAnimationFrame(() => { visible.value = true })
})

async function handleLogin() {
  if (!form.value.username.trim() || !form.value.password.trim()) {
    showMessage('请输入用户名和密码', 'warning')
    return
  }
  loading.value = true
  try {
    await userStore.login(form.value.username, form.value.password)
    showMessage('登录成功', 'success')
    router.push('/admin/index')
  } catch (e) {
    showMessage(e.message || '登录失败', 'error')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="login-page">
    <button class="theme-toggle" type="button" :aria-label="isDark ? '切换浅色模式' : '切换深色模式'" @click="toggleDark()">
      <svg v-if="isDark" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/>
        <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/>
        <line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/>
        <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/>
      </svg>
      <svg v-else width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" /></svg>
    </button>

    <section class="login-shell" :class="visible ? 'is-visible' : ''">
      <aside class="login-brief">
        <p>Private console</p>
        <h1>把内容后台做成一个安静、克制、可长期使用的工作台。</h1>
        <dl>
          <div><dt>Writing</dt><dd>文章发布与状态控制</dd></div>
          <div><dt>Archive</dt><dd>公告、时间线与站点资料</dd></div>
        </dl>
      </aside>

      <form class="login-card" @submit.prevent="handleLogin">
        <p class="ui-page-kicker">Administrator</p>
        <h2>登录控制台</h2>
        <p class="login-hint">使用你的管理员账号进入内容工作区。</p>

        <div class="login-fields">
          <label>
            <span>用户名</span>
            <n-input v-model:value="form.username" placeholder="admin" size="large" />
          </label>
          <label>
            <span>密码</span>
            <n-input v-model:value="form.password" type="password" show-password-on="click" placeholder="••••••••" size="large" />
          </label>
        </div>

        <n-button type="primary" block strong size="large" :loading="loading" native-type="button" @click="handleLogin">
          {{ loading ? '正在登录...' : '进入后台' }}
        </n-button>
      </form>
    </section>
  </main>
</template>

<style scoped>
.login-page { min-height: 100vh; display: grid; place-items: center; overflow: hidden; background: radial-gradient(circle at 18% 18%, color-mix(in srgb, var(--accent-teal) 14%, transparent), transparent 28%), radial-gradient(circle at 82% 74%, color-mix(in srgb, var(--accent-amber) 12%, transparent), transparent 30%), var(--bg); padding: 1.5rem; }
.theme-toggle { position: fixed; top: 1.25rem; right: 1.25rem; z-index: 3; display: grid; width: 2.35rem; height: 2.35rem; place-items: center; border: 1px solid var(--border); border-radius: 999px; background: var(--bg-card); color: var(--fg-muted); }
.login-shell { display: grid; width: min(100%, 920px); overflow: hidden; border: 1px solid var(--border); border-radius: 2rem; background: var(--bg-card); box-shadow: var(--shadow-panel); opacity: 0; transform: translateY(16px); transition: opacity 0.5s ease, transform 0.5s ease; grid-template-columns: 0.95fr 1.05fr; }
.login-shell.is-visible { opacity: 1; transform: translateY(0); }
.login-brief { display: flex; flex-direction: column; justify-content: space-between; min-height: 520px; background: var(--fg); color: var(--bg); padding: 2.2rem; }
.login-brief p { font-family: 'JetBrains Mono', monospace; font-size: 0.68rem; font-weight: 900; letter-spacing: 0.18em; text-transform: uppercase; opacity: 0.62; }
.login-brief h1 { max-width: 16rem; font-family: 'Noto Serif SC', serif; font-size: clamp(2rem, 4vw, 3.6rem); font-weight: 900; line-height: 1.04; letter-spacing: -0.06em; }
.login-brief dl { display: grid; gap: 0.75rem; }
.login-brief div { border-top: 1px solid color-mix(in srgb, var(--bg) 22%, transparent); padding-top: 0.75rem; }
.login-brief dt { font-family: 'JetBrains Mono', monospace; font-size: 0.66rem; font-weight: 900; letter-spacing: 0.15em; text-transform: uppercase; opacity: 0.58; }
.login-brief dd { margin-top: 0.28rem; font-size: 0.86rem; }
.login-card { display: flex; flex-direction: column; justify-content: center; padding: clamp(1.5rem, 5vw, 3.4rem); }
.login-card h2 { margin-top: 0.65rem; color: var(--fg); font-family: 'Noto Serif SC', serif; font-size: 2rem; font-weight: 900; letter-spacing: -0.04em; }
.login-hint { margin-top: 0.45rem; color: var(--fg-muted); font-size: 0.9rem; }
.login-fields { display: grid; gap: 1rem; margin: 2rem 0 1.35rem; }
.login-fields label > span { display: block; margin-bottom: 0.45rem; color: var(--fg-muted); font-size: 0.74rem; font-weight: 900; }
@media (max-width: 760px) { .login-shell { grid-template-columns: 1fr; } .login-brief { min-height: auto; gap: 2rem; padding: 1.5rem; } .login-brief h1 { max-width: none; font-size: 2rem; } }
</style>
