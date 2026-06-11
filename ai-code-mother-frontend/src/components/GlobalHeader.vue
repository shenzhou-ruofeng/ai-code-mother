<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import type { MenuProps } from 'ant-design-vue'
import logoSrc from '@/assets/ai-image.png'

export interface HeaderMenuItem {
  key: string
  label: string
  path: string
}

const props = defineProps<{
  title: string
  menuItems: HeaderMenuItem[]
}>()

const router = useRouter()
const route = useRoute()

const selectedKeys = computed(() => {
  const currentItem = props.menuItems.find((item) => item.path === route.path)
  return currentItem ? [currentItem.key] : []
})

const antMenuItems = computed<MenuProps['items']>(() =>
  props.menuItems.map((item) => ({
    key: item.key,
    label: item.label,
  }))
)

function handleMenuClick({ key }: { key: string }) {
  const item = props.menuItems.find((i) => i.key === key)
  if (item) {
    router.push(item.path)
  }
}
</script>

<template>
  <a-layout-header class="global-header">
    <div class="header-inner">
      <!-- Left: Logo + Title -->
      <div class="header-left">
        <router-link to="/" class="logo-link">
          <img :src="logoSrc" alt="logo" class="logo-img" />
          <span class="app-title">{{ title }}</span>
        </router-link>
      </div>

      <!-- Center: Navigation Menu -->
      <a-menu
        class="header-menu"
        mode="horizontal"
        :selected-keys="selectedKeys"
        :items="antMenuItems"
        @click="handleMenuClick"
      />

      <!-- Right: Login Button -->
      <div class="header-right">
        <a-button type="primary" size="small">登录</a-button>
      </div>
    </div>
  </a-layout-header>
</template>

<style scoped>
.global-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
  line-height: 64px;
}

.header-inner {
  display: flex;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
}

.header-left {
  flex-shrink: 0;
}

.logo-link {
  display: flex;
  align-items: center;
  text-decoration: none;
  color: inherit;
}

.logo-img {
  width: 32px;
  height: 32px;
  margin-right: 8px;
}

.app-title {
  font-size: 18px;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.85);
  white-space: nowrap;
}

.header-menu {
  flex: 1;
  border-bottom: none;
  margin-left: 32px;
  background: transparent;
  line-height: 64px;
}

.header-right {
  flex-shrink: 0;
  margin-left: auto;
}

/* Responsive: stack on small screens */
@media (max-width: 768px) {
  .global-header {
    padding: 0 20px;
  }

  .app-title {
    font-size: 16px;
  }

  .header-menu {
    margin-left: 12px;
  }

  .logo-img {
    width: 28px;
    height: 28px;
  }
}
</style>
