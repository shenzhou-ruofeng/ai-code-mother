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
  background: #f0f2f5;
  padding: 16px 24px;
  color: rgba(0, 0, 0, 0.65);
  font-size: 14px;
}

.footer-content a {
  color: #1677ff;
  text-decoration: none;
  font-weight: 500;
}

.footer-content a:hover {
  text-decoration: underline;
}
</style>
