<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>菜单管理</span>
          <el-button type="primary" @click="handleAdd(null)">
            <el-icon><Plus /></el-icon>
            新增菜单
          </el-button>
        </div>
      </template>

      <!-- 树形表格展示 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        row-key="id"
        default-expand-all
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        stripe
      >
        <el-table-column prop="name" label="菜单名称" min-width="200">
          <template #default="{ row }">
            <div class="menu-name-cell">
              <el-icon v-if="row.icon" class="menu-icon"
                ><component :is="row.icon"
              /></el-icon>
              <span :class="{ 'is-bold': row.type === 1 }">{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag
              :type="
                row.type === 1
                  ? 'primary'
                  : row.type === 2
                    ? 'success'
                    : 'warning'
              "
              size="small"
            >
              {{ typeMap[row.type] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="permission"
          label="权限标识"
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column
          prop="path"
          label="路由路径"
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 1 ? 'success' : 'danger'"
              size="small"
            >
              {{ row.status === 1 ? "正常" : "停用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="70" align="center" />
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button text type="primary" @click="handleAdd(row)"
                >新增</el-button
              >
              <el-button text type="primary" @click="handleEdit(row)"
                >编辑</el-button
              >
              <el-button text type="danger" @click="handleDelete(row)"
                >删除</el-button
              >
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 菜单表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      append-to-body
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="menuOptions"
            :props="{ label: 'name', value: 'id', children: 'children' } as any"
            placeholder="请选择上级菜单"
            check-strictly
            default-expand-all
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="type">
          <el-radio-group v-model="formData.type">
            <el-radio :value="1">目录</el-radio>
            <el-radio :value="2">菜单</el-radio>
            <el-radio :value="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item v-if="formData.type !== 3" label="菜单图标" prop="icon">
          <el-input
            v-model="formData.icon"
            placeholder="请输入图标名称 (如 User)"
          />
        </el-form-item>
        <el-form-item v-if="formData.type !== 3" label="路由路径" prop="path">
          <el-input v-model="formData.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item
          v-if="formData.type === 2"
          label="组件路径"
          prop="component"
        >
          <el-input
            v-model="formData.component"
            placeholder="如 rbac/users/index"
          />
        </el-form-item>
        <el-form-item label="权限标识" prop="permission">
          <el-input v-model="formData.permission" placeholder="如 user:list" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="formData.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, defineOptions } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import { ElMessage, ElMessageBox } from "element-plus";
import { Plus } from "@element-plus/icons-vue";
import {
  getMenuTree,
  createMenu,
  updateMenu,
  deleteMenu,
} from "@/api/rbac/menu";
import type { MenuTree } from "@/types";

// 定义组件名称，用于 Keep-Alive 缓存
defineOptions({ name: "RbacMenus" });

const typeMap: Record<number, string> = { 1: "目录", 2: "菜单", 3: "按钮" };

const loading = ref(false);
const tableData = ref<MenuTree[]>([]);
const dialogVisible = ref(false);
const isEdit = ref(false);

const formData = reactive({
  id: undefined as number | undefined,
  parentId: 0,
  name: "",
  type: 2,
  icon: "",
  path: "",
  component: "",
  permission: "",
  sort: 0,
  status: 1,
});

const formRef = ref<FormInstance>();
const formRules: FormRules = {
  name: [{ required: true, message: "请输入菜单名称", trigger: "blur" }],
  type: [{ required: true, message: "请选择菜单类型", trigger: "change" }],
};

const dialogTitle = computed(() => (isEdit.value ? "编辑菜单" : "新增菜单"));

// 构建树形选择器的数据（包含“顶级菜单”选项）
const menuOptions = computed(() => [
  { id: 0, name: "顶级菜单", children: tableData.value },
]);

onMounted(() => fetchData());

async function fetchData() {
  loading.value = true;
  try {
    const res = await getMenuTree();
    // 确保后端返回的数据是树形结构
    // 如果后端返回的是扁平列表，这里需要转换。
    // 假设 getMenuTree 返回的已经是树，或者前端处理。
    // 为保险起见，如果 res 是数组且没有 children，可以尝试转换（视后端实现而定）。
    // 这里直接使用返回值，因为 API 命名暗示是 Tree。
    tableData.value = Array.isArray(res) ? res : [];
  } finally {
    loading.value = false;
  }
}

function handleAdd(row: MenuTree | null) {
  isEdit.value = false;
  formData.id = undefined;
  formData.parentId = row?.id || 0;
  formData.name = "";
  formData.type = row ? 2 : 1; // 如果是在节点下新增，默认是菜单；顶级默认是目录
  formData.icon = "";
  formData.path = "";
  formData.component = "";
  formData.permission = "";
  formData.sort = 0;
  formData.status = 1;
  dialogVisible.value = true;
}

function handleEdit(row: MenuTree) {
  isEdit.value = true;
  Object.assign(formData, row);
  dialogVisible.value = true;
}

async function handleSubmit() {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    try {
      if (isEdit.value && formData.id) {
        await updateMenu(formData.id, formData);
        ElMessage.success("更新成功");
      } else {
        await createMenu(formData);
        ElMessage.success("创建成功");
      }
      dialogVisible.value = false;
      fetchData();
    } catch {
      /* ignore */
    }
  });
}

async function handleDelete(row: MenuTree) {
  await ElMessageBox.confirm(`确定删除菜单 "${row.name}" 吗?`, "提示", {
    type: "warning",
  });
  try {
    await deleteMenu(row.id);
    ElMessage.success("删除成功");
    fetchData();
  } catch {
    /* ignore */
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
.table-actions {
  display: flex;
  justify-content: center;
  gap: 8px;
}
</style>
