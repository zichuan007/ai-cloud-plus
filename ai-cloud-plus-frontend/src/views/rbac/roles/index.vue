<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="角色名称">
          <el-input
            v-model="queryParams.roleName"
            placeholder="请输入角色名称"
            clearable
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择"
            clearable
          >
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-card>
      <template #header>
        <div class="card-header">
          <span>角色列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增角色
          </el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="roleName" label="角色名称" min-width="120" />
        <el-table-column prop="roleCode" label="角色编码" min-width="120" />
        <el-table-column label="数据权限" min-width="120">
          <template #default="{ row }">
            {{ dataScopeMap[row.dataScope] || "未知" }}
          </template>
        </el-table-column>
        <el-table-column prop="userCount" label="用户数" width="80" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? "正常" : "禁用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button text type="primary" @click="handleEdit(row)"
                >编辑</el-button
              >
              <el-button text type="warning" @click="handleAssignPerm(row)"
                >分配权限</el-button
              >
              <el-button text type="danger" @click="handleDelete(row)"
                >删除</el-button
              >
            </div>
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

    <!-- 角色表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      append-to-body
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input
            v-model="formData.roleCode"
            placeholder="请输入角色编码"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="数据权限" prop="dataScope">
          <el-select v-model="formData.dataScope" placeholder="请选择">
            <el-option label="全部数据" :value="1" />
            <el-option label="本部门及下级" :value="2" />
            <el-option label="本部门" :value="3" />
            <el-option label="仅本人" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, defineOptions } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import { ElMessage, ElMessageBox } from "element-plus";
import { Plus } from "@element-plus/icons-vue";
import {
  getRoleList,
  createRole,
  updateRole,
  deleteRole,
} from "@/api/rbac/role";
import type { RoleVO, RoleCreateDTO } from "@/types";

// 定义组件名称，用于 Keep-Alive 缓存
defineOptions({ name: "RbacRoles" });

const dataScopeMap: Record<number, string> = {
  1: "全部数据",
  2: "本部门及下级",
  3: "本部门",
  4: "仅本人",
};

const loading = ref(false);
const tableData = ref<RoleVO[]>([]);
const total = ref(0);
const dialogVisible = ref(false);
const isEdit = ref(false);

const queryParams = reactive({
  current: 1,
  size: 10,
  roleName: "",
  status: undefined as number | undefined,
});

const formData = reactive<RoleCreateDTO & { id?: number }>({
  roleName: "",
  roleCode: "",
  dataScope: 3,
  status: 1,
  remark: "",
});

const formRef = ref<FormInstance>();
const formRules: FormRules = {
  roleName: [{ required: true, message: "请输入角色名称", trigger: "blur" }],
  roleCode: [{ required: true, message: "请输入角色编码", trigger: "blur" }],
};

const dialogTitle = computed(() => (isEdit.value ? "编辑角色" : "新增角色"));

onMounted(() => fetchData());

async function fetchData() {
  loading.value = true;
  try {
    const res = await getRoleList(queryParams);
    tableData.value = res.records || [];
    total.value = res.total || 0;
  } catch (error) {
    console.error("[角色列表] 获取失败:", error);
  } finally {
    loading.value = false;
  }
}

function handleQuery() {
  queryParams.current = 1;
  fetchData();
}
function handleReset() {
  queryParams.roleName = "";
  queryParams.status = undefined;
  handleQuery();
}
function handleAdd() {
  isEdit.value = false;
  dialogVisible.value = true;
}
function handleEdit(row: RoleVO) {
  isEdit.value = true;
  Object.assign(formData, row);
  dialogVisible.value = true;
}

async function handleSubmit() {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    try {
      if (isEdit.value && formData.id) {
        await updateRole(formData.id, formData);
        ElMessage.success("更新成功");
      } else {
        await createRole(formData);
        ElMessage.success("创建成功");
      }
      dialogVisible.value = false;
      fetchData();
    } catch {
      /* ignore */
    }
  });
}

async function handleDelete(row: RoleVO) {
  await ElMessageBox.confirm(`确定删除角色 "${row.roleName}" 吗?`, "提示", {
    type: "warning",
  });
  try {
    await deleteRole(row.id);
    ElMessage.success("删除成功");
    fetchData();
  } catch {
    /* ignore */
  }
}

function handleAssignPerm(_row: RoleVO) {
  ElMessage.info("权限分配功能开发中...");
}
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
