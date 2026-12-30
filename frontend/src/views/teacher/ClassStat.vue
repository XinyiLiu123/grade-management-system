<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div>
          <h3 class="page-title">成绩统计</h3>
          <div class="page-subtitle">按教学班统计平均分、及格率与成绩分布，辅助教学质量分析</div>
        </div>
        <el-select v-model="selectedId" placeholder="请选择教学班" style="width: 320px" filterable
                   @change="load">
          <el-option v-for="item in classes" :key="item.id" :value="item.id"
                     :label="`${item.courseName} · ${item.className}（${item.semesterName}）`" />
        </el-select>
      </div>

      <el-empty v-if="!selectedId" description="请选择需要统计的教学班" />

      <template v-else>
        <div class="class-info">
          <span><b>课程：</b>{{ info.courseName }}（{{ info.courseNo }}）</span>
          <span><b>班级：</b>{{ info.className }}</span>
          <span><b>学期：</b>{{ info.semesterName }}</span>
          <span><b>状态：</b>{{ statusText(info.scoreStatus) }}</span>
        </div>

        <div class="stat-grid">
          <div class="stat-card">
            <div class="stat-icon" style="background: #2f6fed"><el-icon><User /></el-icon></div>
            <div>
              <div class="stat-label">名单人数</div>
              <div class="stat-value">{{ stat.total || 0 }}</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: #7048e8"><el-icon><TrendCharts /></el-icon></div>
            <div>
              <div class="stat-label">平均分</div>
              <div class="stat-value">{{ stat.avgScore ?? '-' }}</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: #12b886"><el-icon><Top /></el-icon></div>
            <div>
              <div class="stat-label">最高分</div>
              <div class="stat-value">{{ stat.maxScore ?? '-' }}</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: #fa5252"><el-icon><Bottom /></el-icon></div>
            <div>
              <div class="stat-label">最低分</div>
              <div class="stat-value">{{ stat.minScore ?? '-' }}</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: #f59f00"><el-icon><CircleCheck /></el-icon></div>
            <div>
              <div class="stat-label">及格率</div>
              <div class="stat-value">{{ stat.passRate != null ? stat.passRate + '%' : '-' }}</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: #0ca678"><el-icon><Star /></el-icon></div>
            <div>
              <div class="stat-label">优秀率(≥90)</div>
              <div class="stat-value">{{ stat.excellentRate != null ? stat.excellentRate + '%' : '-' }}</div>
            </div>
          </div>
        </div>

        <el-row :gutter="16" style="margin-top: 16px">
          <el-col :xs="24" :lg="12">
            <div class="chart-card">
              <h4 class="chart-title">成绩分段分布</h4>
              <BaseChart :option="distributionOption" :height="280" />
            </div>
          </el-col>
          <el-col :xs="24" :lg="12">
            <div class="chart-card">
              <h4 class="chart-title">平时 / 期末 / 总评平均分</h4>
              <BaseChart :option="averageOption" :height="280" />
            </div>
          </el-col>
        </el-row>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import BaseChart from '@/components/BaseChart.vue'
import { statApi, teachingClassApi } from '@/api'

const route = useRoute()
const classes = ref([])
const selectedId = ref(null)
const info = ref({})
const stat = ref({})
const distribution = ref([])

const statusText = (status) => ({ 0: '待录入', 1: '待审核', 2: '已发布', 3: '已退回' }[status] || '-')

const distributionOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 40, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: distribution.value.map((i) => i.name) },
  yAxis: { type: 'value', name: '人数', minInterval: 1 },
  series: [
    {
      type: 'bar',
      barWidth: 40,
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: (params) => ['#12b886', '#2f6fed', '#f59f00', '#fd7e14', '#fa5252'][params.dataIndex]
      },
      label: { show: true, position: 'top' },
      data: distribution.value.map((i) => i.value)
    }
  ]
}))

const averageOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 40, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: ['平时成绩', '期末成绩', '总评成绩'] },
  yAxis: { type: 'value', min: 50, max: 100 },
  series: [
    {
      type: 'bar',
      barWidth: 46,
      itemStyle: { borderRadius: [6, 6, 0, 0], color: (p) => ['#2f6fed', '#7048e8', '#12b886'][p.dataIndex] },
      label: { show: true, position: 'top' },
      data: [stat.value.avgUsual ?? 0, stat.value.avgExam ?? 0, stat.value.avgScore ?? 0]
    }
  ]
}))

async function load() {
  if (!selectedId.value) return
  const res = await statApi.teachingClass(selectedId.value)
  info.value = res.data.teachingClass || {}
  stat.value = res.data.stat || {}
  distribution.value = res.data.distribution || []
}

onMounted(async () => {
  const res = await teachingClassApi.mine({})
  classes.value = res.data || []
  if (!classes.value.length) return
  const queryId = Number(route.query.tcId)
  selectedId.value = classes.value.some((item) => item.id === queryId) ? queryId : classes.value[0].id
  await load()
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
  margin-bottom: 16px;
}
</style>
