<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="审批组名称">
          <el-input
            v-model="queryParams.keyword"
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
          prop="groupName"
          label="审批组名称"
          min-width="150"
          align="center"
        />
        <el-table-column
          prop="groupCode"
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
        <el-form-item label="审批组名称" prop="groupName">
          <el-input v-model="formData.groupName" placeholder="请输入审批组名称" />
        </el-form-item>
        <el-form-item label="审批组编码" prop="groupCode">
          <el-input v-model="formData.groupCode" placeholder="请输入审批组编码" />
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
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading"
          >确定</el-button
        >
      </template>
    </el-dialog>

    <!-- 成员管理对话框 -->
    <el-dialog
      v-model="memberDialogVisible"
      title="成员管理"
      width="800px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="member-manager">
        <div class="member-header">
          <span>当前组成员</span>
          <el-button type="primary" :icon="Plus" @click="handleAddMember"
            >添加成员</el-button
          >
        </div>
        <el-table :data="memberList" border stripe>
          <el-table-column prop="memberId" label="用户ID" width="100" align="center" />
          <el-table-column prop="memberName" label="姓名" width="120" align="center" />
          <el-table-column prop="memberType" label="类型" width="100" align="center">
            <template #default="{ row }">
              <el-tag>{{ row.memberType === 'USER' ? '用户' : row.memberType }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="priority" label="优先级" width="100" align="center" />
          <el-table-column label="操作" width="100" align="center">
            <template #default="{ row }">
              <el-button type="danger" link @click="handleRemoveMember(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <!-- 选择用户对话框 -->
    <el-dialog
      v-model="memberSelectVisible"
      title="选择用户"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-transfer
        v-model="selectedUserIds"
        :data="userOptions"
        :titles="['可选用户', '已选用户']"
        filterable
        filter-placeholder="请输入用户名"
      />
      <template #footer>
        <el-button @click="memberSelectVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmAddMember">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, Refresh, Plus } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import {
  getApprovalGroupList,
  createApprovalGroup,
  updateApprovalGroup,
  deleteApprovalGroup,
  getGroupMembers,
  addGroupMember,
  removeGroupMember,
  batchAddGroupMembers,
} from '@/api/workflow';
import type { ApprovalGroupVO, GroupMemberVO } from '@/types';

// 查询参数
const queryParams = reactive({
  keyword: '',
  status: undefined as number | undefined,
});

// 表格数据
const groupList = ref<ApprovalGroupVO[]>([]);
const loading = ref(false);

// 对话框
const dialogVisible = ref(false);
const dialogTitle = ref('');
const submitLoading = ref(false);
const formRef = ref<FormInstance>();

// 表单数据
const formData = reactive({
  id: undefined as number | undefined,
  groupName: '',
  groupCode: '',
  description: '',
  status: 1,
});

// 表单校验规则
const formRules = {
  groupName: [{ required: true, message: '请输入审批组名称', trigger: 'blur' }],
  groupCode: [{ required: true, message: '请输入审批组编码', trigger: 'blur' }],
};

// 成员管理
const memberDialogVisible = ref(false);
const currentGroupId = ref<number>();
const memberList = ref<GroupMemberVO[]>([]);
const memberSelectVisible = ref(false);
const selectedUserIds = ref<number[]>([]);
const userOptions = ref<Array<{ key: number; label: string }>>([
  { key: 1, label: 'admin' },
  { key: 2, label: 'zhangsan' },
  { key: 3, label: 'lisi' },
  { key: 4, label: 'wangwu' },
  { key: 5, label: 'zhaoliu' },
  { key: 34, label: 'fin01' },
  { key: 35, label: 'fin02' },
  { key: 36, label: 'yangshiba' },
]);

// 查询列表
const handleQuery = async () => {
  loading.value = true;
  try {
    const res = await getApprovalGroupList(queryParams);
    groupList.value = res.data || [];
  } catch (error) {
    ElMessage.error('获取审批组列表失败');
  } finally {
    loading.value = false;
  }
};

// 重置查询
const handleReset = () => {
  queryParams.keyword = '';
  queryParams.status = undefined;
  handleQuery();
};

// 新建
const handleCreate = () => {
  dialogTitle.value = '新建审批组';
  formData.id = undefined;
  formData.groupName = '';
  formData.groupCode = '';
  formData.description = '';
  formData.status = 1;
  dialogVisible.value = true;
};

// 编辑
const handleEdit = (row: ApprovalGroupVO) => {
  dialogTitle.value = '编辑审批组';
  formData.id = row.id;
  formData.groupName = row.groupName;
  formData.groupCode = row.groupCode;
  formData.description = row.description || '';
  formData.status = row.status;
  dialogVisible.value = true;
};

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    submitLoading.value = true;
    try {
      if (formData.id) {
        await updateApprovalGroup(String(formData.id), {
          name: formData.groupName,
          description: formData.description,
        });
        ElMessage.success('更新成功');
      } else {
        await createApprovalGroup({
          name: formData.groupName,
          code: formData.groupCode,
          description: formData.description,
          tenantId: 1,
        });
        ElMessage.success('创建成功');
      }
      dialogVisible.value = false;
      handleQuery();
    } catch (error) {
      ElMessage.error('操作失败');
    } finally {
      submitLoading.value = false;
    }
  });
};

// 删除
const handleDelete = async (row: ApprovalGroupVO) => {
  await ElMessageBox.confirm('确定删除该审批组吗？', '提示', {
    type: 'warning',
  });
  try {
    await deleteApprovalGroup(String(row.id));
    ElMessage.success('删除成功');
    handleQuery();
  } catch (error) {
    ElMessage.error('删除失败');
  }
};

// 成员管理
const handleManageMembers = async (row: ApprovalGroupVO) => {
  currentGroupId.value = row.id;
  memberDialogVisible.value = true;
  await loadMembers();
};

const loadMembers = async () => {
  if (!currentGroupId.value) return;
  try {
    const res = await getGroupMembers(String(currentGroupId.value));
    memberList.value = res.data || [];
  } catch (error) {
    ElMessage.error('获取成员列表失败');
  }
};
  memberDialogVisible.value = true;
  await loadMembers();
};

const loadMembers = async () => {
  if (!currentGroupId.value) return;
  try {
    const res = await getGroupMembers(String(currentGroupId.value));
    memberList.value = res.data || [];
  } catch (error) {
    ElMessage.error('获取成员列表失败');
  }
};

const handleAddMember = () => {
  memberSelectVisible.value = true;
};

const handleConfirmAddMember = async () => {
  if (!currentGroupId.value || selectedUserIds.value.length === 0) {
    ElMessage.warning('请选择要添加的成员');
    return;
  }
  try {
    const members = selectedUserIds.value.map((id: number) => ({
      memberType: 'USER',
      memberId: id,
      priority: 10,
    }));
    await batchAddGroupMembers(String(currentGroupId.value), members);
    ElMessage.success('添加成功');
    memberSelectVisible.value = false;
    selectedUserIds.value = [];
    await loadMembers();
  } catch (error: any) {
    ElMessage.error('添加失败: ' + error.message);
  }
};

const handleRemoveMember = async (row: GroupMemberVO) => {
  if (!currentGroupId.value) return;
  await ElMessageBox.confirm('确定移除该成员吗？', '提示', { type: 'warning' });
  try {
    await removeGroupMember(String(currentGroupId.value), row.memberId);
    ElMessage.success('移除成功');
    await loadMembers();
  } catch (error) {
    ElMessage.error('移除失败');
  }
};

onMounted(() => {
  handleQuery();
});
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.search-bar {
  margin-bottom: 20px;
}

.card-container {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-actions {
  display: flex;
  gap: 8px;
}

.member-manager {
  padding: 10px;
}

.member-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
</style>
