import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getToken, setToken, removeToken } from '@/composables/cookie'
import { getUserInfo, login as loginApi } from '@/api/admin/user'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref({})

  async function setUserInfo() {
    const res = await getUserInfo()
    userInfo.value = res.data
  }

  async function login(username, password) {
    const res = await loginApi(username, password)
    setToken(res.data.token)
    await setUserInfo()
    return res
  }

  function logout() {
    removeToken()
    userInfo.value = {}
  }

  function isLoggedIn() {
    return !!getToken()
  }

  return {
    userInfo,
    setUserInfo,
    login,
    logout,
    isLoggedIn,
  }
}, {
  persist: true,
})
