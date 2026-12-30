<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div>
          <h3 class="page-title">{{ title }}</h3>
          <div v-if="subtitle" class="page-subtitle">{{ subtitle }}</div>
        </div>
        <div class="header-actions">
          <slot name="header-actions" />
          <el-button v-if="canAdd" type="primary" :icon="Plus" @click="openCreate">{{ addText }}</el-button>
        </div>
      </div>

      <div v-if="searchFields.length" class="toolbar">
        <template v-for="field in searchFields" :key="field.prop">
          <el-input
            v-if="!field.type || field.type === 'input'"
            v-model="query[field.prop]"
            :placeholder="field.placeholder || `请输入${field.label}`"
            :style="{ width: field.width || '200px' }"
            clearable
            @keyup.enter="search"
          />
          <el-select
            v-else-if="field.type === 'select'"
            v-model="query[field.prop]"
            :placeholder="field.placeholder || `请选择${field.label}`"
            :style="{ width: field.width || '180px' }"
            clearable
          >
            <el-option v-for="opt in field.options || []" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </template>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="resetSearch">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" :row-key="rowKey" stripe style="width: 100%">
        <el-table-column
          v-for="col in columns"
          :key="col.prop"
          :prop="col.prop"
          :label="col.label"
          :width="col.width"
          :min-width="col.minWidth || 100"
          :align="col.align || 'left'"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <slot v-if="$slots['col-' + col.prop]" :name="'col-' + col.prop" :row="row" />
            <el-tag v-else-if="col.type === 'tag'" :type="tagOf(col, row).type" size="small">
              {{ tagOf(col, row).text }}
            </el-tag>
            <span v-else>{{ display(col, row) }}</span>
          </template>
        </el-table-column>
        <el-table-column v-if="canEdit || canDelete || $slots['row-actions']" label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <slot name="row-actions" :row="row" />
            <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="canDelete" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="mode === 'create' ? addText : '编辑'"
      :width="formWidth"
      destroy-on-close
      append-to-body
      @closed="formRef?.resetFields()"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col v-for="field in fields" :key="field.prop" :span="field.span || 24">
            <el-form-item :label="field.label" :prop="field.prop">
              <el-input
                v-if="!field.type || field.type === 'input'"
                v-model="form[field.prop]"
                :placeholder="field.placeholder || `请输入${field.label}`"
                :disabled="field.disabled || (mode === 'edit' && field.editDisabled)"
                clearable
              />
              <el-input
                v-else-if="field.type === 'password'"
                v-model="form[field.prop]"
                type="password"
                show-password
                :placeholder="field.placeholder || `请输入${field.label}`"
              />
              <el-input
                v-else-if="field.type === 'textarea'"
                v-model="form[field.prop]"
                type="textarea"
                :rows="field.rows || 3"
                :placeholder="field.placeholder || `请输入${field.label}`"
              />
              <el-input-number
                v-else-if="field.type === 'number'"
                v-model="form[field.prop]"
                :min="field.min ?? 0"
                :max="field.max ?? 999"
                :step="field.step || 1"
                :precision="field.precision"
                controls-position="right"
                style="width: 100%"
              />
              <el-select
                v-else-if="field.type === 'select'"
                v-model="form[field.prop]"
                :placeholder="field.placeholder || `请选择${field.label}`"
                filterable
                clearable
                style="width: 100%"
              >
                <el-option v-for="opt in field.options || []" :key="opt.value" :label="opt.label" :value="opt.value" />
              </el-select>
              <el-date-picker
                v-else-if="field.type === 'date'"
                v-model="form[field.prop]"
                type="date"
                value-format="YYYY-MM-DD"
                :placeholder="field.placeholder || `请选择${field.label}`"
                style="width: 100%"
              />
              <el-switch
                v-else-if="field.type === 'switch'"
                v-model="form[field.prop]"
                :active-value="field.activeValue ?? 1"
                :inactive-value="field.inactiveValue ?? 0"
              />
              <div v-if="field.tip" class="field-tip">{{ field.tip }}</div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'

const props = defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  api: { type: Object, required: true },
  columns: { type: Array, default: () => [] },
  fields: { type: Array, default: () => [] },
  searchFields: { type: Array, default: () => [] },
  defaultForm: { type: Object, default: () => ({}) },
  rules: { type: Object, default: () => ({}) },
  rowKey: { type: String, default: 'id' },
  pageSize: { type: Number, default: 10 },
  canAdd: { type: Boolean, default: true },
  canEdit: { type: Boolean, default: true },
  canDelete: { type: Boolean, default: true },
  addText: { type: String, default: '新增' },
  formWidth: { type: String, default: '560px' }
})

const emit = defineEmits(['loaded'])

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const mode = ref('create')
const formRef = ref()
const form = reactive({})

const query = reactive({ page: 1, size: props.pageSize })
props.searchFields.forEach((field) => {
  query[field.prop] = ''
})

async function load() {
  loading.value = true
  try {
    const params = {}
    Object.keys(query).forEach((key) => {
      if (query[key] !== '' && query[key] !== null && query[key] !== undefined) {
        params[key] = query[key]
      }
    })
    const res = await props.api.list(params)
    const data = res.data
    if (Array.isArray(data)) {
      rows.value = data
      total.value = data.length
    } else {
      rows.value = data.list || []
      total.value = data.total || 0
    }
    emit('loaded', rows.value)
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function resetSearch() {
  props.searchFields.forEach((field) => {
    query[field.prop] = ''
  })
  search()
}

function display(col, row) {
  const value = row[col.prop]
  if (col.formatter) return col.formatter(value, row)
  return value === null || value === undefined || value === '' ? '-' : value
}

function tagOf(col, row) {
  const raw = row[col.prop]
  const map = col.tagMap || {}
  return map[raw] || { text: raw ?? '-', type: 'info' }
}

function clearForm() {
  Object.keys(form).forEach((key) => delete form[key])
}

function openCreate() {
  clearForm()
  Object.assign(form, props.defaultForm)
  mode.value = 'create'
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  clearForm()
  Object.assign(form, row)
  mode.value = 'edit'
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function submit() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (mode.value === 'create') {
        await props.api.create({ ...form })
        ElMessage.success('新增成功')
      } else {
        await props.api.update(form[props.rowKey], { ...form })
        ElMessage.success('修改成功')
      }
      dialogVisible.value = false
      load()
    } finally {
      submitting.value = false
    }
  })
}

async function remove(row) {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确认删除该记录吗？', '删除确认', {
      type: 'warning',
      confirmButtonText: '确认删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  await props.api.remove(row[props.rowKey])
  ElMessage.success('删除成功')
  if (rows.value.length === 1 && query.page > 1) query.page -= 1
  load()
}

defineExpose({ load, openCreate, query, rows })

onMounted(load)
</script>

<style scoped>
.header-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.field-tip {
  font-size: 12px;
  color: var(--gms-muted);
  line-height: 1.5;
  margin-top: 4px;
}
</style>
