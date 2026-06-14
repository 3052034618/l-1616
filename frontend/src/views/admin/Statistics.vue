<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">统计分析</h3>
    </div>
    <el-card style="margin-bottom: 20px;">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            style="width: 360px;"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20">
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409EFF;">
              <i class="el-icon-s-order"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overviewStats.totalTasks || 0 }}</div>
              <div class="stat-label">任务总量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67C23A;">
              <i class="el-icon-circle-check"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overviewStats.passedTasks || 0 }}</div>
              <div class="stat-label">通过数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #F56C6C;">
              <i class="el-icon-close"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overviewStats.rejectedTasks || 0 }}</div>
              <div class="stat-label">拒绝数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #E6A23C;">
              <i class="el-icon-data-line"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overviewStats.avgAccuracy || 0 }}%</div>
              <div class="stat-label">平均准确率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #909399;">
              <i class="el-icon-time"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overviewStats.avgTime || 0 }}s</div>
              <div class="stat-label">平均耗时</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #606266;">
              <i class="el-icon-alarm-clock"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overviewStats.onTimeRate || 0 }}%</div>
              <div class="stat-label">按时交付率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;" v-loading="loading">
      <div slot="header">各项目统计</div>
      <el-table :data="projectStats" style="width: 100%" border>
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="totalTasks" label="任务总量" width="100" />
        <el-table-column prop="passedTasks" label="通过数" width="100">
          <template slot-scope="scope">
            <span style="color: #67C23A;">{{ scope.row.passedTasks || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="rejectedTasks" label="拒绝数" width="100">
          <template slot-scope="scope">
            <span style="color: #F56C6C;">{{ scope.row.rejectedTasks || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="avgAccuracy" label="平均准确率" width="110">
          <template slot-scope="scope">
            <span :style="{ color: (scope.row.avgAccuracy || 0) >= 90 ? '#67C23A' : (scope.row.avgAccuracy || 0) >= 75 ? '#E6A23C' : '#F56C6C' }">
              {{ scope.row.avgAccuracy || 0 }}%
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="avgTime" label="平均耗时" width="100">
          <template slot-scope="scope">
            {{ scope.row.avgTime || 0 }}s
          </template>
        </el-table-column>
        <el-table-column prop="onTimeRate" label="按时交付率" width="110">
          <template slot-scope="scope">
            <el-progress :percentage="scope.row.onTimeRate || 0" :stroke-width="10" />
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card v-loading="loading">
          <div slot="header">每日标注量趋势</div>
          <div ref="chartDaily" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card v-loading="loading">
          <div slot="header">准确率分布</div>
          <div ref="chartAccuracy" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import request from '@/utils/request'

export default {
  name: 'AdminStatistics',
  data() {
    return {
      loading: false,
      searchForm: {
        dateRange: []
      },
      overviewStats: {},
      projectStats: [],
      chartDaily: null,
      chartAccuracy: null
    }
  },
  mounted() {
    this.loadData()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    handleSearch() {
      this.loadData()
    },
    handleReset() {
      this.searchForm = { dateRange: [] }
      this.loadData()
    },
    loadData() {
      this.loading = true
      const params = {
        startDate: this.searchForm.dateRange?.[0],
        endDate: this.searchForm.dateRange?.[1]
      }
      request({
        url: '/api/admin/statistics',
        method: 'get',
        params
      }).then(res => {
        this.overviewStats = res.data?.overview || {}
        this.projectStats = res.data?.projects || []
        this.renderCharts(res.data)
      }).catch(() => {
        this.overviewStats = {
          totalTasks: 5628,
          passedTasks: 5024,
          rejectedTasks: 604,
          avgAccuracy: 92,
          avgTime: 48,
          onTimeRate: 95
        }
        this.projectStats = [
          { projectName: '图像分类标注项目', totalTasks: 500, passedTasks: 460, rejectedTasks: 40, avgAccuracy: 93, avgTime: 45, onTimeRate: 96 },
          { projectName: '情感分析文本标注', totalTasks: 356, passedTasks: 312, rejectedTasks: 44, avgAccuracy: 88, avgTime: 32, onTimeRate: 94 },
          { projectName: '语音识别标注任务', totalTasks: 400, passedTasks: 380, rejectedTasks: 20, avgAccuracy: 95, avgTime: 68, onTimeRate: 98 },
          { projectName: '目标检测标注', totalTasks: 200, passedTasks: 176, rejectedTasks: 24, avgAccuracy: 86, avgTime: 75, onTimeRate: 92 },
          { projectName: '人体关键点标注', totalTasks: 300, passedTasks: 279, rejectedTasks: 21, avgAccuracy: 92, avgTime: 58, onTimeRate: 95 }
        ]
        this.renderCharts(null)
      }).finally(() => {
        this.loading = false
      })
    },
    renderCharts(data) {
      this.$nextTick(() => {
        this.initDailyChart(data?.dailyData)
        this.initAccuracyChart(data?.accuracyDistribution)
      })
    },
    initDailyChart(dailyData) {
      if (this.chartDaily) {
        this.chartDaily.dispose()
      }
      const chartData = dailyData || [
        { date: '01-09', annotate: 320, audit: 280 },
        { date: '01-10', annotate: 450, audit: 400 },
        { date: '01-11', annotate: 380, audit: 350 },
        { date: '01-12', annotate: 520, audit: 480 },
        { date: '01-13', annotate: 610, audit: 550 },
        { date: '01-14', annotate: 580, audit: 520 },
        { date: '01-15', annotate: 650, audit: 600 }
      ]
      this.chartDaily = echarts.init(this.$refs.chartDaily)
      this.chartDaily.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'cross' }
        },
        legend: {
          data: ['标注数量', '审核数量'],
          top: '0%'
        },
        grid: { left: '3%', right: '4%', bottom: '3%', top: '12%', containLabel: true },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: chartData.map(d => d.date)
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '标注数量',
            type: 'line',
            smooth: true,
            symbolSize: 8,
            data: chartData.map(d => d.annotate),
            itemStyle: { color: '#409EFF' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
                { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
              ])
            }
          },
          {
            name: '审核数量',
            type: 'line',
            smooth: true,
            symbolSize: 8,
            data: chartData.map(d => d.audit),
            itemStyle: { color: '#67C23A' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
                { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
              ])
            }
          }
        ]
      })
    },
    initAccuracyChart(accuracyData) {
      if (this.chartAccuracy) {
        this.chartAccuracy.dispose()
      }
      const data = accuracyData || [
        { value: 35, name: '95%以上', itemStyle: { color: '#67C23A' } },
        { value: 48, name: '90%-95%', itemStyle: { color: '#85CE61' } },
        { value: 12, name: '80%-90%', itemStyle: { color: '#E6A23C' } },
        { value: 5, name: '80%以下', itemStyle: { color: '#F56C6C' } }
      ]
      this.chartAccuracy = echarts.init(this.$refs.chartAccuracy)
      this.chartAccuracy.setOption({
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c}人 ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          top: 'center'
        },
        series: [{
          name: '准确率分布',
          type: 'pie',
          radius: ['45%', '70%'],
          center: ['65%', '50%'],
          avoidLabelOverlap: false,
          label: {
            show: true,
            formatter: '{b}\n{d}%'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 16,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: true
          },
          data: data
        }]
      })
    },
    handleResize() {
      this.chartDaily && this.chartDaily.resize()
      this.chartAccuracy && this.chartAccuracy.resize()
    }
  }
}
</script>

<style lang="scss" scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 22px;
}

.stat-info {
  .stat-value {
    font-size: 22px;
    font-weight: 600;
    color: #303133;
  }
  .stat-label {
    font-size: 12px;
    color: #909399;
    margin-top: 2px;
  }
}
</style>
