<template>
  <template v-if="menu.visible === 1 && menu.type !== 3">
    <!-- 没有子菜单 -->
    <template v-if="!menu.children?.length">
      <el-menu-item :index="resolvePath(menu.path)">
        <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
        <template #title>{{ menu.name }}</template>
      </el-menu-item>
    </template>

    <!-- 有子菜单 -->
    <el-sub-menu v-else :index="resolvePath(menu.path)">
      <template #title>
        <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
        <span>{{ menu.name }}</span>
      </template>
      <sidebar-item
        v-for="child in menu.children"
        :key="child.id"
        :menu="child"
      />
    </el-sub-menu>
  </template>
</template>

<script setup lang="ts">
import type { MenuTree } from "@/types";

const props = defineProps<{ menu: MenuTree }>();

function resolvePath(routePath?: string): string {
  if (!routePath) return "";
  return routePath.startsWith("/") ? routePath : `/${routePath}`;
}
</script>
