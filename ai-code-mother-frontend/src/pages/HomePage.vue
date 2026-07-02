<script setup lang="ts">
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { addApp } from '@/api/appController'
import { listMyAppVoByPage, listGoodAppVoByPage } from '@/api/appController'
import { useLoginUserStore } from '@/stores/loginUser'
import AppCard from '@/components/AppCard.vue'
import { usePagedFetch } from '@/composables/usePagedFetch'

const router = useRouter()
const loginUserStore = useLoginUserStore()

// 提示词输入
const promptText = ref('')

// 打字动画 - 轮流展示提示语
const placeholderPrompts = [
  '帮我创建个人博客网站',
  '帮我创建一个产品原型，用于......',
  '帮我创建一个数据分析看板，用于分析.....',
  '帮我创建一个有趣的小游戏，游戏玩法是......',
  '帮我创建一个活动宣传页面，活动规则是......',
]
const typingText = ref('')
const currentPromptIndex = ref(0)
const currentCharIndex = ref(0)
const typingTimer = ref<ReturnType<typeof setTimeout> | null>(null)
const cycleTimer = ref<ReturnType<typeof setTimeout> | null>(null)

// 启动打字动画
const startTyping = () => {
  const currentPrompt = placeholderPrompts[currentPromptIndex.value]
  // 逐字打出
  if (currentCharIndex.value <= currentPrompt.length) {
    typingText.value = currentPrompt.slice(0, currentCharIndex.value)
    currentCharIndex.value++
    typingTimer.value = setTimeout(startTyping, 100)
  } else {
    // 打完后等待 5 秒再换下一条
    cycleTimer.value = setTimeout(() => {
      currentPromptIndex.value = (currentPromptIndex.value + 1) % placeholderPrompts.length
      currentCharIndex.value = 0
      typingText.value = ''
      startTyping()
    }, 5000)
  }
}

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

// 快捷提示词（简称展示，点击填入完整内容）
const quickPrompts = [
  { label: '创建企业官网', content: '帮我创建一个企业官网，主色调深蓝，包含首页、产品介绍、关于我们、联系方式四个模块，首页要有轮播Banner和数据统计展示，整体风格专业大气' },
  { label: '创建摄影作品集', content: '帮我创建一个个人摄影作品展示网站，采用瀑布流布局，支持图片分类筛选和灯箱放大查看，深色主题背景让照片更突出，页面加载时要有优雅的淡入动画效果' },
  { label: '创建餐厅点餐页', content: '帮我创建一个餐厅在线点餐页面，左侧展示菜单分类，右侧为菜品列表，每个菜品有图片、价格和加购按钮，支持购物车功能和订单提交，整体配色温暖有食欲感' },
  { label: '创建简历生成器', content: '帮我创建一个在线简历生成工具，用户可以填写个人信息、教育经历、工作经历和技能标签，实时预览简历效果，支持导出为PDF，提供多种简历模板风格可选' },
]
const handleQuickPrompt = (prompt: { label: string; content: string }) => {
  promptText.value = prompt.content
}

// 我的应用
const {
  data: myApps,
  total: myTotal,
  searchParams: mySearchParams,
  pagination: myPagination,
  fetchData: fetchMyApps,
  onPageChange: onMyPageChange,
} = usePagedFetch<API.AppVO, API.AppQueryRequest>(listMyAppVoByPage, { pageNum: 1, pageSize: 9 }, {
  errorMsg: '获取我的应用失败',
  showTotal: (total: number) => `共 ${total} 个应用`,
})

// 精选应用
const {
  data: goodApps,
  total: goodTotal,
  searchParams: goodSearchParams,
  pagination: goodPagination,
  fetchData: fetchGoodApps,
  onPageChange: onGoodPageChange,
} = usePagedFetch<API.AppVO, API.AppQueryRequest>(listGoodAppVoByPage, { pageNum: 1, pageSize: 9 }, {
  errorMsg: '获取精选应用失败',
  showTotal: (total: number) => `共 ${total} 个应用`,
})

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

// AppCard 导航事件
const handleCardGoChat = (appId: string | number, viewMode: boolean, readonly: boolean) => {
  goToChat(appId, viewMode, readonly)
}

// 鼠标跟随背景光效
const mouseX = ref(50)
const mouseY = ref(30)
const onMouseMove = (e: MouseEvent) => {
  mouseX.value = (e.clientX / window.innerWidth) * 100
  mouseY.value = (e.clientY / window.innerHeight) * 100
}

onMounted(() => {
  startTyping()
  fetchMyApps()
  fetchGoodApps()
  window.addEventListener('mousemove', onMouseMove)
})

onUnmounted(() => {
  if (typingTimer.value) clearTimeout(typingTimer.value)
  if (cycleTimer.value) clearTimeout(cycleTimer.value)
  window.removeEventListener('mousemove', onMouseMove)
})
</script>

<template>
  <div class="home-page">
    <!-- 科技感渐变背景 -->
    <div class="tech-gradient-bg" />
    <!-- 鼠标跟随光效背景 -->
    <div
      class="mouse-glow"
      :style="{ background: `radial-gradient(circle 500px at ${mouseX}% ${mouseY}%, rgba(99, 102, 241, 0.12) 0%, rgba(0, 212, 170, 0.06) 40%, transparent 70%)` }"
    />

    <!-- 标题区域 -->
    <div class="hero-section">
      <h1 class="site-title">AI 应用生成平台</h1>
      <p class="site-subtitle">一句话轻松创建网站应用</p>
    </div>

    <!-- 提示词输入区域 -->
    <div class="prompt-section">
      <div class="prompt-input-wrapper">
        <a-textarea
          v-model:value="promptText"
          class="prompt-input"
          :rows="3"
          :placeholder="typingText"
          :auto-size="{ minRows: 3, maxRows: 6 }"
          @press-enter="doCreateApp"
        />
        <div class="prompt-actions">
          <div />
          <a-button type="primary" shape="circle" size="large" class="send-btn" @click="doCreateApp">
            <template #icon>↑</template>
          </a-button>
        </div>
      </div>

      <!-- 快捷提示词 -->
      <div class="quick-prompts">
        <a-button
          v-for="(prompt, index) in quickPrompts"
          :key="index"
          class="quick-prompt-btn"
          @click="handleQuickPrompt(prompt)"
        >
          {{ prompt.label }}
        </a-button>
      </div>
    </div>

    <!-- 我的应用 -->
    <div v-if="loginUserStore.loginUser.id" class="apps-section">
      <h2 class="section-title">我的作品</h2>
      <div v-if="myApps.length > 0" class="app-cards">
        <AppCard
          v-for="app in myApps"
          :key="app.id"
          :app="app"
          @go-chat="handleCardGoChat"
        />
      </div>
      <a-empty v-else description="暂无应用，快去创建一个吧" />
      <div v-if="myTotal > 9" class="pagination-wrapper">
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
        <AppCard
          v-for="app in goodApps"
          :key="app.id"
          :app="app"
          :readonly="app.userId !== loginUserStore.loginUser.id"
          placeholder-icon="🐱"
          @go-chat="handleCardGoChat"
        />
      </div>
      <a-empty v-else description="暂无精选应用" />
      <div v-if="goodTotal > 9" class="pagination-wrapper">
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
  width: 100%;
  position: relative;
  min-height: calc(100vh - 64px);
  overflow-x: hidden;
  padding-bottom: 40px;
}

/* 科技感渐变背景 - 全宽 */
.tech-gradient-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  background:
    radial-gradient(ellipse at 20% 20%, rgba(99, 102, 241, 0.15) 0%, transparent 50%),
    radial-gradient(ellipse at 80% 10%, rgba(0, 212, 170, 0.12) 0%, transparent 50%),
    radial-gradient(ellipse at 50% 60%, rgba(59, 130, 246, 0.08) 0%, transparent 60%),
    radial-gradient(ellipse at 80% 90%, rgba(99, 102, 241, 0.10) 0%, transparent 50%),
    radial-gradient(ellipse at 20% 80%, rgba(0, 180, 148, 0.08) 0%, transparent 50%),
    linear-gradient(180deg, #f8faff 0%, #f0f4ff 30%, #f5faf9 70%, #f8fbff 100%);
}

/* 鼠标跟随光效 */
.mouse-glow {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
  transition: background 0.15s ease-out;
}

.home-page > *:not(.tech-gradient-bg):not(.mouse-glow) {
  position: relative;
  z-index: 2;
}

/* Hero Section */
.hero-section {
  text-align: center;
  padding-top: 72px;
  margin-bottom: 36px;
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.site-title {
  font-size: 48px;
  font-weight: 800;
  margin: 0 0 14px;
  letter-spacing: -0.5px;
  background: linear-gradient(135deg, #1a1a2e 0%, #333 50%, #00b894 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.site-subtitle {
  font-size: 18px;
  color: #64748b;
  margin: 0;
  font-weight: 400;
}

/* Prompt Section */
.prompt-section {
  margin-bottom: 48px;
  animation: fadeInUp 0.6s ease-out 0.15s both;
  max-width: 720px;
  margin-left: auto;
  margin-right: auto;
  padding: 0 24px;
}

.prompt-input-wrapper {
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: none;
  border-radius: 20px;
  padding: 20px;
  box-shadow:
    0 4px 24px rgba(0, 0, 0, 0.06),
    0 1px 2px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  transition: all 0.3s;
}

.prompt-input-wrapper:focus-within {
  box-shadow:
    0 8px 40px rgba(99, 102, 241, 0.12),
    0 2px 4px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  background: rgba(255, 255, 255, 0.92);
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

.prompt-input :deep(.ant-input::placeholder) {
  color: #94a3b8;
}

.prompt-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
}

.send-btn {
  background: linear-gradient(135deg, #6366f1 0%, #00d4aa 100%);
  border: none;
  width: 40px;
  height: 40px;
  box-shadow: 0 2px 12px rgba(99, 102, 241, 0.3);
  transition: all 0.25s;
}

.send-btn:hover {
  box-shadow: 0 4px 20px rgba(99, 102, 241, 0.45);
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
  border: 1px solid rgba(99, 102, 241, 0.15);
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(10px);
  color: #475569;
  padding: 8px 20px;
  font-size: 14px;
  transition: all 0.25s;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.quick-prompt-btn:hover {
  border-color: #6366f1;
  color: #6366f1;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 2px 12px rgba(99, 102, 241, 0.12);
  transform: translateY(-1px);
}

/* Apps Section */
.apps-section {
  margin-bottom: 40px;
  padding: 0 24px;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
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
  background: linear-gradient(180deg, #6366f1 0%, #00d4aa 100%);
  border-radius: 2px;
}

.app-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

/* Pagination */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

/* Responsive */
@media (max-width: 768px) {
  .hero-section {
    padding-top: 40px;
  }

  .site-title {
    font-size: 32px;
  }

  .prompt-section {
    max-width: 100%;
  }

  .app-cards {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
}

@media (max-width: 480px) {
  .app-cards {
    grid-template-columns: 1fr;
  }
}
</style>
