import axios from '@/axios'

export function getArticlePageList(data) {
  return axios.post('/article/list', data)
}

export function getArticleDetail(articleId) {
  return axios.post('/article/detail', { articleId })
}
