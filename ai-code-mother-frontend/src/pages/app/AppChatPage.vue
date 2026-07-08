<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  getAppVoById,
  deployApp,
  chatToGenCode,
  deleteApp,
} from '@/api/appController'
import { listAppChatHistoryByPage } from '@/api/chatHistoryController'
import { useLoginUserStore } from '@/stores/loginUser'
import { formatCodeGenType } from '@/utils/codeGenTypes'
import aiAvatar from '@/assets/aiAvatar.png'
import hljs from 'highlight.js'
import { marked } from 'marked'
import AppDetailModal from '@/components/AppDetailModal.vue'
import { API_BASE_URL, DEPLOY_DOMAIN, STATIC_BASE_URL, getStaticPreviewUrl } from '@/config/env'
import { VisualEditor, type ElementInfo } from '@/utils/visualEditor'

// 配置 marked 使用 highlight.js 进行代码高亮
marked.setOptions({
  breaks: true,
  gfm: true,
})
marked.use({
  renderer: {
    code(this: any, { text, lang }: { text: string; lang?: string }) {
      const language = (lang || 'plaintext').trim()
      let highlighted: string
      try {
        if (language && hljs.getLanguage(language)) {
          highlighted = hljs.highlight(text, { language }).value
        } else {
          highlighted = hljs.highlightAuto(text).value
        }
      } catch {
        highlighted = text
      }
      return `<pre class="code-block"><code class="hljs language-${language}">${highlighted}</code></pre>`
    },
  },
})

const route = useRoute()
const router = useRouter()
const loginUserStore = useLoginUserStore()

const appId = computed(() => String(route.params.appId))

// 浏览模式（view=1 时进入纯浏览，不发送提示词）
const isViewMode = computed(() => route.query.view === '1')

// 只读模式（readonly=1 时禁用输入，非本人作品时使用）
const isReadOnly = computed(() => route.query.readonly === '1')

// 判断当前用户是否为应用所有者或管理员
const isOwnerOrAdmin = computed(() => {
  const user = loginUserStore.loginUser
  if (!user.id || !appInfo.value.userId) return false
  return user.id === appInfo.value.userId || user.userRole === 'admin'
})

// 应用信息
const appInfo = ref<API.AppVO>({})
const loading = ref(true)

// 对话消息
interface ChatMessage {
  role: 'user' | 'ai'
  content: string
  loading?: boolean
  streaming?: boolean
  id?: number
  createTime?: string
}
const messages = ref<ChatMessage[]>([])
const userMessage = ref('')
const textareaKey = ref(0)
const sending = ref(false)

// 历史消息加载相关
const hasMoreHistory = ref(true)
const loadingHistory = ref(false)
const firstCursor = ref<string>('') // 第一条消息的创建时间，作为游标

// AI 回复流式内容
const aiStreamingContent = ref('')
const isStreaming = ref(false)

// 网页预览
const previewUrl = ref('')
const previewKey = ref(0)
const showPreview = ref(false)
const previewLoading = ref(false)

// 部署
const deploying = ref(false)
const deployedUrl = ref('')
const showDeployModal = ref(false)
const deployModalUrl = ref('')

// 应用详情弹窗
const showDetailModal = ref(false)

// 可视化编辑器
const visualEditor = ref(new VisualEditor({
  onElementSelected: (elementInfo: ElementInfo) => {
    console.log('选中元素:', elementInfo)
  },
  onElementHover: (elementInfo: ElementInfo) => {
    // 可在此处添加悬浮提示逻辑
  },
}))
const isEditMode = ref(false)
const previewIframeRef = ref<HTMLIFrameElement>()

// 切换可视化编辑模式
const toggleEditMode = () => {
  isEditMode.value = visualEditor.value.toggleEditMode()
}

// 清除可视化编辑器选中
const clearEditorSelection = () => {
  visualEditor.value.clearSelection()
}

// iframe 加载完成
const onIframeLoad = () => {
  visualEditor.value.onIframeLoad()
}

// 处理来自 iframe 的消息
const handleIframeMessage = (event: MessageEvent) => {
  visualEditor.value.handleIframeMessage(event)
}

// 代码生成类型中文名映射（使用统一常量）
const codeGenTypeLabel = computed(() => formatCodeGenType(appInfo.value.codeGenType))

// 打开编辑页
const goToEdit = () => {
  showDetailModal.value = false
  router.push(`/app/${appId.value}/edit`)
}

// 删除应用
const doDeleteApp = async () => {
  showDetailModal.value = false
  try {
    const res = await deleteApp({ id: appId.value })
    if (res.data.code === 0) {
      message.success('应用已删除')
      router.push('/')
    } else {
      message.error('删除失败：' + res.data.message)
    }
  } catch {
    message.error('删除失败')
  }
}

// 加载历史消息（游标分页）
const loadHistoryMessages = async (isLoadMore = false) => {
  if (loadingHistory.value) return
  loadingHistory.value = true
  
  try {
    const pageSize = 10
    const params: API.ChatHistoryQueryRequest = {
      appId: appId.value as any,  // 使用字符串类型，避免雪花ID精度丢失
      pageSize,
      sortField: 'createTime',
      sortOrder: 'descend', // 降序获取最新的
    }
    
    // 如果是加载更多，使用游标
    if (isLoadMore && firstCursor.value) {
      params.localCreateTime = firstCursor.value as any
    }
    
    const res = await listAppChatHistoryByPage(params)
    
    if (res.data.code === 0 && res.data.data) {
      const records = res.data.data.records || []
      
      // 转换为前端消息格式（需要反转为升序）
      const newMessages: ChatMessage[] = records
        .map((item: API.ChatHistoryVO) => ({
          id: item.id,
          role: (item.messageType === 'user' ? 'user' : 'ai') as 'user' | 'ai',
          content: item.message || '',
          createTime: item.createTime,
        }))
        .reverse() // 反转为升序
      
      if (isLoadMore) {
        // 加载更多：添加到列表前面
        messages.value = [...newMessages, ...messages.value]
      } else {
        // 首次加载：直接赋值
        messages.value = newMessages
      }
      
      // 更新游标（第一条消息的创建时间）
      if (newMessages.length > 0) {
        firstCursor.value = newMessages[0].createTime || ''
      }
      
      // 判断是否还有更多
      const totalRow = res.data.data.totalRow || 0
      hasMoreHistory.value = messages.value.length < totalRow
    }
  } catch (error) {
    console.error('加载历史消息失败:', error)
    message.error('加载历史消息失败')
  } finally {
    loadingHistory.value = false
  }
}

// 加载更多历史消息
const loadMoreHistory = async () => {
  await loadHistoryMessages(true)
}

// 获取应用信息
const fetchAppInfo = async (skipInitPrompt = false) => {
  loading.value = true
  const res = await getAppVoById({ id: appId.value })
  if (res.data.code === 0 && res.data.data) {
    appInfo.value = res.data.data
    
    if (isViewMode.value) {
      // 浏览模式：直接展示网页预览，不发送对话
      showWebPreview()
    } else {
      // 对话模式：先加载历史消息
      await loadHistoryMessages(false)
      
      // 如果是自己的 app，并且没有对话历史，才自动发送初始消息
      if (!skipInitPrompt && isOwnerOrAdmin.value && messages.value.length === 0 && appInfo.value.initPrompt) {
        await sendMessage(appInfo.value.initPrompt, true)
      }
      
      // 如果有至少 2 条对话记录，展示网页预览
      if (messages.value.length >= 2) {
        showWebPreview()
      }
    }
  } else {
    message.error('获取应用信息失败')
  }
  loading.value = false
}

// 处理 Enter 发送（通过 Vue 3 fallthrough 在原生 textarea 上拦截 keydown）
// .prevent 修饰符阻止浏览器插入换行，.exact 确保 Shift+Enter 仍可换行
const handleEnterSend = () => {
  sendMessage()
}

// 发送消息
const sendMessage = async (text?: string, isInit = false) => {
  if (sending.value) return
  const msg = text || userMessage.value.trim()
  if (!msg) {
    message.warning('请输入消息')
    return
  }
  if (!isInit) {
    userMessage.value = ''
    // 强制 Vue 重建 textarea 组件，彻底清除 ant-design-vue 内部状态
    textareaKey.value++
  }

  // 添加用户消息
  messages.value.push({ role: 'user', content: msg })

  // 添加 AI 消息占位
  const aiMsgIndex = messages.value.length
  messages.value.push({ role: 'ai', content: '', loading: true, streaming: true })
  aiStreamingContent.value = ''
  isStreaming.value = true
  sending.value = true

  try {
    // 使用 fetch 进行 SSE 流式请求
    const url = `${API_BASE_URL}/app/chat/gen/code?appId=${appId.value}&userMessage=${encodeURIComponent(msg)}`

    const response = await fetch(url, {
      method: 'GET',
      credentials: 'include',
      headers: {
        'Accept': 'text/event-stream',
      },
    })

    if (!response.ok) {
      throw new Error('请求失败')
    }

    const reader = response.body?.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    if (reader) {
      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        buffer += decoder.decode(value, { stream: true })

        // 解析 SSE 事件（按双换行分割完整事件）
        const events = buffer.split('\n\n')
        buffer = events.pop() || ''

        for (const event of events) {
          const lines = event.split('\n')
          for (const line of lines) {
            if (line.startsWith('event:')) {
              const eventName = line.slice(6).trim()
              if (eventName === 'done') {
                break
              }
            }
            if (line.startsWith('data:')) {
              const data = line.slice(5).trim()
              if (data && data !== '[DONE]') {
                try {
                  const parsed = JSON.parse(data)
                  // 后端数据格式为 {"d": "代码片段"}
                  if (parsed.d !== undefined) {
                    aiStreamingContent.value += parsed.d
                  } else if (typeof parsed === 'string') {
                    aiStreamingContent.value += parsed
                  } else if (parsed.content) {
                    aiStreamingContent.value += parsed.content
                  }
                } catch {
                  console.warn('SSE 数据解析失败:', data)
                }
              }
            }
          }
        }

        // 实时更新消息内容
        messages.value[aiMsgIndex] = {
          role: 'ai',
          content: aiStreamingContent.value,
          loading: false,
          streaming: true,
        }
      }
    }
  } catch (error: any) {
    message.error('AI 回复失败：' + (error.message || '未知错误'))
    messages.value[aiMsgIndex] = {
      role: 'ai',
      content: '抱歉，生成过程中出现了错误，请重试。',
      loading: false,
      streaming: false,
    }
  } finally {
    isStreaming.value = false
    sending.value = false
    // 流式结束后，标记消息为非流式状态（触发完整代码高亮）
    if (messages.value[aiMsgIndex]) {
      messages.value[aiMsgIndex].streaming = false
    }
    // 流式结束后，自动展示网页预览
    showWebPreview()
  }
}

// 展示网页预览（每次调用强制刷新 iframe）
const showWebPreview = () => {
  const app = appInfo.value
  if (app.codeGenType && app.id) {
    // 递增 key 强制 Vue 重建 iframe，时间戳防止浏览器缓存
    previewKey.value++
    previewUrl.value = `${getStaticPreviewUrl(app.codeGenType!, String(app.id))}?t=${Date.now()}`
    showPreview.value = true
  }
}

// 部署应用
const doDeploy = async () => {
  deploying.value = true
  const res = await deployApp({ appId: appId.value })
  if (res.data.code === 0 && res.data.data) {
    deployedUrl.value = res.data.data
    deployModalUrl.value = res.data.data
    showDeployModal.value = true
    // 部署后更新应用信息，跳过重新发送提示词
    await fetchAppInfo(true)
  } else {
    message.error('部署失败：' + res.data.message)
  }
  deploying.value = false
}

// 新窗口打开预览网页
const openInNewWindow = () => {
  if (previewUrl.value) {
    window.open(previewUrl.value, '_blank')
  }
}

// 初始化可视化编辑器
const initVisualEditor = () => {
  if (previewIframeRef.value) {
    visualEditor.value.init(previewIframeRef.value)
  }
}

// 复制部署 URL
const copyDeployUrl = async () => {
  try {
    await navigator.clipboard.writeText(deployModalUrl.value)
    message.success('链接已复制')
  } catch {
    message.error('复制失败，请手动复制')
  }
}

// 访问部署的网站
const visitDeployedSite = () => {
  if (deployModalUrl.value) {
    window.open(deployModalUrl.value, '_blank')
  }
  showDeployModal.value = false
}

// HTML 转义（用于流式输出中的纯文本展示）
const escapeHtml = (str: string): string => {
  return str
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
}

// 格式化消息内容（流式输出时转义原文，完成后使用 marked 解析）
const formatMessage = (content: string, streaming: boolean = false) => {
  if (!content) return ''

  if (streaming) {
    // 流式输出中：转义 HTML 显示纯文本 + 闪烁光标
    let html = escapeHtml(content).replace(/\n/g, '<br/>')
    html += '<span class="streaming-cursor"></span>'
    return html
  }

  // 流式完成后：使用 marked 渲染完整 Markdown
  return marked.parse(content) as string
}

// 滚动到底部
const chatContainerRef = ref<HTMLElement>()
const scrollToBottom = () => {
  nextTick(() => {
    if (chatContainerRef.value) {
      chatContainerRef.value.scrollTop = chatContainerRef.value.scrollHeight
    }
  })
}

watch(messages, () => {
  scrollToBottom()
}, { deep: true })

onMounted(() => {
  fetchAppInfo()
  window.addEventListener('message', handleIframeMessage)
})

onUnmounted(() => {
  window.removeEventListener('message', handleIframeMessage)
})
</script>

<template>
  <div class="chat-page">
    <!-- 顶部栏 -->
    <div class="chat-header">
      <div class="chat-header-left">
        <a-avatar :size="28" :src="appInfo.userVO?.userAvatar" class="header-avatar" />
        <a-dropdown>
          <a class="app-name-link">
            {{ appInfo.appName || '未命名应用' }}
            <DownOutlined />
          </a>
        </a-dropdown>
      </div>
      <div class="chat-header-right">
        <a-button
          v-if="deployedUrl"
          type="link"
          :href="deployedUrl"
          target="_blank"
        >
          查看部署
        </a-button>
        <a-button @click="showDetailModal = true">
          <template #icon>ℹ️</template>
          应用详情
        </a-button>
        <a-button
          type="primary"
          :loading="deploying"
          @click="doDeploy"
        >
          <template #icon>🚀</template>
          部署
        </a-button>
      </div>
    </div>

    <!-- 核心内容区域 -->
    <div class="chat-body">
      <!-- 左侧对话区域 -->
      <div class="chat-left">
        <div class="chat-messages" ref="chatContainerRef">
          <!-- 加载更多历史消息 -->
          <div v-if="hasMoreHistory" class="load-more-container">
            <a-button 
              type="link" 
              :loading="loadingHistory"
              @click="loadMoreHistory"
            >
              加载更多历史消息
            </a-button>
          </div>
          
          <div
            v-for="(msg, index) in messages"
            :key="msg.id || index"
            :class="['message-item', msg.role === 'user' ? 'user-message' : 'ai-message']"
          >
            <div v-if="msg.role === 'ai'" class="message-avatar ai-avatar">
              <img :src="aiAvatar" alt="AI" />
            </div>
            <div class="message-content">
              <div class="message-bubble">
                <template v-if="msg.loading">
                  <div class="loading-dots">
                    <span></span>
                    <span></span>
                    <span></span>
                  </div>
                </template>
                <template v-else>
                  <div class="message-text" v-html="formatMessage(msg.content, msg.streaming)"></div>
                </template>
              </div>
              <div v-if="msg.role === 'user'" class="message-time"></div>
            </div>
            <div v-if="msg.role === 'user'" class="message-avatar user-avatar">
              <a-avatar :size="28" :src="loginUserStore.loginUser.userAvatar" />
            </div>
          </div>
        </div>

        <!-- 消息输入框 -->
        <div class="chat-input-area">
          <!-- 只读模式提示气泡（非本人作品时显示） -->
          <div v-if="isReadOnly" class="view-mode-tooltip">
            无法在别人的作品下对话哦~
          </div>
          <div class="chat-input-wrapper" :class="{ 'input-disabled': isReadOnly }">
            <a-textarea
              :key="textareaKey"
              v-model:value="userMessage"
              class="chat-input"
              :rows="2"
              placeholder="请描述你想生成的网站，越详细效果越好哦"
              :auto-size="{ minRows: 2, maxRows: 4 }"
              :disabled="sending || isReadOnly"
              @keydown.enter.exact.prevent="handleEnterSend"
            />
            <div class="chat-input-actions">
              <div />
              <a-button
                type="primary"
                shape="circle"
                size="large"
                class="send-btn"
                :loading="sending"
                :disabled="sending || isReadOnly"
                @click="sendMessage()"
              >
                <template #icon>↑</template>
              </a-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧网页展示区域 -->
      <div class="chat-right">
        <!-- 预览头部 -->
        <div v-if="showPreview" class="preview-header">
          <span class="preview-header-title">生成后的网页展示</span>
          <div class="preview-header-actions">
            <a-button
              :type="isEditMode ? 'primary' : 'default'"
              size="small"
              @click="toggleEditMode"
            >
              {{ isEditMode ? '退出编辑' : '可视化编辑' }}
            </a-button>
            <a-button
              v-if="isEditMode"
              size="small"
              @click="clearEditorSelection"
            >
              清除选中
            </a-button>
            <a-button type="primary" size="small" @click="openInNewWindow">
              <template #icon>↗</template>
              新窗口打开
            </a-button>
          </div>
        </div>
        <div v-if="showPreview" class="preview-container">
          <iframe
            ref="previewIframeRef"
            :key="previewKey"
            :src="previewUrl"
            class="preview-iframe"
            frameborder="0"
            scrolling="auto"
            @load="onIframeLoad"
          ></iframe>
        </div>
        <div v-else class="preview-empty">
          <div class="preview-empty-content">
            <span class="preview-empty-icon">🌐</span>
            <p>生成后的网页展示</p>
            <p class="preview-empty-hint">AI 回复完成后将在此展示网页效果</p>
            <p class="preview-empty-hint">静态资源基址：{{ STATIC_BASE_URL }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 应用详情弹窗 -->
    <AppDetailModal
      v-model:visible="showDetailModal"
      :app="appInfo"
      :is-owner-or-admin="isOwnerOrAdmin"
      @edit="goToEdit"
      @delete="doDeleteApp"
    />

    <!-- 部署成功弹窗 -->
    <a-modal
      v-model:open="showDeployModal"
      :footer="null"
      :closable="true"
      width="480px"
      class="deploy-modal"
    >
      <div class="deploy-modal-content">
        <div class="deploy-success-icon">✅</div>
        <h2 class="deploy-title">网站部署成功！</h2>
        <p class="deploy-desc">你的网站已经成功部署于 <strong>{{ DEPLOY_DOMAIN }}</strong>，可以通过以下链接访问：</p>
        <div class="deploy-url-box">
          <a-input
            :value="deployModalUrl"
            readonly
            class="deploy-url-input"
          />
          <a-button class="copy-btn" @click="copyDeployUrl">
            <template #icon>📋</template>
          </a-button>
        </div>
        <div class="deploy-actions">
          <a-button type="primary" block size="large" @click="visitDeployedSite">
            访问网站
          </a-button>
          <a-button block size="large" @click="showDeployModal = false">
            关闭
          </a-button>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<style scoped>
.chat-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #eef1f5;
  position: relative;
  overflow: hidden;
}

/* 动态网格背景 */
.chat-page::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image:
    linear-gradient(rgba(0, 212, 170, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 170, 0.03) 1px, transparent 1px);
  background-size: 40px 40px;
  animation: chatGridShift 25s linear infinite;
  pointer-events: none;
  z-index: 0;
}

@keyframes chatGridShift {
  0% { transform: translate(0, 0); }
  100% { transform: translate(40px, 40px); }
}

.chat-page > * {
  position: relative;
  z-index: 1;
}

/* 顶部栏 */
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  height: 52px;
  flex-shrink: 0;
}

.chat-header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-avatar {
  background: #00d4aa;
}

.app-name-link {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  text-decoration: none;
}

.chat-header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 核心内容区域 */
.chat-body {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* 左侧对话区域 - 2:3 比例中的 2 */
.chat-left {
  flex: 2;
  display: flex;
  flex-direction: column;
  min-width: 0;
  border-right: 1px solid rgba(0, 0, 0, 0.04);
  background: rgba(255, 255, 255, 0.9);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.load-more-container {
  text-align: center;
  padding: 8px 0;
  margin-bottom: 8px;
}

.message-item {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
}

.user-message {
  justify-content: flex-end;
}

.message-avatar {
  flex-shrink: 0;
}

.ai-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #f0f0f0;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.ai-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
}

.message-content {
  max-width: 70%;
  display: flex;
  flex-direction: column;
}

.user-message .message-content {
  align-items: flex-end;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}

.ai-message .message-bubble {
  background: #f5f5f5;
  color: #333;
  border-top-left-radius: 4px;
}

.user-message .message-bubble {
  background: #00d4aa;
  color: #fff;
  border-top-right-radius: 4px;
}

.message-text {
  /* 使用默认 normal，marked.parse 输出的 HTML 自带标签处理换行 */
}

.message-text :deep(.code-block) {
  background: #1e1e2e;
  border-radius: 8px;
  padding: 14px 16px;
  overflow-x: auto;
  margin: 8px 0;
  font-size: 13px;
  line-height: 1.5;
}

.message-text :deep(.code-block code) {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  background: none;
  padding: 0;
  color: #d4d4d4;
}

.message-text :deep(.inline-code) {
  background: rgba(0, 0, 0, 0.06);
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  color: #c7254e;
}

.streaming-cursor {
  display: inline-block;
  width: 8px;
  height: 16px;
  background: #00d4aa;
  margin-left: 2px;
  animation: blink 1s infinite;
  vertical-align: text-bottom;
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

.loading-dots {
  display: flex;
  gap: 4px;
  align-items: center;
  padding: 4px 0;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #00d4aa;
  animation: dot-bounce 1.4s infinite ease-in-out both;
}

.loading-dots span:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dots span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes dot-bounce {
  0%, 80%, 100% {
    transform: scale(0.6);
    opacity: 0.4;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  padding: 0 4px;
}

/* 消息输入框 */
.chat-input-area {
  padding: 10px 16px;
  border-top: 1px solid rgba(0, 0, 0, 0.04);
  background: rgba(255, 255, 255, 0.9);
}

.chat-input-wrapper {
  background: #f9f9f9;
  border: 1px solid #e8e8e8;
  border-radius: 10px;
  padding: 10px;
}

.chat-input {
  border: none !important;
  box-shadow: none !important;
  background: transparent;
  font-size: 14px;
  resize: none;
}

.chat-input-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.send-btn {
  background: #00d4aa;
  border: none;
  width: 36px;
  height: 36px;
}

.send-btn:hover {
  background: #00b894;
}

/* 右侧网页展示 - 2:3 比例中的 3 */
.chat-right {
  flex: 3;
  min-width: 0;
  background: rgba(255, 255, 255, 0.92);
  display: flex;
  flex-direction: column;
}

/* 浏览模式提示气泡 */
.view-mode-tooltip {
  background: #333;
  color: #fff;
  text-align: center;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  margin-bottom: 8px;
  position: relative;
}

.view-mode-tooltip::after {
  content: '';
  position: absolute;
  bottom: -6px;
  left: 50%;
  transform: translateX(-50%);
  border-left: 6px solid transparent;
  border-right: 6px solid transparent;
  border-top: 6px solid #333;
}

.input-disabled {
  opacity: 0.6;
  pointer-events: none;
}

.preview-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 14px;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
  flex-shrink: 0;
}

.preview-header-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.preview-header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.preview-container {
  flex: 1;
  position: relative;
  overflow: hidden;
  min-height: 0;
}

.preview-iframe {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border: none;
}

.preview-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
}

.preview-empty-content {
  text-align: center;
  color: #999;
}

.preview-empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 16px;
}

.preview-empty-content p {
  margin: 4px 0;
}

.preview-empty-hint {
  font-size: 13px;
  color: #bbb;
}

/* 部署成功弹窗 */
.deploy-modal-content {
  text-align: center;
  padding: 16px 0;
}

.deploy-success-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.deploy-title {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 8px;
}

.deploy-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 20px;
}

.deploy-url-box {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.deploy-url-input {
  flex: 1;
}

.copy-btn {
  flex-shrink: 0;
}

.deploy-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* Responsive */
@media (max-width: 768px) {
  .chat-body {
    flex-direction: column;
  }

  .chat-left {
    border-right: none;
    border-bottom: 1px solid #f0f0f0;
    max-height: 60vh;
  }

  .chat-right {
    min-height: 40vh;
  }

  .message-content {
    max-width: 85%;
  }
}
</style>
