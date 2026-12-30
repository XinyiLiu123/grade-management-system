<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div>
          <h3 class="page-title">成绩审核</h3>
          <div class="page-subtitle">审核教师提交的成绩，发布后学生方可查询；发布后如需修改可撤回或退回</div>
        </div>
      </div>

      <div class="toolbar">
        <el-select v-model="query.semesterId" placeholder="学期" style="width: 220px" clearable>
          <el-option v-for="item in semesterOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="课程 / 教师 / 教学班代码" style="width: 240px" clearable
                  @keyup.enter="search" />
        <el-select v-model="query.scoreStatus" placeholder="成绩状态" style="width: 160px" clearable>
          <el-option label="待录入" :value="0" />
          <el-option label="待审核" :value="1" />
          <el-option label="已发布" :value="2" />
          <el-option label="已退回" :value="3" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" stripe>
        <el-table-column prop="classCode" label="教学班" width="120" />
        <el-table-column label="课程" min-width="200">
          <template #default="{ row }">
            <div class="cell-main">{{ row.courseName }}</div>
            <div class="cell-sub">{{ row.courseNo }} · {{ row.credit }} 学分</div>
          </template>
        </el-table-column>
        <el-table-column prop="teacherName" label="任课教师" width="110" />
        <el-table-column prop="className" label="班级" width="140" />
        <el-table-column prop="semesterName" label="学期" min-width="180" />
        <el-table-column label="录入进度" width="130" align="center">
          <template #default="{ row }">
            <el-progress :percentage="progressOf(row)" :stroke-width="8" :show-text="false" style="margin-bottom: 4px" />
            <span class="muted">{{ row.enteredCount || 0 }}/{{ row.studentCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="成绩状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="scoreTag(row.scoreStatus)" size="small">{{ scoreText(row.scoreStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">明细</el-button>
            <el-button v-if="row.scoreStatus === 1" link type="success" @click="publish(row)">发布</el-button>
            <el-button v-if="row.scoreStatus === 2" link type="warning" @click="revoke(row)">撤回</el-button>
            <el-button v-if="row.scoreStatus === 1 || row.scoreStatus === 2" link type="danger"
                       @click="returnBack(row)">退回</el-button>
            <el-button link type="info" @click="exportExcel(row)">导出</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total"
                       :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper" background
                       @size-change="load" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="detailVisible" :title="`成绩明细 - ${current?.courseName || ''}`" width="900px"
               append-to-body>
      <div v-if="current" class="detail-head">
        <span>教学班：{{ current.classCode }}</span>
        <span>教师：{{ current.teacherName }}</span>
        <span>班级：{{ current.className }}</span>
        <span>状态：{{ scoreText(current.scoreStatus) }}</span>
      </div>
      <el-table v-loading="detailLoading" :data="detailRows" size="small" max-height="420" stripe>
        <el-table-column prop="studentNo" label="学号" width="110" />
        <el-table-column prop="studentName" label="姓名" width="90" />
        <el-table-column prop="usualScore" label="平时" width="80" align="center" />
        <el-table-column prop="examScore" label="期末" width="80" align="center" />
        <el-table-column prop="totalScore" label="总评" width="80" align="center" />
        <el-table-column prop="gradePoint" label="绩点" width="80" align="center" />
        <el-table-column label="结果" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.totalScore != null" :type="row.totalScore >= 60 ? 'success' : 'danger'" size="small">
              {{ row.totalScore >= 60 ? '及格' : '不及格' }}
            </el-tag>
            <span v-else class="muted">未录入</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import { exportApi, scoreApi, semesterApi, teachingClassApi } from '@/api'
import { downloadBlob } from '@/utils/download'

const loading = ref(false)
const detailLoading = ref(false)
const rows = ref([])
const total = ref(0)
const semesterOptions = ref([])
const detailVisible = ref(false)
const detailRows = ref([])
const current = ref(null)

const query = reactive({ semesterId: '', keyword: '', scoreStatus: 1, page: 1, size: 10 })

const scoreText = (status) => ({ 0: '待录入', 1: '待审核', 2: '已发布', 3: '已退回' }[status] || '-')
const scoreTag = (status) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[status] || 'info')
const progressOf = (row) => {
  if (!row.studentCount) return 0
  return Math.round(((row.enteredCount || 0) / row.studentCount) * 100)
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
  Object.assign(query, { semesterId: '', keyword: '', scoreStatus: 1, page: 1 })
  load()
}

async function openDetail(row) {
  current.value = row
  detailVisible.value = true
  detailLoading.value = true
  try {
    const res = await scoreApi.byClass(row.id)
    detailRows.value = res.data || []
  } finally {
    detailLoading.value = false
  }
}

async function publish(row) {
  try {
    await ElMessageBox.confirm(
      `确认发布「${row.courseName}」的成绩吗？发布后学生即可查询。`,
      '发布成绩',
      { type: 'warning' }
    )
  } catch {
    return
  }
  await scoreApi.publish(row.id)
  ElMessage.success('成绩已发布')
  load()
}

async function revoke(row) {
  try {
    await ElMessageBox.confirm('撤回后学生将暂时无法查询该课程成绩，确认撤回吗？', '撤回发布', {
      type: 'warning'
    })
  } catch {
    return
  }
  await scoreApi.revoke(row.id)
  ElMessage.success('已撤回发布')
  load()
}

async function returnBack(row) {
  let remark
  try {
    const result = await ElMessageBox.prompt('请填写退回原因，教师可在成绩录入页看到该说明', '退回修改', {
      inputPlaceholder: '如：期末登分有误，请核对试卷后重新提交',
      confirmButtonText: '确认退回',
      cancelButtonText: '取消'
    })
    remark = result.value
  } catch {
    return
  }
  await scoreApi.returnBack(row.id, remark)
  ElMessage.success('已退回任课教师')
  load()
}

async function exportExcel(row) {
  const response = await exportApi.teachingClass(row.id)
  downloadBlob(response, `${row.courseName}-成绩表.xlsx`)
}

onMounted(async () => {
  const res = await semesterApi.list()
  semesterOptions.value = (res.data || []).map((item) => ({ label: item.name, value: item.id }))
  const currentSemester = (res.data || []).find((item) => item.isCurrent === 1)
  if (currentSemester) query.semesterId = currentSemester.id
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

.detail-head {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
  font-size: 13px;
  color: var(--gms-muted);
  margin-bottom: 12px;
}
</style>
