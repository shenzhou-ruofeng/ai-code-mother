<script setup lang="ts">
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { addApp } from '@/api/appController'
import { listMyAppVoByPage, listGoodAppVoByPage } from '@/api/appController'
import { useLoginUserStore } from '@/stores/loginUser'

const router = useRouter()
const loginUserStore = useLoginUserStore()

// 提示词输入
const promptText = ref('')

// 创建应用
const doCreateApp = async () => {
  if (!promptText.value.trim()) {
    message.warning('请输入提示词')
    return
  }
  const res = await addApp({
    appName: promptText.value.trim().slice(0, 20),
    initPrompt: promptText.value.trim(),
    codeGenType: 'NoCode',
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('应用创建成功')
    router.push(`/app/${res.data.data}/chat`)
  } else {
    message.error('创建应用失败，' + res.data.message)
  }
}

// 快捷提示词
const quickPrompts = ['波普风电商页面', '企业网站', '电商运营后台', '暗黑话题社区']
const handleQuickPrompt = (text: string) => {
  promptText.value = text
}

// 我的应用
const myApps = ref<API.AppVO[]>([])
const myTotal = ref(0)
const mySearchParams = reactive<API.AppQueryRequest>({
  pageNum: 1,
  pageSize: 20,
})

const fetchMyApps = async () => {
  const res = await listMyAppVoByPage({ ...mySearchParams })
  if (res.data.code === 0 && res.data.data) {
    myApps.value = res.data.data.records ?? []
    myTotal.value = res.data.data.totalRow ?? 0
  }
}

const myPagination = computed(() => ({
  current: mySearchParams.pageNum ?? 1,
  pageSize: mySearchParams.pageSize ?? 20,
  total: myTotal.value,
  showSizeChanger: false,
  showTotal: (total: number) => `共 ${total} 个应用`,
}))

const onMyPageChange = (page: number, pageSize: number) => {
  mySearchParams.pageNum = page
  mySearchParams.pageSize = pageSize
  fetchMyApps()
}

// 精选应用
const goodApps = ref<API.AppVO[]>([])
const goodTotal = ref(0)
const goodSearchParams = reactive<API.AppQueryRequest>({
  pageNum: 1,
  pageSize: 20,
})

const fetchGoodApps = async () => {
  const res = await listGoodAppVoByPage({ ...goodSearchParams })
  if (res.data.code === 0 && res.data.data) {
    goodApps.value = res.data.data.records ?? []
    goodTotal.value = res.data.data.totalRow ?? 0
  }
}

const goodPagination = computed(() => ({
  current: goodSearchParams.pageNum ?? 1,
  pageSize: goodSearchParams.pageSize ?? 20,
  total: goodTotal.value,
  showSizeChanger: false,
  showTotal: (total: number) => `共 ${total} 个应用`,
}))

const onGoodPageChange = (page: number, pageSize: number) => {
  goodSearchParams.pageNum = page
  goodSearchParams.pageSize = pageSize
  fetchGoodApps()
}

// 跳转到应用对话
const goToChat = (appId: string | number, viewMode = false, readonly = false) => {
  const query: Record<string, string> = {}
  if (viewMode) query.view = '1'
  if (readonly) query.readonly = '1'
  if (Object.keys(query).length > 0) {
    router.push({ path: `/app/${appId}/chat`, query })
  } else {
    router.push(`/app/${appId}/chat`)
  }
}

// 查看作品（打开部署链接）
const goToWork = (e: Event, app: API.AppVO) => {
  e.stopPropagation()
  if (app.deployKey) {
    window.open(`http://localhost:8123/api/static/${app.deployKey}/`, '_blank')
  } else {
    message.info('该应用尚未部署')
  }
}

// 获取相对时间
const getRelativeTime = (timeStr?: string) => {
  if (!timeStr) return ''
  const now = Date.now()
  const time = new Date(timeStr).getTime()
  const diff = now - time
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  if (diff < minute) return '刚刚'
  if (diff < hour) return `${Math.floor(diff / minute)} 分钟前`
  if (diff < day) return `${Math.floor(diff / hour)} 小时前`
  if (diff < 7 * day) return `${Math.floor(diff / day)} 天前`
  return `${Math.floor(diff / (30 * day))} 月前`
}

onMounted(() => {
  fetchMyApps()
  fetchGoodApps()
  // 监听鼠标移动，驱动背景光效
  window.addEventListener('mousemove', onMouseMove)
})

onUnmounted(() => {
  window.removeEventListener('mousemove', onMouseMove)
})

// 鼠标跟随背景光效
const mouseX = ref(50) // 百分比
const mouseY = ref(30) // 百分比
const onMouseMove = (e: MouseEvent) => {
  mouseX.value = (e.clientX / window.innerWidth) * 100
  mouseY.value = (e.clientY / window.innerHeight) * 100
}
</script>

<template>
  <div class="home-page">
    <!-- 鼠标跟随光效背景 -->
    <div
      class="mouse-glow"
      :style="{ background: `radial-gradient(circle 500px at ${mouseX}% ${mouseY}%, rgba(0, 212, 170, 0.10) 0%, rgba(0, 180, 148, 0.04) 40%, transparent 70%)` }"
    />
    <!-- 第二个光晕层，更柔和 -->
    <div
      class="mouse-glow mouse-glow-2"
      :style="{ background: `radial-gradient(circle 350px at ${mouseX}% ${mouseY}%, rgba(100, 120, 255, 0.06) 0%, transparent 60%)` }"
    />

    <!-- 标题区域 -->
    <div class="hero-section">
      <h1 class="site-title">
        一句话
        <span class="title-icon">🐱</span>
        呈所想
      </h1>
      <p class="site-subtitle">与 AI 对话轻松创建应用和网站</p>
    </div>

    <!-- 提示词输入区域 -->
    <div class="prompt-section">
      <div class="prompt-input-wrapper">
        <a-textarea
          v-model:value="promptText"
          class="prompt-input"
          :rows="3"
          placeholder="使用 NoCode 创建一个高效的小工具，帮我计算......"
          :auto-size="{ minRows: 3, maxRows: 6 }"
          @press-enter="doCreateApp"
        />
        <div class="prompt-actions">
          <div class="prompt-left-actions">
            <a-button class="action-btn" size="small">
              <template #icon>📎</template>
              上传
            </a-button>
            <a-button class="action-btn" size="small">
              <template #icon>✨</template>
              优化
            </a-button>
          </div>
          <a-button type="primary" shape="circle" size="large" class="send-btn" @click="doCreateApp">
            <template #icon>↑</template>
          </a-button>
        </div>
      </div>

      <!-- 快捷提示词 -->
      <div class="quick-prompts">
        <a-button
          v-for="prompt in quickPrompts"
          :key="prompt"
          class="quick-prompt-btn"
          @click="handleQuickPrompt(prompt)"
        >
          {{ prompt }}
        </a-button>
      </div>
    </div>

    <!-- 我的应用 -->
    <div v-if="loginUserStore.loginUser.id" class="apps-section">
      <h2 class="section-title">我的作品</h2>
      <div v-if="myApps.length > 0" class="app-cards">
        <div
          v-for="app in myApps"
          :key="app.id"
          class="app-card"
          @click="goToChat(app.id!)"
        >
          <div class="app-card-cover">
            <img v-if="app.cover" :src="app.cover" :alt="app.appName" />
            <div v-else class="app-card-placeholder">
              <span class="placeholder-icon"></span>
            </div>
            <!-- 悬浮操作按钮 -->
            <div class="app-card-overlay">
              <a-button type="primary" size="small" @click.stop="goToChat(app.id!, true)">查看对话</a-button>
              <a-button size="small" @click="goToWork($event, app)">查看作品</a-button>
            </div>
          </div>
          <div class="app-card-info">
            <h3 class="app-card-name">{{ app.appName || '未命名应用' }}</h3>
            <p class="app-card-time">创建于 {{ getRelativeTime(app.createTime) }}</p>
          </div>
        </div>
      </div>
      <a-empty v-else description="暂无应用，快去创建一个吧" />
      <div v-if="myTotal > 20" class="pagination-wrapper">
        <a-pagination
          v-bind="myPagination"
          @change="onMyPageChange"
        />
      </div>
    </div>

    <!-- 精选应用 -->
    <div class="apps-section">
      <h2 class="section-title">精选案例</h2>
      <div v-if="goodApps.length > 0" class="app-cards">
        <div
          v-for="app in goodApps"
          :key="app.id"
          class="app-card featured-card"
          @click="goToChat(app.id!)"
        >
          <div class="app-card-cover">
            <img v-if="app.cover" :src="app.cover" :alt="app.appName" />
            <div v-else class="app-card-placeholder">
              <span class="placeholder-icon">🐱</span>
            </div>
            <!-- 悬浮操作按钮 -->
            <div class="app-card-overlay">
              <a-button type="primary" size="small" @click.stop="goToChat(app.id!, true, true)">查看对话</a-button>
            </div>
          </div>
          <div class="app-card-info">
            <div class="featured-user">
              <a-avatar :size="24" :src="app.userVO?.userAvatar" />
              <span class="featured-user-name">{{ app.userVO?.userName || app.user?.userName || '匿名' }}</span>
              <a-tag v-if="app.userVO?.userRole === 'admin'" size="small" color="blue">官方</a-tag>
              <a-tag v-else size="small">用户应用</a-tag>
            </div>
            <h3 class="app-card-name">{{ app.appName || '未命名应用' }}</h3>
            <p class="app-card-type">{{ app.codeGenType || 'NoCode' }}</p>
          </div>
        </div>
      </div>
      <a-empty v-else description="暂无精选应用" />
      <div v-if="goodTotal > 20" class="pagination-wrapper">
        <a-pagination
          v-bind="goodPagination"
          @change="onGoodPageChange"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.home-page {
  max-width: 1360px;
  margin: 0 auto;
  padding: 32px 24px;
  position: relative;
  min-height: calc(100vh - 64px);
}

/* 鼠标跟随光效 */
.mouse-glow {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
  transition: background 0.15s ease-out;
}

.mouse-glow-2 {
  transition: background 0.3s ease-out;
}

.home-page > *:not(.mouse-glow):not(.mouse-glow-2) {
  position: relative;
  z-index: 1;
}

/* Hero Section */
.hero-section {
  text-align: center;
  margin-bottom: 32px;
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.site-title {
  font-size: 44px;
  font-weight: 800;
  color: #1a1a2e;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  letter-spacing: -0.5px;
}

.title-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 52px;
  height: 52px;
  background: linear-gradient(135deg, #00d4aa 0%, #00b894 100%);
  border-radius: 50%;
  font-size: 28px;
  box-shadow: 0 4px 16px rgba(0, 212, 170, 0.3);
  animation: iconPulse 3s ease-in-out infinite;
}

@keyframes iconPulse {
  0%, 100% { transform: scale(1); box-shadow: 0 4px 16px rgba(0, 212, 170, 0.3); }
  50% { transform: scale(1.06); box-shadow: 0 6px 24px rgba(0, 212, 170, 0.45); }
}

.site-subtitle {
  font-size: 18px;
  color: #888;
  margin: 0;
}

/* Prompt Section */
.prompt-section {
  margin-bottom: 40px;
  animation: fadeInUp 0.6s ease-out 0.15s both;
  max-width: 66%;
  margin-left: auto;
  margin-right: auto;
}

.prompt-input-wrapper {
  background: rgba(255, 255, 255, 0.85);
  border: 1px solid rgba(0, 212, 170, 0.12);
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
}

.prompt-input-wrapper:focus-within {
  box-shadow: 0 6px 28px rgba(0, 212, 170, 0.18);
  border-color: rgba(0, 212, 170, 0.35);
  background: #fff;
}

.prompt-input {
  border: none !important;
  box-shadow: none !important;
  font-size: 16px;
  resize: none;
  background: transparent !important;
}

.prompt-input :deep(.ant-input) {
  font-size: 16px;
  background: transparent;
}

.prompt-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
}

.prompt-left-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  border-radius: 20px;
  border: 1px solid #e8e8e8;
  color: #666;
  transition: all 0.25s;
}

.action-btn:hover {
  border-color: #00d4aa;
  color: #00d4aa;
}

.send-btn {
  background: linear-gradient(135deg, #00d4aa 0%, #00b894 100%);
  border: none;
  width: 40px;
  height: 40px;
  box-shadow: 0 2px 8px rgba(0, 212, 170, 0.3);
  transition: all 0.25s;
}

.send-btn:hover {
  background: linear-gradient(135deg, #00c49a 0%, #00a884 100%);
  box-shadow: 0 4px 14px rgba(0, 212, 170, 0.45);
  transform: translateY(-1px);
}

/* Quick Prompts */
.quick-prompts {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 20px;
  justify-content: center;
}

.quick-prompt-btn {
  border-radius: 20px;
  border: 1px solid #e8e8e8;
  background: rgba(255, 255, 255, 0.8);
  color: #333;
  padding: 8px 20px;
  transition: all 0.25s;
}

.quick-prompt-btn:hover {
  border-color: #00d4aa;
  color: #00d4aa;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 212, 170, 0.12);
  transform: translateY(-1px);
}

/* Apps Section */
.apps-section {
  margin-bottom: 40px;
  animation: fadeInUp 0.6s ease-out 0.3s both;
}

.section-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 20px;
  background: linear-gradient(180deg, #00d4aa 0%, #00b894 100%);
  border-radius: 2px;
}

.app-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.app-card {
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(0, 0, 0, 0.04);
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.app-card:hover {
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
  transform: translateY(-4px);
  border-color: rgba(0, 212, 170, 0.2);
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
  background: linear-gradient(135deg, #f0f4f8 0%, #e4e8ec 100%);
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

.app-card-overlay .ant-btn-primary {
  background: #00d4aa;
  border-color: #00d4aa;
}

.app-card-overlay .ant-btn:not(.ant-btn-primary) {
  background: #fff;
  border-color: #fff;
  color: #333;
}

.app-card-info {
  padding: 14px 16px;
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

.app-card-time {
  font-size: 13px;
  color: #999;
  margin: 0;
}

/* Featured Card */
.featured-card .app-card-info {
  padding-bottom: 12px;
}

.featured-user {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.featured-user-name {
  font-size: 13px;
  color: #666;
}

.app-card-type {
  font-size: 13px;
  color: #999;
  margin: 0;
}

/* Pagination */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

/* Responsive */
@media (max-width: 768px) {
  .home-page {
    padding: 20px 12px;
  }

  .prompt-section {
    max-width: 95%;
  }

  .site-title {
    font-size: 28px;
  }

  .title-icon {
    width: 36px;
    height: 36px;
    font-size: 20px;
  }

  .app-cards {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .app-card-cover {
    height: 120px;
  }
}

@media (max-width: 480px) {
  .app-cards {
    grid-template-columns: 1fr;
  }
}
</style>
