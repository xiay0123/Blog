import axios from '@/axios'

export function getBaseStatisticsInfo() {
  return axios.post('/admin/dashboard/statistics')
}

export function getPublishArticleStatisticsInfo() {
  return axios.post('/admin/dashboard/publishArticle/statistics')
}

export function getArticlePVStatisticsInfo() {
  return axios.post('/admin/dashboard/pv/statistics')
}
