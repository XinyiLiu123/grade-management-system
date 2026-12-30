<template>
  <div class="page" v-loading="loading">
    <div class="welcome">
      <div>
        <h2 class="welcome-title">教务数据看板</h2>
        <p class="welcome-sub">实时掌握全校成绩运行情况，数据来源于已发布成绩记录</p>
      </div>
      <div class="welcome-meta">
        <div class="meta-item">
          <span class="meta-label">当前学期</span>
          <span class="meta-value">{{ currentSemester?.name || '未设置' }}</span>
        </div>
        <div class="meta-item">
          <span class="meta-label">待审核</span>
          <span class="meta-value highlight">{{ overview.submittedCount || 0 }} 条成绩</span>
        </div>
        <div class="meta-item">
          <span class="meta-label">待录入</span>
          <span class="meta-value">{{ overview.pendingCount || 0 }} 条记录</span>
        </div>
      </div>
    </div>

    <div class="stat-grid" style="margin: 16px 0">
      <div v-for="card in statCards" :key="card.label" class="stat-card">
        <div class="stat-icon" :style="{ background: card.color }">
          <el-icon><component :is="card.icon" /></el-icon>
        </div>
        <div>
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value">{{ card.value }}</div>
        </div>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="14">
        <div class="chart-card">
          <h4 class="chart-title">各学院平均分与及格率</h4>
          <BaseChart :option="collegeOption" :height="300" />
        </div>
      </el-col>
      <el-col :xs="24" :lg="10">
        <div class="chart-card">
          <h4 class="chart-title">成绩分段分布</h4>
          <BaseChart :option="distributionOption" :height="300" />
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :xs="24" :lg="12">
        <div class="chart-card">
          <h4 class="chart-title">学期成绩趋势</h4>
          <BaseChart :option="trendOption" :height="280" />
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="chart-card">
          <h4 class="chart-title">课程性质平均分</h4>
          <BaseChart :option="courseTypeOption" :height="280" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import BaseChart from '@/components/BaseChart.vue'
import { semesterApi, statApi } from '@/api'

const loading = ref(false)
const overview = ref({})
const colleges = ref([])
const trend = ref([])
const distribution = ref([])
const courseType = ref([])
const currentSemester = ref(null)

const statCards = computed(() => [
  { label: '在读学生', value: overview.value.studentCount ?? 0, icon: 'User', color: '#2f6fed' },
  { label: '任课教师', value: overview.value.teacherCount ?? 0, icon: 'Avatar', color: '#12b886' },
  { label: '开设课程', value: overview.value.courseCount ?? 0, icon: 'Reading', color: '#f59f00' },
  { label: '教学班', value: overview.value.teachingClassCount ?? 0, icon: 'Grid', color: '#7048e8' },
  { label: '平均分', value: overview.value.avgScore ?? '-', icon: 'TrendCharts', color: '#e8590c' },
  { label: '及格率', value: overview.value.passRate != null ? overview.value.passRate + '%' : '-', icon: 'CircleCheck', color: '#0ca678' }
])

const collegeOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['平均分', '及格率'], top: 0 },
  grid: { left: 40, right: 40, top: 40, bottom: 30 },
  xAxis: { type: 'category', data: colleges.value.map((i) => i.name), axisLabel: { interval: 0, fontSize: 11 } },
  yAxis: [
    { type: 'value', name: '平均分', min: 50, max: 100 },
    { type: 'value', name: '及格率(%)', min: 0, max: 100 }
  ],
  series: [
    {
      name: '平均分',
      type: 'bar',
      barWidth: 26,
      itemStyle: { color: '#2f6fed', borderRadius: [6, 6, 0, 0] },
      data: colleges.value.map((i) => i.avgScore)
    },
    {
      name: '及格率',
      type: 'line',
      yAxisIndex: 1,
      smooth: true,
      itemStyle: { color: '#12b886' },
      data: colleges.value.map((i) => i.passRate)
    }
  ]
}))

const distributionOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} 人次 ({d}%)' },
  legend: { bottom: 0 },
  series: [
    {
      type: 'pie',
      radius: ['45%', '68%'],
      center: ['50%', '46%'],
      itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b}\n{d}%', fontSize: 11 },
      data: distribution.value.map((i) => ({ name: i.name, value: i.value }))
    }
  ]
}))

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['平均分', '及格率'], top: 0 },
  grid: { left: 40, right: 40, top: 40, bottom: 40 },
  xAxis: {
    type: 'category',
    data: trend.value.map((i) => i.name.replace('学年', '\n')),
    axisLabel: { fontSize: 10 }
  },
  yAxis: [
    { type: 'value', name: '平均分', min: 50, max: 100 },
    { type: 'value', name: '及格率(%)', min: 0, max: 100 }
  ],
  series: [
    {
      name: '平均分',
      type: 'line',
      smooth: true,
      areaStyle: { opacity: 0.12 },
      itemStyle: { color: '#7048e8' },
      data: trend.value.map((i) => i.avgScore)
    },
    {
      name: '及格率',
      type: 'line',
      smooth: true,
      yAxisIndex: 1,
      itemStyle: { color: '#f59f00' },
      data: trend.value.map((i) => i.passRate)
    }
  ]
}))

const courseTypeOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 40, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: courseType.value.map((i) => i.name) },
  yAxis: { type: 'value', min: 50, max: 100, name: '平均分' },
  series: [
    {
      type: 'bar',
      barWidth: 34,
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: (params) => ['#2f6fed', '#12b886', '#f59f00'][params.dataIndex % 3]
      },
      label: { show: true, position: 'top' },
      data: courseType.value.map((i) => i.avgScore)
    }
  ]
}))

async function load() {
  loading.value = true
  try {
    const [dash, semester] = await Promise.all([statApi.dashboard(), semesterApi.current()])
    overview.value = dash.data.overview || {}
    colleges.value = dash.data.collegeAverage || []
    trend.value = dash.data.semesterTrend || []
    distribution.value = dash.data.distribution || []
    courseType.value = dash.data.courseTypeAverage || []
    currentSemester.value = semester.data
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.welcome {
  background: linear-gradient(120deg, #2f6fed, #1b46b8);
  color: #fff;
  border-radius: var(--gms-radius);
  padding: 22px 24px;
  display: flex;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
  box-shadow: 0 10px 24px rgba(47, 111, 237, 0.28);
}

.welcome-title {
  margin: 0;
  font-size: 20px;
  letter-spacing: 1px;
}

.welcome-sub {
  margin: 8px 0 0;
  font-size: 13px;
  opacity: 0.85;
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
  opacity: 0.75;
}

.meta-value {
  font-size: 15px;
  font-weight: 600;
}

.meta-value.highlight {
  color: #ffe066;
}

@media (max-width: 768px) {
  .welcome-meta {
    gap: 16px;
  }
}
</style>
