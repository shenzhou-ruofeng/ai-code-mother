<script setup lang="ts">
import type { HeaderMenuItem } from '@/components/GlobalHeader.vue'
import GlobalHeader from '@/components/GlobalHeader.vue'
import GlobalFooter from '@/components/GlobalFooter.vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const siteTitle = '智搭 AI零代码应用生成平台'

const menuItems: HeaderMenuItem[] = [
  { key: 'home', label: '首页', path: '/' },
  { key: 'about', label: '关于', path: '/about' },
]

// 是否隐藏布局（对话页面不需要默认布局）
const hideLayout = route.meta.hideLayout === true
</script>

<template>
  <!-- 对话页面：不显示默认布局 -->
  <RouterView v-if="hideLayout" />

  <!-- 其他页面：显示默认布局 -->
  <a-layout v-else class="basic-layout">
    <GlobalHeader :title="siteTitle" :menu-items="menuItems" />

    <a-layout-content class="basic-layout-content">
      <RouterView />
    </a-layout-content>

    <GlobalFooter />
  </a-layout>
</template>

<style scoped>
.basic-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #eef1f5;
  position: relative;
  overflow-x: hidden;
}

/* 动态网格背景 */
.basic-layout::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image:
    linear-gradient(rgba(0, 212, 170, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 170, 0.04) 1px, transparent 1px);
  background-size: 48px 48px;
  animation: gridShift 20s linear infinite;
  pointer-events: none;
  z-index: 0;
}

/* 浮动光晕装饰 */
.basic-layout::after {
  content: '';
  position: fixed;
  top: -30%;
  right: -20%;
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(0, 212, 170, 0.08) 0%, transparent 70%);
  border-radius: 50%;
  animation: floatGlow 12s ease-in-out infinite alternate;
  pointer-events: none;
  z-index: 0;
}

@keyframes gridShift {
  0% { transform: translate(0, 0); }
  100% { transform: translate(48px, 48px); }
}

@keyframes floatGlow {
  0% { transform: translate(0, 0) scale(1); opacity: 0.6; }
  50% { transform: translate(-80px, 60px) scale(1.15); opacity: 1; }
  100% { transform: translate(40px, -40px) scale(0.95); opacity: 0.7; }
}

.basic-layout > * {
  position: relative;
  z-index: 1;
}

.basic-layout-content {
  flex: 1;
  padding: 20px 24px;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  box-sizing: border-box;
}

@media (max-width: 768px) {
  .basic-layout-content {
    padding: 12px 8px;
  }
}
</style>
