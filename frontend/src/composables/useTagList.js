import { ref } from 'vue'
import { getTabList, setTabList } from './cookie'

export function useTagList() {
  const tabList = ref(getTabList())

  function addTab(tab) {
    if (!tabList.value.find(t => t.path === tab.path)) {
      tabList.value.push(tab)
      setTabList(tabList.value)
    }
  }

  function removeTab(tab) {
    const idx = tabList.value.findIndex(t => t.path === tab.path)
    if (idx > -1) {
      tabList.value.splice(idx, 1)
      setTabList(tabList.value)
    }
  }

  function closeOthers(currentPath) {
    tabList.value = tabList.value.filter(
      t => t.path === currentPath || t.path === '/admin/index'
    )
    setTabList(tabList.value)
  }

  function closeAll() {
    tabList.value = [{ title: '仪表盘', path: '/admin/index' }]
    setTabList(tabList.value)
  }

  return {
    tabList,
    addTab,
    removeTab,
    closeOthers,
    closeAll,
  }
}
