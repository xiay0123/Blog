import axios from '@/axios'

export function getBlogSettingsDetail() {
  return axios.post('/admin/blog/settings/detail')
}

export function updateBlogSettings(data) {
  return axios.post('/admin/blog/settings/update', data)
}
