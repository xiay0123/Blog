<script setup>
import { useMenuStore } from '@/stores/menu'
import AdminMenu from './AdminMenu.vue'
import AdminHeader from './AdminHeader.vue'
import AdminTagList from './AdminTagList.vue'

const menuStore = useMenuStore()
</script>

<template>
  <div class="admin-shell">
    <AdminMenu />
    <section class="admin-workbench" :style="{ marginLeft: menuStore.menuWidth }">
      <AdminHeader />
      <AdminTagList />
      <main class="admin-content">
        <router-view v-slot="{ Component }">
          <transition name="slide" mode="out-in">
            <keep-alive :max="10">
              <component :is="Component" />
            </keep-alive>
          </transition>
        </router-view>
      </main>
    </section>
  </div>
</template>

<style scoped>
.admin-shell {
  min-height: 100vh;
  background:
    linear-gradient(90deg, color-mix(in srgb, var(--border) 44%, transparent) 1px, transparent 1px),
    linear-gradient(color-mix(in srgb, var(--border) 34%, transparent) 1px, transparent 1px),
    radial-gradient(circle at 80% 8%, color-mix(in srgb, var(--accent-teal) 10%, transparent), transparent 32%),
    var(--bg);
  background-size: 36px 36px, 36px 36px, auto, auto;
}

.admin-workbench {
  min-height: 100vh;
  transition: margin-left 0.28s ease;
}

.admin-content {
  min-height: calc(100vh - 116px);
  padding: 1.25rem;
}

@media (max-width: 760px) {
  .admin-workbench {
    margin-left: 72px !important;
  }

  .admin-content {
    padding: 0.8rem;
  }
}
</style>
