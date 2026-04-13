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
            v-for="route in sidebarRoutes"
            :key="route.path"
            :item="route"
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
            <component :is="Component" />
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

// 侧边栏菜单路由
const sidebarRoutes = computed(() => {
  const routes = router.getRoutes();
  const layout = routes.find((r) => r.name === "BaseLayout");
  return layout?.children || [];
});

// 下拉菜单命令
function handleCommand(command: string) {
  if (command === "logout") {
    userStore.logout();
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

  .sidebar {
    width: $sidebar-width;
    background: $color-bg-sidebar;
    transition: width $transition-slow;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    border-right: 1px solid $color-border-light;

    .sidebar-logo {
      height: $header-height;
      display: flex;
      align-items: center;
      justify-content: flex-start;
      gap: $space-3;
      padding: 0 $space-5;
      border-bottom: 1px solid $color-border-light;
      background: $color-bg-card;

      .logo-img {
        width: 32px;
        height: 32px;
      }

      .logo-text {
        color: $color-text-primary;
        font-size: $font-size-lg;
        font-weight: 600;
        white-space: nowrap;
      }
    }

    :deep(.el-menu) {
      border-right: none;
      background: transparent;

      .el-menu-item {
        height: 44px;
        line-height: 44px;
        margin: 4px 8px;
        padding: 0 16px !important;
        border-radius: 8px;

        &:hover {
          background: rgba($color-primary, 0.06);
          color: $color-primary;
        }

        &.is-active {
          background: linear-gradient(
            135deg,
            rgba($color-primary, 0.15) 0%,
            rgba($color-primary, 0.08) 100%
          ) !important;
          color: $color-primary !important;
          font-weight: 600;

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
        }
      }

      .el-sub-menu__title {
        height: 44px;
        line-height: 44px;
        margin: 4px 8px;
        padding: 0 16px !important;
        border-radius: 8px;

        &:hover {
          background: rgba($color-primary, 0.06);
          color: $color-primary;
        }
      }

      .el-sub-menu.is-opened > .el-sub-menu__title {
        color: $color-text-primary;
        font-weight: 600;
        background: rgba($color-primary, 0.04) !important;
      }
    }

    :deep(.el-scrollbar) {
      flex: 1;
      .el-scrollbar__wrap {
        overflow-x: hidden;
      }
    }
  }

  .main-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .app-header {
      height: $header-height;
      background: $color-bg-card;
      border-bottom: 1px solid $color-border-light;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 $space-6;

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

          &:hover {
            color: $color-primary;
            background: $color-bg-hover;
          }
        }
      }

      .header-right {
        .user-info {
          display: flex;
          align-items: center;
          gap: $space-2;
          cursor: pointer;
          padding: $space-2 $space-3;
          border-radius: $radius-sm;

          &:hover {
            background: $color-bg-hover;
          }

          .el-avatar {
            background: $color-primary;
          }

          .username {
            color: $color-text-primary;
            max-width: 100px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }
      }
    }

    .app-main {
      flex: 1;
      padding: $content-padding;
      background: $color-bg-page;
      overflow-y: auto;
    }
  }
}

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

.fade-slide-enter-active {
  transition: all 0.3s ease;
}

.fade-slide-leave-active {
  transition: all 0.2s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
