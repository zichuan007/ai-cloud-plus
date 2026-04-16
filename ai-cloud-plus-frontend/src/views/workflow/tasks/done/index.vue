<template>
  <div class="page-container">
    <el-card>
      <template #header><span>已办任务</span></template>
      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="taskName" label="任务名称" min-width="180" />
        <el-table-column prop="processName" label="流程名称" min-width="150" />
        <el-table-column prop="startUserName" label="发起人" width="120" />
        <el-table-column prop="createTime" label="处理时间" width="170" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button text type="primary" @click="handleDetail(row)"
              >详情</el-button
            >
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { getDoneTasks } from "@/api/workflow";
import type { TodoTaskVO } from "@/types";

const router = useRouter();
const loading = ref(false);
const tableData = ref<TodoTaskVO[]>([]);
const total = ref(0);
const queryParams = reactive({ current: 1, size: 10 });

onMounted(() => fetchData());

async function fetchData() {
  loading.value = true;
  try {
    const res = await getDoneTasks(queryParams);
    tableData.value = Array.isArray(res) ? res : (res as any).records || [];
    total.value = Array.isArray(res) ? res.length : (res as any).total || 0;
  } finally {
    loading.value = false;
  }
}

function handleDetail(row: TodoTaskVO) {
  router.push({
    path: "/workflow/instances/detail",
    query: { id: row.processInstanceId },
  });
}
</script>

<style scoped lang="scss">
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
