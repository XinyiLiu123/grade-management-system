<template>
  <div class="page">
    <div class="welcome">
      <div>
        <h2 class="welcome-title">您好，{{ userStore.realName }} 老师</h2>
        <p class="welcome-sub">{{ userStore.user?.extraInfo }} · 当前学期：{{ currentSemesterName }}</p>
      </div>
      <div class="welcome-meta">
        <div class="meta-item">
          <span class="meta-label">任教教学班</span>
          <span class="meta-value">{{ overview.classCount || 0 }}</span>
        </div>
        <div class="meta-item">
          <span class="meta-label">授课学生</span>
          <span class="meta-value">{{ overview.studentCount || 0 }}</span>
        </div>
        <div class="meta-item">
          <span class="meta-label">待录入教学班</span>
          <span class="meta-value highlight">{{ overview.pendingCount || 0 }}</span>
        </div>
        <div class="meta-item">
          <span class="meta-label">待审核</span>
          <span class="meta-value">{{ overview.submittedCount || 0 }}</span>
        </div>
      </div>
    </div>

    <div class="page-card" style="margin-top: 16px">
      <div class="page-header">
        <div>
          <h3 class="page-title">我的教学班</h3>
          <div class="page-subtitle">成绩录入需在“进行中”的教学班完成，提交后由教务审核发布</div>
        </div>
        <el-select v-model="semesterId" placeholder="全部学期" style="width: 220px" clearable @change="loadClasses">
          <el-option v-for="item in semesterOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </div>

      <el-table v-loading="loading" :data="classes" stripe>
        <el-table-column prop="classCode" label="教学班" width="130" />
        <el-table-column label="课程" min-width="200">
          <template #default="{ row }">
            <div class="cell-main">{{ row.courseName }}</div>
            <div class="cell-sub">{{ row.courseNo }} · {{ row.credit }} 学分 · {{ row.courseType }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="className" label="授课班级" width="140" />
        <el-table-column prop="semesterName" label="学期" min-width="180" />
        <el-table-column label="录入进度" width="140" align="center">
          <template #default="{ row }">
            <el-progress :percentage="progressOf(row)" :stroke-width="8" :show-text="false" style="margin-bottom: 4px" />
            <span class="muted">{{ row.enteredCount || 0 }}/{{ row.studentCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="成绩状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.scoreStatus)" size="small">{{ statusText(row.scoreStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="enterScore(row)">
              {{ row.scoreStatus === 0 || row.scoreStatus === 3 ? '录入成绩' : '查看成绩' }}
            </el-button>
            <el-button link type="success" @click="viewStat(row)">成绩统计</el-button>
            <el-button link type="info" @click="exportExcel(row)">导出</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { exportApi, semesterApi, statApi, teachingClassApi } from '@/api'
import { downloadBlob } from '@/utils/download'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const classes = ref([])
const overview = ref({})
const semesterId = ref('')
const semesterOptions = ref([])
const currentSemesterName = ref('')

const statusText = (status) => ({ 0: '待录入', 1: '待审核', 2: '已发布', 3: '已退回' }[status] || '待录入')
const statusTag = (status) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[status] || 'info')
const progressOf = (row) => (row.studentCount ? Math.round(((row.enteredCount || 0) / row.studentCount) * 100) : 0)

async function loadClasses() {
  loading.value = true
  try {
    const res = await teachingClassApi.mine(semesterId.value ? { semesterId: semesterId.value } : {})
    classes.value = res.data || []
  } finally {
    loading.value = false
  }
}

function enterScore(row) {
  router.push({ path: '/teacher/scores', query: { tcId: row.id } })
}

function viewStat(row) {
  router.push({ path: '/teacher/stat', query: { tcId: row.id } })
}

async function exportExcel(row) {
  const response = await exportApi.teachingClass(row.id)
  downloadBlob(response, `${row.courseName}-成绩表.xlsx`)
  ElMessage.success('成绩表已开始下载')
}

onMounted(async () => {
  const [stat, semesters] = await Promise.all([statApi.teacher(), semesterApi.list()])
  overview.value = stat.data.overview || {}
  semesterOptions.value = (semesters.data || []).map((item) => ({ label: item.name, value: item.id }))
  currentSemesterName.value = (semesters.data || []).find((item) => item.isCurrent === 1)?.name || '-'
  await loadClasses()
})
</script>

<style scoped>
.welcome {
  background: linear-gradient(120deg, #12b886, #0b7285);
  color: #fff;
  border-radius: var(--gms-radius);
  padding: 22px 24px;
  display: flex;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
  box-shadow: 0 10px 24px rgba(18, 184, 134, 0.25);
}

.welcome-title {
  margin: 0;
  font-size: 20px;
}

.welcome-sub {
  margin: 8px 0 0;
  font-size: 13px;
  opacity: 0.9;
}

.welcome-meta {
  display: flex;
  gap: 28px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.meta-label {
  font-size: 12px;
  opacity: 0.8;
}

.meta-value {
  font-size: 18px;
  font-weight: 700;
}

.meta-value.highlight {
  color: #ffe066;
}

.cell-main {
  font-weight: 500;
}

.cell-sub {
  font-size: 12px;
  color: var(--gms-muted);
  margin-top: 2px;
}
</style>
