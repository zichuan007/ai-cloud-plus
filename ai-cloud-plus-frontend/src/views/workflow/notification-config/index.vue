<template>
  <div class="page-container">
    <el-card class="card-container" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>流程通知配置</span>
          <el-button type="primary" @click="handleSave" :loading="saving">
            保存配置
          </el-button>
        </div>
      </template>

      <el-form :model="form" label-width="120px">
        <!-- 渠道选择 -->
        <el-form-item label="启用渠道">
          <el-checkbox-group v-model="form.enabledChannels">
            <el-checkbox
              v-for="channel in channels"
              :key="channel.code"
              :label="channel.code"
            >
              {{ channel.name }}
              <el-tag
                v-if="!isConfigured(channel.code)"
                size="small"
                type="warning"
              >
                未配置
              </el-tag>
              <el-tag v-else size="small" type="success">已配置</el-tag>
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <!-- 渠道参数配置 -->
        <el-divider>渠道参数配置</el-divider>
        <el-tabs v-model="activeTab">
          <!-- 飞书配置 -->
          <el-tab-pane label="飞书" name="feishu">
            <el-form-item label="App ID">
              <el-input
                v-model="form.feishu.app_id"
                placeholder="请输入飞书 App ID"
              />
            </el-form-item>
            <el-form-item label="App Secret">
              <el-input
                v-model="form.feishu.app_secret"
                type="password"
                show-password
                placeholder="请输入 App Secret"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                @click="testChannel('feishu')"
                :loading="testing === 'feishu'"
              >
                测试连接
              </el-button>
            </el-form-item>
          </el-tab-pane>

          <!-- 钉钉配置 -->
          <el-tab-pane label="钉钉" name="dingtalk">
            <el-form-item label="Webhook">
              <el-input
                v-model="form.dingtalk.webhook"
                type="textarea"
                :rows="2"
                placeholder="https://oapi.dingtalk.com/robot/send?access_token=..."
              />
            </el-form-item>
            <el-form-item label="Secret">
              <el-input
                v-model="form.dingtalk.secret"
                type="password"
                show-password
                placeholder="签名密钥（可选）"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                @click="testChannel('dingtalk')"
                :loading="testing === 'dingtalk'"
              >
                测试连接
              </el-button>
            </el-form-item>
          </el-tab-pane>

          <!-- 企业微信配置 -->
          <el-tab-pane label="企业微信" name="wechat_work">
            <el-form-item label="Corp ID">
              <el-input
                v-model="form.wechat_work.corp_id"
                placeholder="企业ID"
              />
            </el-form-item>
            <el-form-item label="Corp Secret">
              <el-input
                v-model="form.wechat_work.corp_secret"
                type="password"
                show-password
                placeholder="应用Secret"
              />
            </el-form-item>
            <el-form-item label="Agent ID">
              <el-input
                v-model="form.wechat_work.agent_id"
                placeholder="应用AgentId"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                @click="testChannel('wechat_work')"
                :loading="testing === 'wechat_work'"
              >
                测试连接
              </el-button>
            </el-form-item>
          </el-tab-pane>
        </el-tabs>

        <!-- 通知触发规则 -->
        <el-divider>通知触发规则</el-divider>
        <el-table :data="form.rules" border stripe>
          <el-table-column
            prop="eventType"
            label="触发事件"
            width="180"
            align="center"
          >
            <template #default="{ row }">
              <el-select v-model="row.eventType" placeholder="选择事件">
                <el-option label="任务创建" value="TASK_CREATED" />
                <el-option label="任务完成" value="TASK_COMPLETED" />
                <el-option label="流程结束" value="PROCESS_COMPLETED" />
                <el-option label="任务超时" value="TASK_TIMEOUT" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column
            prop="receiverType"
            label="通知对象"
            width="180"
            align="center"
          >
            <template #default="{ row }">
              <el-select v-model="row.receiverType" placeholder="选择对象">
                <el-option label="当前审批人" value="ASSIGNEE" />
                <el-option label="流程发起人" value="INITIATOR" />
                <el-option label="指定人员" value="SPECIFIC" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column prop="channels" label="通知渠道" align="center">
            <template #default="{ row }">
              <el-checkbox-group v-model="row.channels">
                <el-checkbox
                  v-for="ch in form.enabledChannels"
                  :key="ch"
                  :label="ch"
                >
                  {{ getChannelName(ch) }}
                </el-checkbox>
              </el-checkbox-group>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" align="center">
            <template #default="{ $index }">
              <el-button type="danger" link @click="removeRule($index)"
                >删除</el-button
              >
            </template>
          </el-table-column>
        </el-table>
        <el-button
          type="primary"
          link
          @click="addRule"
          style="margin-top: 12px"
        >
          + 添加规则
        </el-button>

        <!-- 测试通知 -->
        <el-divider>发送测试通知</el-divider>
        <el-form-item label="测试渠道">
          <el-checkbox-group v-model="testChannels">
            <el-checkbox
              v-for="ch in form.enabledChannels"
              :key="ch"
              :label="ch"
            >
              {{ getChannelName(ch) }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item>
          <el-button
            type="success"
            @click="handleSendTest"
            :loading="sendingTest"
            :disabled="testChannels.length === 0"
          >
            发送测试通知
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { ElMessage } from "element-plus";
import {
  getNotificationChannels,
  testNotificationChannel,
  sendTestNotification,
  getNotifyConfigs,
  saveNotifyConfigs,
} from "@/api/workflow";

const loading = ref(false);
const saving = ref(false);
const testing = ref<string | null>(null);
const sendingTest = ref(false);
const activeTab = ref("feishu");
const testChannels = ref<string[]>([]);

const channels = ref<Array<{ code: string; name: string }>>([
  { code: "feishu", name: "飞书" },
  { code: "dingtalk", name: "钉钉" },
  { code: "wechat_work", name: "企业微信" },
]);

const form = reactive({
  enabledChannels: [] as string[],
  feishu: { app_id: "", app_secret: "" },
  dingtalk: { webhook: "", secret: "" },
  wechat_work: { corp_id: "", corp_secret: "", agent_id: "" },
  rules: [
    { eventType: "TASK_CREATED", receiverType: "ASSIGNEE", channels: [] },
    { eventType: "PROCESS_COMPLETED", receiverType: "INITIATOR", channels: [] },
  ],
});

onMounted(async () => {
  await fetchChannels();
  await fetchConfigs();
});

async function fetchChannels() {
  loading.value = true;
  try {
    const res = await getNotificationChannels();
    if (res.code === 200 && res.data) {
      channels.value = res.data;
    }
  } catch (error: any) {
    console.error("获取渠道列表失败:", error);
  } finally {
    loading.value = false;
  }
}

async function fetchConfigs() {
  try {
    const res = await getNotifyConfigs();
    if (res.code === 200 && res.data) {
      form.rules = res.data.map((item: any) => ({
        id: item.id,
        eventType: item.eventType,
        receiverType: item.channelCodes?.split(',')[0] || 'ASSIGNEE',
        channels: item.channelCodes?.split(',') || [],
      }));
    }
  } catch (error: any) {
    console.error("获取通知配置失败:", error);
  }
}

function isConfigured(channel: string): boolean {
  switch (channel) {
    case "feishu":
      return !!(form.feishu.app_id && form.feishu.app_secret);
    case "dingtalk":
      return !!form.dingtalk.webhook;
    case "wechat_work":
      return !!(
        form.wechat_work.corp_id &&
        form.wechat_work.corp_secret &&
        form.wechat_work.agent_id
      );
    default:
      return false;
  }
}

function getChannelName(code: string): string {
  return channels.value.find((c) => c.code === code)?.name || code;
}

function addRule() {
  form.rules.push({ eventType: "", receiverType: "", channels: [] });
}

function removeRule(index: number) {
  form.rules.splice(index, 1);
}

async function testChannel(channel: string) {
  if (!isConfigured(channel)) {
    ElMessage.warning("请先完成渠道配置");
    return;
  }

  testing.value = channel;
  try {
    const config = form[channel as keyof typeof form];
    await testNotificationChannel(channel, config as Record<string, any>);
    ElMessage.success(`${getChannelName(channel)} 连接测试成功`);
  } catch (error: any) {
    ElMessage.error(
      `${getChannelName(channel)} 连接测试失败: ${error.message}`,
    );
  } finally {
    testing.value = null;
  }
}

async function handleSendTest() {
  if (testChannels.value.length === 0) {
    ElMessage.warning("请选择测试渠道");
    return;
  }

  sendingTest.value = true;
  try {
    const configs: Record<string, any> = {};
    for (const ch of testChannels.value) {
      configs[ch] = form[ch as keyof typeof form];
    }

    await sendTestNotification(testChannels.value, configs);
    ElMessage.success("测试通知已发送，请检查对应渠道");
  } catch (error: any) {
    ElMessage.error(`发送测试通知失败: ${error.message}`);
  } finally {
    sendingTest.value = false;
  }
}

async function handleSave() {
  saving.value = true;
  try {
    const configs = form.rules.map((rule: any) => ({
      id: rule.id || null,
      processKey: '*',
      nodeId: null,
      eventType: rule.eventType,
      channelCodes: rule.channels.join(','),
      templateCode: `tpl_${rule.eventType.toLowerCase()}`,
      enabled: 1,
    }));
    await saveNotifyConfigs(configs);
    ElMessage.success("配置保存成功");
  } catch (error: any) {
    ElMessage.error(`配置保存失败: ${error.message}`);
  } finally {
    saving.value = false;
  }
}
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}
</style>
