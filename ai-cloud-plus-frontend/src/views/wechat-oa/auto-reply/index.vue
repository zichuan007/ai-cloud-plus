<template>
  <div class="wechat-oa-auto-reply">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="公众号">
          <el-select v-model="queryParams.accountId" placeholder="请选择公众号" clearable>
            <el-option
              v-for="item in accountList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="规则类型">
          <el-select v-model="queryParams.ruleType" placeholder="请选择规则类型" clearable>
            <el-option label="关注回复" :value="1" />
            <el-option label="关键词回复" :value="2" />
            <el-option label="收到消息回复" :value="3" />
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
          <span>自动回复规则</span>
          <el-button type="primary" @click="handleAdd">新增规则</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="ruleName" label="规则名称" min-width="150" />
        <el-table-column prop="ruleType" label="规则类型" width="120">
          <template #default="{ row }">
            {{ ruleTypeText(row.ruleType) }}
          </template>
        </el-table-column>
        <el-table-column prop="keywords" label="关键词" min-width="150">
          <template #default="{ row }">
            {{ formatKeywords(row.keywords) }}
          </template>
        </el-table-column>
        <el-table-column prop="replyType" label="回复类型" width="100">
          <template #default="{ row }">
            {{ replyTypeText(row.replyType) }}
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80" />
        <el-table-column prop="enabled" label="状态" width="80">
          <template #default="{ row }">
            <el-switch
              v-model="row.enabled"
              :active-value="1"
              :inactive-value="0"
              @change="handleToggle(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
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
      width="700px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="公众号" prop="accountId">
          <el-select v-model="formData.accountId" placeholder="请选择公众号">
            <el-option
              v-for="item in accountList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="formData.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="规则类型" prop="ruleType">
          <el-radio-group v-model="formData.ruleType">
            <el-radio :label="1">关注回复</el-radio>
            <el-radio :label="2">关键词回复</el-radio>
            <el-radio :label="3">收到消息回复</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item
          v-if="formData.ruleType === 2"
          label="关键词"
          prop="keywords"
        >
          <el-input
            v-model="formData.keywords"
            placeholder="多个关键词用逗号分隔"
          />
        </el-form-item>
        <el-form-item
          v-if="formData.ruleType === 2"
          label="匹配模式"
        >
          <el-radio-group v-model="formData.matchMode">
            <el-radio :label="1">全匹配</el-radio>
            <el-radio :label="2">半匹配</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="回复类型" prop="replyType">
          <el-radio-group v-model="formData.replyType">
            <el-radio :label="1">文本</el-radio>
            <el-radio :label="2">图文</el-radio>
            <el-radio :label="3">图片</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="回复内容" prop="replyContent">
          <el-input
            v-model="formData.replyContent"
            type="textarea"
            :rows="4"
            placeholder="请输入回复内容"
          />
        </el-form-item>
        <el-form-item label="优先级">
          <el-input-number v-model="formData.priority" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="2"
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
  getAutoReplyRuleList,
  createAutoReplyRule,
  updateAutoReplyRule,
  deleteAutoReplyRule,
  toggleAutoReplyRule,
  getAccountList,
} from '@/api/wechat-oa';

// 公众号列表
const accountList = ref<any[]>([]);

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  accountId: undefined as number | undefined,
  ruleType: undefined as number | undefined,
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
  accountId: undefined as number | undefined,
  ruleName: '',
  ruleType: 1,
  matchMode: 1,
  keywords: '',
  replyType: 1,
  replyContent: '',
  priority: 0,
  remark: '',
});

const formRules: FormRules = {
  accountId: [{ required: true, message: '请选择公众号', trigger: 'change' }],
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  ruleType: [{ required: true, message: '请选择规则类型', trigger: 'change' }],
  replyType: [{ required: true, message: '请选择回复类型', trigger: 'change' }],
  replyContent: [{ required: true, message: '请输入回复内容', trigger: 'blur' }],
};

// 获取数据
const fetchData = async () => {
  if (!queryParams.accountId) {
    tableData.value = [];
    total.value = 0;
    return;
  }
  loading.value = true;
  try {
    const res = await getAutoReplyRuleList(queryParams);
    tableData.value = res.records || [];
    total.value = res.total || 0;
  } catch (error) {
    ElMessage.error('获取数据失败');
  } finally {
    loading.value = false;
  }
};

// 获取公众号列表
const fetchAccounts = async () => {
  try {
    const res = await getAccountList({ current: 1, size: 100 });
    accountList.value = res.records || [];
    if (accountList.value.length > 0) {
      queryParams.accountId = accountList.value[0].id;
      fetchData();
    }
  } catch (error) {
    ElMessage.error('获取公众号列表失败');
  }
};

// 查询
const handleQuery = () => {
  queryParams.current = 1;
  fetchData();
};

// 重置
const handleReset = () => {
  queryParams.ruleType = undefined;
  handleQuery();
};

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增规则';
  dialogVisible.value = true;
};

// 编辑
const handleEdit = (row: any) => {
  dialogTitle.value = '编辑规则';
  formData.id = row.id;
  formData.accountId = row.accountId;
  formData.ruleName = row.ruleName;
  formData.ruleType = row.ruleType;
  formData.matchMode = row.matchMode;
  formData.keywords = row.keywords || '';
  formData.replyType = row.replyType;
  formData.replyContent = row.replyContent;
  formData.priority = row.priority;
  formData.remark = row.remark;
  dialogVisible.value = true;
};

// 删除
const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认删除该规则？', '提示', { type: 'warning' });
    await deleteAutoReplyRule(row.id);
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败');
    }
  }
};

// 启用/禁用
const handleToggle = async (row: any) => {
  try {
    await toggleAutoReplyRule(row.id, row.enabled);
    ElMessage.success('操作成功');
  } catch (error) {
    row.enabled = row.enabled === 1 ? 0 : 1;
    ElMessage.error('操作失败');
  }
};

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    submitLoading.value = true;
    try {
      const data = {
        ...formData,
        keywords: formData.ruleType === 2 ? JSON.stringify(formData.keywords.split(/[,，]/).filter(Boolean)) : null,
      };
      if (formData.id) {
        await updateAutoReplyRule(formData.id, data);
        ElMessage.success('修改成功');
      } else {
        await createAutoReplyRule(data);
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
  formData.accountId = queryParams.accountId;
  formData.ruleName = '';
  formData.ruleType = 1;
  formData.matchMode = 1;
  formData.keywords = '';
  formData.replyType = 1;
  formData.replyContent = '';
  formData.priority = 0;
  formData.remark = '';
};

// 规则类型文本
const ruleTypeText = (type: number) => {
  const map: Record<number, string> = { 1: '关注回复', 2: '关键词回复', 3: '收到消息回复' };
  return map[type] || '未知';
};

// 回复类型文本
const replyTypeText = (type: number) => {
  const map: Record<number, string> = { 1: '文本', 2: '图文', 3: '图片', 4: '视频', 5: '音乐' };
  return map[type] || '未知';
};

// 格式化关键词
const formatKeywords = (keywords: string) => {
  if (!keywords) return '-';
  try {
    const arr = JSON.parse(keywords);
    return Array.isArray(arr) ? arr.join(', ') : keywords;
  } catch {
    return keywords;
  }
};

onMounted(() => {
  fetchAccounts();
});
</script>

<style scoped lang="scss">
.wechat-oa-auto-reply {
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
