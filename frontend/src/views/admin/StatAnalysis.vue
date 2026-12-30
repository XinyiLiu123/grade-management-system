<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div>
          <h3 class="page-title">统计分析</h3>
          <div class="page-subtitle">基于已发布成绩，按学期与班级进行学业排名与趋势分析</div>
        </div>
      </div>

      <div class="toolbar">
        <el-select v-model="query.semesterId" placeholder="全部学期" style="width: 220px" clearable>
          <el-option v-for="item in semesterOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-select v-model="query.classId" placeholder="全部班级" style="width: 200px" clearable>
          <el-option v-for="item in classOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="loadRanking">查询排名</el-button>
      </div>

      <div class="stat-grid" style="margin-bottom: 16px">
        <div class="stat-card">
          <div class="stat-icon" style="background: #2f6fed"><el-icon><TrendCharts /></el-icon></div>
          <div>
            <div class="stat-label">全校平均分</div>
            <div class="stat-value">{{ overview.avgScore ?? '-' }}</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon" style="background: #12b886"><el-icon><CircleCheck /></el-icon></div>
          <div>
            <div class="stat-label">全校及格率</div>
            <div class="stat-value">{{ overview.passRate != null ? overview.passRate + '%' : '-' }}</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon" style="background: #7048e8"><el-icon><Tickets /></el-icon></div>
          <div>
            <div class="stat-label">已发布成绩</div>
            <div class="stat-value">{{ overview.scoreCount ?? 0 }}</div>
          </div>
        </div>
      </div>

      <el-row :gutter="16">
        <el-col :xs="24" :lg="12">
          <div class="chart-card">
            <h4 class="chart-title">学期平均分与及格率趋势</h4>
            <BaseChart :option="trendOption" :height="280" />
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="chart-card">
            <h4 class="chart-title">成绩分段分布</h4>
            <BaseChart :option="distributionOption" :height="280" />
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="page-card" style="margin-top: 16px">
      <div class="page-header" style="margin-bottom: 12px">
        <div>
          <h4 class="page-title" style="font-size: 16px">学生学业排名</h4>
          <div class="page-subtitle">按平均绩点降序排列，最多展示 100 条</div>
        </div>
      </div>
      <el-table v-loading="rankingLoading" :data="rankingRows" stripe max-height="520">
        <el-table-column label="排名" width="80" align="center">
          <template #default="{ row }">
            <span class="rank-badge" :class="`rank-${row.rank}`">{{ row.rank }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="150" />
        <el-table-column prop="courseCount" label="课程数" width="90" align="center" />
        <el-table-column prop="totalCredit" label="总学分" width="90" align="center" />
        <el-table-column prop="avgScore" label="平均分" width="100" align="center">
          <template #default="{ row }">
            <span :class="{ danger: row.avgScore < 60 }">{{ row.avgScore ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="gpa" label="平均绩点" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.gpa >= 3.5 ? 'success' : row.gpa >= 2 ? 'warning' : 'danger'" size="small">
              {{ row.gpa ?? '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="failCount" label="不及格门数" min-width="110" align="center" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import BaseChart from '@/components/BaseChart.vue'
import { classApi, semesterApi, statApi } from '@/api'

const overview = ref({})
const trend = ref([])
const distribution = ref([])
const rankingRows = ref([])
const rankingLoading = ref(false)
const semesterOptions = ref([])
const classOptions = ref([])

const query = reactive({ semesterId: '', classId: '' })

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['平均分', '及格率'], top: 0 },
  grid: { left: 40, right: 40, top: 40, bottom: 50 },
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
      itemStyle: { color: '#2f6fed' },
      data: trend.value.map((i) => i.avgScore)
    },
    {
      name: '及格率',
      type: 'line',
      smooth: true,
      yAxisIndex: 1,
      itemStyle: { color: '#12b886' },
      data: trend.value.map((i) => i.passRate)
    }
  ]
}))

const distributionOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 40, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: distribution.value.map((i) => i.name) },
  yAxis: { type: 'value', name: '人次' },
  series: [
    {
      type: 'bar',
      barWidth: 36,
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: (params) => ['#12b886', '#2f6fed', '#f59f00', '#fd7e14', '#fa5252'][params.dataIndex]
      },
      label: { show: true, position: 'top' },
      data: distribution.value.map((i) => i.value)
    }
  ]
}))

async function loadRanking() {
  rankingLoading.value = true
  try {
    const params = {}
    if (query.semesterId) params.semesterId = query.semesterId
    if (query.classId) params.classId = query.classId
    const res = await statApi.classRanking(params)
    rankingRows.value = (res.data || []).slice(0, 100)
  } finally {
    rankingLoading.value = false
  }
}

onMounted(async () => {
  const [dash, semesters, classes] = await Promise.all([
    statApi.dashboard(),
    semesterApi.list(),
    classApi.list()
  ])
  overview.value = dash.data.overview || {}
  trend.value = dash.data.semesterTrend || []
  distribution.value = dash.data.distribution || []
  semesterOptions.value = (semesters.data || []).map((item) => ({ label: item.name, value: item.id }))
  classOptions.value = (classes.data || []).map((item) => ({ label: item.name, value: item.id }))
  await loadRanking()
})
</script>

<style scoped>
.rank-badge {
  display: inline-flex;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  background: #eef2f9;
  color: #5b6b85;
}

.rank-1 {
  background: #ffe3e3;
  color: #e03131;
  font-weight: 700;
}

.rank-2 {
  background: #fff3bf;
  color: #e67700;
  font-weight: 700;
}

.rank-3 {
  background: #d3f9d8;
  color: #2b8a3e;
  font-weight: 700;
}

.danger {
  color: #e03131;
  font-weight: 600;
}
</style>
