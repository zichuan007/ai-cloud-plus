<template>
  <div class="app-container">
    <!-- 搜索区域 (JeecgBoot Style) -->
    <el-card shadow="hover" class="search-card">
      <el-form :model="queryParams" ref="queryRef" :inline="true" label-width="80px">
        <el-form-item label="公众号名称" prop="name">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入公众号名称"
            clearable
            style="width: 240px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select
            v-model="queryParams.status"
            placeholder="公众号状态"
            clearable
            style="width: 240px"
          >
            <el-option
              v-for="dict in statusOptions"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 (JeecgBoot Style) -->
    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="header-title">公众号列表</span>
          <div class="header-btns">
            <el-button
              type="primary"
              plain
              :icon="Plus"
              @click="handleAdd"
              v-permission="['wechat:account:add']"
            >新增</el-button>
            <el-button
              type="success"
              plain
              :icon="Refresh"
              @click="handleQuery"
            >刷新</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column label="AppID" align="center" prop="appId" min-width="150" show-overflow-tooltip />
        <el-table-column label="公众号名称" align="center" prop="name" min-width="150" show-overflow-tooltip />
        <el-table-column label="类型" align="center" prop="accountType" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.accountType === 1 ? 'success' : 'warning'">
              {{ scope.row.accountType === 1 ? '订阅号' : '服务号' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" align="center" prop="status" width="100">
          <template #default="scope">
            <el-tag :type="statusTagType(scope.row.status)">
              {{ statusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="剩余群发" align="center" prop="remainingQuota" width="100" />
        <el-table-column label="创建时间" align="center" prop="createTime" width="160" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="220">
          <template #default="scope">
            <el-button link type="primary" :icon="Edit" @click="handleUpdate(scope.row)" v-permission="['wechat:account:edit']">编辑</el-button>
            <el-button link type="primary" :icon="RefreshRight" @click="handleRefreshToken(scope.row)" v-permission="['wechat:account:refresh']">刷新 Token</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(scope.row)" v-permission="['wechat:account:remove']">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.current"
        v-model:limit="queryParams.size"
        @pagination="getList"
      />
    </el-card>

    <!-- 添加或修改公众号对话框 -->
    <el-dialog :title="title" v-model="open" width="600px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="AppID" prop="appId">
          <el-input v-model="form.appId" placeholder="请输入 AppID" />
        </el-form-item>
        <el-form-item label="AppSecret" prop="appSecret" v-if="!form.id">
          <el-input v-model="form.appSecret" placeholder="请输入 AppSecret" show-password />
        </el-form-item>
        <el-form-item label="公众号名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入公众号名称" />
        </el-form-item>
        <el-form-item label="账号类型" prop="accountType">
          <el-radio-group v-model="form.accountType">
            <el-radio :label="1">订阅号</el-radio>
            <el-radio :label="2">服务号</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus';
import { Search, Refresh, Plus, Edit, Delete, RefreshRight } from '@element-plus/icons-vue';
import { getAccountList, createAccount, updateAccount, deleteAccount, refreshToken } from '@/api/wechat-oa';

// 状态字典
const statusOptions = [
  { label: '正常', value: 1 },
  { label: '禁用', value: 0 },
  { label: '授权过期', value: 2 }
];

const queryRef = ref<FormInstance>();
const formRef = ref<FormInstance>();
const loading = ref(false);
const open = ref(false);
const title = ref('');
const tableData = ref<any[]>([]);
const total = ref(0);

const queryParams = reactive({
  current: 1,
  size: 10,
  name: '',
  status: undefined as number | undefined
});

const form = reactive<any>({
  id: undefined,
  appId: '',
  appSecret: '',
  name: '',
  accountType: 1,
  remark: ''
});

const rules = {
  appId: [{ required: true, message: 'AppID 不能为空', trigger: 'blur' }],
  name: [{ required: true, message: '公众号名称不能为空', trigger: 'blur' }],
  accountType: [{ required: true, message: '账号类型不能为空', trigger: 'change' }]
};

/** 查询公众号列表 */
function getList() {
  loading.value = true;
  getAccountList(queryParams).then((res: any) => {
    tableData.value = res.records || [];
    total.value = res.total || 0;
    loading.value = false;
  }).catch(() => {
    loading.value = false;
  });
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.current = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  queryRef.value?.resetFields();
  handleQuery();
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = '添加公众号';
}

/** 修改按钮操作 */
function handleUpdate(row: any) {
  reset();
  const id = row.id;
  // 实际项目中应调用详情接口
  form.id = id;
  form.appId = row.appId;
  form.name = row.name;
  form.accountType = row.accountType;
  form.remark = row.remark;
  open.value = true;
  title.value = '修改公众号';
}

/** 提交按钮 */
function submitForm() {
  formRef.value?.validate((valid: boolean) => {
    if (valid) {
      if (form.id != undefined) {
        updateAccount(form.id, form).then(() => {
          ElMessage.success('修改成功');
          open.value = false;
          getList();
        });
      } else {
        createAccount(form).then(() => {
          ElMessage.success('新增成功');
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 刷新 Token */
function handleRefreshToken(row: any) {
  ElMessageBox.confirm('确认要刷新该公众号的 Token 吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    refreshToken(row.id).then(() => {
      ElMessage.success('刷新成功');
      getList();
    });
  }).catch(() => {});
}

/** 删除按钮操作 */
function handleDelete(row: any) {
  ElMessageBox.confirm('是否确认删除公众号编号为"' + row.id + '"的数据项？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteAccount(row.id).then(() => {
      ElMessage.success('删除成功');
      getList();
    });
  }).catch(() => {});
}

/** 表单重置 */
function reset() {
  form.id = undefined;
  form.appId = '';
  form.appSecret = '';
  form.name = '';
  form.accountType = 1;
  form.remark = '';
  formRef.value?.resetFields();
}

/** 取消按钮 */
function cancel() {
  open.value = false;
  reset();
}

function statusTagType(status: number): "success" | "warning" | "info" | "danger" {
  const map: Record<number, "success" | "warning" | "info" | "danger"> = { 0: 'danger', 1: 'success', 2: 'warning' };
  return map[status] || 'info';
}

function statusText(status: number) {
  const map: Record<number, string> = { 0: '禁用', 1: '正常', 2: '授权过期' };
  return map[status] || '未知';
}

onMounted(() => {
  getList();
});
</script>

<style scoped>
.app-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 84px);
}
.search-card {
  margin-bottom: 20px;
}
.table-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-btns {
  display: flex;
  gap: 10px;
}
</style>
