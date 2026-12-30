<template>
  <div class="page">
    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: #2f6fed"><el-icon><TrendCharts /></el-icon></div>
        <div>
          <div class="stat-label">平均绩点 (GPA)</div>
          <div class="stat-value">{{ summary.gpa ?? '-' }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #7048e8"><el-icon><Collection /></el-icon></div>
        <div>
          <div class="stat-label">已修学分 / 总学分</div>
          <div class="stat-value">{{ summary.earnedCredit ?? 0 }} / {{ summary.totalCredit ?? 0 }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #12b886"><el-icon><DataLine /></el-icon></div>
        <div>
          <div class="stat-label">平均分</div>
          <div class="stat-value">{{ summary.avgScore ?? '-' }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: #fa5252"><el-icon><Warning /></el-icon></div>
        <div>
          <div class="stat-label">不及格门数</div>
          <div class="stat-value">{{ summary.failCount ?? 0 }}</div>
        </div>
      </div>
    </div>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :xs="24" :lg="12">
        <div class="chart-card">
          <h4 class="chart-title">学期绩点趋势</h4>
          <BaseChart :option="trendOption" :height="260" />
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="chart-card">
          <h4 class="chart-title">成绩分段分布</h4>
          <BaseChart :option="distOption" :height="260" />
        </div>
      </el-col>
    </el-row>

    <div class="page-card" style="margin-top: 16px">
      <div class="page-header">
        <div>
          <h3 class="page-title">我的成绩</h3>
          <div class="page-subtitle">仅显示教务已发布的成绩，如有疑问请联系任课教师或教务处</div>
        </div>
        <el-select v-model="semesterFilter" placeholder="全部学期" clearable style="width: 220px">
          <el-option v-for="item in semesterOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </div>

      <el-table v-loading="loading" :data="filteredRows" stripe>
        <el-table-column prop="semesterName" label="学期" min-width="170" />
        <el-table-column prop="courseNo" label="课程号" width="110" />
        <el-table-column prop="courseName" label="课程名称" min-width="170" />
        <el-table-column label="学分" width="80" align="center">
          <template #default="{ row }">{{ Number(row.credit).toFixed(1) }}</template>
        </el-table-column>
        <el-table-column prop="courseType" label="课程性质" width="100" />
        <el-table-column prop="teacherName" label="任课教师" width="100" />
        <el-table-column label="平时" width="80" align="center">
          <template #default="{ row }">{{ formatScore(row.usualScore) }}</template>
        </el-table-column>
        <el-table-column label="期末" width="80" align="center">
          <template #default="{ row }">{{ formatScore(row.examScore) }}</template>
        </el-table-column>
        <el-table-column label="总评" width="90" align="center">
          <template #default="{ row }">
            <b :class="{ fail: row.totalScore < 60 }">{{ formatScore(row.totalScore) }}</b>
          </template>
        </el-table-column>
        <el-table-column label="绩点" width="80" align="center">
          <template #default="{ row }">{{ Number(row.gradePoint).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="结果" width="90" align="center" fixed="right">
          <template #default="{ row }">
            <el-tag :type="row.totalScore >= 60 ? 'success' : 'danger'" size="small">
              {{ row.totalScore >= 60 ? '及格' : '不及格' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import BaseChart from '@/components/BaseChart.vue'
import { scoreApi, statApi } from '@/api'

const loading = ref(false)
const rows = ref([])
const summary = ref({})
const termGpa = ref([])
const semesterFilter = ref('')

const semesterOptions = computed(() => [...new Set(rows.value.map((r) => r.semesterName))])
const filteredRows = computed(() =>
  semesterFilter.value ? rows.value.filter((r) => r.semesterName === semesterFilter.value) : rows.value
)

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 40, right: 20, top: 30, bottom: 30 },
  xAxis: {
    type: 'category',
    data: termGpa.value.map((i) => shortTerm(i.name)),
    axisLabel: { interval: 0, fontSize: 10, color: '#6b7a90' }
  },
  yAxis: { type: 'value', name: '绩点', min: 0, max: 5 },
  series: [
    {
      type: 'line',
      smooth: true,
      symbolSize: 8,
      data: termGpa.value.map((i) => i.gpa),
      areaStyle: { opacity: 0.15 },
      itemStyle: { color: '#2f6fed' },
      label: { show: true, position: 'top' }
    }
  ]
}))

const distOption = computed(() => {
  const buckets = [
    { name: '90-100', test: (v) => v >= 90 },
    { name: '80-89', test: (v) => v >= 80 && v < 90 },
    { name: '70-79', test: (v) => v >= 70 && v < 80 },
    { name: '60-69', test: (v) => v >= 60 && v < 70 },
    { name: '不及格', test: (v) => v < 60 }
  ]
  return {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
    series: [
      {
        type: 'pie',
        radius: ['40%', '62%'],
        center: ['50%', '44%'],
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { formatter: '{d}%', fontSize: 10, color: '#4a5a72' },
        labelLine: { length: 6, length2: 6 },
        data: buckets.map((b) => ({
          name: b.name,
          value: rows.value.filter((r) => b.test(Number(r.totalScore))).length
        }))
      }
    ]
  }
})

const shortTerm = (name) =>
  String(name || '')
    .replace('学年', '-')
    .replace('第一学期', '1')
    .replace('第二学期', '2')
    .replace('第三学期', '3')

const formatScore = (value) => (value == null ? '-' : Number(value).toFixed(1))

onMounted(async () => {
  loading.value = true
  try {
    const [scores, stat] = await Promise.all([scoreApi.my(), statApi.my()])
    rows.value = scores.data || []
    summary.value = stat.data.summary || {}
    termGpa.value = stat.data.termGpa || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.fail {
  color: #e03131;
}
</style>
