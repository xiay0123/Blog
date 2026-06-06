import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

function includesPackage(id, packageName) {
  const normalized = id.replace(/\\/g, '/')
  return normalized.includes(`/node_modules/${packageName}/`) || normalized.includes(`/node_modules/.pnpm/${packageName.replace('/', '+')}@`)
}

function scopedPackageChunk(id, scope, prefix) {
  const escapedScope = scope.replace('@', '@').replace('/', '\\/')
  const pnpmScope = scope.replace('/', '+')
  const pnpmMatch = id.match(new RegExp(`/node_modules/\\.pnpm/${pnpmScope}\\+([^@/]+)@`))
  const nodeModulesMatch = id.match(new RegExp(`/node_modules/${escapedScope}/([^/]+)/`))
  const packageName = pnpmMatch?.[1] || nodeModulesMatch?.[1]
  return packageName ? `${prefix}-${packageName.replace(/[^a-z0-9_-]/gi, '-')}` : null
}

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src'),
    },
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (!id.includes('node_modules')) return

          const normalized = id.replace(/\\/g, '/')

          if (
            includesPackage(normalized, 'vue') ||
            includesPackage(normalized, 'vue-router') ||
            includesPackage(normalized, 'pinia') ||
            includesPackage(normalized, 'pinia-plugin-persistedstate')
          ) {
            return 'vendor-vue'
          }

          if (includesPackage(normalized, 'naive-ui')) return 'vendor-naive-ui'
          if (
            includesPackage(normalized, 'vueuc') ||
            includesPackage(normalized, 'vdirs') ||
            includesPackage(normalized, 'vooks') ||
            includesPackage(normalized, 'treemate') ||
            includesPackage(normalized, 'seemly') ||
            includesPackage(normalized, 'css-render')
          ) {
            return 'vendor-naive-core'
          }

          const codemirrorChunk = scopedPackageChunk(normalized, '@codemirror', 'vendor-codemirror')
          if (codemirrorChunk && codemirrorChunk !== 'vendor-codemirror-lint') return codemirrorChunk
          const lezerChunk = scopedPackageChunk(normalized, '@lezer', 'vendor-lezer')
          if (lezerChunk) return lezerChunk

          if (includesPackage(normalized, 'md-editor-v3')) return 'vendor-md-editor'
          if (includesPackage(normalized, 'highlight.js')) return 'vendor-highlight'
          if (includesPackage(normalized, 'echarts')) return 'vendor-echarts'
          if (includesPackage(normalized, 'zrender')) return 'vendor-zrender'
          if (normalized.includes('/node_modules/.pnpm/@vicons+') || normalized.includes('/node_modules/@vicons/')) return 'vendor-icons'
          if (normalized.includes('/node_modules/.pnpm/@vueuse+') || normalized.includes('/node_modules/@vueuse/')) return 'vendor-vueuse'
          if (includesPackage(normalized, 'cropperjs') || includesPackage(normalized, 'vue-cropper')) return 'vendor-cropper'
          if (
            includesPackage(normalized, 'axios') ||
            includesPackage(normalized, 'marked') ||
            includesPackage(normalized, 'nprogress') ||
            includesPackage(normalized, 'universal-cookie')
          ) {
            return 'vendor-utils'
          }
          if (includesPackage(normalized, 'gsap')) return 'vendor-gsap'
          return 'vendor-misc'
        },
      },
    },
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:9100',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
})
