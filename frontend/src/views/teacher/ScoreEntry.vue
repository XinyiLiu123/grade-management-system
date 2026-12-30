<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div>
          <h3 class="page-title">成绩录入</h3>
          <div class="page-subtitle">平时成绩占 30%，期末成绩占 70%，系统自动计算总评与绩点并保留一位小数</div>
        </div>
        <el-select v-model="selectedId" placeholder="请选择教学班" style="width: 320px" filterable
                   @change="onClassChange">
          <el-option v-for="item in classes" :key="item.id" :value="item.id"
                     :label="`${item.courseName} · ${item.className}（${item.semesterName}）`" />
        </el-select>
      </div>

      <el-empty v-if="!selectedId" description="请选择需要录入成绩的教学班" />

      <template v-else>
        <el-alert v-if="tc?.scoreStatus === 3" type="error" :closable="false" show-icon style="margin-bottom: 14px"
                  :title="`教务已退回：${returnRemark}`" />
        <el-alert v-if="tc?.scoreStatus === 1" type="warning" :closable="false" show-icon style="margin-bottom: 14px"
                  title="成绩已提交，等待教务审核；如需修改请联系教务退回" />
        <el-alert v-if="tc?.scoreStatus === 2" type="success" :closable="false" show-icon style="margin-bottom: 14px"
                  title="成绩已发布，学生可查询；如需修改请联系教务撤回" />

        <div class="class-info">
          <span><b>课程：</b>{{ tc.courseName }}（{{ tc.courseNo }} · {{ tc.credit }} 学分）</span>
          <span><b>学期：</b>{{ tc.semesterName }}</span>
          <span><b>班级：</b>{{ tc.className }}</span>
          <span><b>人数：</b>{{ rows.length }}</span>
          <span><b>状态：</b>{{ statusText(tc.scoreStatus) }}</span>
        </div>

        <div class="summary">
          <div class="summary-item">
            <span class="summary-label">已录入</span>
            <span class="summary-value">{{ enteredCount }}/{{ rows.length }}</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">平均分</span>
            <span class="summary-value">{{ localStat.avg }}</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">最高分</span>
            <span class="summary-value">{{ localStat.max }}</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">最低分</span>
            <span class="summary-value">{{ localStat.min }}</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">及格率</span>
            <span class="summary-value">{{ localStat.passRate }}</span>
          </div>
        </div>

        <el-table v-loading="loading" :data="rows" stripe max-height="520">
          <el-table-column type="index" label="#" width="50" align="center" />
          <el-table-column prop="studentNo" label="学号" width="120" />
          <el-table-column prop="studentName" label="姓名" width="100" />
          <el-table-column label="平时成绩(30%)" width="150" align="center">
            <template #default="{ row }">
              <el-input-number v-model="row.usualScore" :min="0" :max="100" :precision="1" :step="1"
                               :disabled="!editable" size="small" controls-position="right" style="width: 116px" />
            </template>
          </el-table-column>
          <el-table-column label="期末成绩(70%)" width="150" align="center">
            <template #default="{ row }">
              <el-input-number v-model="row.examScore" :min="0" :max="100" :precision="1" :step="1"
                               :disabled="!editable" size="small" controls-position="right" style="width: 116px" />
            </template>
          </el-table-column>
          <el-table-column label="总评" width="90" align="center">
            <template #default="{ row }">
              <span :class="{ fail: previewTotal(row) != null && previewTotal(row) < 60 }">
                {{ format(previewTotal(row)) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="绩点" width="80" align="center">
            <template #default="{ row }">{{ format(previewPoint(row)) }}</template>
          </el-table-column>
          <el-table-column label="结果" width="90" align="center">
            <template #default="{ row }">
              <el-tag v-if="previewTotal(row) != null" :type="previewTotal(row) >= 60 ? 'success' : 'danger'"
                      size="small">
                {{ previewTotal(row) >= 60 ? '及格' : '不及格' }}
              </el-tag>
              <span v-else class="muted">-</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="160">
            <template #default="{ row }">
              <el-input v-model="row.remark" :disabled="!editable" size="small" placeholder="如：重修 / 缓考" />
            </template>
          </el-table-column>
        </el-table>

        <div class="actions">
          <el-button type="primary" :disabled="!editable" :loading="saving" @click="save">保存成绩</el-button>
          <el-button type="success" :disabled="!editable" :loading="submitting" @click="submit">提交教务审核</el-button>
          <el-button :icon="Download" @click="exportExcel">导出成绩表</el-button>
          <el-button :icon="DataAnalysis" @click="viewStat">查看统计</el-button>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DataAnalysis, Download } from '@element-plus/icons-vue'
import { exportApi, scoreApi, teachingClassApi } from '@/api'
import { downloadBlob } from '@/utils/download'

const route = useRoute()
const router = useRouter()

const classes = ref([])
const selectedId = ref(null)
const tc = ref(null)
const rows = ref([])
const loading = ref(false)
const saving = ref(false)
const submitting = ref(false)

const editable = computed(() => tc.value && (tc.value.scoreStatus === 0 || tc.value.scoreStatus === 3))
const returnRemark = computed(() => rows.value.find((r) => r.remark)?.remark || '请核对成绩后重新提交')
const statusText = (status) => ({ 0: '待录入', 1: '待审核', 2: '已发布', 3: '已退回' }[status] || '-')

const enteredCount = computed(() => rows.value.filter((r) => r.usualScore != null && r.examScore != null).length)

const localStat = computed(() => {
  const totals = rows.value.map((r) => previewTotal(r)).filter((v) => v != null)
  if (!totals.length) return { avg: '-', max: '-', min: '-', passRate: '-' }
  const sum = totals.reduce((a, b) => a + b, 0)
  const pass = totals.filter((v) => v >= 60).length
  return {
    avg: (sum / totals.length).toFixed(1),
    max: Math.max(...totals).toFixed(1),
    min: Math.min(...totals).toFixed(1),
    passRate: ((pass / totals.length) * 100).toFixed(1) + '%'
  }
})

function previewTotal(row) {
  if (row.usualScore == null || row.examScore == null) return null
  return Math.round((row.usualScore * 0.3 + row.examScore * 0.7) * 10) / 10
}

function previewPoint(row) {
  const total = previewTotal(row)
  if (total == null) return null
  if (total < 60) return 0
  return Math.min(5, Math.round(((total - 50) / 10) * 100) / 100)
}

function format(value) {
  return value == null ? '-' : Number(value).toFixed(1)
}

async function loadClasses() {
  const res = await teachingClassApi.mine({})
  classes.value = res.data || []
}

async function loadScores() {
  if (!selectedId.value) return
  loading.value = true
  try {
    const [detail, scores] = await Promise.all([
      teachingClassApi.detail(selectedId.value),
      scoreApi.byClass(selectedId.value)
    ])
    tc.value = detail.data
    rows.value = (scores.data || []).map((item) => ({ ...item }))
  } finally {
    loading.value = false
  }
}

function onClassChange() {
  loadScores()
}

async function save() {
  saving.value = true
  try {
    const items = rows.value.map((row) => ({
      id: row.id,
      usualScore: row.usualScore,
      examScore: row.examScore,
      remark: row.remark
    }))
    await scoreApi.saveBatch({ teachingClassId: selectedId.value, items })
    ElMessage.success('成绩保存成功')
    await loadScores()
  } finally {
    saving.value = false
  }
}

async function submit() {
  const missing = rows.value.filter((r) => r.usualScore == null || r.examScore == null).length
  if (missing > 0) {
    ElMessage.warning(`还有 ${missing} 名学生未录入完整成绩`)
    return
  }
  try {
    await ElMessageBox.confirm('提交后成绩将进入教务审核，期间不能修改，确认提交吗？', '提交成绩', {
      type: 'warning'
    })
  } catch {
    return
  }
  submitting.value = true
  try {
    await save()
    await scoreApi.submit(selectedId.value)
    ElMessage.success('成绩已提交，等待教务审核')
    await loadScores()
  } finally {
    submitting.value = false
  }
}

async function exportExcel() {
  const response = await exportApi.teachingClass(selectedId.value)
  downloadBlob(response, `${tc.value?.courseName || '课程'}-成绩表.xlsx`)
}

function viewStat() {
  router.push({ path: '/teacher/stat', query: { tcId: selectedId.value } })
}

onMounted(async () => {
  await loadClasses()
  if (!classes.value.length) return
  const queryId = Number(route.query.tcId)
  selectedId.value = classes.value.some((item) => item.id === queryId) ? queryId : classes.value[0].id
  await loadScores()
})
</script>

<style scoped>
.class-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  font-size: 13px;
  color: #4a5a72;
  background: #f7f9fc;
  border-radius: 10px;
  padding: 12px 16px;
  margin-bottom: 14px;
}

.summary {
  display: flex;
  gap: 28px;
  flex-wrap: wrap;
  margin-bottom: 14px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.summary-label {
  font-size: 12px;
  color: var(--gms-muted);
}

.summary-value {
  font-size: 18px;
  font-weight: 700;
}

.actions {
  margin-top: 16px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.fail {
  color: #e03131;
  font-weight: 600;
}
</style>
