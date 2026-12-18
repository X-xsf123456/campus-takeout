<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>分类管理</h2>
        <p class="sub">维护菜品分类与套餐分类，分类启用后才会在用户端展示。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增分类</el-button>
    </div>

    <div class="card card-pad">
      <el-tabs v-model="type" @tab-change="onTab">
        <el-tab-pane label="菜品分类" name="1" />
        <el-tab-pane label="套餐分类" name="2" />
      </el-tabs>

      <div class="toolbar">
        <el-input v-model="query.name" placeholder="分类名称" clearable style="width: 200px" @keyup.enter="load" />
        <el-button type="primary" :icon="Search" @click="load">查询</el-button>
        <el-button
          :type="batchAllDisabled ? 'success' : 'danger'"
          plain
          :disabled="!selection.length"
          @click="batchToggleStatus"
        >
          {{ batchAllDisabled ? '批量启用' : '批量停用' }}{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <el-button type="danger" plain :disabled="!selection.length" @click="batchDelete">
          批量删除{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <div class="spacer"></div>
        <span class="muted" style="font-size: 12px">共 {{ total }} 个分类</span>
      </div>

      <el-table v-loading="loading" :data="records" @selection-change="selection = $event">
        <el-table-column type="selection" width="42" />
        <el-table-column prop="name" label="分类名称" min-width="200">
          <template #default="{ row }">
            <div class="cat-name">
              <el-icon class="cat-icon"><Dish v-if="type === '1'" /><TakeawayBox v-else /></el-icon>
              {{ row.name }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="90" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="toggle(row)" />
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="justify-content: flex-end; margin-top: 14px"
        @current-change="load"
      />
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑分类' : '新增分类'" width="440px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="如：川湘风味" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Dish, TakeawayBox } from '@element-plus/icons-vue'
import {
  pageCategories,
  saveCategory,
  updateCategory,
  deleteCategory,
  updateCategoryStatus
} from '@/api'
import { fmtTime } from '@/utils/format'

const type = ref('1')
const loading = ref(false)
const records = ref([])
const total = ref(0)
const selection = ref([])
const batchAllDisabled = computed(
  () => selection.value.length > 0 && selection.value.every((row) => Number(row.status) === 0)
)
const query = reactive({ page: 1, pageSize: 10, name: '' })
const dialog = ref(false)
const formRef = ref()
const form = reactive({ id: null, name: '', sort: 0 })

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const data = await pageCategories({ ...query, type: Number(type.value) })
    records.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function onTab() {
  query.page = 1
  load()
}

async function batchToggleStatus() {
  const count = selection.value.length
  const enable = batchAllDisabled.value
  const targetStatus = enable ? 1 : 0
  const action = enable ? '启用' : '停用'
  const confirmed = await ElMessageBox.confirm(
    enable
      ? `确定启用选中的 ${count} 个分类吗？启用后分类下的菜品/套餐恢复展示。`
      : `确定停用选中的 ${count} 个分类吗？停用后该分类下的菜品/套餐将不再展示。`,
    enable ? '批量启用' : '批量停用',
    { type: 'warning', confirmButtonText: `确认${action}`, cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  for (const row of selection.value) {
    await updateCategoryStatus(row.id, targetStatus)
  }
  ElMessage.success(`已${action} ${count} 个分类`)
  selection.value = []
  load()
}

async function batchDelete() {
  const count = selection.value.length
  const confirmed = await ElMessageBox.confirm(
    `确定删除选中的 ${count} 个分类吗？已被菜品/套餐使用的分类可能删除失败。`,
    '批量删除',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  )
    .then(() => true)
    .catch(() => false)
  if (!confirmed) return
  for (const row of selection.value) {
    await deleteCategory(row.id)
  }
  ElMessage.success('批量删除完成')
  selection.value = []
  load()
}

function openCreate() {
  Object.assign(form, { id: null, name: '', sort: records.value.length + 1 })
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, { id: row.id, name: row.name, sort: row.sort })
  dialog.value = true
}

async function toggle(row) {
  try {
    await updateCategoryStatus(row.id, row.status)
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除分类「${row.name}」吗？`, '删除分类', { type: 'warning' })
  await deleteCategory(row.id)
  ElMessage.success('已删除')
  load()
}

async function save() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    const payload = { ...form, type: Number(type.value) }
    if (payload.id) {
      await updateCategory(payload)
    } else {
      await saveCategory(payload)
    }
    ElMessage.success('保存成功')
    dialog.value = false
    load()
  })
}

onMounted(load)
</script>

<style scoped>
.cat-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}
.cat-icon {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: var(--brand-soft);
  display: grid;
  place-items: center;
  font-size: 15px;
}
</style>
