<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { UploadOutlined } from '@ant-design/icons-vue'
import type { UploadProps } from 'ant-design-vue'
import {
  getAppVoById,
  getAppVoByIdByAdmin,
  updateApp,
  updateAppByAdmin,
} from '@/api/appController'
import { uploadFile } from '@/api/fileController'
import { useLoginUserStore } from '@/stores/loginUser'
import { getDeployUrl } from '@/config/env'
import { formatCodeGenType } from '@/utils/codeGenTypes'
import { formatTime } from '@/utils/time'

const route = useRoute()
const router = useRouter()
const loginUserStore = useLoginUserStore()

// 判断是否为管理员编辑模式
const isAdminEdit = computed(() => route.path.startsWith('/admin'))

// 判断当前登录用户是否为管理员
const isAdmin = computed(() => loginUserStore.loginUser.userRole === 'admin')

// 获取应用 ID
const appId = computed(() => {
  return String(route.params.id)
})

// 应用信息
const appInfo = ref<API.AppVO>({})
const loading = ref(true)

// 表单（用户可编辑应用名称和封面，管理员额外可编辑优先级）
const formState = reactive({
  appName: '',
  cover: '',
  priority: 0,
})

// 保存中
const saving = ref(false)

// 上传中
const uploading = ref(false)

// 封面上传
const handleUpload: UploadProps['customRequest'] = async (options) => {
  uploading.value = true
  try {
    const res = await uploadFile(options.file as File)
    if (res.data.code === 0 && res.data.data) {
      formState.cover = res.data.data
      message.success('封面上传成功')
    } else {
      message.error('上传失败，' + res.data.message)
    }
    options.onSuccess?.(res.data)
  } catch {
    message.error('上传失败，请稍后重试')
    options.onError?.(new Error('上传失败'))
  } finally {
    uploading.value = false
  }
}

// 部署链接
const deployUrl = computed(() => {
  if (appInfo.value.deployKey) {
    return getDeployUrl(appInfo.value.deployKey)
  }
  return ''
})

// 代码生成类型中文名映射（使用统一常量）
const codeGenTypeLabel = computed(() => formatCodeGenType(appInfo.value.codeGenType))

// 获取应用信息
const fetchAppInfo = async () => {
  loading.value = true
  let res
  if (isAdminEdit.value) {
    res = await getAppVoByIdByAdmin({ id: appId.value })
  } else {
    res = await getAppVoById({ id: appId.value })
  }
  if (res.data.code === 0 && res.data.data) {
    appInfo.value = res.data.data
    formState.appName = res.data.data.appName || ''
    formState.cover = res.data.data.cover || ''
    formState.priority = res.data.data.priority ?? 0
  } else {
    message.error('获取应用信息失败')
  }
  loading.value = false
}

// 保存
const doSave = async () => {
  if (!formState.appName.trim()) {
    message.warning('请输入应用名称')
    return
  }
  saving.value = true

  let res
  if (isAdminEdit.value) {
    res = await updateAppByAdmin({
      id: appId.value,
      appName: formState.appName.trim(),
      cover: formState.cover.trim() || undefined,
      priority: formState.priority,
    })
  } else {
    res = await updateApp({
      id: appId.value,
      appName: formState.appName.trim(),
      cover: formState.cover.trim() || undefined,
    })
  }

  if (res.data.code === 0) {
    message.success('保存成功')
    // 保存后重新获取信息以更新应用信息卡片
    await fetchAppInfo()
  } else {
    message.error('保存失败，' + res.data.message)
  }
  saving.value = false
}

// 重置到初始值
const doReset = () => {
  formState.appName = appInfo.value.appName || ''
  formState.cover = appInfo.value.cover || ''
  formState.priority = appInfo.value.priority ?? 0
  message.success('已重置为初始信息')
}

// 进入对话
const goToChat = () => {
  router.push(`/app/${appId.value}/chat`)
}

onMounted(() => {
  fetchAppInfo()
})
</script>

<template>
  <div class="app-edit-page">
    <a-spin :spinning="loading">
      <div class="edit-header">
        <h2 class="edit-title">
          {{ isAdminEdit ? '管理员编辑应用' : '编辑应用信息' }}
        </h2>
      </div>

      <!-- ========== 基本信息卡片 ========== -->
      <div class="info-card">
        <h3 class="card-title">基本信息</h3>

        <a-form layout="vertical" :model="formState" class="edit-form">
          <a-form-item label="应用名称" required>
            <a-input
              v-model:value="formState.appName"
              placeholder="请输入应用名称"
              :maxlength="50"
              show-count
            />
          </a-form-item>

          <a-form-item label="应用封面">
            <a-input
              v-model:value="formState.cover"
              placeholder="请输入封面图片 URL 或点击下方上传"
              :maxlength="500"
            />
            <div class="cover-upload-area">
              <a-upload
                :custom-request="handleUpload"
                :show-upload-list="false"
                accept="image/*"
              >
                <a-button :loading="uploading">
                  <UploadOutlined />
                  上传图片
                </a-button>
              </a-upload>
            </div>
            <div v-if="formState.cover" class="cover-preview">
              <img :src="formState.cover" alt="封面预览" />
            </div>
            <div class="form-hint">输入图片 URL 或上传图片作为应用封面，卡片和详情页将展示此封面</div>
          </a-form-item>

          <a-form-item v-if="isAdmin || isAdminEdit" label="应用优先级">
            <a-input-number
              v-model:value="formState.priority"
              :min="0"
              :max="999"
              style="width: 200px"
            />
            <div class="form-hint">优先级越高越靠前，精选案例优先级为 99（仅管理员可修改）</div>
          </a-form-item>

          <a-form-item label="初始提示词">
            <a-textarea
              :value="appInfo.initPrompt"
              readonly
              :auto-size="{ minRows: 2, maxRows: 4 }"
              :maxlength="1000"
              show-count
              class="readonly-field"
            />
            <div class="form-hint">初始提示词不可修改</div>
          </a-form-item>

          <a-form-item label="生成类型">
            <a-input
              :value="codeGenTypeLabel"
              readonly
              show-count
              class="readonly-field"
            />
            <div class="form-hint">生成类型不可修改</div>
          </a-form-item>

          <a-form-item v-if="appInfo.deployKey" label="部署密钥">
            <a-input
              :value="appInfo.deployKey"
              readonly
              show-count
              class="readonly-field"
            />
            <div class="form-hint">部署密钥不可修改</div>
          </a-form-item>
        </a-form>

        <!-- 操作按钮（卡片内左侧） -->
        <div class="card-actions">
          <a-button type="primary" :loading="saving" @click="doSave">
            保存修改
          </a-button>
          <a-button @click="doReset">重置</a-button>
          <a-button type="link" @click="goToChat">进入对话</a-button>
        </div>
      </div>

      <!-- ========== 应用信息卡片 ========== -->
      <div class="info-card" v-if="!isAdminEdit">
        <h3 class="card-title">应用信息</h3>

        <div class="info-table">
          <div class="info-row">
            <span class="info-label">应用 ID</span>
            <span class="info-value">{{ appInfo.id || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">创建时间</span>
            <span class="info-value">{{ formatTime(appInfo.createTime) || '-' }}</span>
          </div>
          <div class="info-row" v-if="appInfo.deployedTime">
            <span class="info-label">部署时间</span>
            <span class="info-value">{{ formatTime(appInfo.deployedTime) }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">创建者</span>
            <span class="info-value creator-cell">
              <a-avatar :size="22" :src="appInfo.userVO?.userAvatar" class="creator-avatar" />
              {{ appInfo.userVO?.userName || '无名' }}
            </span>
          </div>
          <div class="info-row">
            <span class="info-label">更新时间</span>
            <span class="info-value">{{ formatTime(appInfo.updateTime) || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">访问链接</span>
            <span class="info-value">
              <a v-if="deployUrl" :href="deployUrl" target="_blank" class="deploy-link">查看预览</a>
              <span v-else class="no-link">暂无部署链接</span>
            </span>
          </div>
        </div>
      </div>
    </a-spin>
  </div>
</template>

<style scoped>
.app-edit-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px 16px;
}

.edit-header {
  margin-bottom: 20px;
}

.edit-title {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 8px;
}

/* 卡片样式 */
.info-card {
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 14px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
  transition: box-shadow 0.3s;
}

.info-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f5f5f5;
}

.edit-form {
  max-width: 100%;
}

.form-hint {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

/* 封面预览 */
.cover-upload-area {
  margin-top: 8px;
}

.cover-preview {
  margin-top: 8px;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
  max-width: 200px;
}

.cover-preview img {
  width: 100%;
  height: 120px;
  object-fit: cover;
  display: block;
}

.readonly-field :deep(.ant-input),
.readonly-field :deep(textarea) {
  background: #f5f5f5 !important;
  color: #999 !important;
  cursor: not-allowed;
}

/* 卡片内操作按钮 - 左侧对齐 */
.card-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f5f5f5;
}

/* 应用信息表格 */
.info-table {
  width: 100%;
}

.info-row {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  width: 100px;
  flex-shrink: 0;
  font-size: 14px;
  color: #888;
}

.info-value {
  font-size: 14px;
  color: #333;
}

.creator-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.creator-avatar {
  background: #f0f0f0;
}

.deploy-link {
  color: #1677ff;
  text-decoration: none;
}

.deploy-link:hover {
  text-decoration: underline;
}

.no-link {
  color: #bbb;
}
</style>
