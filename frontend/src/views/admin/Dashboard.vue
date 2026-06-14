<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">平台概览</h3>
    </div>
    <el-row :gutter="20">
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409EFF;">
              <i class="el-icon-folder-opened"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalProjects || 0 }}</div>
              <div class="stat-label">总项目数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67C23A;">
              <i class="el-icon-s-order"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalTasks || 0 }}</div>
              <div class="stat-label">总任务数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #E6A23C;">
              <i class="el-icon-user-solid"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.activeAnnotators || 0 }}</div>
              <div class="stat-label">活跃标注员</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #F56C6C;">
              <i class="el-icon-s-check"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.activeAuditors || 0 }}</div>
              <div class="stat-label">活跃审核员</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #909399;">
              <i class="el-icon-data-line"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.avgAccuracy || 0 }}%</div>
              <div class="stat-label">平台平均准确率</div>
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
              <div class="stat-value">{{ stats.onTimeRate || 0 }}%</div>
              <div class="stat-label">按时交付率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <el-card v-loading="loading">
          <div slot="header">项目状态分布</div>
          <div ref="chartProjectStatus" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card v-loading="loading">
          <div slot="header">近7日任务完成趋势</div>
          <div ref="chartTaskTrend" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card v-loading="loading">
          <div slot="header">各项目准确率对比</div>
          <div ref="chartAccuracyCompare" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import request from '@/utils/request'

export default {
  name: 'AdminDashboard',
  data() {
    return {
      loading: false,
      stats: {},
      chartProjectStatus: null,
      chartTaskTrend: null,
      chartAccuracyCompare: null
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
    loadData() {
      this.loading = true
      request({
        url: '/api/admin/dashboard/stats',
        method: 'get'
      }).then(res => {
        this.stats = res.data?.stats || {}
      }).catch(() => {
        this.stats = {
          totalProjects: 32,
          totalTasks: 5628,
          activeAnnotators: 18,
          activeAuditors: 8,
          avgAccuracy: 92,
          onTimeRate: 95
        }
      }).finally(() => {
        this.loading = false
        this.$nextTick(() => {
          this.initCharts()
        })
      })
    },
    initCharts() {
      this.initProjectStatusChart()
      this.initTaskTrendChart()
      this.initAccuracyCompareChart()
    },
    initProjectStatusChart() {
      this.chartProjectStatus = echarts.init(this.$refs.chartProjectStatus)
      this.chartProjectStatus.setOption({
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          bottom: '0%'
        },
        series: [{
          name: '项目状态',
          type: 'pie',
          radius: ['40%', '65%'],
          avoidLabelOverlap: false,
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 18,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data: [
            { value: 5, name: '草稿', itemStyle: { color: '#909399' } },
            { value: 3, name: '已发布', itemStyle: { color: '#E6A23C' } },
            { value: 15, name: '进行中', itemStyle: { color: '#409EFF' } },
            { value: 8, name: '已完成', itemStyle: { color: '#67C23A' } },
            { value: 1, name: '已暂停', itemStyle: { color: '#F56C6C' } }
          ]
        }]
      })
    },
    initTaskTrendChart() {
      this.chartTaskTrend = echarts.init(this.$refs.chartTaskTrend)
      this.chartTaskTrend.setOption({
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['完成任务数', '新增任务数'],
          top: '0%'
        },
        grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: ['01-09', '01-10', '01-11', '01-12', '01-13', '01-14', '01-15']
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '完成任务数',
            type: 'line',
            smooth: true,
            symbolSize: 8,
            data: [320, 450, 380, 520, 610, 580, 650],
            itemStyle: { color: '#67C23A' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
                { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
              ])
            }
          },
          {
            name: '新增任务数',
            type: 'line',
            smooth: true,
            symbolSize: 8,
            data: [280, 420, 400, 480, 550, 600, 620],
            itemStyle: { color: '#409EFF' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
                { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
              ])
            }
          }
        ]
      })
    },
    initAccuracyCompareChart() {
      this.chartAccuracyCompare = echarts.init(this.$refs.chartAccuracyCompare)
      this.chartAccuracyCompare.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' }
        },
        grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
        xAxis: {
          type: 'category',
          data: ['图像分类', '文本情感', '语音识别', '目标检测', '关键点', '语义分割'],
          axisLabel: {
            interval: 0,
            rotate: 30
          }
        },
        yAxis: {
          type: 'value',
          max: 100,
          min: 70,
          axisLabel: { formatter: '{value}%' }
        },
        series: [{
          type: 'bar',
          data: [
            { value: 95, itemStyle: { color: '#67C23A' } },
            { value: 91, itemStyle: { color: '#409EFF' } },
            { value: 93, itemStyle: { color: '#E6A23C' } },
            { value: 88, itemStyle: { color: '#F56C6C' } },
            { value: 92, itemStyle: { color: '#909399' } },
            { value: 86, itemStyle: { color: '#606266' } }
          ],
          barWidth: '50%',
          label: {
            show: true,
            position: 'top',
            formatter: '{c}%'
          }
        }]
      })
    },
    handleResize() {
      this.chartProjectStatus && this.chartProjectStatus.resize()
      this.chartTaskTrend && this.chartTaskTrend.resize()
      this.chartAccuracyCompare && this.chartAccuracyCompare.resize()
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
