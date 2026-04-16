<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>节点审批人配置</span>
          <div>
            <el-select v-model="selectedProcessKey" placeholder="选择流程" @change="loadConfigs" style="width: 200px; margin-right: 10px;">
              <el-option v-for="p in processList" :key="p.key" :label="p.name" :value="p.key" />
            </el-select>
            <el-button type="primary" :icon="Plus" @click="handleCreate" :disabled="!selectedProcessKey">新增配置</el-button>
          </div>
        </div>
      </template>

      <el-table :data="configList" v-loading="loading" border stripe>
        <el-table-column prop="nodeId" label="节点ID" width="180" />
        <el-table-column prop="nodeName" label="节点名称" width="150" />
        <el-table-column prop="assigneeType" label="审批人类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ typeMap[row.assigneeType] || row.assigneeType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="signType" label="审批方式" width="120">
          <template #default="{ row }">
            <el-tag :type="row.signType === 'COUNTER_SIGN' ? 'warning' : 'success'">
              {{ signMap[row.signType] || row.signType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="emptyHandler" label="空处理" width="120" />
        <el-table-column prop="assigneeConfig" label="配置详情" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 配置对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
        <el-form-item label="流程定义Key" prop="processDefKey">
          <el-input v-model="formData.processDefKey" :disabled="!!formData.id" />
        </el-form-item>
        <el-form-item label="节点ID" prop="nodeId">
          <el-input v-model="formData.nodeId" :disabled="!!formData.id" />
        </el-form-item>
        <el-form-item label="节点名称" prop="nodeName">
          <el-input v-model="formData.nodeName" />
        </el-form-item>
        <el-form-item label="审批人类型" prop="assigneeType">
          <el-select v-model="formData.assigneeType" @change="onTypeChange">
            <el-option label="审批组" value="GROUP" />
            <el-option label="指定人员" value="USER" />
            <el-option label="指定角色" value="ROLE" />
            <el-option label="部门主管" value="DEPT_LEADER" />
            <el-option label="表单字段" value="FORM_FIELD" />
          </el-select>
        </el-form-item>
        
        <!-- 动态配置区域 -->
        <el-form-item label="审批组ID" v-if="formData.assigneeType === 'GROUP'" prop="groupId">
          <el-input-number v-model="configJson.groupId" :min="1" />
        </el-form-item>
        <el-form-item label="用户ID列表" v-if="formData.assigneeType === 'USER'" prop="userIds">
          <el-input v-model="userIdsInput" placeholder="逗号分隔，如: 2,5,8" />
        </el-form-item>
        <el-form-item label="角色ID列表" v-if="formData.assigneeType === 'ROLE'" prop="roleIds">
          <el-input v-model="roleIdsInput" placeholder="逗号分隔，如: 3,4" />
        </el-form-item>
        <el-form-item label="主管层级" v-if="formData.assigneeType === 'DEPT_LEADER'" prop="level">
          <el-select v-model="configJson.level">
            <el-option label="一级主管" :value="1" />
            <el-option label="二级主管" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="表单字段Key" v-if="formData.assigneeType === 'FORM_FIELD'" prop="formFieldKey">
          <el-input v-model="configJson.formFieldKey" placeholder="如: projectManagerId" />
        </el-form-item>

        <el-form-item label="审批方式" prop="signType">
          <el-radio-group v-model="formData.signType">
            <el-radio label="OR_SIGN">或签（一人通过即可）</el-radio>
            <el-radio label="COUNTER_SIGN">会签（需所有人同意）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="找不到人时" prop="emptyHandler">
          <el-select v-model="formData.emptyHandler">
            <el-option label="转交管理员" value="TO_ADMIN" />
            <el-option label="转交发起人" value="TO_INITIATOR" />
            <el-option label="自动跳过" value="SKIP" />
            <el-option label="自动驳回" value="REJECT" />
          </el-select>
        </el-form-item>
        <el-form-item label="允许转交">
          <el-switch v-model="formData.allowTransfer" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="允许加签">
          <el-switch v-model="formData.allowAddSign" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import {
  getNodeConfigsByProcess,
  createNodeConfig,
  updateNodeConfig,
  deleteNodeConfig,
  getDefinitionList,
} from '@/api/workflow';
import type { NodeAssigneeConfigVO } from '@/types';

const typeMap: Record<string, string> = {
  GROUP: '审批组',
  USER: '指定人员',
  ROLE: '指定角色',
  DEPT_LEADER: '部门主管',
  FORM_FIELD: '表单字段',
};

const signMap: Record<string, string> = {
  OR_SIGN: '或签',
  COUNTER_SIGN: '会签',
};

// 流程列表
const processList = ref<Array<{ key: string; name: string }>>([]);
const selectedProcessKey = ref('');

const configList = ref<NodeAssigneeConfigVO[]>([]);
const loading = ref(false);
const dialogVisible = ref(false);
const dialogTitle = ref('');
const submitLoading = ref(false);
const formRef = ref<FormInstance>();

const formData = reactive<NodeAssigneeConfigVO>({
  id: undefined,
  processDefKey: '',
  nodeId: '',
  nodeName: '',
  assigneeType: 'GROUP',
  assigneeConfig: '{}',
  signType: 'OR_SIGN',
  emptyHandler: 'TO_ADMIN',
  allowTransfer: 1,
  allowAddSign: 1,
});

const configJson = reactive<Record<string, any>>({});
const userIdsInput = ref('');
const roleIdsInput = ref('');

const formRules = {
  processDefKey: [{ required: true, message: '请输入流程定义Key', trigger: 'blur' }],
  nodeId: [{ required: true, message: '请输入节点ID', trigger: 'blur' }],
  assigneeType: [{ required: true, message: '请选择审批人类型', trigger: 'change' }],
};

const loadConfigs = async () => {
  if (!selectedProcessKey.value) return;
  loading.value = true;
  try {
    const res = await getNodeConfigsByProcess(selectedProcessKey.value);
    configList.value = Array.isArray(res) ? res : [];
  } catch (error) {
    ElMessage.error('加载配置失败');
  } finally {
    loading.value = false;
  }
};

const loadProcessList = async () => {
  try {
    const res = await getDefinitionList({ current: 1, size: 100 });
    processList.value = (Array.isArray(res) ? res : []).map((item: any) => ({
      key: item.key || item.processDefinitionKey,
      name: item.name || item.processDefinitionName,
    }));
  } catch (error) {
    console.error('获取流程列表失败:', error);
  }
};

const handleCreate = () => {
  dialogTitle.value = '新增节点配置';
  Object.assign(formData, {
    id: undefined,
    processDefKey: selectedProcessKey.value,
    nodeId: '',
    nodeName: '',
    assigneeType: 'GROUP',
    assigneeConfig: '{}',
    signType: 'OR_SIGN',
    emptyHandler: 'TO_ADMIN',
    allowTransfer: 1,
    allowAddSign: 1,
  });
  Object.assign(configJson, { groupId: 1 });
  userIdsInput.value = '';
  roleIdsInput.value = '';
  dialogVisible.value = true;
};

const handleEdit = (row: NodeAssigneeConfigVO) => {
  dialogTitle.value = '编辑节点配置';
  Object.assign(formData, row);
  try {
    const json = JSON.parse(row.assigneeConfig || '{}');
    Object.assign(configJson, json);
    userIdsInput.value = (json.userIds || []).join(',');
    roleIdsInput.value = (json.roleIds || []).join(',');
  } catch {
    Object.assign(configJson, {});
    userIdsInput.value = '';
    roleIdsInput.value = '';
  }
  dialogVisible.value = true;
};

const onTypeChange = () => {
  Object.assign(configJson, {});
  userIdsInput.value = '';
  roleIdsInput.value = '';
};

const handleSubmit = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    
    // 构建 JSON 配置
    const json: Record<string, any> = {};
    if (formData.assigneeType === 'GROUP') json.groupId = configJson.groupId;
    if (formData.assigneeType === 'USER') json.userIds = userIdsInput.value.split(',').map(Number).filter(Boolean);
    if (formData.assigneeType === 'ROLE') json.roleIds = roleIdsInput.value.split(',').map(Number).filter(Boolean);
    if (formData.assigneeType === 'DEPT_LEADER') json.level = configJson.level || 1;
    if (formData.assigneeType === 'FORM_FIELD') json.formFieldKey = configJson.formFieldKey;
    
    formData.assigneeConfig = JSON.stringify(json);
    
    submitLoading.value = true;
    try {
      if (formData.id) {
        await updateNodeConfig(String(formData.id), formData);
        ElMessage.success('更新成功');
      } else {
        await createNodeConfig(formData);
        ElMessage.success('创建成功');
      }
      dialogVisible.value = false;
      loadConfigs();
    } catch (error) {
      ElMessage.error('操作失败');
    } finally {
      submitLoading.value = false;
    }
  });
};

const handleDelete = async (row: NodeAssigneeConfigVO) => {
  await ElMessageBox.confirm('确定删除该配置吗？', '提示', { type: 'warning' });
  try {
    await deleteNodeConfig(String(row.id));
    ElMessage.success('删除成功');
    loadConfigs();
  } catch (error) {
    ElMessage.error('删除失败');
  }
};

onMounted(async () => {
  await loadProcessList();
  if (processList.value.length > 0) {
    selectedProcessKey.value = processList.value[0].key;
    loadConfigs();
  }
});
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
