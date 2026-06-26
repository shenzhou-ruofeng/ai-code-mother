<script setup lang="ts">
</script>

<template>
  <a-layout-footer class="global-footer">
    <div class="footer-content">
      <span>原创项目 by </span>
      <a href="https://github.com/shenzhou-ruofeng" target="_blank" rel="noopener noreferrer">程序员若风</a>
    </div>
  </a-layout-footer>
</template>

<style scoped>
.global-footer {
  text-align: center;
  background: rgba(240, 242, 245, 0.6);
  backdrop-filter: blur(8px);
  padding: 16px 24px;
  color: rgba(0, 0, 0, 0.55);
  font-size: 14px;
  border-top: 1px solid rgba(255, 255, 255, 0.4);
}

.footer-content a {
  color: #00b894;
  text-decoration: none;
  font-weight: 500;
}

.footer-content a:hover {
  text-decoration: underline;
}
</style>
