<template>
  <div class="wechat-oa-accounts">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="公众号名称">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入公众号名称"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
            <el-option label="授权过期" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>公众号列表</span>
          <el-button type="primary" @click="handleAdd">新增公众号</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="appId" label="AppID" width="180" />
        <el-table-column prop="name" label="公众号名称" min-width="150" />
        <el-table-column prop="accountType" label="类型" width="100">
          <template #default="{ row }">
            {{ row.accountType === 1 ? '订阅号' : '服务号' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remainingQuota" label="剩余群发次数" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="handleRefreshToken(row)">刷新Token</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="AppID" prop="appId">
          <el-input v-model="formData.appId" placeholder="请输入微信 AppID" />
        </el-form-item>
        <el-form-item label="AppSecret" prop="appSecret">
          <el-input
            v-model="formData.appSecret"
            placeholder="请输入微信 AppSecret"
            show-password
          />
        </el-form-item>
        <el-form-item label="公众号名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入公众号名称" />
        </el-form-item>
        <el-form-item label="账号类型" prop="accountType">
          <el-radio-group v-model="formData.accountType">
            <el-radio :label="1">订阅号</el-radio>
            <el-radio :label="2">服务号</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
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
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import {
  getAccountList,
  createAccount,
  updateAccount,
  deleteAccount,
  refreshToken,
} from '@/api/wechat-oa';

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  name: '',
  status: undefined as number | undefined,
});

// 表格数据
const tableData = ref<any[]>([]);
const total = ref(0);
const loading = ref(false);

// 对话框
const dialogVisible = ref(false);
const dialogTitle = ref('');
const submitLoading = ref(false);
const formRef = ref<FormInstance>();
const formData = reactive({
  id: undefined as number | undefined,
  appId: '',
  appSecret: '',
  name: '',
  accountType: 1,
  remark: '',
});

const formRules: FormRules = {
  appId: [{ required: true, message: '请输入 AppID', trigger: 'blur' }],
  appSecret: [{ required: true, message: '请输入 AppSecret', trigger: 'blur' }],
  name: [{ required: true, message: '请输入公众号名称', trigger: 'blur' }],
  accountType: [{ required: true, message: '请选择账号类型', trigger: 'change' }],
};

// 获取数据
const fetchData = async () => {
  loading.value = true;
  try {
    const res = await getAccountList(queryParams);
    tableData.value = res.records || [];
    total.value = res.total || 0;
  } catch (error) {
    ElMessage.error('获取数据失败');
  } finally {
    loading.value = false;
  }
};

// 查询
const handleQuery = () => {
  queryParams.current = 1;
  fetchData();
};

// 重置
const handleReset = () => {
  queryParams.name = '';
  queryParams.status = undefined;
  handleQuery();
};

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增公众号';
  dialogVisible.value = true;
};

// 编辑
const handleEdit = (row: any) => {
  dialogTitle.value = '编辑公众号';
  formData.id = row.id;
  formData.appId = row.appId;
  formData.name = row.name;
  formData.accountType = row.accountType;
  formData.remark = row.remark;
  dialogVisible.value = true;
};

// 删除
const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认删除该公众号？', '提示', {
      type: 'warning',
    });
    await deleteAccount(row.id);
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败');
    }
  }
};

// 刷新 Token
const handleRefreshToken = async (row: any) => {
  try {
    await refreshToken(row.id);
    ElMessage.success('刷新 Token 成功');
    fetchData();
  } catch (error) {
    ElMessage.error('刷新 Token 失败');
  }
};

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    submitLoading.value = true;
    try {
      if (formData.id) {
        await updateAccount(formData.id, formData);
        ElMessage.success('修改成功');
      } else {
        await createAccount(formData);
        ElMessage.success('新增成功');
      }
      dialogVisible.value = false;
      fetchData();
    } catch (error) {
      ElMessage.error('操作失败');
    } finally {
      submitLoading.value = false;
    }
  });
};

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields();
  formData.id = undefined;
  formData.appId = '';
  formData.appSecret = '';
  formData.name = '';
  formData.accountType = 1;
  formData.remark = '';
};

// 状态标签类型
const statusTagType = (status: number) => {
  const map: Record<number, string> = { 0: 'danger', 1: 'success', 2: 'warning' };
  return map[status] || 'info';
};

// 状态文本
const statusText = (status: number) => {
  const map: Record<number, string> = { 0: '禁用', 1: '正常', 2: '授权过期' };
  return map[status] || '未知';
};

onMounted(() => {
  fetchData();
});
</script>

<style scoped lang="scss">
.wechat-oa-accounts {
  .search-card {
    margin-bottom: 16px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .el-pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>
