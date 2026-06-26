<script setup lang="ts">
import {computed} from 'vue'
import { useRouter, useRoute } from 'vue-router'
import type { MenuProps } from 'ant-design-vue'
import logoSrc from '@/assets/ai-image.png'
import {useLoginUserStore} from "@/stores/loginUser.ts";
import {LogoutOutlined} from '@ant-design/icons-vue'
import {userLogout} from "@/api/userController.ts";
import {message} from "ant-design-vue";

// 用户注销
const doLogout = async () => {
  const res = await userLogout();
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({
      userName: '未登录',
    })
    message.success('退出登录成功')
    await router.push('/user/login')
  } else {
    message.error('退出登录失败，' + res.data.message)
  }
}

//获取登录用户状态
const loginUserStore = useLoginUserStore();
export interface HeaderMenuItem {
  key: string
  label: string
  path: string
}

const props = defineProps<{
  title: string
  menuItems: HeaderMenuItem[]
}>()

const router = useRouter()
const route = useRoute()

const selectedKeys = computed(() => {
  const currentItem = props.menuItems.find((item) => item.path === route.path)
  return currentItem ? [currentItem.key] : []
})

// const antMenuItems = computed<MenuProps['items']>(() =>
//   props.menuItems.map((item) => ({
//     key: item.key,
//     label: item.label,
//   }))
// )



// 菜单配置项
const originItems = [
  {
    key: '/',
    label: '主页',
    title: '主页',
  },
  {
    key: '/admin/appManage',
    label: '应用管理',
    title: '应用管理',
  },
  {
    key: '/admin/userManage',
    label: '用户管理',
    title: '用户管理',
  },
  {
    key: '/about',
    label: '关于',
    title: '关于我们',
  },
]

// 过滤菜单项
const filterMenus = (menus = [] as MenuProps['items']) => {
  return menus?.filter((menu) => {
    const menuKey = menu?.key as string
    if (menuKey?.startsWith('/admin')) {
      const loginUser = loginUserStore.loginUser
      if (!loginUser || loginUser.userRole !== 'admin') {
        return false
      }
    }
    return true
  })
}

// 展示在菜单的路由数组
const antMenuItems = computed<MenuProps['items']>(() => filterMenus(originItems))


function handleMenuClick({ key }: { key: string }) {
  // originItems 的 key 就是路由路径，直接跳转
  router.push(key)
}
</script>

<template>
  <a-layout-header class="global-header">
    <div class="header-inner">
      <!-- Left: Logo + Title -->
      <div class="header-left">
        <router-link to="/" class="logo-link">
          <img :src="logoSrc" alt="logo" class="logo-img" />
          <span class="app-title">{{ title }}</span>
        </router-link>
      </div>

      <!-- Center: Navigation Menu -->
      <a-menu
        class="header-menu"
        mode="horizontal"
        :selected-keys="selectedKeys"
        :items="antMenuItems"
        @click="handleMenuClick"
      />

      <!-- Right: Login Button -->
      <div class="header-right">
        <div v-if="loginUserStore.loginUser.id">
          <a-dropdown>
           <a-space>
              <a-avatar :src="loginUserStore.loginUser.userAvatar" />
              {{ loginUserStore.loginUser.userName ?? '无名' }}
            </a-space>
            <template #overlay>
              <a-menu>
              <a-menu-item @click="doLogout">
                <LogoutOutlined />
                退出登录
              </a-menu-item>
            </a-menu>
       </template>
          </a-dropdown>
      </div>

      </div>
    </div>
  </a-layout-header>
</template>

<style scoped>
.global-header {
  background: rgba(255, 255, 255, 0.78);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.06);
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
  line-height: 64px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.5);
}

.header-inner {
  display: flex;
  align-items: center;
  max-width: 1400px;
  margin: 0 auto;
}

.header-left {
  flex-shrink: 0;
}

.logo-link {
  display: flex;
  align-items: center;
  text-decoration: none;
  color: inherit;
}

.logo-img {
  width: 32px;
  height: 32px;
  margin-right: 8px;
}

.app-title {
  font-size: 18px;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.85);
  white-space: nowrap;
}

.header-menu {
  flex: 1;
  border-bottom: none;
  margin-left: 32px;
  background: transparent;
  line-height: 64px;
}

.header-right {
  flex-shrink: 0;
  margin-left: auto;
}

/* Responsive: stack on small screens */
@media (max-width: 768px) {
  .global-header {
    padding: 0 20px;
  }

  .app-title {
    font-size: 16px;
  }

  .header-menu {
    margin-left: 12px;
  }

  .logo-img {
    width: 28px;
    height: 28px;
  }
}
</style>
