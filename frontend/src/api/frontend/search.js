import axios from '@/axios'

export function getArticleSearchPageList(data, config = {}) {
  return axios.post('/article/search', data, config)
}
