<script setup lang="ts">
import type { HeaderMenuItem } from '@/components/GlobalHeader.vue'
import GlobalHeader from '@/components/GlobalHeader.vue'
import GlobalFooter from '@/components/GlobalFooter.vue'

const siteTitle = '智搭 AI零代码应用生成平台'

const menuItems: HeaderMenuItem[] = [
  { key: 'home', label: '首页', path: '/' },
  { key: 'about', label: '关于', path: '/about' },
]
</script>

<template>
  <a-layout class="basic-layout">
    <GlobalHeader :title="siteTitle" :menu-items="menuItems" />

    <a-layout-content class="basic-layout-content">
      <div class="content-wrapper">
        <RouterView />
      </div>
    </a-layout-content>

    <GlobalFooter />
  </a-layout>
</template>

<style scoped>
.basic-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f5f5;
}

.basic-layout-content {
  flex: 1;
  padding: 24px;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  min-height: 400px;
}

@media (max-width: 768px) {
  .basic-layout-content {
    padding: 12px;
  }

  .content-wrapper {
    padding: 16px;
    border-radius: 4px;
  }
}
</style>
