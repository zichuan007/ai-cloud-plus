<template>
  <div class="wechat-oa-materials">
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
        <el-form-item label="素材名称">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入素材名称"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 素材列表 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>素材库</span>
          <el-upload
            :show-file-list="false"
            :before-upload="handleBeforeUpload"
            accept="image/*,video/*,audio/*"
          >
            <el-button type="primary">上传素材</el-button>
          </el-upload>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-click="handleTabChange">
        <el-tab-pane label="图片" name="image" />
        <el-tab-pane label="语音" name="voice" />
        <el-tab-pane label="视频" name="video" />
        <el-tab-pane label="缩略图" name="thumb" />
      </el-tabs>

      <el-row :gutter="16" v-loading="loading">
        <el-col
          v-for="item in tableData"
          :key="item.id"
          :xs="12"
          :sm="8"
          :md="6"
          :lg="4"
        >
          <el-card shadow="hover" class="material-card">
            <div class="material-preview">
              <el-image
                v-if="activeTab === 'image' || activeTab === 'thumb'"
                :src="item.fileUrl || '/placeholder.png'"
                fit="cover"
                style="width: 100%; height: 150px"
              />
              <div v-else class="material-placeholder">
                <el-icon :size="48"><VideoCamera v-if="activeTab === 'video'" /><Microphone v-else /></el-icon>
              </div>
            </div>
            <div class="material-info">
              <div class="material-name" :title="item.name">{{ item.name }}</div>
              <div class="material-meta">
                <span>{{ formatFileSize(item.fileSize) }}</span>
                <el-tag size="small" v-if="item.isPermanent === 1">永久</el-tag>
              </div>
              <div class="material-actions">
                <el-button link type="primary" size="small" @click="handleUploadToWechat(item)">上传微信</el-button>
                <el-button link type="danger" size="small" @click="handleDelete(item)">删除</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-if="tableData.length === 0 && !loading" description="暂无素材" />

      <el-pagination
        v-if="total > 0"
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { VideoCamera, Microphone } from '@element-plus/icons-vue';
import type { TabsPaneContext } from 'element-plus';
import {
  getMaterialList,
  uploadMaterial,
  uploadMaterialToWechat,
  deleteMaterial,
  getAccountList,
} from '@/api/wechat-oa';

// 公众号列表
const accountList = ref<any[]>([]);

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 12,
  accountId: undefined as number | undefined,
  name: '',
  type: 1,
});

// 表格数据
const tableData = ref<any[]>([]);
const total = ref(0);
const loading = ref(false);

// 当前 Tab
const activeTab = ref('image');

// 获取数据
const fetchData = async () => {
  if (!queryParams.accountId) {
    tableData.value = [];
    total.value = 0;
    return;
  }
  loading.value = true;
  try {
    const res = await getMaterialList(queryParams);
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

// Tab 切换
const handleTabChange = (tab: TabsPaneContext) => {
  const typeMap: Record<string, number> = { image: 1, voice: 2, video: 3, thumb: 4 };
  queryParams.type = typeMap[tab.paneName as string] || 1;
  queryParams.current = 1;
  fetchData();
};

// 查询
const handleQuery = () => {
  queryParams.current = 1;
  fetchData();
};

// 重置
const handleReset = () => {
  queryParams.name = '';
  handleQuery();
};

// 上传前校验
const handleBeforeUpload = (file: File) => {
  if (!queryParams.accountId) {
    ElMessage.warning('请先选择公众号');
    return false;
  }

  const typeMap: Record<string, number> = { image: 1, voice: 2, video: 3, thumb: 4 };
  const type = typeMap[activeTab.value] || 1;

  const formData = new FormData();
  formData.append('accountId', String(queryParams.accountId));
  formData.append('type', String(type));
  formData.append('name', file.name);
  formData.append('file', file);

  uploadMaterial(formData)
    .then(() => {
      ElMessage.success('上传成功');
      fetchData();
    })
    .catch(() => {
      ElMessage.error('上传失败');
    });

  return false; // 阻止默认上传行为
};

// 上传到微信
const handleUploadToWechat = async (row: any) => {
  try {
    await uploadMaterialToWechat(row.id);
    ElMessage.success('上传到微信成功');
    fetchData();
  } catch (error) {
    ElMessage.error('上传到微信失败');
  }
};

// 删除
const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认删除该素材？', '提示', { type: 'warning' });
    await deleteMaterial(row.id);
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败');
    }
  }
};

// 格式化文件大小
const formatFileSize = (bytes: number) => {
  if (!bytes) return '-';
  if (bytes < 1024) return bytes + ' B';
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
};

onMounted(() => {
  fetchAccounts();
});
</script>

<style scoped lang="scss">
.wechat-oa-materials {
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

  .material-card {
    margin-bottom: 16px;

    .material-preview {
      height: 150px;
      overflow: hidden;
      border-radius: 4px;

      .material-placeholder {
        height: 150px;
        display: flex;
        align-items: center;
        justify-content: center;
        background: #f5f7fa;
        color: #909399;
      }
    }

    .material-info {
      padding-top: 8px;

      .material-name {
        font-size: 14px;
        font-weight: 500;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        margin-bottom: 4px;
      }

      .material-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-size: 12px;
        color: #909399;
        margin-bottom: 8px;
      }

      .material-actions {
        display: flex;
        justify-content: space-around;
        border-top: 1px solid #ebeef5;
        padding-top: 8px;
      }
    }
  }

  .el-pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>
