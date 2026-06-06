import axios from '@/axios'

export function getNoticeInfo() {
  return axios.post('/notice/info')
}
