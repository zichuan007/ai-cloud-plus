<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="queryParams" inline>
        <el-form-item label="用户名">
          <el-input
            v-model="queryParams.username"
            placeholder="请输入用户名"
            clearable
          />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input
            v-model="queryParams.phone"
            placeholder="请输入手机号"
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
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 操作栏 -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户列表</span>
          <div>
            <el-button
              type="primary"
              v-permission="['user:add']"
              @click="handleAdd"
            >
              <el-icon><Plus /></el-icon>
              新增用户
            </el-button>
            <el-button
              type="danger"
              :disabled="selectedIds.length === 0"
              v-permission="['user:delete']"
              @click="handleBatchDelete"
            >
              <el-icon><Delete /></el-icon>
              批量删除
            </el-button>
          </div>
        </div>
      </template>

      <!-- 表格 -->
      <el-table
        :data="tableData"
        @selection-change="handleSelectionChange"
        stripe
        v-if="!loading"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="姓名" min-width="100" />
        <el-table-column prop="departmentName" label="部门" min-width="140">
          <template #default="{ row }">
            {{ row.departmentName || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="角色" min-width="180">
          <template #default="{ row }">
            <div v-if="row.roleNames && row.roleNames.length" class="role-cell">
              <el-tag
                v-for="role in row.roleNames"
                :key="role"
                size="small"
                class="role-tag"
              >
                {{ role }}
              </el-tag>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? "正常" : "禁用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button
                text
                type="primary"
                v-permission="['user:edit']"
                @click="handleEdit(row)"
              >
                编辑
              </el-button>
              <el-button
                text
                type="warning"
                v-permission="['user:reset-pwd']"
                @click="handleResetPwd(row)"
              >
                重置密码
              </el-button>
              <el-button
                text
                type="danger"
                v-permission="['user:delete']"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 骨架屏加载 -->
      <div v-if="loading" class="skeleton-container">
        <el-skeleton :rows="5" animated />
      </div>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      append-to-body
      destroy-on-close
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="formData.username"
            :disabled="isEdit"
            placeholder="请输入用户名"
          />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input
            v-model="formData.password"
            type="password"
            show-password
            placeholder="请输入密码"
          />
        </el-form-item>
        <el-form-item label="姓名" prop="nickname">
          <el-input v-model="formData.nickname" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="部门" prop="departmentId">
          <el-tree-select
            v-model="formData.departmentId"
            :data="departmentTree"
            :props="{ label: 'name', value: 'id' } as any"
            placeholder="请选择部门"
            check-strictly
            default-expand-all
          />
        </el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-select
            v-model="formData.roleIds"
            multiple
            placeholder="请选择角色"
          >
            <el-option
              v-for="role in roleList"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit"
          >确定</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, defineOptions } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import { Search, Refresh, Plus, Delete } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  getUserList,
  createUser,
  updateUser,
  deleteUser,
  resetUserPassword,
} from "@/api/rbac/user";
import { getDepartmentTree } from "@/api/rbac/department";
import { getRoleList } from "@/api/rbac/role";
import type { UserVO, UserCreateDTO, DepartmentTree, RoleVO } from "@/types";

// 定义组件名称，用于 Keep-Alive 缓存
defineOptions({ name: "RbacUsers" });

const loading = ref(false);
const submitLoading = ref(false);
const tableData = ref<UserVO[]>([]);
const total = ref(0);
const selectedIds = ref<number[]>([]);
const dialogVisible = ref(false);
const isEdit = ref(false);
const departmentTree = ref<DepartmentTree[]>([]);
const roleList = ref<RoleVO[]>([]);

const queryParams = reactive({
  current: 1,
  size: 10,
  username: "",
  phone: "",
  status: undefined as number | undefined,
});

const formData = reactive<UserCreateDTO & { id?: number }>({
  username: "",
  nickname: "",
  password: "",
  email: "",
  phone: "",
  departmentId: 0,
  roleIds: [],
  status: 1,
  remark: "",
});

const formRef = ref<FormInstance>();

const formRules: FormRules = {
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
  nickname: [{ required: true, message: "请输入姓名", trigger: "blur" }],
  departmentId: [{ required: true, message: "请选择部门", trigger: "change" }],
  roleIds: [{ required: true, message: "请选择角色", trigger: "change" }],
};

const dialogTitle = computed(() => (isEdit.value ? "编辑用户" : "新增用户"));

onMounted(() => {
  fetchData();
  fetchRoles();
  fetchDepartments();
});

async function fetchData() {
  loading.value = true;
  try {
    const res = await getUserList(queryParams);
    tableData.value = res.records || [];
    total.value = res.total || 0;
  } catch (error) {
    console.error("[用户列表] 获取失败:", error);
  } finally {
    loading.value = false;
  }
}

async function fetchRoles() {
  try {
    const res = await getRoleList({ current: 1, size: 1000 });
    roleList.value = Array.isArray(res) ? res : (res as any).records || [];
  } catch {
    // ignore
  }
}

async function fetchDepartments() {
  try {
    departmentTree.value = await getDepartmentTree();
  } catch {
    // ignore
  }
}

function handleQuery() {
  queryParams.current = 1;
  fetchData();
}

function handleReset() {
  queryParams.username = "";
  queryParams.phone = "";
  queryParams.status = undefined;
  handleQuery();
}

function handleSelectionChange(rows: UserVO[]) {
  selectedIds.value = rows.map((r) => r.id);
}

function handleAdd() {
  isEdit.value = false;
  dialogVisible.value = true;
}

function handleEdit(row: UserVO) {
  isEdit.value = true;
  Object.assign(formData, {
    id: row.id,
    username: row.username,
    nickname: row.nickname,
    email: row.email,
    phone: row.phone,
    departmentId: row.departmentId,
    status: row.status,
    remark: "",
  });
  dialogVisible.value = true;
}

async function handleSubmit() {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return;

    submitLoading.value = true;
    try {
      if (isEdit.value && formData.id) {
        await updateUser(formData.id, formData as any);
        ElMessage.success("更新成功");
      } else {
        await createUser(formData);
        ElMessage.success("创建成功");
      }
      dialogVisible.value = false;
      fetchData();
    } catch {
      // ignore
    } finally {
      submitLoading.value = false;
    }
  });
}

async function handleDelete(row: UserVO) {
  await ElMessageBox.confirm(`确定删除用户 "${row.username}" 吗?`, "提示", {
    type: "warning",
  });
  try {
    await deleteUser(row.id);
    ElMessage.success("删除成功");
    fetchData();
  } catch {
    // ignore
  }
}

async function handleBatchDelete() {
  await ElMessageBox.confirm(
    `确定删除选中的 ${selectedIds.value.length} 个用户吗?`,
    "提示",
    {
      type: "warning",
    },
  );
  try {
    for (const id of selectedIds.value) {
      await deleteUser(id);
    }
    ElMessage.success("批量删除成功");
    fetchData();
  } catch {
    // ignore
  }
}

async function handleResetPwd(row: UserVO) {
  const { value } = await ElMessageBox.prompt("请输入新密码", "重置密码", {
    inputType: "password",
    inputValidator: (v) => (v && v.length >= 6 ? true : "密码至少 6 位"),
  });
  try {
    await resetUserPassword(row.id, value);
    ElMessage.success("密码重置成功");
  } catch {
    // ignore
  }
}

function resetForm() {
  formData.id = undefined;
  formData.username = "";
  formData.nickname = "";
  formData.password = "";
  formData.email = "";
  formData.phone = "";
  formData.departmentId = 0;
  formData.roleIds = [];
  formData.status = 1;
  formData.remark = "";
  formRef.value?.resetFields();
}
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.role-cell {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.role-tag {
  margin: 0;
}

.text-muted {
  color: #909399;
  font-size: 13px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.skeleton-container {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}
</style>
