<script setup lang="ts">
import { computed } from 'vue'
import { message } from 'ant-design-vue'
import { getDeployUrl } from '@/config/env'

const props = defineProps<{
  app: API.AppVO
  /** 查看对话时是否为只读模式（非本人作品） */
  readonly?: boolean
  /** 占位图标，默认空 */
  placeholderIcon?: string
}>()

const emit = defineEmits<{
  (e: 'goChat', appId: string | number, viewMode: boolean, readonly: boolean): void
}>()

// 封面图片 URL
const coverSrc = computed(() => props.app.cover || '')

// 用户信息
const userName = computed(() => props.app.userVO?.userName || (props.app as any).user?.userName || '匿名')

// 点击卡片
const handleClick = () => {
  emit('goChat', props.app.id!, true, props.readonly ?? false)
}

// 查看对话
const handleChat = (e: Event) => {
  e.stopPropagation()
  emit('goChat', props.app.id!, true, props.readonly ?? false)
}

// 查看作品
const handleWork = (e: Event) => {
  e.stopPropagation()
  if (props.app.deployKey) {
    window.open(getDeployUrl(props.app.deployKey), '_blank')
  } else {
    message.info('该应用尚未部署')
  }
}

const placeholderIcon = computed(() => props.placeholderIcon || '')
</script>

<template>
  <div class="app-card" @click="handleClick">
    <div class="app-card-cover">
      <img v-if="coverSrc" :src="coverSrc" :alt="app.appName" />
      <div v-else class="app-card-placeholder">
        <span class="placeholder-icon">{{ placeholderIcon }}</span>
      </div>
      <!-- 悬浮操作按钮 -->
      <div class="app-card-overlay">
        <a-button type="primary" size="small" @click.stop="handleChat">查看对话</a-button>
        <a-button v-if="app.deployKey" size="small" @click="handleWork">查看作品</a-button>
      </div>
    </div>
    <div class="app-card-info">
      <div class="app-card-info-left">
        <a-avatar :size="36" :src="app.userVO?.userAvatar" class="card-user-avatar" />
      </div>
      <div class="app-card-info-right">
        <h3 class="app-card-name">{{ app.appName || '未命名应用' }}</h3>
        <p class="app-card-username">{{ userName }}</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.app-card {
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(0, 0, 0, 0.04);
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.app-card:hover {
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
  transform: translateY(-4px);
  border-color: rgba(99, 102, 241, 0.2);
}

.app-card-cover {
  width: 100%;
  height: 160px;
  overflow: hidden;
  background: #f5f5f5;
  position: relative;
}

.app-card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s;
}

.app-card:hover .app-card-cover img {
  transform: scale(1.05);
}

.app-card-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #eef2ff 0%, #e4e8ec 100%);
}

.placeholder-icon {
  font-size: 48px;
  opacity: 0.5;
}

/* 悬浮操作按钮遮罩 */
.app-card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  opacity: 0;
  transition: opacity 0.25s;
}

.app-card:hover .app-card-overlay {
  opacity: 1;
}

.app-card-overlay :deep(.ant-btn-primary) {
  background: #6366f1;
  border-color: #6366f1;
}

.app-card-overlay :deep(.ant-btn:not(.ant-btn-primary)) {
  background: #fff;
  border-color: #fff;
  color: #333;
}

.app-card-info {
  padding: 14px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.app-card-info-left {
  flex-shrink: 0;
}

.card-user-avatar {
  background: linear-gradient(135deg, #6366f1 0%, #00d4aa 100%);
}

.app-card-info-right {
  min-width: 0;
  flex: 1;
}

.app-card-name {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-card-username {
  font-size: 13px;
  color: #888;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 768px) {
  .app-card-cover {
    height: 120px;
  }
}
</style>
