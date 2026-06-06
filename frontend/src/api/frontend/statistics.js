import axios from '@/axios'

export function getStatisticsInfo() {
  return axios.post('/statistics/info')
}
