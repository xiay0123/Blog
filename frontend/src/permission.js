import router from './router'
import { getToken } from '@/composables/cookie'
import { useUserStore } from '@/stores/user'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { startLoading, stopLoading, showMessage } from '@/composables/util'

router.beforeEach(async (to, from, next) => {
  startLoading()

  const token = getToken()

  if (to.path.startsWith('/admin') && !token) {
    showMessage('请先登录', 'warning')
    return next({ path: '/login' })
  }

  if (to.path === '/login' && token) {
    return next({ path: '/admin/index' })
  }

  if (token && !to.path.startsWith('/admin')) {
    try {
      const userStore = useUserStore()
      if (!userStore.userInfo.username) {
        await userStore.setUserInfo()
      }
    } catch (e) {
      // ignore
    }
  }

  if (!to.path.startsWith('/admin')) {
    try {
      const blogSettingsStore = useBlogSettingsStore()
      if (!blogSettingsStore.blogSettings.name) {
        await blogSettingsStore.getBlogSettings()
      }
    } catch (e) {
      // ignore
    }
  }

  document.title = to.meta.title ? `${to.meta.title} - Blog` : 'Blog'
  next()
})

router.afterEach(() => {
  stopLoading()
})
