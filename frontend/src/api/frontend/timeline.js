import axios from '@/axios'

export function getTimelineList(params) {
  return axios.post('/timeline/list', params)
}
