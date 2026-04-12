<template>
  <div class="page-container">
    <el-card class="card-container" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>流程引擎状态</span>
          <el-button
            :icon="Refresh"
            @click="fetchEngineStatus"
            :loading="loading"
          >
            刷新状态
          </el-button>
        </div>
      </template>

      <!-- 引擎基本信息 -->
      <el-descriptions :column="2" border class="engine-info">
        <el-descriptions-item label="引擎名称">
          {{ engineInfo.name || "Flowable Engine" }}
        </el-descriptions-item>
        <el-descriptions-item label="引擎版本">
          <el-tag type="success">{{ engineInfo.version || "6.8.0" }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="运行状态">
          <el-tag :type="engineStatus === 'RUNNING' ? 'success' : 'danger'">
            {{ engineStatus === "RUNNING" ? "运行中" : "已停止" }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="数据库类型">
          {{ engineInfo.databaseType || "MySQL" }}
        </el-descriptions-item>
        <el-descriptions-item label="历史级别">
          {{ engineInfo.historyLevel || "full" }}
        </el-descriptions-item>
        <el-descriptions-item label="异步执行器">
          <el-tag :type="engineInfo.asyncExecutor ? 'success' : 'info'">
            {{ engineInfo.asyncExecutor ? "已启用" : "已禁用" }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 统计卡片 -->
      <el-row :gutter="24" class="stat-row">
        <el-col :xs="24" :sm="12" :lg="6">
          <div class="stat-card">
            <div
              class="stat-icon"
              style="background: linear-gradient(135deg, #0284c7, #38bdf8)"
            >
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-value">{{ stats.processDefinitions }}</div>
            <div class="stat-label">流程定义</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :lg="6">
          <div class="stat-card">
            <div
              class="stat-icon"
              style="background: linear-gradient(135deg, #22c55e, #4ade80)"
            >
              <el-icon><VideoPlay /></el-icon>
            </div>
            <div class="stat-value">{{ stats.runningInstances }}</div>
            <div class="stat-label">运行中实例</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :lg="6">
          <div class="stat-card">
            <div
              class="stat-icon"
              style="background: linear-gradient(135deg, #f59e0b, #fbbf24)"
            >
              <el-icon><Tickets /></el-icon>
            </div>
            <div class="stat-value">{{ stats.pendingTasks }}</div>
            <div class="stat-label">待办任务</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :lg="6">
          <div class="stat-card">
            <div
              class="stat-icon"
              style="background: linear-gradient(135deg, #8b5cf6, #a78bfa)"
            >
              <el-icon><Finished /></el-icon>
            </div>
            <div class="stat-value">{{ stats.completedInstances }}</div>
            <div class="stat-label">已完成实例</div>
          </div>
        </el-col>
      </el-row>

      <!-- 最近部署记录 -->
      <el-card class="deployments-card">
        <template #header>
          <span>最近部署记录</span>
        </template>
        <el-table :data="recentDeployments" stripe border>
          <el-table-column
            prop="id"
            label="部署 ID"
            min-width="180"
            align="center"
          />
          <el-table-column
            prop="name"
            label="部署名称"
            min-width="150"
            align="center"
          />
          <el-table-column
            prop="deployTime"
            label="部署时间"
            width="180"
            align="center"
          />
          <el-table-column
            prop="resourceCount"
            label="资源数"
            width="100"
            align="center"
          />
        </el-table>
        <el-empty
          v-if="recentDeployments.length === 0"
          description="暂无部署记录"
        />
      </el-card>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import {
  Refresh,
  Document,
  VideoPlay,
  Tickets,
  Finished,
} from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import {
  getDefinitionList,
  getPendingCount,
  getMonitorStatistics,
} from "@/api/workflow";

const loading = ref(false);

const engineInfo = reactive({
  name: "Flowable Engine",
  version: "6.8.0",
  databaseType: "MySQL",
  historyLevel: "full",
  asyncExecutor: false,
});

const engineStatus = ref("RUNNING");

const stats = reactive({
  processDefinitions: 0,
  runningInstances: 0,
  pendingTasks: 0,
  completedInstances: 0,
});

const recentDeployments = ref<any[]>([]);

onMounted(() => {
  fetchEngineStatus();
});

async function fetchEngineStatus() {
  loading.value = true;
  try {
    // 获取流程定义列表
    const definitions = await getDefinitionList({});
    stats.processDefinitions = Array.isArray(definitions)
      ? definitions.length
      : 0;

    // 获取待办任务数量
    const pendingCount = await getPendingCount();
    stats.pendingTasks = pendingCount || 0;

    // 获取监控统计数据
    const monitorStats = await getMonitorStatistics();
    if (monitorStats) {
      stats.runningInstances = monitorStats.runningInstances || 0;
      stats.completedInstances = monitorStats.completedToday || 0;
    }

    // 获取最近部署记录（从流程定义中获取）
    if (Array.isArray(definitions)) {
      recentDeployments.value = definitions.slice(0, 5).map((def: any) => ({
        id: def.id,
        name: def.name,
        deployTime: def.deploymentTime || "-",
        resourceCount: 1,
      }));
    }
  } catch (error: any) {
    ElMessage.error(`获取引擎状态失败: ${error.message}`);
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.engine-info {
  margin-bottom: 24px;
}

.stat-row {
  margin-bottom: 24px;

  .stat-card {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    transition: all 0.3s;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }

    .stat-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 56px;
      height: 56px;
      border-radius: 12px;
      color: #fff;
      font-size: 24px;
    }

    .stat-value {
      font-size: 24px;
      font-weight: 600;
      color: #333;
    }

    .stat-label {
      font-size: 13px;
      color: #666;
    }
  }
}

.deployments-card {
  margin-top: 24px;
}
</style>
