<template>
  <div class="page">
    <div class="toolbar no-print">
      <el-button type="primary" :icon="Printer" @click="printSheet">打印 / 另存为 PDF</el-button>
      <el-button :icon="Download" @click="exportExcel">导出 Excel 成绩单</el-button>
      <span class="muted">打印时请选择 A4 纵向，页边距默认</span>
    </div>

    <div v-loading="loading" class="sheet">
      <div class="sheet-header">
        <h1>江西理工大学</h1>
        <h2>学生成绩单</h2>
      </div>

      <div class="sheet-info">
        <span>姓　　名：{{ student.name || '-' }}</span>
        <span>学　　号：{{ student.studentNo || '-' }}</span>
        <span>学　　院：{{ student.collegeName || '-' }}</span>
        <span>专　　业：{{ student.majorName || '-' }}</span>
        <span>班　　级：{{ student.className || '-' }}</span>
        <span>入学年份：{{ student.enrollYear || '-' }}</span>
      </div>

      <table class="sheet-table">
        <thead>
          <tr>
            <th style="width: 44px">序号</th>
            <th>学期</th>
            <th>课程名称</th>
            <th style="width: 64px">学分</th>
            <th style="width: 76px">课程性质</th>
            <th style="width: 72px">总评</th>
            <th style="width: 56px">绩点</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(row, index) in rows" :key="row.id">
            <td class="center">{{ index + 1 }}</td>
            <td>{{ row.semesterName }}</td>
            <td>{{ row.courseName }}</td>
            <td class="center">{{ Number(row.credit).toFixed(1) }}</td>
            <td class="center">{{ row.courseType }}</td>
            <td class="center" :class="{ fail: row.totalScore < 60 }">{{ Number(row.totalScore).toFixed(1) }}</td>
            <td class="center">{{ Number(row.gradePoint).toFixed(2) }}</td>
          </tr>
          <tr v-if="!rows.length">
            <td colspan="7" class="center muted">暂无已发布的成绩记录</td>
          </tr>
        </tbody>
        <tfoot>
          <tr>
            <td colspan="3" class="center">合计</td>
            <td class="center">{{ summary.totalCredit ?? 0 }}</td>
            <td colspan="3" class="center">
              已修 {{ summary.earnedCredit ?? 0 }} 学分 · 平均分 {{ summary.avgScore ?? '-' }} · 平均绩点
              {{ summary.gpa ?? '-' }}
            </td>
          </tr>
        </tfoot>
      </table>

      <div class="sheet-footer">
        <div class="footer-line">打印日期：{{ printDate }}</div>
        <div class="footer-line">教务处（盖章）：____________________</div>
      </div>
      <p class="sheet-tip no-print">
        说明：本成绩单由大学成绩管理系统生成，仅统计教务已发布的成绩；总评 = 平时成绩 × 30% + 期末成绩 × 70%，
        绩点 =（总评 − 50）/ 10，总评低于 60 分记 0 绩点。
      </p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Printer } from '@element-plus/icons-vue'
import { exportApi, scoreApi, statApi } from '@/api'
import { downloadBlob } from '@/utils/download'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const rows = ref([])
const student = ref({})
const summary = ref({})

const printDate = computed(() => {
  const now = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`
})

function printSheet() {
  window.print()
}

async function exportExcel() {
  const response = await exportApi.transcript(userStore.user?.refId)
  downloadBlob(response, `${student.value.name || '学生'}-成绩单.xlsx`)
  ElMessage.success('成绩单已开始下载')
}

onMounted(async () => {
  loading.value = true
  try {
    const [scores, stat] = await Promise.all([scoreApi.my(), statApi.my()])
    rows.value = scores.data || []
    student.value = stat.data.student || {}
    summary.value = stat.data.summary || {}
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.sheet {
  background: #fff;
  border-radius: var(--gms-radius);
  box-shadow: var(--gms-shadow);
  padding: 34px 40px 26px;
  max-width: 900px;
  margin: 0 auto;
}

.sheet-header {
  text-align: center;
  border-bottom: 2px solid #1f2a44;
  padding-bottom: 12px;
  margin-bottom: 16px;
}

.sheet-header h1 {
  margin: 0;
  font-size: 26px;
  letter-spacing: 6px;
  font-family: 'Songti SC', SimSun, serif;
}

.sheet-header h2 {
  margin: 8px 0 0;
  font-size: 18px;
  letter-spacing: 4px;
  font-weight: 500;
  color: #33415c;
}

.sheet-info {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px 20px;
  font-size: 13px;
  margin-bottom: 14px;
}

.sheet-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.sheet-table th,
.sheet-table td {
  border: 1px solid #b9c3d3;
  padding: 6px 8px;
}

.sheet-table th {
  background: #f2f5fa;
  font-weight: 600;
}

.sheet-table tfoot td {
  background: #fafbfd;
  font-weight: 600;
}

.center {
  text-align: center;
}

.fail {
  color: #e03131;
  font-weight: 600;
}

.sheet-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 22px;
  font-size: 13px;
  color: #33415c;
}

.sheet-tip {
  font-size: 12px;
  color: var(--gms-muted);
  margin-top: 18px;
  line-height: 1.7;
}

@media print {
  .sheet {
    box-shadow: none;
    padding: 0;
    max-width: none;
  }
}

@media (max-width: 768px) {
  .sheet {
    padding: 18px 14px;
  }

  .sheet-info {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
