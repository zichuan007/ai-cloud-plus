<template>
  <div
    class="app-layout"
    :class="{ 'sidebar-collapsed': appStore.sidebarCollapsed }"
  >
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-logo">
        <img src="/vite.svg" alt="Logo" class="logo-img" />
        <span v-show="!appStore.sidebarCollapsed" class="logo-text"
          >AI Cloud Plus</span
        >
      </div>
      <el-scrollbar>
        <el-menu
          :default-active="activeMenu"
          :collapse="appStore.sidebarCollapsed"
          :unique-opened="true"
          background-color="#ffffff"
          text-color="#595959"
          active-text-color="#1890ff"
          @select="handleMenuSelect"
        >
          <sidebar-item
            v-for="route in menuRoutes"
            :key="route.path"
            :item="route"
            base-path=""
          />
        </el-menu>
      </el-scrollbar>
    </aside>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 顶栏 -->
      <header class="app-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="appStore.toggleSidebar">
            <Fold v-if="!appStore.sidebarCollapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item
              v-for="item in breadcrumbs"
              :key="item.path"
              :to="item.path !== '/' ? item.path : undefined"
            >
              {{ item.meta?.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.avatar || undefined">
                {{ userStore.nickname?.charAt(0) || "U" }}
              </el-avatar>
              <span class="username">{{ userStore.nickname || "用户" }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout"
                  >退出登录</el-dropdown-item
                >
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 内容区 -->
      <main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <keep-alive :include="cachedViews">
              <component :is="Component" :key="route.name" />
            </keep-alive>
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";
import { useAppStore } from "@/stores/app";
import { Fold, Expand, ArrowDown } from "@element-plus/icons-vue";
import SidebarItem from "./components/SidebarItem.vue";
import { transformMenuToRoutes } from "@/utils/generateRoutes";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();
const appStore = useAppStore();

// 当前激活菜单
const activeMenu = computed(() => route.path);

// 面包屑
const breadcrumbs = computed(() =>
  route.matched.filter((item) => item.meta?.title),
);

// 菜单路由 - 使用 Store 中的动态菜单
const menuRoutes = computed(() => {
  // 将 MenuTree 转换为路由格式供侧边栏使用
  return transformMenuToRoutes(userStore.menus || []);
});

// 缓存视图
const cachedViews = computed(() => {
  return route.matched
    .filter((item) => item.meta?.keepAlive !== false)
    .map((item) => item.name as string);
});

// 下拉菜单命令
function handleCommand(command: string) {
  if (command === "logout") {
    userStore.logout();
  } else if (command === "profile") {
    // TODO: 跳转个人中心
  }
}

// 菜单点击处理
function handleMenuSelect(index: string) {
  if (route.path !== index) {
    router.push(index);
  }
}
</script>

<style scoped lang="scss">
@import "@/assets/styles/tokens.scss";

.app-layout {
  display: flex;
  height: 100vh;
  width: 100%;
  background: $color-bg-page;

  // ==================== 侧边栏 - Ant Design 浅色风格 ====================
  .sidebar {
    width: $sidebar-width;
    background: $color-bg-sidebar;
    transition: width $transition-slow;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    border-right: 1px solid $color-border-light;
    position: relative;
    z-index: 100;

    // Logo 区域
    .sidebar-logo {
      height: $header-height;
      display: flex;
      align-items: center;
      justify-content: flex-start;
      gap: $space-3;
      padding: 0 $space-5;
      border-bottom: 1px solid $color-border-light;
      background: $color-bg-card;
      cursor: pointer;

      .logo-img {
        width: 32px;
        height: 32px;
        transition: transform $transition-base;
      }

      .logo-text {
        color: $color-text-primary;
        font-size: $font-size-lg;
        font-weight: 600;
        white-space: nowrap;
      }
    }

    // 菜单样式 - Ant Design 风格
    :deep(.el-menu) {
      border-right: none !important;
      background: transparent !important;

      // 一级菜单项
      .el-menu-item {
        height: 44px;
        line-height: 44px;
        margin: 4px 8px;
        padding: 0 16px !important;
        border-radius: 8px;
        color: $color-text-regular;
        font-size: $font-size-base;
        transition: all $transition-fast;

        &:hover {
          background: rgba($color-primary, 0.06);
          color: $color-primary;
        }

        // 激活状态 - 更明显的高亮
        &.is-active {
          background: linear-gradient(
            135deg,
            rgba($color-primary, 0.15) 0%,
            rgba($color-primary, 0.08) 100%
          ) !important;
          color: $color-primary !important;
          font-weight: 600;
          position: relative;

          // 左侧指示条
          &::before {
            content: "";
            position: absolute;
            left: 0;
            top: 50%;
            transform: translateY(-50%);
            width: 4px;
            height: 24px;
            background: $color-primary;
            border-radius: 0 4px 4px 0;
          }

          .el-icon {
            color: $color-primary;
          }
        }

        .el-icon {
          font-size: 17px;
          margin-right: $space-3;
          vertical-align: middle;
        }
      }

      // 子菜单标题
      .el-sub-menu__title {
        height: 44px;
        line-height: 44px;
        margin: 4px 8px;
        padding: 0 16px !important;
        border-radius: 8px;
        color: $color-text-regular;
        font-size: $font-size-base;
        transition: all $transition-fast;

        &:hover {
          background: rgba($color-primary, 0.06);
          color: $color-primary;
        }

        .el-icon {
          font-size: 17px;
          margin-right: $space-3;
          vertical-align: middle;
        }
      }

      // 子菜单
      .el-sub-menu {
        // 展开的子菜单标题
        &.is-opened > .el-sub-menu__title {
          color: $color-text-primary;
          font-weight: 600;
          background: rgba($color-primary, 0.04) !important;
        }

        // 子菜单容器
        .el-menu {
          background: rgba(0, 0, 0, 0.02) !important;

          // 子菜单项
          .el-menu-item {
            height: 40px;
            line-height: 40px;
            margin: 2px 8px;
            padding: 0 16px !important;
            border-radius: 6px;
            min-width: auto;

            &:hover {
              background: rgba($color-primary, 0.06);
              color: $color-primary;
            }

            // 子菜单激活状态
            &.is-active {
              background: linear-gradient(
                135deg,
                rgba($color-primary, 0.15) 0%,
                rgba($color-primary, 0.08) 100%
              ) !important;
              color: $color-primary !important;
              font-weight: 600;
              position: relative;

              &::before {
                content: "";
                position: absolute;
                left: 0;
                top: 50%;
                transform: translateY(-50%);
                width: 3px;
                height: 18px;
                background: $color-primary;
                border-radius: 0 3px 3px 0;
              }
            }
          }
        }
      }

      // 收起状态
      &.el-menu--collapse {
        .el-menu-item,
        .el-sub-menu__title {
          padding-left: 0 !important;
          text-align: center;

          span {
            display: none;
          }

          .el-icon {
            margin-right: 0;
          }
        }
      }
    }

    // 滚动条
    :deep(.el-scrollbar) {
      flex: 1;

      .el-scrollbar__wrap {
        overflow-x: hidden;
      }
    }
  }

  // ==================== 主内容区 ====================
  .main-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    min-width: 0;

    // ==================== 顶栏 ====================
    .app-header {
      height: $header-height;
      background: $color-bg-card;
      border-bottom: 1px solid $color-border-light;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 $space-6;
      position: relative;
      z-index: 90;

      .header-left {
        display: flex;
        align-items: center;
        gap: $space-4;

        .collapse-btn {
          width: 40px;
          height: 40px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 18px;
          cursor: pointer;
          color: $color-text-secondary;
          border-radius: $radius-sm;
          transition: all $transition-fast;

          &:hover {
            color: $color-primary;
            background: $color-bg-sidebar-hover;
          }
        }

        :deep(.el-breadcrumb) {
          font-size: $font-size-base;

          .el-breadcrumb__item {
            .el-breadcrumb__inner {
              color: $color-text-secondary;
              font-weight: 400;

              &:hover {
                color: $color-primary;
              }
            }

            &:last-child .el-breadcrumb__inner {
              color: $color-text-primary;
              font-weight: 500;
            }
          }

          .el-breadcrumb__separator {
            color: $color-text-placeholder;
          }
        }
      }

      .header-right {
        display: flex;
        align-items: center;
        gap: $space-4;

        .user-info {
          display: flex;
          align-items: center;
          gap: $space-2;
          cursor: pointer;
          padding: $space-2 $space-3;
          border-radius: $radius-sm;
          transition: all $transition-fast;

          &:hover {
            background: $color-bg-hover;
          }

          .el-avatar {
            background: $color-primary;
            font-weight: 500;
            font-size: $font-size-sm;
          }

          .username {
            color: $color-text-primary;
            font-size: $font-size-base;
            max-width: 100px;
            @include text-ellipsis;
          }

          .el-icon {
            color: $color-text-secondary;
          }
        }
      }
    }

    // ==================== 内容区 ====================
    .app-main {
      flex: 1;
      padding: $content-padding;
      background: $color-bg-page;
      overflow-y: auto;
      overflow-x: hidden;

      @include scrollbar;
    }
  }
}

// ==================== 侧边栏收起状态 ====================
.sidebar-collapsed {
  .sidebar {
    width: $sidebar-collapsed-width;

    .sidebar-logo {
      justify-content: center;
      padding: 0;

      .logo-text {
        display: none;
      }
    }
  }
}

// ==================== 页面切换动画 ====================
.fade-slide-enter-active {
  transition: all 0.35s cubic-bezier(0.16, 1, 0.3, 1);
}

.fade-slide-leave-active {
  transition: all 0.25s cubic-bezier(0.4, 0, 1, 1);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(12px) scale(0.98);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-8px) scale(0.98);
}

// ==================== 响应式适配 ====================
@media (max-width: 768px) {
  .app-layout {
    .sidebar {
      position: fixed;
      left: 0;
      top: 0;
      bottom: 0;
      z-index: 1000;
      transform: translateX(-100%);
      transition: transform $transition-slow;

      &.is-mobile-open {
        transform: translateX(0);
      }
    }

    .main-container {
      .app-main {
        padding: $space-4;
      }
    }
  }
}
</style>
