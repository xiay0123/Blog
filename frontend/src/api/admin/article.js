import axios from '@/axios'

export function getArticlePageList(data) {
  return axios.post('/admin/article/list', data)
}

export function deleteArticle(id) {
  return axios.post('/admin/article/delete', { id })
}

export function publishArticle(data) {
  return axios.post('/admin/article/publish', data)
}

export function getArticleDetail(id) {
  return axios.post('/admin/article/detail', { id })
}

export function updateArticle(data) {
  return axios.post('/admin/article/update', data)
}

export function updateArticleIsTop(data) {
  return axios.post('/admin/article/isTop/update', data)
}

export function updateArticleIsPublish(data) {
  return axios.post('/admin/article/isPublish/update', data)
}
