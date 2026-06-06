import axios from '@/axios'

export function getNoticePageList(data) {
  return axios.post('/admin/notice/list', data)
}

export function updateNoticeIsShow(data) {
  return axios.post('/admin/notice/isShow/update', data)
}

export function addNotice(data) {
  return axios.post('/admin/notice/add', data)
}

export function deleteNotice(id) {
  return axios.post('/admin/notice/delete', { id })
}

export function updateNotice(data) {
  return axios.post('/admin/notice/update', data)
}
