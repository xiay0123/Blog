import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getBlogSettingsDetail } from '@/api/frontend/blogsettings'

export const useBlogSettingsStore = defineStore('blogsettings', () => {
  const blogSettings = ref({})

  async function getBlogSettings() {
    const res = await getBlogSettingsDetail()
    blogSettings.value = res.data
  }

  return {
    blogSettings,
    getBlogSettings,
  }
}, {
  persist: true,
})
