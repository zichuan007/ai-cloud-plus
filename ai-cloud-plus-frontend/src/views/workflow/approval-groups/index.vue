<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="审批组名称">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入审批组名称"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择状态"
            clearable
          >
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery"
            >搜索</el-button
          >
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格 -->
    <el-card class="card-container">
      <template #header>
        <div class="card-header">
          <span>审批组列表</span>
          <el-button type="primary" :icon="Plus" @click="handleCreate"
            >新建审批组</el-button
          >
        </div>
      </template>

      <el-table :data="groupList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column
          prop="name"
          label="审批组名称"
          min-width="150"
          align="center"
        />
        <el-table-column
          prop="code"
          label="审批组编码"
          min-width="150"
          align="center"
        />
        <el-table-column
          prop="description"
          label="描述"
          min-width="200"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column
          prop="memberCount"
          label="成员数"
          width="100"
          align="center"
        />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? "启用" : "禁用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="createTime"
          label="创建时间"
          width="180"
          align="center"
        />
        <el-table-column label="操作" width="340" align="center" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button type="primary" link @click="handleEdit(row)"
                >编辑</el-button
              >
              <el-button type="success" link @click="handleManageMembers(row)"
                >成员管理</el-button
              >
              <el-button type="danger" link @click="handleDelete(row)"
                >删除</el-button
              >
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        class="pagination"
      />
    </el-card>

    <!-- 新建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="审批组名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入审批组名称" />
        </el-form-item>
        <el-form-item label="审批组编码" prop="code">
          <el-input v-model="formData.code" placeholder="请输入审批组编码" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting"
          >确定</el-button
        >
      </template>
    </el-dialog>

    <!-- 成员管理对话框 -->
    <el-dialog
      v-model="memberDialogVisible"
      :title="`成员管理 - ${currentGroup?.name}`"
      width="800px"
      destroy-on-close
    >
      <div class="member-management">
        <div class="member-toolbar">
          <el-button type="primary" :icon="Plus" @click="handleAddMembers"
            >添加成员</el-button
          >
        </div>
        <el-table :data="memberList" border stripe max-height="400">
          <el-table-column prop="id" label="ID" width="80" align="center" />
          <el-table-column
            prop="username"
            label="用户名"
            width="150"
            align="center"
          />
          <el-table-column
            prop="nickname"
            label="姓名"
            width="150"
            align="center"
          />
          <el-table-column
            prop="departmentName"
            label="部门"
            min-width="150"
            align="center"
          />
          <el-table-column
            prop="joinTime"
            label="加入时间"
            width="180"
            align="center"
          />
          <el-table-column label="操作" width="100" align="center">
            <template #default="{ row }">
              <el-button type="danger" link @click="handleRemoveMember(row)"
                >移除</el-button
              >
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <!-- 添加成员对话框 -->
    <el-dialog
      v-model="addMemberDialogVisible"
      title="添加成员"
      width="600px"
      destroy-on-close
    >
      <el-transfer
        v-model="selectedUserIds"
        :data="availableUsers"
        :props="{ key: 'id', label: 'nickname' }"
        filterable
        filter-placeholder="搜索用户"
        :titles="['可选用户', '已选用户']"
      />
      <template #footer>
        <el-button @click="addMemberDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          @click="handleConfirmAddMembers"
          :loading="addingMembers"
          >确定</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from "vue";
import { Search, Refresh, Plus } from "@element-plus/icons-vue";
import {
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules,
} from "element-plus";
import {
  getApprovalGroupList,
  createApprovalGroup,
  updateApprovalGroup,
  deleteApprovalGroup,
  addGroupMembers,
  removeGroupMembers,
} from "@/api/workflow";

interface GroupItem {
  id: string;
  name: string;
  code: string;
  description: string;
  memberCount: number;
  status: number;
  createTime: string;
}

interface MemberItem {
  id: number;
  username: string;
  nickname: string;
  departmentName: string;
  joinTime: string;
}

interface UserOption {
  id: number;
  nickname: string;
  username: string;
}

const loading = ref(false);
const groupList = ref<GroupItem[]>([]);
const total = ref(0);
const dialogVisible = ref(false);
const memberDialogVisible = ref(false);
const addMemberDialogVisible = ref(false);
const submitting = ref(false);
const addingMembers = ref(false);
const formRef = ref<FormInstance>();
const currentGroup = ref<GroupItem | null>(null);
const memberList = ref<MemberItem[]>([]);
const availableUsers = ref<UserOption[]>([]);
const selectedUserIds = ref<number[]>([]);

const queryParams = reactive({
  current: 1,
  size: 10,
  name: "",
  status: undefined as number | undefined,
});

const formData = reactive({
  id: "",
  name: "",
  code: "",
  description: "",
  status: 1,
});

const formRules: FormRules = {
  name: [{ required: true, message: "请输入审批组名称", trigger: "blur" }],
  code: [{ required: true, message: "请输入审批组编码", trigger: "blur" }],
};

const dialogTitle = computed(() => {
  return formData.id ? "编辑审批组" : "新建审批组";
});

onMounted(() => {
  fetchGroupList();
});

async function fetchGroupList() {
  loading.value = true;
  try {
    const res = await getApprovalGroupList(queryParams);
    // 兼容分页结构 { records: [], total: 0 } 和直接数组
    const rawData = Array.isArray(res) ? res : (res as any).records || [];

    // 映射后端字段到前端
    groupList.value = rawData.map((item: any) => ({
      id: item.id,
      name: item.groupName,
      code: item.groupCode,
      description: item.description,
      memberCount: 0, // 后端暂无此字段，后续可通过关联查询补充
      status: item.status,
      createTime: item.createTime,
    }));

    total.value = (res as any).total || rawData.length;
  } catch (error) {
    ElMessage.error("获取审批组列表失败");
  } finally {
    loading.value = false;
  }
}

function handleQuery() {
  queryParams.current = 1;
  fetchGroupList();
}

function handleReset() {
  queryParams.name = "";
  queryParams.status = undefined;
  handleQuery();
}

function handleCreate() {
  formData.id = "";
  formData.name = "";
  formData.code = "";
  formData.description = "";
  formData.status = 1;
  dialogVisible.value = true;
}

function handleEdit(row: GroupItem) {
  formData.id = row.id;
  formData.name = row.name;
  formData.code = row.code;
  formData.description = row.description;
  formData.status = row.status;
  dialogVisible.value = true;
}

async function handleSubmit() {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (!valid) return;

    submitting.value = true;
    try {
      if (formData.id) {
        await updateApprovalGroup(formData.id, {
          name: formData.name,
          description: formData.description,
        });
        ElMessage.success("更新成功");
      } else {
        await createApprovalGroup({
          name: formData.name,
          code: formData.code,
          description: formData.description,
        });
        ElMessage.success("创建成功");
      }
      dialogVisible.value = false;
      fetchGroupList();
    } catch (error: any) {
      ElMessage.error(`操作失败: ${error.message}`);
    } finally {
      submitting.value = false;
    }
  });
}

function handleDelete(row: GroupItem) {
  ElMessageBox.confirm(`确认删除审批组「${row.name}」?`, "确认删除", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(async () => {
      try {
        await deleteApprovalGroup(row.id);
        ElMessage.success("删除成功");
        fetchGroupList();
      } catch (error: any) {
        ElMessage.error(`删除失败: ${error.message}`);
      }
    })
    .catch(() => {});
}

async function handleManageMembers(row: GroupItem) {
  currentGroup.value = row;
  memberDialogVisible.value = true;
  await fetchMembers();
}

async function fetchMembers() {
  if (!currentGroup.value) return;

  try {
    const { getGroupMembers } = await import("@/api/workflow");
    const members = await getGroupMembers(currentGroup.value.id);
    // 兼容分页结构 { records: [], total: 0 } 和直接数组
    const rawData = Array.isArray(members)
      ? members
      : (members as any).records || [];

    // 映射后端字段到前端
    memberList.value = rawData.map((item: any) => ({
      id: item.memberId,
      username: item.memberValue || `用户${item.memberId}`,
      nickname: item.memberValue || `用户${item.memberId}`,
      departmentName: "-",
      joinTime: item.createTime,
    }));
  } catch (error: any) {
    ElMessage.error(`获取成员列表失败: ${error.message}`);
    memberList.value = [];
  }
}

async function handleAddMembers() {
  if (!currentGroup.value) return;

  try {
    const { getAvailableUsers } = await import("@/api/workflow");
    const users = await getAvailableUsers();
    availableUsers.value = Array.isArray(users) ? users : [];
    selectedUserIds.value = [];
    addMemberDialogVisible.value = true;
  } catch (error: any) {
    ElMessage.error(`获取可选用户失败: ${error.message}`);
  }
}

async function handleConfirmAddMembers() {
  if (!currentGroup.value || selectedUserIds.value.length === 0) {
    ElMessage.warning("请选择要添加的成员");
    return;
  }

  addingMembers.value = true;
  try {
    await addGroupMembers(currentGroup.value.id, selectedUserIds.value);
    ElMessage.success("添加成功");
    addMemberDialogVisible.value = false;
    await fetchMembers();
  } catch (error: any) {
    ElMessage.error(`添加失败: ${error.message}`);
  } finally {
    addingMembers.value = false;
  }
}

function handleRemoveMember(row: MemberItem) {
  ElMessageBox.confirm(`确认移除成员「${row.nickname}」?`, "确认移除", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(async () => {
      if (!currentGroup.value) return;

      try {
        await removeGroupMembers(currentGroup.value.id, [row.id]);
        ElMessage.success("移除成功");
        await fetchMembers();
      } catch (error: any) {
        ElMessage.error(`移除失败: ${error.message}`);
      }
    })
    .catch(() => {});
}
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}

.member-management {
  .member-toolbar {
    margin-bottom: 16px;
  }
}
</style>
