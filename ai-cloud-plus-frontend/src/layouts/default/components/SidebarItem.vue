<template>
  <template v-if="menu.visible === 1 && menu.type !== 3">
    <!-- 没有子菜单 -->
    <template v-if="!menu.children?.length">
      <el-menu-item :index="fullPath">
        <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
        <template #title>{{ menu.name }}</template>
      </el-menu-item>
    </template>

    <!-- 有子菜单 -->
    <el-sub-menu v-else :index="fullPath">
      <template #title>
        <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
        <span>{{ menu.name }}</span>
      </template>
      <sidebar-item
        v-for="child in menu.children"
        :key="child.id"
        :menu="child"
        :parent-path="fullPath"
      />
    </el-sub-menu>
  </template>
</template>

<script setup lang="ts">
import { computed } from "vue";
import type { MenuTree } from "@/types";

const props = defineProps<{ menu: MenuTree; parentPath?: string }>();

// 计算完整路径：父路径 + 当前路径
const fullPath = computed(() => {
  const basePath = props.parentPath || "";
  const currentPath = props.menu.path || "";

  if (!currentPath) return basePath || "/";

  // 清理路径
  const cleanBase = basePath.replace(/\/$/, "");
  const cleanCurrent = currentPath.startsWith("/")
    ? currentPath
    : `/${currentPath}`;

  const result = `${cleanBase}${cleanCurrent}`;
  console.log("[SidebarItem] 菜单:", props.menu.name, "路径:", result);
  return result;
});
</script>
