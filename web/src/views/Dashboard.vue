<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <div class="welcome-card">
          <div class="welcome-text">
            <h2>早安，{{ auth.username }}，祝你开心每一天！</h2>
            <p>欢迎使用电力公司离退休职工管理系统，当前系统运行平稳。</p>
          </div>
          <div class="welcome-img">
            <el-icon :size="80" color="rgba(255,255,255,0.8)"><Sunny /></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card blue">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-title">总档案数</div>
              <div class="stat-value">5,201</div>
            </div>
            <div class="stat-icon">
              <el-icon><User /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card green">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-title">本月活动</div>
              <div class="stat-value">28</div>
            </div>
            <div class="stat-icon">
              <el-icon><Flag /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card orange">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-title">待办核算</div>
              <div class="stat-value">126</div>
            </div>
            <div class="stat-icon">
              <el-icon><Money /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card purple">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-title">AI咨询量</div>
              <div class="stat-value">8,943</div>
            </div>
            <div class="stat-icon">
              <el-icon><Service /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">业务趋势分析</div>
          </template>
          <div ref="lineChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">退休人员分布</div>
          </template>
          <div ref="pieChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { nextTick, onActivated, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { useAuthStore } from '../stores/auth'
import { User, Flag, Money, Service, Sunny } from '@element-plus/icons-vue'

const auth = useAuthStore()
const lineChartRef = ref()
const pieChartRef = ref()
let lineChart, pieChart
let lineObserver, pieObserver

const initCharts = async () => {
  await nextTick()
  await new Promise((resolve) => requestAnimationFrame(() => resolve()))
  await new Promise((resolve) => requestAnimationFrame(() => resolve()))

  initLineChart()
  initPieChart()
  resize()

  if (lineChartRef.value && !lineObserver) {
    lineObserver = new ResizeObserver(() => {
      if (lineChart) lineChart.resize()
    })
    lineObserver.observe(lineChartRef.value)
  }
  if (pieChartRef.value && !pieObserver) {
    pieObserver = new ResizeObserver(() => {
      if (pieChart) pieChart.resize()
    })
    pieObserver.observe(pieChartRef.value)
  }
}

const initLineChart = () => {
  if (!lineChartRef.value) return
  const old = echarts.getInstanceByDom(lineChartRef.value)
  if (old) old.dispose()
  lineChart = echarts.init(lineChartRef.value)
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['档案新增', '活动报名', '政策查询'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { 
      type: 'category', 
      boundaryGap: false,
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月'] 
    },
    yAxis: { type: 'value' },
    series: [
      { 
        name: '档案新增', 
        type: 'line', 
        smooth: true,
        data: [12, 15, 20, 26, 30, 25, 22],
        areaStyle: { opacity: 0.1 }
      },
      { 
        name: '活动报名', 
        type: 'line', 
        smooth: true,
        data: [120, 150, 180, 220, 260, 240, 210],
        areaStyle: { opacity: 0.1 }
      },
      { 
        name: '政策查询', 
        type: 'line', 
        smooth: true,
        data: [300, 350, 400, 480, 520, 490, 450],
        areaStyle: { opacity: 0.1 }
      }
    ]
  })
}

const initPieChart = () => {
  if (!pieChartRef.value) return
  const old = echarts.getInstanceByDom(pieChartRef.value)
  if (old) old.dispose()
  pieChart = echarts.init(pieChartRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '5%', left: 'center' },
    series: [
      {
        name: '人员分布',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false, position: 'center' },
        emphasis: {
          label: { show: true, fontSize: '20', fontWeight: 'bold' }
        },
        labelLine: { show: false },
        data: [
          { value: 1048, name: '管理岗位' },
          { value: 735, name: '生产运行' },
          { value: 580, name: '检修岗位' },
          { value: 484, name: '营销岗位' },
          { value: 300, name: '调度岗位' }
        ]
      }
    ]
  })
}

const resize = () => {
  if (lineChart) lineChart.resize()
  if (pieChart) pieChart.resize()
}

onMounted(() => {
  initCharts()
  window.addEventListener('resize', resize)
})

onActivated(() => {
  resize()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  if (lineObserver) {
    lineObserver.disconnect()
    lineObserver = null
  }
  if (pieObserver) {
    pieObserver.disconnect()
    pieObserver = null
  }
  if (lineChart) lineChart.dispose()
  if (pieChart) pieChart.dispose()
})
</script>

<style scoped>
.dashboard-container {
  padding: 10px;
}

.welcome-card {
  background: linear-gradient(135deg, #1890ff 0%, #36cfc9 100%);
  border-radius: 8px;
  padding: 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.2);
}

.welcome-text h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  font-weight: 600;
}

.welcome-text p {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border: none;
  border-radius: 8px;
  color: #fff;
}

.stat-card.blue { background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%); }
.stat-card.green { background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%); }
.stat-card.orange { background: linear-gradient(135deg, #fa8c16 0%, #d46b08 100%); }
.stat-card.purple { background: linear-gradient(135deg, #722ed1 0%, #531dab 100%); }

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-title {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
}

.stat-icon {
  font-size: 48px;
  opacity: 0.3;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}

.chart-row {
  margin-top: 20px;
}
</style>
