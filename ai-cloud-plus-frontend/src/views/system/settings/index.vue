<template>
  <div class="page-container">
    <el-card>
      <template #header><span>系统配置</span></template>
      <el-tabs>
        <el-tab-pane label="基础配置">
          <el-form label-width="120px" style="max-width: 600px">
            <el-form-item label="系统名称">
              <el-input value="AI Cloud Plus" />
            </el-form-item>
            <el-form-item label="系统版本">
              <el-input value="v1.0.0" disabled />
            </el-form-item>
            <el-form-item label="登录超时 (分钟)">
              <el-input-number :model-value="30" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="邮件配置">
          <el-empty description="暂无配置" />
        </el-tab-pane>
        <el-tab-pane label="短信配置">
          <el-empty description="暂无配置" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
// TODO: 实现系统配置功能
</script>
