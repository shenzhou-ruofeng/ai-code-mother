## 1. 核心设计体系
本项目采用 **Ant Design Vue** 作为基础 UI 组件库，并在此基础上定制了一套以 **“科技绿” (#00d4aa)** 为主色调的现代化、轻拟物（Glassmorphism）视觉风格。

### 1.1 色彩系统
- **主色调 (Primary):** `#00d4aa` (Teal/Green)，用于按钮、高亮文本、图标背景及交互反馈。
- **辅助色:** `#00b894` (深绿)，用于渐变过渡或悬停状态。
- **背景色:** `#eef1f5` (浅灰蓝)，配合动态网格背景营造空间感。
- **文本色:** `#1a1a2e` (深蓝黑) 用于标题，`#666`/`#999` 用于次要信息。
- **代码高亮:** 引入 `highlight.js` (github-dark 主题)，在深色背景 (`#1e1e2e`) 上展示 AI 生成的代码。

### 1.2 视觉特效
- **毛玻璃效果 (Glassmorphism):** 广泛使用 `backdrop-filter: blur()` 配合半透明背景 (`rgba(255, 255, 255, 0.78)`)，应用于顶部导航栏 (`GlobalHeader`)、底部栏 (`GlobalFooter`) 及登录卡片，增强层次感。
- **动态背景:** 
  - **网格动画:** 使用 CSS `linear-gradient` 绘制网格，并通过 `@keyframes` 实现无限平移 (`gridShift`)。
  - **鼠标跟随光晕:** 在首页 (`HomePage.vue`) 通过监听 `mousemove` 事件更新 CSS 变量，实现径向渐变光晕随鼠标移动的效果。
- **微交互:** 按钮和卡片普遍采用 `transition: all 0.25s` 或 `cubic-bezier` 缓动函数，提供平滑的悬停上浮 (`translateY`) 和阴影加深效果。

## 2. 样式架构与组织
项目采用 **Vue 3 Scoped CSS** 方案，未使用 Sass/Less 等预处理器，也未引入 Tailwind CSS。

### 2.1 文件组织
- **全局样式:** 极少，仅在 `App.vue` 中保留最小化重置。主要依赖 Ant Design 的全局样式 (`ant-design-vue/dist/reset.css`)。
- **组件样式:** 每个 `.vue` 文件内部使用 `<style scoped>` 模块化管理样式，避免全局污染。
- **布局样式:** `BasicLayout.vue` 定义了页面的整体骨架（Header-Content-Footer）及背景装饰层。

### 2.2 响应式策略
- **断点:** 主要针对移动端进行适配，常见断点为 `768px` 和 `480px`。
- **实现方式:** 使用 `@media (max-width: ...)` 媒体查询调整内边距、字体大小及网格列数 (`grid-template-columns`)。

## 3. 开发规范与约定
1. **组件库优先:** 优先使用 `ant-design-vue` 提供的组件（如 `a-button`, `a-input`, `a-layout`），仅在对默认样式有显著定制需求时编写自定义 CSS。
2. **Scoped 样式:** 所有页面和组件必须使用 `<style scoped>`，确保样式隔离。
3. **深度选择器:** 如需修改 Ant Design 组件内部样式，使用 `:deep()` 选择器（如 `.prompt-input :deep(.ant-input)`）。
4. **动画性能:** 复杂动画（如光晕、网格）应使用 `transform` 和 `opacity` 属性，并开启 `will-change` 或确保运行在合成层，以避免重排。
5. **代码块渲染:** AI 生成的代码片段需通过 `highlight.js` 进行语法高亮，并包裹在自定义的 `.code-block` 容器中，保持统一的深色主题风格。