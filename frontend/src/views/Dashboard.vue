<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="(stat, index) in statCards" :key="index">
        <div class="stat-icon" :style="{ background: stat.gradient }">
          <el-icon :size="28"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <h3>{{ stat.value }}</h3>
          <p>{{ stat.label }}</p>
        </div>
        <div class="stat-trend" :class="stat.trend > 0 ? 'up' : 'down'">
          <el-icon><TrendCharts /></el-icon>
          <span>{{ Math.abs(stat.trend) }}%</span>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-row">
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>员工状态分布</span>
          </div>
        </template>
        <div ref="pieChartRef" class="chart-container"></div>
      </el-card>

      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>近期入职趋势</span>
          </div>
        </template>
        <div ref="lineChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 快捷操作 -->
    <el-card class="quick-actions">
      <template #header>
        <div class="card-header">
          <span>快捷操作</span>
        </div>
      </template>
      <div class="actions-grid">
        <div class="action-item" @click="$router.push('/employees')">
          <div class="action-icon" style="background: linear-gradient(135deg, #6366f1, #8b5cf6)">
            <el-icon :size="24"><User /></el-icon>
          </div>
          <span>员工管理</span>
        </div>
        <div class="action-item" @click="$router.push('/departments')">
          <div class="action-icon" style="background: linear-gradient(135deg, #10b981, #34d399)">
            <el-icon :size="24"><OfficeBuilding /></el-icon>
          </div>
          <span>部门管理</span>
        </div>
        <div class="action-item" @click="handleAddEmployee">
          <div class="action-icon" style="background: linear-gradient(135deg, #f59e0b, #fbbf24)">
            <el-icon :size="24"><Plus /></el-icon>
          </div>
          <span>添加员工</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { dashboardApi } from '@/api'
import * as echarts from 'echarts'

const router = useRouter()
const pieChartRef = ref(null)
const lineChartRef = ref(null)
const stats = ref({
  employeeCount: 0,
  departmentCount: 0,
  activeCount: 0,
  trialCount: 0,
  resignedCount: 0
})

const statCards = computed(() => [
  {
    label: '总员工数',
    value: stats.value.employeeCount,
    icon: 'User',
    gradient: 'linear-gradient(135deg, #6366f1, #8b5cf6)',
    trend: 12
  },
  {
    label: '部门数量',
    value: stats.value.departmentCount,
    icon: 'OfficeBuilding',
    gradient: 'linear-gradient(135deg, #10b981, #34d399)',
    trend: 5
  },
  {
    label: '在职员工',
    value: stats.value.activeCount,
    icon: 'Checked',
    gradient: 'linear-gradient(135deg, #3b82f6, #60a5fa)',
    trend: 8
  },
  {
    label: '试用期员工',
    value: stats.value.trialCount,
    icon: 'Timer',
    gradient: 'linear-gradient(135deg, #f59e0b, #fbbf24)',
    trend: -3
  }
])

const initPieChart = () => {
  const chart = echarts.init(pieChartRef.value)
  chart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: '#ffffff',
      borderColor: '#e5e7eb',
      textStyle: { color: '#1f2937' }
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: '#6b7280' }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#ffffff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: {
          show: true,
          fontSize: 16,
          fontWeight: 'bold',
          color: '#1f2937'
        }
      },
      data: [
        { value: stats.value.activeCount || 1, name: '在职', itemStyle: { color: '#10b981' } },
        { value: stats.value.trialCount || 0, name: '试用期', itemStyle: { color: '#f59e0b' } },
        { value: stats.value.resignedCount || 0, name: '离职', itemStyle: { color: '#ef4444' } }
      ]
    }]
  })
  
  window.addEventListener('resize', () => chart.resize())
}

const initLineChart = () => {
  const chart = echarts.init(lineChartRef.value)
  const months = ['1月', '2月', '3月', '4月', '5月', '6月']
  
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#ffffff',
      borderColor: '#e5e7eb',
      textStyle: { color: '#1f2937' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: months,
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#6b7280' }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#6b7280' },
      splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } }
    },
    series: [{
      name: '入职人数',
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(99, 102, 241, 0.3)' },
          { offset: 1, color: 'rgba(99, 102, 241, 0.05)' }
        ])
      },
      lineStyle: { color: '#6366f1', width: 3 },
      itemStyle: { color: '#6366f1' },
      data: [3, 5, 2, 8, 4, 6]
    }]
  })
  
  window.addEventListener('resize', () => chart.resize())
}

const handleAddEmployee = () => {
  router.push('/employees')
  ElMessage.info('请在员工管理页面添加员工')
}


onMounted(async () => {
  try {
    const res = await dashboardApi.getStats()
    stats.value = res.data
  } catch (error) {
    console.error('Failed to load stats:', error)
  }
  
  await nextTick()
  initPieChart()
  initLineChart()
})
</script>

<style lang="scss" scoped>
.dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid var(--border-color);
  transition: all 0.3s;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 24px -8px rgba(0, 0, 0, 0.1);
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
  }

  .stat-info {
    flex: 1;

    h3 {
      font-size: 28px;
      font-weight: 700;
      color: var(--text-primary);
      margin-bottom: 4px;
    }

    p {
      font-size: 13px;
      color: var(--text-secondary);
    }
  }

  .stat-trend {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    font-weight: 500;

    &.up {
      color: var(--success-color);
    }

    &.down {
      color: var(--danger-color);
    }
  }
}

.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  .card-header {
    font-size: 16px;
    font-weight: 600;
    color: var(--text-primary);
  }

  .chart-container {
    height: 300px;
  }
}

.quick-actions {
  .card-header {
    font-size: 16px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 24px;
  background: #f8fafc;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid transparent;

  &:hover {
    background: #f1f5f9;
    border-color: var(--primary-color);
    transform: translateY(-2px);
  }

  .action-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
  }

  span {
    font-size: 14px;
    color: var(--text-primary);
    font-weight: 500;
  }
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid,
  .charts-row,
  .actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
