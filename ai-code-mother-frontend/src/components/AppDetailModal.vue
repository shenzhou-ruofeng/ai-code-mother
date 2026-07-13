<script setup lang="ts">
import { computed } from 'vue'
import type { API } from '@/api/typings'
import { formatTime, formatRelativeTime, formatDate } from '@/utils/time'
import { formatCodeGenType } from '@/utils/codeGenTypes'

const props = defineProps<{
  /** 应用信息 */
  app: API.AppVO
  /** 弹窗是否可见 */
  visible: boolean
  /** 当前用户是否为应用所有者或管理员（控制编辑/删除按钮显隐） */
  isOwnerOrAdmin?: boolean
}>()

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
  (e: 'edit'): void
  (e: 'delete'): void
}>()

const codeGenTypeLabel = computed(() => formatCodeGenType(props.app.codeGenType))

const handleClose = () => {
  emit('update:visible', false)
}

const handleEdit = () => {
  handleClose()
  emit('edit')
}

const handleDelete = () => {
  handleClose()
  emit('delete')
}
</script>

<template>
  <a-modal
    :open="visible"
    :footer="null"
    :closable="true"
    width="480px"
    class="detail-modal"
    @cancel="handleClose"
  >
    <template #title>
      <span>应用详情</span>
    </template>
    <div class="detail-modal-content">
      <!-- 基础信息 -->
      <div class="detail-section">
        <div class="detail-section-title">基础信息</div>
        <div class="detail-row">
          <span class="detail-label">创建者：</span>
          <div class="detail-value">
            <a-avatar :size="28" :src="app.userVO?.userAvatar" class="detail-avatar" />
            <span class="detail-user-name">{{ app.userVO?.userName || '无名' }}</span>
          </div>
        </div>
        <div class="detail-row">
          <span class="detail-label">生成类型：</span>
          <span class="detail-value">{{ codeGenTypeLabel }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">创建时间：</span>
          <span class="detail-value">{{ formatTime(app.createTime) || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">相对时间：</span>
          <span class="detail-value">{{ formatRelativeTime(app.createTime) || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">创建日期：</span>
          <span class="detail-value">{{ formatDate(app.createTime) || '-' }}</span>
        </div>
      </div>
      <!-- 操作栏（仅本人或管理员可见） -->
      <div v-if="isOwnerOrAdmin" class="detail-actions">
        <a-button type="primary" @click="handleEdit">
          <template #icon>✏️</template>
          修改
        </a-button>
        <a-popconfirm
          title="确定要删除该应用吗？"
          ok-text="确认删除"
          cancel-text="取消"
          ok-type="danger"
          @confirm="handleDelete"
        >
          <a-button danger>
            <template #icon>🗑️</template>
            删除
          </a-button>
        </a-popconfirm>
      </div>
    </div>
  </a-modal>
</template>

<style scoped>
.detail-modal-content {
  padding: 8px 0;
}

.detail-section {
  margin-bottom: 8px;
}

.detail-section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.detail-row {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}

.detail-row:last-of-type {
  border-bottom: none;
}

.detail-label {
  width: 90px;
  flex-shrink: 0;
  font-size: 14px;
  color: #888;
}

.detail-value {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #333;
}

.detail-avatar {
  background: #f0f0f0;
}

.detail-user-name {
  font-weight: 500;
}

.detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}
</style>
