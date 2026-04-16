<template>
  <div class="page-container">
    <el-card class="card-container">
      <template #header>
        <div class="card-header">
          <span>流程版本对比</span>
          <div class="header-actions">
            <el-select
              v-model="compareModel"
              placeholder="选择模型"
              style="width: 200px"
            >
              <el-option label="请假审批流程" value="leave_approval" />
              <el-option label="合同评审流程" value="contract_review" />
            </el-select>
            <el-select
              v-model="versionA"
              placeholder="版本 A"
              style="width: 120px"
            >
              <el-option label="V1.0" value="1" />
              <el-option label="V2.0" value="2" />
            </el-select>
            <span>VS</span>
            <el-select
              v-model="versionB"
              placeholder="版本 B"
              style="width: 120px"
            >
              <el-option label="V1.0" value="1" />
              <el-option label="V2.0" value="2" />
            </el-select>
            <el-button type="primary" @click="handleCompare">对比</el-button>
          </div>
        </div>
      </template>

      <el-row :gutter="24">
        <el-col :span="12">
          <el-card class="version-card">
            <template #header>
              <div class="version-header">
                <span>版本 A (V{{ versionA }}.0)</span>
                <el-tag type="info"
                  >{{ diffStats.addedA }} 新增 /
                  {{ diffStats.removedA }} 删除</el-tag
                >
              </div>
            </template>
            <div ref="viewerARef" class="bpmn-viewer" />
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="version-card">
            <template #header>
              <div class="version-header">
                <span>版本 B (V{{ versionB }}.0)</span>
                <el-tag type="success"
                  >{{ diffStats.addedB }} 新增 /
                  {{ diffStats.removedB }} 删除</el-tag
                >
              </div>
            </template>
            <div ref="viewerBRef" class="bpmn-viewer" />
          </el-card>
        </el-col>
      </el-row>

      <el-card class="diff-table-card">
        <template #header><span>差异详情</span></template>
        <el-table :data="diffDetails" stripe border>
          <el-table-column
            prop="type"
            label="变更类型"
            width="100"
            align="center"
          >
            <template #default="{ row }">
              <el-tag
                :type="
                  row.type === '新增'
                    ? 'success'
                    : row.type === '删除'
                      ? 'danger'
                      : 'warning'
                "
              >
                {{ row.type }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="nodeId"
            label="节点 ID"
            min-width="150"
            align="center"
          />
          <el-table-column
            prop="nodeName"
            label="节点名称"
            min-width="150"
            align="center"
          />
          <el-table-column
            prop="nodeType"
            label="节点类型"
            width="120"
            align="center"
          />
          <el-table-column
            prop="description"
            label="变更说明"
            min-width="200"
            align="center"
          />
        </el-table>
      </el-card>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { ElMessage } from "element-plus";

const compareModel = ref("leave_approval");
const versionA = ref("1");
const versionB = ref("2");

const viewerARef = ref<HTMLElement>();
const viewerBRef = ref<HTMLElement>();

const diffStats = reactive({
  addedA: 0,
  removedA: 0,
  addedB: 0,
  removedB: 0,
});

const diffDetails = ref([
  {
    type: "新增",
    nodeId: "Task_3",
    nodeName: "HR 备案",
    nodeType: "UserTask",
    description: "新增 HR 备案节点",
  },
  {
    type: "删除",
    nodeId: "Task_2",
    nodeName: "部门经理审批",
    nodeType: "UserTask",
    description: "移除部门经理审批节点",
  },
  {
    type: "修改",
    nodeId: "Task_1",
    nodeName: "直接主管审批",
    nodeType: "UserTask",
    description: "审批人从部门经理改为直接主管",
  },
]);

onMounted(() => {
  handleCompare();
});

async function handleCompare() {
  if (!compareModel.value || !versionA.value || !versionB.value) {
    ElMessage.warning("请选择模型和版本");
    return;
  }

  loading.value = true;
  try {
    // 获取两个版本的 BPMN XML
    const [resA, resB] = await Promise.all([
      getModelXml(`${compareModel.value}_v${versionA.value}`),
      getModelXml(`${compareModel.value}_v${versionB.value}`),
    ]);

    const xmlA = resA.data || "";
    const xmlB = resB.data || "";

    // 渲染 BPMN 视图
    if (viewerA.value) {
      await viewerA.value.importXML(xmlA);
      viewerA.value.get("canvas").zoom("fit-viewport");
    }
    if (viewerB.value) {
      await viewerB.value.importXML(xmlB);
      viewerB.value.get("canvas").zoom("fit-viewport");
    }

    // 计算差异
    const diffA = xmlA.split("\n").length;
    const diffB = xmlB.split("\n").length;
    diffStats.addedA = 0;
    diffStats.removedA = diffA > diffB ? diffA - diffB : 0;
    diffStats.addedB = diffB > diffA ? diffB - diffA : 0;
    diffStats.removedB = 0;

    ElMessage.success("版本对比完成");
  } catch (error: any) {
    ElMessage.error("版本对比失败: " + error.message);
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

  .header-actions {
    display: flex;
    align-items: center;
    gap: 12px;
  }
}

.version-card {
  margin-bottom: 24px;

  .version-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .bpmn-viewer {
    height: 400px;
    border: 1px solid #e8e8e8;
    border-radius: 8px;
  }
}

.diff-table-card {
  margin-top: 24px;
}
</style>
