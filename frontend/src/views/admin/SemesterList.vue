<template>
  <CrudPage
    ref="crudRef"
    title="学期管理"
    subtitle="学期是开课与成绩统计的时间维度，同一时间仅允许一个当前学期"
    :api="api"
    :columns="columns"
    :fields="fields"
    :default-form="defaultForm"
    :rules="rules"
    add-text="新增学期"
    :can-delete="true"
    form-width="560px"
  >
    <template #col-isCurrent="{ row }">
      <el-tag v-if="row.isCurrent === 1" type="success" size="small" effect="dark">当前学期</el-tag>
      <span v-else class="muted">-</span>
    </template>
    <template #row-actions="{ row }">
      <el-button v-if="row.isCurrent !== 1" link type="warning" @click="setCurrent(row)">设为当前</el-button>
    </template>
  </CrudPage>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import CrudPage from '@/components/CrudPage.vue'
import { semesterApi } from '@/api'

const crudRef = ref()

const api = {
  list: () => semesterApi.list(),
  create: (data) => semesterApi.create(data),
  update: (id, data) => semesterApi.update(id, data),
  remove: (id) => semesterApi.remove(id)
}

const columns = [
  { prop: 'name', label: '学期名称', minWidth: 220 },
  { prop: 'startDate', label: '开始日期', width: 140 },
  { prop: 'endDate', label: '结束日期', width: 140 },
  { prop: 'isCurrent', label: '状态', width: 120, align: 'center' }
]

const fields = [
  { prop: 'name', label: '学期名称', span: 24, placeholder: '如 2026-2027学年第一学期' },
  { prop: 'startDate', label: '开始日期', type: 'date', span: 12 },
  { prop: 'endDate', label: '结束日期', type: 'date', span: 12 },
  { prop: 'isCurrent', label: '设为当前', type: 'switch', span: 24 }
]

const defaultForm = { name: '', startDate: '', endDate: '', isCurrent: 0 }

const rules = {
  name: [{ required: true, message: '请输入学期名称', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

async function setCurrent(row) {
  try {
    await ElMessageBox.confirm(`确认将「${row.name}」设为当前学期吗？`, '设置当前学期', {
      type: 'warning'
    })
  } catch {
    return
  }
  await semesterApi.setCurrent(row.id)
  ElMessage.success('已设为当前学期')
  crudRef.value.load()
}
</script>
