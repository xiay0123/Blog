import nprogress from 'nprogress'

// Naive UI message instance — set by NMessageProvider in App.vue
let messageApi = null

export function setMessageApi(api) {
  messageApi = api
}

export function showMessage(message, type = 'success') {
  if (messageApi) {
    messageApi[type]?.(message, { duration: 2000 })
  } else {
    // Fallback before provider is ready
    console.warn('[showMessage]', message)
  }
}

export function startLoading() {
  nprogress.start()
}

export function stopLoading() {
  nprogress.done()
}
