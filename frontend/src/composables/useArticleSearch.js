import { computed, onUnmounted, ref } from 'vue'
import { getArticleSearchPageList } from '@/api/frontend/search'

export function useArticleSearch(options = {}) {
  const defaultSize = options.size || 10
  const delay = options.delay || 280

  const keyword = ref(options.keyword || '')
  const current = ref(options.current || 1)
  const size = ref(defaultSize)
  const total = ref(0)
  const results = ref([])
  const loading = ref(false)
  const error = ref('')

  let debounceTimer = null
  let controller = null
  let requestSeq = 0

  const trimmedKeyword = computed(() => keyword.value.trim())
  const hasKeyword = computed(() => trimmedKeyword.value.length > 0)
  const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size.value)))

  function reset() {
    results.value = []
    total.value = 0
    error.value = ''
    loading.value = false
  }

  function abort() {
    controller?.abort()
    controller = null
  }

  function clearTimer() {
    if (debounceTimer) {
      clearTimeout(debounceTimer)
      debounceTimer = null
    }
  }

  function scheduleSearch(params = {}) {
    clearTimer()
    debounceTimer = setTimeout(() => searchNow(params), delay)
  }

  async function searchNow(params = {}) {
    const word = String(params.word ?? trimmedKeyword.value).trim()
    const nextCurrent = Number(params.current ?? current.value) || 1
    const nextSize = Number(params.size ?? size.value) || defaultSize

    current.value = nextCurrent
    size.value = nextSize
    abort()

    if (!word) {
      reset()
      return
    }

    const seq = ++requestSeq
    controller = new AbortController()
    loading.value = true
    error.value = ''

    try {
      const res = await getArticleSearchPageList(
        { word, current: nextCurrent, size: nextSize },
        { signal: controller.signal }
      )
      if (seq !== requestSeq) return
      results.value = res.data || []
      total.value = res.total || 0
    } catch (e) {
      if (e.name === 'CanceledError' || e.code === 'ERR_CANCELED') return
      if (seq !== requestSeq) return
      results.value = []
      total.value = 0
      error.value = e.message || '搜索失败'
    } finally {
      if (seq === requestSeq) loading.value = false
    }
  }

  onUnmounted(() => {
    clearTimer()
    abort()
  })

  return {
    keyword,
    current,
    size,
    total,
    results,
    loading,
    error,
    trimmedKeyword,
    hasKeyword,
    pageCount,
    scheduleSearch,
    searchNow,
    reset,
    abort,
  }
}
