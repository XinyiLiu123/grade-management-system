<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div>
          <h3 class="page-title">教师管理</h3>
          <div class="page-subtitle">维护教师档案与登录账号，教师账号用于录入本人教学班成绩</div>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增教师</el-button>
      </div>

      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="工号 / 姓名" style="width: 200px" clearable
                  @keyup.enter="search" />
        <el-select v-model="query.collegeId" placeholder="所属学院" style="width: 180px" clearable>
          <el-option v-for="item in collegeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" stripe>
        <el-table-column prop="teacherNo" label="工号" width="130" />
        <el-table-column prop="name" label="姓名" width="110" />
        <el-table-column prop="gender" label="性别" width="70" align="center" />
        <el-table-column prop="collegeName" label="所属学院" min-width="170" />
        <el-table-column prop="title" label="职称" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.title === '教授' ? 'danger' : row.title === '副教授' ? 'warning' : 'info'"
                    size="small">{{ row.title }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="username" label="登录账号" width="130" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="resetPassword(row)">重置密码</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total"
                       :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper" background
                       @size-change="load" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="mode === 'create' ? '新增教师' : '编辑教师'" width="600px"
               append-to-body destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="工号" prop="teacherNo">
              <el-input v-model="form.teacherNo" :disabled="mode === 'edit'" placeholder="如 T2026001" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio value="男">男</el-radio>
                <el-radio value="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职称">
              <el-select v-model="form.title" style="width: 100%">
                <el-option label="教授" value="教授" />
                <el-option label="副教授" value="副教授" />
                <el-option label="讲师" value="讲师" />
                <el-option label="助教" value="助教" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="所属学院" prop="collegeId">
              <el-select v-model="form.collegeId" style="width: 100%" placeholder="请选择学院">
                <el-option v-for="item in collegeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="联系电话">
              <el-input v-model="form.phone" maxlength="11" />
            </el-form-item>
          </el-col>
          <template v-if="mode === 'create'">
            <el-col :span="12">
              <el-form-item label="登录账号">
                <el-input v-model="form.username" placeholder="默认与工号一致" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="初始密码">
                <el-input v-model="form.password" placeholder="默认 123456" />
              </el-form-item>
            </el-col>
          </template>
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { collegeApi, teacherApi } from '@/api'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const mode = ref('create')
const formRef = ref()
const collegeOptions = ref([])

const query = reactive({ keyword: '', collegeId: '', page: 1, size: 10 })
const form = reactive({
  teacherNo: '',
  name: '',
  gender: '男',
  collegeId: null,
  title: '讲师',
  phone: '',
  username: '',
  password: ''
})

const rules = {
  teacherNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  collegeId: [{ required: true, message: '请选择所属学院', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const params = {}
    Object.keys(query).forEach((key) => {
      if (query[key] !== '' && query[key] !== null && query[key] !== undefined) params[key] = query[key]
    })
    const res = await teacherApi.page(params)
    rows.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  Object.assign(query, { keyword: '', collegeId: '', page: 1 })
  load()
}

function openCreate() {
  mode.value = 'create'
  Object.assign(form, {
    teacherNo: '',
    name: '',
    gender: '男',
    collegeId: null,
    title: '讲师',
    phone: '',
    username: '',
    password: ''
  })
  dialogVisible.value = true
}

function openEdit(row) {
  mode.value = 'edit'
  Object.assign(form, {
    id: row.id,
    teacherNo: row.teacherNo,
    name: row.name,
    gender: row.gender,
    collegeId: row.collegeId,
    title: row.title,
    phone: row.phone,
    username: row.username,
    password: ''
  })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (mode.value === 'create') {
        await teacherApi.create({ ...form })
        ElMessage.success('新增成功，初始密码为 123456')
      } else {
        await teacherApi.update(form.id, { ...form })
        ElMessage.success('修改成功')
      }
      dialogVisible.value = false
      load()
    } finally {
      submitting.value = false
    }
  })
}

async function resetPassword(row) {
  try {
    await ElMessageBox.confirm(`确认将「${row.name}」的密码重置为 123456 吗？`, '重置密码', { type: 'warning' })
  } catch {
    return
  }
  await teacherApi.resetPassword(row.id)
  ElMessage.success('密码已重置为 123456')
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除教师「${row.name}」吗？`, '删除确认', { type: 'warning' })
  } catch {
    return
  }
  await teacherApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const res = await collegeApi.list()
  collegeOptions.value = (res.data || []).map((item) => ({ label: item.name, value: item.id }))
  load()
})
</script>
