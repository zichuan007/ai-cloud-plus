<template>
  <div class="wechat-oa-fans">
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
        <el-form-item label="昵称">
          <el-input
            v-model="queryParams.nickname"
            placeholder="请输入昵称"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="关注状态">
          <el-select v-model="queryParams.subscribeStatus" placeholder="请选择" clearable>
            <el-option label="已关注" :value="1" />
            <el-option label="已取消" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleSync">同步粉丝</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>粉丝列表</span>
          <span class="total-text">共 {{ total }} 位粉丝</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column label="头像" width="60">
          <template #default="{ row }">
            <el-avatar :size="36" :src="row.headImgUrl" />
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="sex" label="性别" width="60">
          <template #default="{ row }">
            {{ row.sex === 1 ? '男' : row.sex === 2 ? '女' : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="地区" width="120">
          <template #default="{ row }">
            {{ row.province || '' }} {{ row.city || '' }}
          </template>
        </el-table-column>
        <el-table-column prop="subscribeStatus" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.subscribeStatus === 1 ? 'success' : 'danger'">
              {{ row.subscribeStatus === 1 ? '已关注' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="subscribeTime" label="关注时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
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

    <!-- 粉丝详情对话框 -->
    <el-dialog v-model="detailVisible" title="粉丝详情" width="600px">
      <el-descriptions :column="2" border v-if="currentFan">
        <el-descriptions-item label="昵称">{{ currentFan.nickname }}</el-descriptions-item>
        <el-descriptions-item label="性别">
          {{ currentFan.sex === 1 ? '男' : currentFan.sex === 2 ? '女' : '未知' }}
        </el-descriptions-item>
        <el-descriptions-item label="地区">
          {{ currentFan.country }} {{ currentFan.province }} {{ currentFan.city }}
        </el-descriptions-item>
        <el-descriptions-item label="语言">{{ currentFan.language }}</el-descriptions-item>
        <el-descriptions-item label="OpenID">{{ currentFan.openId }}</el-descriptions-item>
        <el-descriptions-item label="关注状态">
          <el-tag :type="currentFan.subscribeStatus === 1 ? 'success' : 'danger'">
            {{ currentFan.subscribeStatus === 1 ? '已关注' : '已取消' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关注时间">{{ currentFan.subscribeTime }}</el-descriptions-item>
        <el-descriptions-item label="最后互动时间">{{ currentFan.lastInteractTime || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { getFanList, syncFans, getAccountList } from '@/api/wechat-oa';

// 公众号列表
const accountList = ref<any[]>([]);

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  accountId: undefined as number | undefined,
  nickname: '',
  subscribeStatus: undefined as number | undefined,
});

// 表格数据
const tableData = ref<any[]>([]);
const total = ref(0);
const loading = ref(false);

// 详情对话框
const detailVisible = ref(false);
const currentFan = ref<any>(null);

// 获取数据
const fetchData = async () => {
  if (!queryParams.accountId) {
    tableData.value = [];
    total.value = 0;
    return;
  }
  loading.value = true;
  try {
    const res = await getFanList(queryParams);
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
  queryParams.nickname = '';
  queryParams.subscribeStatus = undefined;
  handleQuery();
};

// 同步粉丝
const handleSync = async () => {
  if (!queryParams.accountId) {
    ElMessage.warning('请先选择公众号');
    return;
  }
  try {
    await syncFans(queryParams.accountId);
    ElMessage.success('同步任务已提交，请稍后刷新查看');
  } catch (error) {
    ElMessage.error('同步失败');
  }
};

// 查看详情
const handleDetail = async (row: any) => {
  currentFan.value = row;
  detailVisible.value = true;
};

onMounted(() => {
  fetchAccounts();
});
</script>

<style scoped lang="scss">
.wechat-oa-fans {
  .search-card {
    margin-bottom: 16px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .total-text {
        color: #909399;
        font-size: 14px;
      }
    }
  }

  .el-pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>
