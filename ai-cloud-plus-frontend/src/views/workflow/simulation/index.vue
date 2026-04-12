<template>
  <div class="page-container">
    <el-card class="card-container">
      <template #header>
        <div class="card-header">
          <span>流程模型模拟测试</span>
          <el-tag type="info">基于库中模型 XML 运行</el-tag>
        </div>
      </template>

      <div class="simulation-layout">
        <!-- 左侧：模型列表 -->
        <div class="model-list-panel">
          <div class="panel-header">
            <span>选择模型</span>
            <el-button
              :icon="Refresh"
              circle
              size="small"
              @click="fetchModels"
            />
          </div>
          <div class="model-list" v-loading="listLoading">
            <div
              v-for="model in modelList"
              :key="model.id"
              class="model-item"
              :class="{ active: selectedModel?.id === model.id }"
              @click="selectModel(model)"
            >
              <div class="model-info">
                <div class="model-name">{{ model.name }}</div>
                <div class="model-key">{{ model.key }}</div>
              </div>
              <el-tag
                size="small"
                :type="model.status === 1 ? 'success' : 'info'"
              >
                {{ model.status === 1 ? "已部署" : "草稿" }}
              </el-tag>
            </div>
            <el-empty
              v-if="modelList.length === 0 && !listLoading"
              description="暂无模型"
            />
          </div>
        </div>

        <!-- 右侧：模拟画布 -->
        <div class="simulation-canvas">
          <div v-if="!selectedModel" class="empty-state">
            <el-icon :size="64" color="#ccc"><VideoCamera /></el-icon>
            <p>请在左侧选择一个流程模型开始模拟</p>
          </div>
          <div v-else class="canvas-wrapper" v-loading="xmlLoading">
            <div class="canvas-header">
              <span>当前模拟：{{ selectedModel.name }}</span>
              <div class="canvas-actions">
                <el-tooltip content="点击左侧工具栏的模拟图标开启 Token 流转">
                  <el-tag type="success">模拟模式</el-tag>
                </el-tooltip>
              </div>
            </div>
            <BpmnViewer
              v-if="currentXml"
              :xml="currentXml"
              :enable-simulation="true"
              :show-controls="false"
            />
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { Refresh, VideoCamera } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import BpmnViewer from "@/components/bpmn/BpmnViewer.vue";
import { getModelList, getModelXml } from "@/api/workflow";

interface ModelItem {
  id: string;
  name: string;
  key: string;
  status: number;
}

const modelList = ref<ModelItem[]>([]);
const selectedModel = ref<ModelItem | null>(null);
const currentXml = ref("");
const listLoading = ref(false);
const xmlLoading = ref(false);

onMounted(() => {
  fetchModels();
});

async function fetchModels() {
  listLoading.value = true;
  try {
    const res = await getModelList({});
    modelList.value = Array.isArray(res) ? res : [];
  } catch (error: any) {
    ElMessage.error(`获取模型列表失败: ${error.message}`);
  } finally {
    listLoading.value = false;
  }
}

async function selectModel(model: ModelItem) {
  selectedModel.value = model;
  currentXml.value = ""; // 清空旧数据
  xmlLoading.value = true;

  try {
    const xml = await getModelXml(model.id);
    if (xml) {
      currentXml.value = xml;
    } else {
      ElMessage.warning("该模型暂无 XML 数据");
    }
  } catch (error: any) {
    ElMessage.error(`获取模型 XML 失败: ${error.message}`);
  } finally {
    xmlLoading.value = false;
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

.simulation-layout {
  display: flex;
  height: 70vh;
  gap: 16px;

  .model-list-panel {
    width: 300px;
    border: 1px solid #e8e8e8;
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    background: #fff;

    .panel-header {
      padding: 12px 16px;
      border-bottom: 1px solid #e8e8e8;
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: 500;
    }

    .model-list {
      flex: 1;
      overflow-y: auto;
      padding: 8px;

      .model-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px;
        margin-bottom: 8px;
        border-radius: 6px;
        cursor: pointer;
        transition: all 0.2s;
        border: 1px solid transparent;

        &:hover {
          background: #f5f7fa;
        }

        &.active {
          background: #e6f7ff;
          border-color: #1890ff;
        }

        .model-info {
          .model-name {
            font-size: 14px;
            font-weight: 500;
            color: #333;
            margin-bottom: 4px;
          }
          .model-key {
            font-size: 12px;
            color: #999;
          }
        }
      }
    }
  }

  .simulation-canvas {
    flex: 1;
    border: 1px solid #e8e8e8;
    border-radius: 8px;
    background: #fff;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .empty-state {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #999;

      p {
        margin-top: 16px;
        font-size: 14px;
      }
    }

    .canvas-wrapper {
      flex: 1;
      display: flex;
      flex-direction: column;

      .canvas-header {
        padding: 12px 16px;
        border-bottom: 1px solid #e8e8e8;
        display: flex;
        justify-content: space-between;
        align-items: center;
        background: #fafafa;

        .canvas-actions {
          display: flex;
          gap: 8px;
        }
      }
    }
  }
}
</style>
