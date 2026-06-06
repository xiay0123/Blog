import { ref } from 'vue'

const STORAGE_KEY = 'search_history'
const MAX_HISTORY = 8

export function useSearchHistory() {
  const history = ref(loadHistory())

  function loadHistory() {
    try {
      return JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]')
    } catch {
      return []
    }
  }

  function saveHistory() {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(history.value))
  }

  function addHistory(keyword) {
    if (!keyword || !keyword.trim()) return
    const trimmed = keyword.trim()
    // Remove if already exists
    history.value = history.value.filter(item => item !== trimmed)
    // Add to beginning
    history.value.unshift(trimmed)
    // Limit to MAX_HISTORY
    if (history.value.length > MAX_HISTORY) {
      history.value = history.value.slice(0, MAX_HISTORY)
    }
    saveHistory()
  }

  function removeHistory(keyword) {
    history.value = history.value.filter(item => item !== keyword)
    saveHistory()
  }

  function clearHistory() {
    history.value = []
    saveHistory()
  }

  return { history, addHistory, removeHistory, clearHistory }
}
