<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div>
          <h3 class="page-title">开课管理</h3>
          <div class="page-subtitle">为教学班安排课程与任课教师，保存后系统按授课班级自动生成学生成绩名单</div>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增开课</el-button>
      </div>

      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="课程 / 教师 / 教学班代码" style="width: 240px" clearable
                  @keyup.enter="search" />
        <el-select v-model="query.semesterId" placeholder="学期" style="width: 210px" clearable>
          <el-option v-for="item in semesterOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-select v-model="query.classId" placeholder="授课班级" style="width: 170px" clearable>
          <el-option v-for="item in classOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-select v-model="query.status" placeholder="教学班状态" style="width: 150px" clearable>
          <el-option label="未开课" :value="0" />
          <el-option label="进行中" :value="1" />
          <el-option label="已结课" :value="2" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" stripe>
        <el-table-column prop="classCode" label="教学班代码" width="130" />
        <el-table-column label="课程" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="cell-main">{{ row.courseName }}</div>
            <div class="cell-sub">{{ row.courseNo }} · {{ row.credit }} 学分 · {{ row.courseType }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="teacherName" label="任课教师" width="110" />
        <el-table-column prop="semesterName" label="学期" min-width="180" />
        <el-table-column prop="className" label="授课班级" width="140" />
        <el-table-column label="名单" width="110" align="center">
          <template #default="{ row }">
            <span>{{ row.enteredCount || 0 }}/{{ row.studentCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== 2" link type="success" @click="finish(row)">结课</el-button>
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

    <el-dialog v-model="dialogVisible" :title="mode === 'create' ? '新增开课' : '编辑开课'" width="620px"
               append-to-body destroy-on-close>
      <el-alert v-if="mode === 'create'" type="info" :closable="false" show-icon
                title="保存后将根据授课班级的在读学生自动生成成绩名单（状态：待录入）"
                style="margin-bottom: 16px" />
      <el-form ref="formRef" :model="form" :rules="rules" label-width="102px">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-form-item label="课程" prop="courseId">
              <el-select v-model="form.courseId" filterable placeholder="请选择课程" style="width: 100%">
                <el-option v-for="item in courseOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="任课教师" prop="teacherId">
              <el-select v-model="form.teacherId" filterable placeholder="请选择教师" style="width: 100%">
                <el-option v-for="item in teacherOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="学期" prop="semesterId">
              <el-select v-model="form.semesterId" placeholder="请选择学期" style="width: 100%">
                <el-option v-for="item in semesterOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="授课班级" prop="classId">
              <el-select v-model="form.classId" filterable placeholder="请选择授课班级" style="width: 100%">
                <el-option v-for="item in classOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="教学班代码">
              <el-input v-model="form.classCode" placeholder="留空自动生成" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="容量">
              <el-input-number v-model="form.capacity" :min="1" :max="200" controls-position="right"
                               style="width: 100%" />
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { classApi, courseApi, semesterApi, teacherApi, teachingClassApi } from '@/api'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const mode = ref('create')
const formRef = ref()

const semesterOptions = ref([])
const classOptions = ref([])
const courseOptions = ref([])
const teacherOptions = ref([])

const query = reactive({ keyword: '', semesterId: '', classId: '', status: '', page: 1, size: 10 })

const form = reactive({
  classCode: '',
  courseId: null,
  teacherId: null,
  semesterId: null,
  classId: null,
  capacity: 60,
  status: 1
})

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择任课教师', trigger: 'change' }],
  semesterId: [{ required: true, message: '请选择学期', trigger: 'change' }],
  classId: [{ required: true, message: '请选择授课班级', trigger: 'change' }]
}

function statusText(status) {
  return { 0: '未开课', 1: '进行中', 2: '已结课' }[status] || '-'
}

function statusTag(status) {
  return { 0: 'info', 1: 'primary', 2: 'success' }[status] || 'info'
}

async function load() {
  loading.value = true
  try {
    const params = {}
    Object.keys(query).forEach((key) => {
      if (query[key] !== '' && query[key] !== null && query[key] !== undefined) params[key] = query[key]
    })
    const res = await teachingClassApi.page(params)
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
  Object.assign(query, { keyword: '', semesterId: '', classId: '', status: '', page: 1 })
  load()
}

function openCreate() {
  mode.value = 'create'
  Object.assign(form, {
    classCode: '',
    courseId: null,
    teacherId: null,
    semesterId: query.semesterId || semesterOptions.value.find((i) => i.current)?.value || null,
    classId: null,
    capacity: 60,
    status: 1
  })
  dialogVisible.value = true
}

function openEdit(row) {
  mode.value = 'edit'
  Object.assign(form, {
    id: row.id,
    classCode: row.classCode,
    courseId: row.courseId,
    teacherId: row.teacherId,
    semesterId: row.semesterId,
    classId: row.classId,
    capacity: row.capacity,
    status: row.status
  })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (mode.value === 'create') {
        await teachingClassApi.create({ ...form })
        ElMessage.success('开课成功，成绩名单已生成')
      } else {
        await teachingClassApi.update(form.id, { ...form })
        ElMessage.success('修改成功')
      }
      dialogVisible.value = false
      load()
    } finally {
      submitting.value = false
    }
  })
}

async function finish(row) {
  try {
    await ElMessageBox.confirm(`确认将「${row.courseName}」标记为已结课吗？`, '结课确认', { type: 'warning' })
  } catch {
    return
  }
  await teachingClassApi.changeStatus(row.id, 2)
  ElMessage.success('已结课')
  load()
}

async function remove(row) {
  try {
    await ElMessageBox.confirm('删除开课记录将同时删除该教学班的成绩名单，确认删除吗？', '删除确认', {
      type: 'warning'
    })
  } catch {
    return
  }
  await teachingClassApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const [semesters, classes, courses, teachers] = await Promise.all([
    semesterApi.list(),
    classApi.list(),
    courseApi.all(),
    teacherApi.all()
  ])
  semesterOptions.value = (semesters.data || []).map((item) => ({
    label: item.name,
    value: item.id,
    current: item.isCurrent === 1
  }))
  classOptions.value = (classes.data || []).map((item) => ({
    label: `${item.majorName} · ${item.name}`,
    value: item.id
  }))
  courseOptions.value = (courses.data.list || []).map((item) => ({
    label: `${item.name}（${item.courseNo} · ${item.credit}学分）`,
    value: item.id
  }))
  teacherOptions.value = (teachers.data || []).map((item) => ({
    label: `${item.name}（${item.teacherNo} · ${item.collegeName || ''}）`,
    value: item.id
  }))
  load()
})
</script>

<style scoped>
.cell-main {
  font-weight: 500;
}

.cell-sub {
  font-size: 12px;
  color: var(--gms-muted);
  margin-top: 2px;
}
</style>
