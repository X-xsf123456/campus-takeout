<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>套餐管理</h2>
        <p class="sub">组合菜品为套餐，设置套餐价与起售状态，套餐内菜品停售时无法起售。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增套餐</el-button>
    </div>

    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="query.name" placeholder="套餐名称" clearable style="width: 180px" @keyup.enter="search" />
        <el-select v-if="isAdmin" v-model="query.merchantId" placeholder="全部商家" clearable style="width: 170px">
          <el-option v-for="m in merchants" :key="m.id" :label="m.name" :value="m.id" />
        </el-select>
        <el-select v-model="query.categoryId" placeholder="套餐分类" clearable style="width: 150px">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="起售中" :value="1" />
          <el-option label="已停售" :value="0" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button
          :type="batchAllOff ? 'success' : 'warning'"
          plain
          :disabled="!selection.length"
          @click="batchToggleStatus"
        >
          {{ batchAllOff ? '批量起售' : '批量停售' }}{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <el-button type="danger" plain :disabled="!selection.length" @click="removeBatch">
          批量删除{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <div class="spacer"></div>
      </div>

      <el-table v-loading="loading" :data="records" @selection-change="selection = $event">
        <el-table-column type="selection" width="42" />
        <el-table-column label="套餐" min-width="260">
          <template #default="{ row }">
            <div class="meal-cell">
              <img :src="row.image || '/favicon.svg'" alt="" />
              <div>
                <b>{{ row.name }}</b>
                <div class="muted small">{{ row.description || '暂无描述' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="merchantName" label="商家" width="150" />
        <el-table-column prop="categoryName" label="分类" width="110" />
        <el-table-column label="套餐价" width="100">
          <template #default="{ row }"><span class="price">¥{{ money(row.price) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="toggle(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="removeOne(row)">删除</el-button>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑套餐' : '新增套餐'" width="720px" top="5vh">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="86px">
        <div class="form-grid">
          <el-form-item label="套餐名称" prop="name">
            <el-input v-model="form.name" placeholder="如：黄焖鸡单人套餐" />
          </el-form-item>
          <el-form-item v-if="isAdmin" label="所属商家" prop="merchantId">
            <el-select v-model="form.merchantId" style="width: 100%" @change="loadDishes">
              <el-option v-for="m in merchants" :key="m.id" :label="m.name" :value="m.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="套餐分类" prop="categoryId">
            <el-select v-model="form.categoryId" style="width: 100%">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="套餐价格" prop="price">
            <el-input-number v-model="form.price" :min="0.01" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="套餐图片" class="full">
            <div class="upload-row">
              <img class="preview" :src="form.image || '/favicon.svg'" alt="" />
              <el-upload :show-file-list="false" :http-request="doUpload" accept="image/*">
                <el-button :icon="Upload">上传图片</el-button>
              </el-upload>
              <el-input v-model="form.image" placeholder="或填写图片地址" style="flex: 1" />
            </div>
          </el-form-item>
          <el-form-item label="描述" class="full">
            <el-input v-model="form.description" type="textarea" :rows="2" maxlength="150" show-word-limit />
          </el-form-item>
          <el-form-item label="包含菜品" class="full">
            <div class="dish-picker">
              <div class="picker-head">
                <span class="muted small">勾选套餐包含的菜品，并设置份数</span>
              </div>
              <div
                v-for="d in dishOptions"
                :key="d.id"
                class="pick-row"
                :class="{ picked: isPicked(d.id) }"
                @click="togglePick(d)"
              >
                <el-checkbox
                  :model-value="isPicked(d.id)"
                  @click.stop
                  @change="onPick(d, $event)"
                />
                <img :src="d.image || '/favicon.svg'" alt="" />
                <div class="pick-name">
                  <b>{{ d.name }}</b>
                  <span class="muted small">¥{{ money(d.price) }}</span>
                </div>
                <el-input-number
                  v-if="isPicked(d.id)"
                  :model-value="copiesOf(d.id)"
                  :min="1"
                  size="small"
                  style="width: 100px"
                  @click.stop
                  @update:model-value="setCopies(d.id, $event)"
                />
              </div>
              <el-empty v-if="!dishOptions.length" description="该商家暂无菜品" :image-size="70" />
            </div>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Upload } from '@element-plus/icons-vue'
import {
  pageSetmeals,
  getSetmeal,
  saveSetmeal,
  updateSetmeal,
  deleteSetmeals,
  updateSetmealStatus,
  listMerchants,
  pageCategories,
  pageDishes,
  uploadFile
} from '@/api'
import { useUserStore } from '@/store/user'
import { money } from '@/utils/format'

const store = useUserStore()
const isAdmin = computed(() => store.role === 1)

const loading = ref(false)
const saving = ref(false)
const records = ref([])
const total = ref(0)
const selection = ref([])
const batchAllOff = computed(
  () => selection.value.length > 0 && selection.value.every((row) => Number(row.status) === 0)
)
const merchants = ref([])
const categories = ref([])
const dishOptions = ref([])
const picked = ref([])

const query = reactive({ page: 1, pageSize: 8, name: '', merchantId: null, categoryId: null, status: null })
const dialog = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  merchantId: null,
  categoryId: null,
  name: '',
  price: 20,
  image: '',
  description: '',
  status: 1
})
const rules = {
  name: [{ required: true, message: '请输入套餐名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  merchantId: [{ required: true, message: '请选择商家', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const data = await pageSetmeals({ ...query })
    records.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  Object.assign(query, { page: 1, name: '', merchantId: null, categoryId: null, status: null })
  load()
}

function isPicked(id) {
  return picked.value.some((p) => p.dishId === id)
}

function copiesOf(id) {
  const item = picked.value.find((p) => p.dishId === id)
  return item ? item.copies : 1
}

function setCopies(id, copies) {
  const item = picked.value.find((p) => p.dishId === id)
  if (item) item.copies = copies
}

function onPick(dish, checked) {
  if (checked) {
    if (isPicked(dish.id)) return
    picked.value.push({
      dishId: dish.id,
      name: dish.name,
      price: Number(dish.price),
      copies: 1
    })
  } else {
    picked.value = picked.value.filter((p) => p.dishId !== dish.id)
  }
}

function togglePick(dish) {
  onPick(dish, !isPicked(dish.id))
}

async function loadDishes() {
  const merchantId = isAdmin.value ? form.merchantId : store.merchantId
  if (!merchantId) {
    dishOptions.value = []
    return
  }
  const data = await pageDishes({ page: 1, pageSize: 200, merchantId })
  dishOptions.value = data.records || []
}

async function openCreate() {
  Object.assign(form, {
    id: null,
    merchantId: isAdmin.value ? query.merchantId : store.merchantId,
    categoryId: null,
    name: '',
    price: 20,
    image: '',
    description: '',
    status: 1
  })
  picked.value = []
  await loadDishes()
  dialog.value = true
}

async function openEdit(row) {
  const detail = await getSetmeal(row.id)
  Object.assign(form, {
    id: detail.id,
    merchantId: detail.merchantId,
    categoryId: detail.categoryId,
    name: detail.name,
    price: Number(detail.price),
    image: detail.image,
    description: detail.description,
    status: detail.status
  })
  await loadDishes()
  picked.value = (detail.setmealDishes || []).map((d) => ({
    dishId: d.dishId,
    name: d.name,
    price: Number(d.price),
    copies: d.copies || 1
  }))
  dialog.value = true
}

async function doUpload({ file }) {
  form.image = await uploadFile(file)
  ElMessage.success('上传成功')
}

async function save() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    if (!picked.value.length) {
      ElMessage.warning('请至少选择一个菜品')
      return
    }
    saving.value = true
    try {
      const payload = {
        ...form,
        setmealDishes: picked.value.map((p) => ({
          dishId: p.dishId,
          name: p.name,
          price: p.price,
          copies: p.copies
        }))
      }
      if (payload.id) {
        await updateSetmeal(payload)
      } else {
        await saveSetmeal(payload)
      }
      ElMessage.success('保存成功')
      dialog.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

async function toggle(row) {
  try {
    await updateSetmealStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '已起售' : '已停售')
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
  }
}

async function removeOne(row) {
  await ElMessageBox.confirm(`确定删除套餐「${row.name}」吗？`, '删除套餐', { type: 'warning' })
  await deleteSetmeals([row.id])
  ElMessage.success('已删除')
  load()
}

async function batchToggleStatus() {
  const enable = batchAllOff.value
  const targetStatus = enable ? 1 : 0
  const action = enable ? '起售' : '停售'
  await ElMessageBox.confirm(
    `确定${action}选中的 ${selection.value.length} 个套餐吗？`,
    `批量${action}`,
    { type: 'warning' }
  )
  for (const row of selection.value) {
    await updateSetmealStatus(row.id, targetStatus)
  }
  ElMessage.success(`已批量${action}`)
  selection.value = []
  load()
}

async function removeBatch() {
  await ElMessageBox.confirm(`确定删除选中的 ${selection.value.length} 个套餐吗？`, '批量删除', { type: 'warning' })
  await deleteSetmeals(selection.value.map((r) => r.id))
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  load()
  merchants.value = (await listMerchants()) || []
  const data = await pageCategories({ page: 1, pageSize: 100, type: 2 })
  categories.value = data.records || []
})
</script>

<style scoped>
.meal-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.meal-cell img {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  object-fit: cover;
  background: #f4f8f6;
}
.small {
  font-size: 12px;
  line-height: 1.5;
}
.upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}
.preview {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  object-fit: cover;
  border: 1px solid var(--line);
}
.dish-picker {
  width: 100%;
  max-height: 280px;
  overflow-y: auto;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 8px 12px;
}
.picker-head {
  padding: 4px 0 8px;
}
.pick-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 0;
  border-bottom: 1px dashed #eef4f0;
  cursor: pointer;
  user-select: none;
}
.pick-row:last-child {
  border-bottom: none;
}
.pick-row img {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  object-fit: cover;
}
.pick-name {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.pick-name b {
  font-size: 13px;
}
.pick-row.picked {
  background: #f7fcf9;
}
</style>
