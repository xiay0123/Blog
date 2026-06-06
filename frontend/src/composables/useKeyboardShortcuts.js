import { onMounted, onUnmounted } from 'vue'

export function useKeyboardShortcuts(shortcuts = {}) {
  function handleKeyDown(e) {
    // Don't trigger shortcuts when typing in input/textarea
    const tag = e.target.tagName.toLowerCase()
    if (tag === 'input' || tag === 'textarea' || e.target.isContentEditable) {
      return
    }

    const key = e.key.toLowerCase()
    const handler = shortcuts[key]

    if (handler) {
      e.preventDefault()
      handler(e)
    }
  }

  onMounted(() => {
    document.addEventListener('keydown', handleKeyDown)
  })

  onUnmounted(() => {
    document.removeEventListener('keydown', handleKeyDown)
  })
}
