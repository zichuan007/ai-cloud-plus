<template>
  <div class="wechat-oa-articles">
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
        <el-form-item label="标题">
          <el-input
            v-model="queryParams.title"
            placeholder="请输入标题"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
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
          <span>图文列表</span>
          <el-button type="primary" @click="handleAdd">新建图文</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <el-image
              v-if="row.coverImage"
              :src="row.coverImage"
              fit="cover"
              style="width: 50px; height: 50px; border-radius: 4px"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="readCount" label="阅读量" width="80" />
        <el-table-column prop="shareCount" label="分享量" width="80" />
        <el-table-column prop="publishTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button
              link
              type="success"
              @click="handlePublish(row)"
              v-if="row.status === 0"
            >发布</el-button>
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
      width="900px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入标题（最多64字符）" maxlength="64" show-word-limit />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="formData.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="formData.coverImage" placeholder="请输入封面图 URL" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-input
            v-model="formData.summary"
            type="textarea"
            :rows="2"
            placeholder="选填，不填则自动截取正文前54字"
          />
        </el-form-item>
        <el-form-item label="正文内容" prop="content">
          <el-input
            v-model="formData.content"
            type="textarea"
            :rows="10"
            placeholder="支持 HTML 格式"
          />
        </el-form-item>
        <el-form-item label="阅读原文">
          <el-input v-model="formData.readMoreUrl" placeholder="请输入阅读原文链接" />
        </el-form-item>
        <el-form-item label="评论">
          <el-switch v-model="formData.commentFlag" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleSaveDraft">保存草稿</el-button>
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
  getArticleList,
  createArticle,
  updateArticle,
  deleteArticle,
  publishArticle,
  saveDraft,
  getAccountList,
} from '@/api/wechat-oa';

// 公众号列表
const accountList = ref<any[]>([]);

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  accountId: undefined as number | undefined,
  title: '',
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
  accountId: undefined as number | undefined,
  title: '',
  author: '',
  coverImage: '',
  summary: '',
  content: '',
  readMoreUrl: '',
  commentFlag: 0,
});

const formRules: FormRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入正文内容', trigger: 'blur' }],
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
    const res = await getArticleList(queryParams);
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
  queryParams.title = '';
  queryParams.status = undefined;
  handleQuery();
};

// 新增
const handleAdd = () => {
  dialogTitle.value = '新建图文';
  formData.accountId = queryParams.accountId;
  dialogVisible.value = true;
};

// 编辑
const handleEdit = (row: any) => {
  dialogTitle.value = '编辑图文';
  formData.id = row.id;
  formData.accountId = row.accountId;
  formData.title = row.title;
  formData.author = row.author;
  formData.coverImage = row.coverImage;
  formData.summary = row.summary;
  formData.content = row.content;
  formData.readMoreUrl = row.readMoreUrl;
  formData.commentFlag = row.commentFlag;
  dialogVisible.value = true;
};

// 发布
const handlePublish = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认发布该图文？发布后无法修改', '提示', { type: 'warning' });
    await publishArticle(row.id);
    ElMessage.success('发布成功');
    fetchData();
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('发布失败');
    }
  }
};

// 删除
const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认删除该图文？', '提示', { type: 'warning' });
    await deleteArticle(row.id);
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败');
    }
  }
};

// 保存草稿
const handleSaveDraft = async () => {
  if (!formData.title) {
    ElMessage.warning('请输入标题');
    return;
  }
  submitLoading.value = true;
  try {
    await saveDraft(formData);
    ElMessage.success('保存草稿成功');
    dialogVisible.value = false;
    fetchData();
  } catch (error) {
    ElMessage.error('保存草稿失败');
  } finally {
    submitLoading.value = false;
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
        await updateArticle(formData.id, formData);
        ElMessage.success('更新成功');
      } else {
        await createArticle(formData);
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
  formData.title = '';
  formData.author = '';
  formData.coverImage = '';
  formData.summary = '';
  formData.content = '';
  formData.readMoreUrl = '';
  formData.commentFlag = 0;
};

onMounted(() => {
  fetchAccounts();
});
</script>

<style scoped lang="scss">
.wechat-oa-articles {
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
