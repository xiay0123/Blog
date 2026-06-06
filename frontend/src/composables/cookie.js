import Cookies from 'universal-cookie'

const cookies = new Cookies()

const TOKEN_KEY = 'Authorization'
const TAB_LIST_KEY = 'tabList'

export function getToken() {
  return cookies.get(TOKEN_KEY)
}

export function setToken(token) {
  cookies.set(TOKEN_KEY, token, { path: '/', maxAge: 60 * 60 * 24 })
}

export function removeToken() {
  cookies.remove(TOKEN_KEY, { path: '/' })
}

export function getTabList() {
  return cookies.get(TAB_LIST_KEY) || []
}

export function setTabList(tabList) {
  cookies.set(TAB_LIST_KEY, tabList, { path: '/', maxAge: 60 * 60 * 24 })
}
