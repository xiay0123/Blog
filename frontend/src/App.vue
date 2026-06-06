<script setup>
import { computed, onMounted } from 'vue'
import { NConfigProvider, NDialogProvider, NMessageProvider, NNotificationProvider, NLoadingBarProvider, NGlobalStyle } from 'naive-ui'
import { useDark } from '@vueuse/core'
import { lightThemeOverrides, darkThemeOverrides, darkTheme } from './theme'
import ApiSetup from './ApiSetup.vue'

const isDark = useDark()
const theme = computed(() => isDark.value ? darkTheme : null)
const themeOverrides = computed(() => isDark.value ? darkThemeOverrides : lightThemeOverrides)

onMounted(() => {
  const loader = document.querySelector('.app-loader')
  if (loader) { loader.classList.add('out'); setTimeout(() => loader.remove(), 600) }
})
</script>

<template>
  <n-config-provider :theme="theme" :theme-overrides="themeOverrides">
    <n-global-style />
    <n-loading-bar-provider>
      <n-dialog-provider>
        <n-notification-provider>
          <n-message-provider>
            <api-setup><router-view /></api-setup>
          </n-message-provider>
        </n-notification-provider>
      </n-dialog-provider>
    </n-loading-bar-provider>
  </n-config-provider>
</template>
