<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">数据报告</h3>
    </div>
    <el-card style="margin-bottom: 20px;">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="选择项目">
          <el-select v-model="searchForm.projectId" placeholder="请选择项目" style="width: 300px;" @change="handleProjectChange">
            <el-option
              v-for="item in projectOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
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
              <div class="stat-value">{{ reportStats.total || 0 }}</div>
              <div class="stat-label">总量</div>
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
              <div class="stat-value">{{ reportStats.passed || 0 }}</div>
              <div class="stat-label">通过量</div>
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
              <div class="stat-value">{{ reportStats.rejected || 0 }}</div>
              <div class="stat-label">拒绝量</div>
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
              <div class="stat-value">{{ reportStats.avgAccuracy || 0 }}%</div>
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
              <div class="stat-value">{{ reportStats.avgTime || 0 }}s</div>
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
              <div class="stat-value">{{ reportStats.onTimeRate || 0 }}%</div>
              <div class="stat-label">按时交付率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card v-loading="loading">
          <div slot="header">每日标注量</div>
          <div ref="chartDaily" style="height: 320px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card v-loading="loading">
          <div slot="header">审核结果分布</div>
          <div ref="chartAudit" style="height: 320px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import request from '@/utils/request'

export default {
  name: 'ClientReports',
  data() {
    return {
      loading: false,
      searchForm: {
        projectId: ''
      },
      projectOptions: [],
      reportStats: {},
      chartDaily: null,
      chartAudit: null
    }
  },
  mounted() {
    this.loadProjectOptions()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    loadProjectOptions() {
      request({
        url: '/api/client/projects/options',
        method: 'get'
      }).then(res => {
        this.projectOptions = res.data || []
        if (this.projectOptions.length > 0) {
          this.searchForm.projectId = this.projectOptions[0].id
          this.loadReportData()
        }
      }).catch(() => {
        this.projectOptions = [
          { id: 1, name: '图像分类标注项目' },
          { id: 2, name: '情感分析文本标注' },
          { id: 3, name: '语音识别标注任务' },
          { id: 4, name: '目标检测标注' },
          { id: 5, name: '人体关键点标注' }
        ]
        this.searchForm.projectId = this.projectOptions[0].id
        this.loadReportData()
      })
    },
    handleProjectChange() {
      this.loadReportData()
    },
    loadReportData() {
      if (!this.searchForm.projectId) return
      this.loading = true
      request({
        url: `/api/client/projects/${this.searchForm.projectId}/report`,
        method: 'get'
      }).then(res => {
        this.reportStats = res.data?.stats || {}
        this.renderCharts(res.data)
      }).catch(() => {
        this.reportStats = {
          total: 500,
          passed: 445,
          rejected: 55,
          avgAccuracy: 93,
          avgTime: 45,
          onTimeRate: 96
        }
        this.renderCharts(null)
      }).finally(() => {
        this.loading = false
      })
    },
    renderCharts(data) {
      this.$nextTick(() => {
        this.initDailyChart(data?.dailyData)
        this.initAuditChart(data?.auditData)
      })
    },
    initDailyChart(dailyData) {
      if (this.chartDaily) {
        this.chartDaily.dispose()
      }
      const chartData = dailyData || [
        { date: '01-09', count: 45 },
        { date: '01-10', count: 62 },
        { date: '01-11', count: 58 },
        { date: '01-12', count: 75 },
        { date: '01-13', count: 68 },
        { date: '01-14', count: 82 },
        { date: '01-15', count: 70 }
      ]
      this.chartDaily = echarts.init(this.$refs.chartDaily)
      this.chartDaily.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'cross' }
        },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: chartData.map(d => d.date)
        },
        yAxis: {
          type: 'value'
        },
        series: [{
          name: '标注量',
          type: 'line',
          smooth: true,
          symbolSize: 8,
          data: chartData.map(d => d.count),
          itemStyle: { color: '#409EFF' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
            ])
          }
        }]
      })
    },
    initAuditChart(auditData) {
      if (this.chartAudit) {
        this.chartAudit.dispose()
      }
      const chartData = auditData || [
        { value: 445, name: '通过', itemStyle: { color: '#67C23A' } },
        { value: 55, name: '拒绝', itemStyle: { color: '#F56C6C' } }
      ]
      this.chartAudit = echarts.init(this.$refs.chartAudit)
      this.chartAudit.setOption({
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          top: 'center'
        },
        series: [{
          name: '审核结果',
          type: 'pie',
          radius: ['45%', '70%'],
          center: ['60%', '50%'],
          avoidLabelOverlap: false,
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 20,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data: chartData
        }]
      })
    },
    handleResize() {
      this.chartDaily && this.chartDaily.resize()
      this.chartAudit && this.chartAudit.resize()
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
