<template>
  <div class="page-container">
    <el-card>
      <template #header><span>操作日志</span></template>
      <el-table :data="[]" stripe>
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="action" label="操作类型" width="120" />
        <el-table-column prop="result" label="结果" width="100" />
        <el-table-column prop="ip" label="IP 地址" width="140" />
        <el-table-column prop="duration" label="耗时 (ms)" width="100" />
        <el-table-column prop="createTime" label="操作时间" width="170" />
        <el-table-column label="操作" width="100">
          <template #default>
            <el-button text type="primary">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty description="暂无数据" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
// TODO: 实现操作日志功能
</script>
