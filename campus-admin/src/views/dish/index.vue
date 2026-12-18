<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>菜品管理</h2>
        <p class="sub">维护食堂菜品、价格、口味、库存与上下架状态，库存低于阈值自动预警。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增菜品</el-button>
    </div>

    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="query.name" placeholder="菜品名称" clearable style="width: 180px" @keyup.enter="search" />
        <el-select v-if="isAdmin" v-model="query.merchantId" placeholder="全部商家" clearable style="width: 170px">
          <el-option v-for="m in merchants" :key="m.id" :label="m.name" :value="m.id" />
        </el-select>
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 150px">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="上架状态" clearable style="width: 130px">
          <el-option label="起售中" :value="1" />
          <el-option label="已停售" :value="0" />
        </el-select>
        <el-checkbox v-model="query.warningOnly" label="只看库存预警" />
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button
          :type="batchAllOff ? 'success' : 'warning'"
          plain
          :disabled="!selection.length"
          @click="batchToggleStatus"
        >
          {{ batchAllOff ? '批量起售' : '批量停售' }}{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <el-button type="danger" plain :icon="Delete" :disabled="!selection.length" @click="removeBatch">
          批量删除{{ selection.length ? `（${selection.length}）` : '' }}
        </el-button>
        <div class="spacer"></div>
      </div>

      <el-table v-loading="loading" :data="records" @selection-change="selection = $event">
        <el-table-column type="selection" width="42" />
        <el-table-column label="菜品" min-width="240">
          <template #default="{ row }">
            <div class="dish-cell">
              <img class="dish-img" :src="row.image || '/favicon.svg'" alt="" />
              <div>
                <b>{{ row.name }}</b>
                <div class="muted small">{{ row.description || '暂无描述' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="merchantName" label="商家" width="150" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="110" />
        <el-table-column label="价格" width="100">
          <template #default="{ row }"><span class="price">¥{{ money(row.price) }}</span></template>
        </el-table-column>
        <el-table-column label="库存" width="120">
          <template #default="{ row }">
            <el-tag :type="row.stock <= row.warningStock ? 'danger' : 'success'" effect="light" round size="small">
              {{ row.stock }}
            </el-tag>
            <span class="muted small"> / 预警 {{ row.warningStock }}</span>
          </template>
        </el-table-column>
        <el-table-column label="销量" width="90">
          <template #default="{ row }">{{ row.sold }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="toggle(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="openStock(row)">库存</el-button>
            <el-button link type="danger" @click="removeOne(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[8, 15, 30]"
        layout="total, sizes, prev, pager, next"
        style="justify-content: flex-end; margin-top: 14px"
        @current-change="load"
        @size-change="load"
      />
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑菜品' : '新增菜品'" width="680px" top="6vh">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="86px">
        <div class="form-grid">
          <el-form-item label="菜品名称" prop="name">
            <el-input v-model="form.name" placeholder="如：麻辣香锅（微辣）" />
          </el-form-item>
          <el-form-item v-if="isAdmin" label="所属商家" prop="merchantId">
            <el-select v-model="form.merchantId" placeholder="选择商家" style="width: 100%">
              <el-option v-for="m in merchants" :key="m.id" :label="m.name" :value="m.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="价格" prop="price">
            <el-input-number v-model="form.price" :min="0.01" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="库存">
            <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
          </el-form-item>
          <el-form-item label="预警阈值">
            <el-input-number v-model="form.warningStock" :min="0" style="width: 100%" />
          </el-form-item>
          <el-form-item label="菜品图片" class="full">
            <div class="upload-row">
              <img class="preview" :src="form.image || '/favicon.svg'" alt="" />
              <el-upload :show-file-list="false" :http-request="doUpload" accept="image/*">
                <el-button :icon="Upload">上传图片</el-button>
              </el-upload>
              <el-input v-model="form.image" placeholder="或填写图片地址" style="flex: 1" />
            </div>
          </el-form-item>
          <el-form-item label="描述" class="full">
            <el-input v-model="form.description" type="textarea" :rows="2" maxlength="120" show-word-limit />
          </el-form-item>
          <el-form-item label="口味" class="full">
            <div class="flavor-list">
              <div v-for="(f, idx) in flavors" :key="idx" class="flavor-row">
                <el-input v-model="f.name" placeholder="口味名，如辣度" style="width: 150px" />
                <el-input v-model="f.values" placeholder="多个值用逗号分隔，如：微辣,中辣,特辣" style="flex: 1" />
                <el-button :icon="Delete" circle text type="danger" @click="flavors.splice(idx, 1)" />
              </div>
              <el-button text type="primary" :icon="Plus" @click="flavors.push({ name: '', values: '' })">
                添加口味
              </el-button>
            </div>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="stockDialog" title="调整库存" width="400px">
      <el-form label-width="90px">
        <el-form-item label="菜品">{{ stockForm.name }}</el-form-item>
        <el-form-item label="库存数量">
          <el-input-number v-model="stockForm.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预警阈值">
          <el-input-number v-model="stockForm.warningStock" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockDialog = false">取消</el-button>
        <el-button type="primary" @click="saveStock">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Plus, Search, Upload } from '@element-plus/icons-vue'
import {
  pageDishes,
  getDish,
  saveDish,
  updateDish,
  deleteDishes,
  updateDishStatus,
  updateDishStock,
  listMerchants,
  pageCategories,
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
const query = reactive({
  page: 1,
  pageSize: 8,
  name: '',
  merchantId: null,
  categoryId: null,
  status: null,
  warningOnly: false
})

const dialog = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  merchantId: null,
  name: '',
  categoryId: null,
  price: 10,
  image: '',
  description: '',
  stock: 50,
  warningStock: 10,
  status: 1
})
const flavors = ref([])

const rules = {
  name: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  merchantId: [{ required: true, message: '请选择商家', trigger: 'change' }]
}

const stockDialog = ref(false)
const stockForm = reactive({ id: null, name: '', stock: 0, warningStock: 10 })

async function load() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.warningOnly) delete params.warningOnly
    const data = await pageDishes(params)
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
  Object.assign(query, { page: 1, name: '', merchantId: null, categoryId: null, status: null, warningOnly: false })
  load()
}

function openCreate() {
  Object.assign(form, {
    id: null,
    merchantId: isAdmin.value ? query.merchantId : store.merchantId,
    name: '',
    categoryId: null,
    price: 10,
    image: '',
    description: '',
    stock: 50,
    warningStock: 10,
    status: 1
  })
  flavors.value = []
  dialog.value = true
}

async function openEdit(row) {
  const detail = await getDish(row.id)
  Object.assign(form, {
    id: detail.id,
    merchantId: detail.merchantId,
    name: detail.name,
    categoryId: detail.categoryId,
    price: Number(detail.price),
    image: detail.image,
    description: detail.description,
    stock: detail.stock,
    warningStock: detail.warningStock,
    status: detail.status
  })
  flavors.value = (detail.flavors || []).map((f) => {
    let values = ''
    try {
      values = JSON.parse(f.value).join(',')
    } catch (e) {
      values = f.value
    }
    return { name: f.name, values }
  })
  dialog.value = true
}

async function doUpload({ file }) {
  form.image = await uploadFile(file)
  ElMessage.success('上传成功')
}

function buildFlavors() {
  return flavors.value
    .filter((f) => f.name && f.values)
    .map((f) => ({
      name: f.name,
      value: JSON.stringify(
        f.values
          .split(/[,，]/)
          .map((v) => v.trim())
          .filter(Boolean)
      )
    }))
}

async function save() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      const payload = { ...form, flavors: buildFlavors() }
      if (payload.id) {
        await updateDish(payload)
      } else {
        await saveDish(payload)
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
    await updateDishStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '已起售' : '已停售')
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
  }
}

function openStock(row) {
  Object.assign(stockForm, {
    id: row.id,
    name: row.name,
    stock: row.stock,
    warningStock: row.warningStock
  })
  stockDialog.value = true
}

async function saveStock() {
  await updateDishStock({ ...stockForm })
  ElMessage.success('库存已更新')
  stockDialog.value = false
  load()
}

async function removeOne(row) {
  await ElMessageBox.confirm(`确定删除菜品「${row.name}」吗？`, '删除菜品', { type: 'warning' })
  await deleteDishes([row.id])
  ElMessage.success('已删除')
  load()
}

async function batchToggleStatus() {
  const enable = batchAllOff.value
  const targetStatus = enable ? 1 : 0
  const action = enable ? '起售' : '停售'
  await ElMessageBox.confirm(
    `确定${action}选中的 ${selection.value.length} 个菜品吗？`,
    `批量${action}`,
    { type: 'warning' }
  )
  for (const row of selection.value) {
    await updateDishStatus(row.id, targetStatus)
  }
  ElMessage.success(`已批量${action}`)
  selection.value = []
  load()
}

async function removeBatch() {
  await ElMessageBox.confirm(`确定删除选中的 ${selection.value.length} 个菜品吗？`, '批量删除', { type: 'warning' })
  await deleteDishes(selection.value.map((r) => r.id))
  ElMessage.success('已删除')
  load()
}

function openRow() {}

onMounted(async () => {
  load()
  merchants.value = (await listMerchants()) || []
  const data = await pageCategories({ page: 1, pageSize: 100, type: 1 })
  categories.value = data.records || []
})
</script>

<style scoped>
.dish-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.dish-img {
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
.flavor-list {
  width: 100%;
}
.flavor-row {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
  align-items: center;
}
</style>
