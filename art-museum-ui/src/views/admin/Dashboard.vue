<template>
  <div class="dashboard">
    <!-- 超级管理员看到的平台数据 -->
    <template v-if="userStore.isSuperAdmin">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #e8f4ff">
                <el-icon class="icon" style="color: #165dff"><User /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.userCount || 0 }}</div>
                <div class="label">用户总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #e8fff3">
                <el-icon class="icon" style="color: #00b42a"><OfficeBuilding /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.museumCount || 0 }}</div>
                <div class="label">美术馆数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #fff7e8">
                <el-icon class="icon" style="color: #ff7d00"><Picture /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.artworkCount || 0 }}</div>
                <div class="label">艺术品数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #ffece8">
                <el-icon class="icon" style="color: #f53f3f"><Calendar /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.exhibitionCount || 0 }}</div>
                <div class="label">展览总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #f2f3f5">
                <el-icon class="icon" style="color: #4e5969"><VideoPlay /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.ongoingExhibitionCount || 0 }}</div>
                <div class="label">进行中展览</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #e8f7ff">
                <el-icon class="icon" style="color: #14c9c9"><Tickets /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.todayReservationCount || 0 }}</div>
                <div class="label">今日预约</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #f0e8ff">
                <el-icon class="icon" style="color: #722ed1"><UserFilled /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.artistCount || 0 }}</div>
                <div class="label">艺术家数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #e8ffed">
                <el-icon class="icon" style="color: #52c41a"><Check /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.checkinCount || 0 }}</div>
                <div class="label">今日签到</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <!-- 美术馆管理员/员工看到的本馆数据 -->
    <template v-else>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #fff7e8">
                <el-icon class="icon" style="color: #ff7d00"><Picture /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.artworkCount || 0 }}</div>
                <div class="label">本馆艺术品</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #ffece8">
                <el-icon class="icon" style="color: #f53f3f"><Calendar /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.exhibitionCount || 0 }}</div>
                <div class="label">本馆展览</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #f0e8ff">
                <el-icon class="icon" style="color: #722ed1"><UserFilled /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.artistCount || 0 }}</div>
                <div class="label">本馆艺术家</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #f2f3f5">
                <el-icon class="icon" style="color: #4e5969"><VideoPlay /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.ongoingExhibitionCount || 0 }}</div>
                <div class="label">进行中展览</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #e8f7ff">
                <el-icon class="icon" style="color: #14c9c9"><Tickets /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.todayReservationCount || 0 }}</div>
                <div class="label">今日预约</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #e8ffed">
                <el-icon class="icon" style="color: #52c41a"><Check /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.checkinCount || 0 }}</div>
                <div class="label">今日签到</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #fff0f6">
                <el-icon class="icon" style="color: #eb2f96"><Document /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.newsCount || 0 }}</div>
                <div class="label">新闻资讯</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card-wrap">
            <div class="stat-card">
              <div class="icon-wrap" style="background: #e6f7ff">
                <el-icon class="icon" style="color: #1890ff"><Star /></el-icon>
              </div>
              <div class="info">
                <div class="value">{{ stats.bannerCount || 0 }}</div>
                <div class="label">轮播图</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>近7日预约趋势</span></template>
          <div ref="reservationChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>展览状态分布</span></template>
          <div ref="exhibitionChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>艺术品分类分布</span></template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>预约状态分布</span></template>
          <div ref="museumChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getDashboard, getReservationStats, getExhibitionStats } from '@/api/statistics'
import { useUserStore } from '@/stores/user'
import * as echarts from 'echarts'

const userStore = useUserStore()
const stats = ref({})
const reservationChartRef = ref()
const exhibitionChartRef = ref()
const categoryChartRef = ref()
const museumChartRef = ref()

let reservationChart = null
let exhibitionChart = null
let categoryChart = null
let museumChart = null

onMounted(async () => {
  const res = await getDashboard()
  stats.value = res.data || {}

  initCharts()
  loadChartData()
})

onUnmounted(() => {
  reservationChart?.dispose()
  exhibitionChart?.dispose()
  categoryChart?.dispose()
  museumChart?.dispose()
})

function initCharts() {
  reservationChart = echarts.init(reservationChartRef.value)
  exhibitionChart = echarts.init(exhibitionChartRef.value)
  categoryChart = echarts.init(categoryChartRef.value)
  museumChart = echarts.init(museumChartRef.value)
}

async function loadChartData() {
  try {
    const [reservationRes, exhibitionRes] = await Promise.all([
      getReservationStats(),
      getExhibitionStats()
    ])

    // 预约趋势图 - 处理后端返回的trend数组
    const reservationData = reservationRes.data || {}
    const trend = reservationData.trend || []
    const dates = trend.map(item => {
      const d = new Date(item.date)
      return `${d.getMonth() + 1}/${d.getDate()}`
    })
    const counts = trend.map(item => item.count || 0)
    
    reservationChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: dates.length > 0 ? dates : getLast7Days() },
      yAxis: { type: 'value' },
      series: [{
        data: counts.length > 0 ? counts : [12, 23, 18, 35, 28, 42, 31],
        type: 'line',
        smooth: true,
        areaStyle: { color: 'rgba(22, 93, 255, 0.1)' },
        lineStyle: { color: '#165dff' },
        itemStyle: { color: '#165dff' }
      }]
    })

    // 热门展览图 - 使用状态统计
    const exhibitionData = exhibitionRes.data || {}
    const statusStats = exhibitionData.statusStats || {}
    exhibitionChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: ['草稿', '已发布', '进行中', '已结束'] },
      series: [{
        data: [statusStats.draft || 0, statusStats.published || 0, statusStats.ongoing || 0, statusStats.ended || 0],
        type: 'bar',
        itemStyle: { color: '#00b42a', borderRadius: [0, 4, 4, 0] }
      }]
    })

    // 分类分布图
    const categoryData = stats.value.categoryStats || [
      { name: '油画', value: 35 },
      { name: '国画', value: 28 },
      { name: '雕塑', value: 18 },
      { name: '版画', value: 12 },
      { name: '其他', value: 7 }
    ]
    categoryChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: categoryData,
        emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } },
        label: { formatter: '{b}: {c} ({d}%)' }
      }]
    })

    // 预约状态分布图
    const reservationStatusStats = reservationData.statusStats || {}
    museumChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      xAxis: { type: 'category', data: ['已取消', '已预约', '已签到'] },
      yAxis: { type: 'value' },
      series: [{
        data: [reservationStatusStats.cancelled || 0, reservationStatusStats.reserved || 0, reservationStatusStats.checkedIn || 0],
        type: 'bar',
        itemStyle: { color: '#722ed1', borderRadius: [4, 4, 0, 0] }
      }]
    })
  } catch (e) {
    console.error('加载图表数据失败', e)
  }
}

function getLast7Days() {
  const days = []
  for (let i = 6; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    days.push(`${d.getMonth() + 1}/${d.getDate()}`)
  }
  return days
}
</script>

<style scoped lang="scss">
.dashboard {
  .stat-card-wrap { border-radius: 8px; }

  .stat-card {
    display: flex;
    align-items: center;
    padding: 8px 0;

    .icon-wrap {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 16px;
      .icon { font-size: 28px; }
    }

    .info {
      .value { font-size: 28px; font-weight: 600; color: #1d2129; }
      .label { font-size: 14px; color: #86909c; margin-top: 4px; }
    }
  }

  .chart-container {
    height: 300px;
  }
}
</style>
