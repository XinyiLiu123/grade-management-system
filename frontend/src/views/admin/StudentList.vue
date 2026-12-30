<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div>
          <h3 class="page-title">学生管理</h3>
          <div class="page-subtitle">维护学生学籍档案，新增学生时自动创建登录账号（初始密码 123456）</div>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增学生</el-button>
      </div>

      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="学号 / 姓名" style="width: 200px" clearable
                  @keyup.enter="search" />
        <el-select v-model="query.collegeId" placeholder="所属学院" style="width: 170px" clearable
                   @change="onCollegeChange">
          <el-option v-for="item in collegeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-select v-model="query.majorId" placeholder="所属专业" style="width: 190px" clearable
                   @change="onMajorChange">
          <el-option v-for="item in filterMajorOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-select v-model="query.classId" placeholder="所属班级" style="width: 150px" clearable>
          <el-option v-for="item in filterClassOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-select v-model="query.status" placeholder="学籍状态" style="width: 130px" clearable>
          <el-option label="在读" value="在读" />
          <el-option label="休学" value="休学" />
          <el-option label="毕业" value="毕业" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" stripe>
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="70" align="center" />
        <el-table-column prop="className" label="班级" width="140" />
        <el-table-column prop="majorName" label="专业" min-width="170" show-overflow-tooltip />
        <el-table-column prop="collegeName" label="学院" min-width="150" show-overflow-tooltip />
        <el-table-column prop="enrollYear" label="入学年份" width="100" align="center" />
        <el-table-column label="学籍状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '在读' ? 'success' : row.status === '休学' ? 'warning' : 'info'"
                    size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="130" />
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

    <el-dialog v-model="dialogVisible" :title="mode === 'create' ? '新增学生' : '编辑学生'" width="640px"
               append-to-body destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="学号" prop="studentNo">
              <el-input v-model="form.studentNo" :disabled="mode === 'edit'" placeholder="如 2024010101" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio value="男">男</el-radio>
                <el-radio value="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入学年份" prop="enrollYear">
              <el-input-number v-model="form.enrollYear" :min="2000" :max="2100" controls-position="right"
                               style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="所属班级" prop="classId">
              <el-select v-model="form.classId" filterable placeholder="请选择班级" style="width: 100%">
                <el-option v-for="item in classOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.phone" maxlength="11" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学籍状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="在读" value="在读" />
                <el-option label="休学" value="休学" />
                <el-option label="毕业" value="毕业" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" />
            </el-form-item>
          </el-col>
          <template v-if="mode === 'create'">
            <el-col :span="12">
              <el-form-item label="登录账号">
                <el-input v-model="form.username" placeholder="默认与学号一致" />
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { classApi, collegeApi, majorApi, studentApi } from '@/api'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const mode = ref('create')
const formRef = ref()

const collegeOptions = ref([])
const majorOptions = ref([])
const classOptions = ref([])
const allClasses = ref([])

const query = reactive({
  keyword: '',
  collegeId: '',
  majorId: '',
  classId: '',
  status: '',
  page: 1,
  size: 10
})

const form = reactive({
  studentNo: '',
  name: '',
  gender: '男',
  classId: null,
  enrollYear: 2024,
  phone: '',
  email: '',
  status: '在读',
  username: '',
  password: ''
})

const rules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  classId: [{ required: true, message: '请选择所属班级', trigger: 'change' }],
  enrollYear: [{ required: true, message: '请输入入学年份', trigger: 'blur' }]
}

const filterMajorOptions = computed(() =>
  query.collegeId ? majorOptions.value.filter((item) => item.collegeId === query.collegeId) : majorOptions.value
)

const filterClassOptions = computed(() => {
  if (query.majorId) return allClasses.value.filter((item) => item.majorId === query.majorId)
  if (query.collegeId) return allClasses.value.filter((item) => item.collegeId === query.collegeId)
  return allClasses.value
})

function onCollegeChange() {
  query.majorId = ''
  query.classId = ''
}

function onMajorChange() {
  query.classId = ''
}

async function load() {
  loading.value = true
  try {
    const params = {}
    Object.keys(query).forEach((key) => {
      if (query[key] !== '' && query[key] !== null && query[key] !== undefined) params[key] = query[key]
    })
    const res = await studentApi.page(params)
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
  Object.assign(query, { keyword: '', collegeId: '', majorId: '', classId: '', status: '', page: 1 })
  load()
}

function openCreate() {
  mode.value = 'create'
  Object.assign(form, {
    studentNo: '',
    name: '',
    gender: '男',
    classId: null,
    enrollYear: 2024,
    phone: '',
    email: '',
    status: '在读',
    username: '',
    password: ''
  })
  dialogVisible.value = true
}

function openEdit(row) {
  mode.value = 'edit'
  Object.assign(form, {
    id: row.id,
    studentNo: row.studentNo,
    name: row.name,
    gender: row.gender,
    classId: row.classId,
    enrollYear: row.enrollYear,
    phone: row.phone,
    email: row.email,
    status: row.status,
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
        await studentApi.create({ ...form })
        ElMessage.success('新增成功，初始密码为 123456')
      } else {
        await studentApi.update(form.id, { ...form })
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
  await studentApi.resetPassword(row.id)
  ElMessage.success('密码已重置为 123456')
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除学生「${row.name}」吗？删除将同时删除其登录账号。`, '删除确认', {
      type: 'warning'
    })
  } catch {
    return
  }
  await studentApi.remove(row.id)
  ElMessage.success('删除成功')
  if (rows.value.length === 1 && query.page > 1) query.page -= 1
  load()
}

async function loadOptions() {
  const [colleges, majors, classes] = await Promise.all([
    collegeApi.list(),
    majorApi.list(),
    classApi.list()
  ])
  collegeOptions.value = (colleges.data || []).map((item) => ({ label: item.name, value: item.id }))
  majorOptions.value = (majors.data || []).map((item) => ({
    label: item.name,
    value: item.id,
    collegeId: item.collegeId
  }))
  allClasses.value = (classes.data || []).map((item) => ({
    label: `${item.majorName} · ${item.name}`,
    value: item.id,
    majorId: item.majorId,
    collegeId: item.collegeId
  }))
  classOptions.value = allClasses.value
}

onMounted(() => {
  loadOptions()
  load()
})
</script>
