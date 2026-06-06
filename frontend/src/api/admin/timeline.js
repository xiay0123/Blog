import axios from '@/axios'

export function getTimelinePageList(params) {
  return axios.post('/admin/timeline/list', params)
}

export function publishTimeline(data) {
  return axios.post('/admin/timeline/publish', data)
}

export function deleteTimeline(id) {
  return axios.post('/admin/timeline/delete', { id })
}
