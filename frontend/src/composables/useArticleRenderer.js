import { ref, onUnmounted } from 'vue'
import { marked } from 'marked'

function isHtml(content) {
  // Check if content starts with HTML-like structure
  const trimmed = content.trim()
  // If it starts with < and contains closing tags, it's likely HTML
  if (trimmed.startsWith('<') && /<\/[a-z]+>/i.test(trimmed)) {
    return true
  }
  return false
}

// Basic HTML sanitization to prevent XSS attacks
function sanitizeHtml(html) {
  if (!html || typeof html !== 'string') return ''

  // Remove script tags
  let sanitized = html.replace(/<script\b[^<]*(?:(?!<\/script>)<[^<]*)*<\/script>/gi, '')

  // Remove iframe tags
  sanitized = sanitized.replace(/<iframe\b[^<]*(?:(?!<\/iframe>)<[^<]*)*<\/iframe>/gi, '')

  // Remove object and embed tags
  sanitized = sanitized.replace(/<object\b[^<]*(?:(?!<\/object>)<[^<]*)*<\/object>/gi, '')
  sanitized = sanitized.replace(/<embed\b[^>]*>/gi, '')

  // Remove event handlers (onclick, onload, onerror, etc.)
  sanitized = sanitized.replace(/\s*on\w+\s*=\s*["'][^"']*["']/gi, '')
  sanitized = sanitized.replace(/\s*on\w+\s*=\s*[^\s>]+/gi, '')

  // Remove javascript: URLs
  sanitized = sanitized.replace(/javascript\s*:/gi, '')

  // Remove data: URLs in href/src (except images)
  sanitized = sanitized.replace(/(href|src)\s*=\s*["']data:(?!image\/)[^"']*["']/gi, '')

  // Remove style attributes with expressions
  sanitized = sanitized.replace(/style\s*=\s*["'][^"']*expression\s*\([^"']*["']/gi, '')

  return sanitized
}

export function renderContent(content) {
  if (!content) return ''
  // If content contains HTML tags, sanitize and return
  if (isHtml(content)) return sanitizeHtml(content)
  // Otherwise, parse as Markdown
  try {
    return marked.parse(content)
  } catch (e) {
    console.error('Markdown parse error:', e)
    return content
  }
}

export function addLazyLoading() {
  document.querySelectorAll('.article-body img').forEach(img => {
    if (!img.hasAttribute('loading')) {
      img.setAttribute('loading', 'lazy')
    }
  })
}

export function addCopyButtons() {
  document.querySelectorAll('.article-body pre').forEach(pre => {
    if (pre.querySelector('.copy-btn')) return
    const codeEl = pre.querySelector('code')
    const lang = codeEl?.className?.match(/language-(\w+)/)?.[1]
    if (lang) {
      const label = document.createElement('span')
      label.textContent = lang
      label.style.cssText = 'position:absolute;top:0;left:12px;padding:2px 8px;font-size:10px;letter-spacing:0.05em;text-transform:uppercase;border-radius:0 0 4px 4px;background:rgba(255,255,255,0.08);color:rgba(255,255,255,0.35);font-family:JetBrains Mono,monospace;'
      pre.style.position = 'relative'
      pre.appendChild(label)
    }
    const btn = document.createElement('button')
    btn.className = 'copy-btn'
    btn.innerHTML = `<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2" ry="2"/><path d="M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1"/></svg><span>复制</span>`
    btn.style.cssText = 'position:absolute;top:10px;right:10px;display:flex;align-items:center;gap:6px;padding:4px 12px;font-size:11px;border-radius:6px;border:1px solid rgba(255,255,255,0.12);background:rgba(255,255,255,0.06);color:rgba(255,255,255,0.4);cursor:pointer;transition:all 0.25s;font-family:JetBrains Mono,monospace;'
    btn.onmouseenter = () => { btn.style.color = '#fff'; btn.style.borderColor = 'rgba(255,255,255,0.25)'; btn.style.background = 'rgba(255,255,255,0.12)'; btn.style.transform = 'scale(1.02)' }
    btn.onmouseleave = () => { btn.style.color = 'rgba(255,255,255,0.4)'; btn.style.borderColor = 'rgba(255,255,255,0.12)'; btn.style.background = 'rgba(255,255,255,0.06)'; btn.style.transform = 'scale(1)' }
    btn.onclick = () => {
      navigator.clipboard.writeText(codeEl?.textContent || '')
      btn.innerHTML = `<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="20 6 9 17 4 12"/></svg><span>已复制</span>`
      btn.style.color = '#4caf50'
      btn.style.borderColor = 'rgba(76,175,80,0.3)'
      btn.style.background = 'rgba(76,175,80,0.1)'
      btn.style.transform = 'scale(1.05)'
      setTimeout(() => {
        btn.innerHTML = `<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2" ry="2"/><path d="M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1"/></svg><span>复制</span>`
        btn.style.color = 'rgba(255,255,255,0.4)'
        btn.style.borderColor = 'rgba(255,255,255,0.12)'
        btn.style.background = 'rgba(255,255,255,0.06)'
        btn.style.transform = 'scale(1)'
      }, 2000)
    }
    pre.style.position = 'relative'
    pre.appendChild(btn)
  })
}

export function useToc() {
  const headings = ref([])
  const activeHeading = ref('')

  function getOffsetTop(el) {
    return el.getBoundingClientRect().top + window.scrollY
  }

  function extractHeadings() {
    const container = document.querySelector('.article-body')
    if (!container) {
      console.warn('TOC: .article-body not found')
      return
    }
    const allHeadings = container.querySelectorAll('h1, h2, h3, h4')
    console.log('TOC: Found headings:', allHeadings.length)
    headings.value = Array.from(allHeadings).map(el => {
      // Generate ID from text content if not exists
      if (!el.id) {
        el.id = 'heading-' + el.textContent.replace(/\s+/g, '-').toLowerCase().replace(/[^a-z0-9一-龥-]/g, '')
      }
      return {
        id: el.id,
        text: el.textContent.trim(),
        level: parseInt(el.tagName[1]),
        top: getOffsetTop(el)
      }
    })
    console.log('TOC: Extracted headings:', headings.value)
  }

  function onScroll() {
    const y = window.scrollY + 120
    let found = false
    for (let i = headings.value.length - 1; i >= 0; i--) {
      if (y >= headings.value[i].top) {
        activeHeading.value = headings.value[i].id
        found = true
        break
      }
    }
    if (!found && headings.value.length > 0) {
      activeHeading.value = headings.value[0].id
    }
  }

  function scrollTo(id) {
    const el = document.getElementById(id)
    if (el) window.scrollTo({ top: getOffsetTop(el) - 100, behavior: 'smooth' })
  }

  function startListening() {
    // Wait for DOM to be fully rendered (v-html needs extra time)
    setTimeout(() => {
      extractHeadings()
      // Re-extract after a longer delay in case content renders slowly
      setTimeout(extractHeadings, 500)
      window.addEventListener('scroll', onScroll, { passive: true })
    }, 200)
  }

  function stopListening() {
    window.removeEventListener('scroll', onScroll)
    headings.value = []
    activeHeading.value = ''
  }

  onUnmounted(stopListening)

  return { headings, activeHeading, extractHeadings, onScroll, scrollTo, startListening, stopListening }
}
