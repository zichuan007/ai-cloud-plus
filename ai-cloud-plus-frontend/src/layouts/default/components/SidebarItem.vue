<template>
  <template v-if="!item.meta?.hidden">
    <!-- 没有子菜单的菜单项 -->
    <template v-if="!item.children || item.children.length === 0">
      <el-menu-item :index="resolvePath(item.path)">
        <el-icon v-if="item.meta?.icon">
          <component :is="item.meta.icon" />
        </el-icon>
        <template #title>{{ item.meta?.title }}</template>
      </el-menu-item>
    </template>

    <!-- 有子菜单 -->
    <el-sub-menu v-else :index="resolvePath(item.path)">
      <template #title>
        <el-icon v-if="item.meta?.icon">
          <component :is="item.meta.icon" />
        </el-icon>
        <span>{{ item.meta?.title }}</span>
      </template>
      <sidebar-item
        v-for="child in item.children"
        :key="child.path"
        :item="child"
        :base-path="resolvePath(item.path)"
      />
    </el-sub-menu>
  </template>
</template>

<script setup lang="ts">
import type { RouteRecordRaw } from "vue-router";

interface Props {
  item: RouteRecordRaw;
  basePath?: string;
}

const props = withDefaults(defineProps<Props>(), {
  basePath: "",
});

// 解析完整路径
function resolvePath(routePath: string): string {
  if (routePath.startsWith("/")) {
    return routePath;
  }

  if (!props.basePath || props.basePath === "/") {
    return "/" + routePath;
  }

  const base = props.basePath.endsWith("/")
    ? props.basePath.slice(0, -1)
    : props.basePath;

  return base + "/" + routePath;
}
</script>
