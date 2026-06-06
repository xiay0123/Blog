import { createRouter, createWebHashHistory } from 'vue-router'
import { getToken } from '@/composables/cookie'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/frontend/index.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/pages/frontend/index.vue'),
        meta: { title: '首页' },
      },
      {
        path: 'archive/list',
        name: 'ArchiveList',
        component: () => import('@/pages/frontend/archive-list.vue'),
        meta: { title: '归档' },
      },
      {
        path: 'timeline',
        name: 'Timeline',
        component: () => import('@/pages/frontend/timeline.vue'),
        meta: { title: '时间轴' },
      },
      {
        path: 'search',
        name: 'Search',
        component: () => import('@/pages/frontend/search.vue'),
        meta: { title: '搜索' },
      },
      {
        path: 'article/:articleId',
        name: 'ArticleDetail',
        component: () => import('@/pages/frontend/article-detail.vue'),
        meta: { title: '文章详情' },
      },
    ],
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/pages/admin/login.vue'),
    meta: { title: '登录' },
  },
  {
    path: '/admin',
    component: () => import('@/layouts/admin/admin.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/admin/index',
      },
      {
        path: 'index',
        name: 'AdminDashboard',
        component: () => import('@/pages/admin/index.vue'),
        meta: { title: '仪表盘' },
      },
      {
        path: 'article/list',
        name: 'AdminArticleList',
        component: () => import('@/pages/admin/article-list.vue'),
        meta: { title: '文章管理' },
      },
      {
        path: 'article/publish',
        name: 'AdminArticlePublish',
        component: () => import('@/pages/admin/article-publish.vue'),
        meta: { title: '发布文章' },
      },
      {
        path: 'timeline/list',
        name: 'AdminTimelineList',
        component: () => import('@/pages/admin/timeline-list.vue'),
        meta: { title: '时间轴管理' },
      },
      {
        path: 'notice/list',
        name: 'AdminNoticeList',
        component: () => import('@/pages/admin/notice-list.vue'),
        meta: { title: '公告管理' },
      },
      {
        path: 'blog/settings',
        name: 'AdminBlogSettings',
        component: () => import('@/pages/admin/blog-settings.vue'),
        meta: { title: '博客设置' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/pages/404.vue'),
    meta: { title: '404' },
  },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0 }
  },
})

router.beforeEach((to, from, next) => {
  if (to.meta.requiresAuth && !getToken()) {
    next('/login')
  } else {
    next()
  }
})

export default router
