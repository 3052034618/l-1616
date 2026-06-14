<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">客户概览</h3>
    </div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409EFF;">
              <i class="el-icon-folder-opened"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalProjects || 0 }}</div>
              <div class="stat-label">项目总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67C23A;">
              <i class="el-icon-loading"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.inProgressProjects || 0 }}</div>
              <div class="stat-label">进行中项目</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #E6A23C;">
              <i class="el-icon-circle-check"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.completedProjects || 0 }}</div>
              <div class="stat-label">已完成项目</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" v-loading="loading">
          <div class="stat-card">
            <div class="stat-icon" style="background: #F56C6C;">
              <i class="el-icon-data-analysis"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalDatasets || 0 }}</div>
              <div class="stat-label">数据集数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card v-loading="loading">
          <div slot="header">各项目任务完成率</div>
          <div ref="chartTaskRate" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card v-loading="loading">
          <div slot="header">标注准确率趋势</div>
          <div ref="chartAccuracy" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top: 20px;" v-loading="loading">
      <div slot="header">最近项目</div>
      <el-table :data="recentProjects" style="width: 100%">
        <el-table-column prop="name" label="项目名称" />
        <el-table-column prop="dataType" label="数据类型" width="120">
          <template slot-scope="scope">
            <el-tag size="small">{{ getDataTypeName(scope.row.dataType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="annotationType" label="标注类型" width="140">
          <template slot-scope="scope">
            <el-tag size="small" type="success">{{ getAnnotationTypeName(scope.row.annotationType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalTasks" label="任务总数" width="100" />
        <el-table-column prop="completedTasks" label="已完成" width="100" />
        <el-table-column prop="progress" label="进度" width="180">
          <template slot-scope="scope">
            <el-progress :percentage="scope.row.progress || 0" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusName(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import request from '@/utils/request'

export default {
  name: 'ClientDashboard',
  data() {
    return {
      loading: false,
      stats: {},
      recentProjects: [],
      chartTaskRate: null,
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
    loadData() {
      this.loading = true
      Promise.all([
        this.loadStats(),
        this.loadRecentProjects()
      ]).finally(() => {
        this.loading = false
        this.$nextTick(() => {
          this.initCharts()
        })
      })
    },
    loadStats() {
      return request({
        url: '/api/client/dashboard/stats',
        method: 'get'
      }).then(res => {
        this.stats = res.data || {}
      }).catch(() => {
        this.stats = {
          totalProjects: 8,
          inProgressProjects: 5,
          completedProjects: 3,
          totalDatasets: 12
        }
      })
    },
    loadRecentProjects() {
      return request({
        url: '/api/client/projects/recent',
        method: 'get'
      }).then(res => {
        this.recentProjects = res.data || []
      }).catch(() => {
        this.recentProjects = [
          { id: 1, name: '图像分类标注项目', dataType: 'IMAGE', annotationType: 'CLASSIFICATION', totalTasks: 500, completedTasks: 325, progress: 65, status: 'IN_PROGRESS', createdAt: '2024-01-10 10:00:00' },
          { id: 2, name: '情感分析文本标注', dataType: 'TEXT', annotationType: 'CLASSIFICATION', totalTasks: 356, completedTasks: 142, progress: 40, status: 'IN_PROGRESS', createdAt: '2024-01-08 14:30:00' },
          { id: 3, name: '语音识别标注任务', dataType: 'AUDIO', annotationType: 'TRANSCRIPTION', totalTasks: 400, completedTasks: 400, progress: 100, status: 'COMPLETED', createdAt: '2024-01-05 09:00:00' },
          { id: 4, name: '目标检测标注', dataType: 'IMAGE', annotationType: 'BOUNDING_BOX', totalTasks: 200, completedTasks: 180, progress: 90, status: 'IN_PROGRESS', createdAt: '2024-01-12 11:00:00' },
          { id: 5, name: '人体关键点标注', dataType: 'IMAGE', annotationType: 'KEYPOINT', totalTasks: 300, completedTasks: 300, progress: 100, status: 'COMPLETED', createdAt: '2024-01-03 16:00:00' }
        ]
      })
    },
    initCharts() {
      this.initTaskRateChart()
      this.initAccuracyChart()
    },
    initTaskRateChart() {
      this.chartTaskRate = echarts.init(this.$refs.chartTaskRate)
      this.chartTaskRate.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' }
        },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          data: this.recentProjects.map(p => p.name.length > 8 ? p.name.slice(0, 8) + '...' : p.name)
        },
        yAxis: {
          type: 'value',
          max: 100,
          axisLabel: { formatter: '{value}%' }
        },
        series: [{
          type: 'bar',
          data: this.recentProjects.map(p => p.progress || 0),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#83bff6' },
              { offset: 0.5, color: '#188df0' },
              { offset: 1, color: '#188df0' }
            ])
          },
          barWidth: '40%',
          label: {
            show: true,
            position: 'top',
            formatter: '{c}%'
          }
        }]
      })
    },
    initAccuracyChart() {
      this.chartAccuracy = echarts.init(this.$refs.chartAccuracy)
      this.chartAccuracy.setOption({
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: ['01-09', '01-10', '01-11', '01-12', '01-13', '01-14', '01-15']
        },
        yAxis: {
          type: 'value',
          max: 100,
          min: 70,
          axisLabel: { formatter: '{value}%' }
        },
        series: [{
          type: 'line',
          data: [85, 88, 90, 92, 89, 94, 93],
          smooth: true,
          symbolSize: 8,
          itemStyle: { color: '#67C23A' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
            ])
          },
          markLine: {
            data: [{ type: 'average', name: '平均值' }]
          }
        }]
      })
    },
    handleResize() {
      this.chartTaskRate && this.chartTaskRate.resize()
      this.chartAccuracy && this.chartAccuracy.resize()
    },
    getDataTypeName(type) {
      const map = { IMAGE: '图像', TEXT: '文本', AUDIO: '音频', VIDEO: '视频' }
      return map[type] || type
    },
    getAnnotationTypeName(type) {
      const map = { CLASSIFICATION: '分类', BOUNDING_BOX: '目标框', SEGMENTATION: '分割', KEYPOINT: '关键点', TRANSCRIPTION: '转写' }
      return map[type] || type
    },
    getStatusName(status) {
      const map = { DRAFT: '草稿', PUBLISHED: '已发布', IN_PROGRESS: '进行中', COMPLETED: '已完成', PAUSED: '已暂停' }
      return map[status] || status
    },
    getStatusType(status) {
      const map = { DRAFT: 'info', PUBLISHED: 'warning', IN_PROGRESS: 'success', COMPLETED: '', PAUSED: 'danger' }
      return map[status] || 'info'
    }
  }
}
</script>

<style lang="scss" scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 26px;
}

.stat-info {
  .stat-value {
    font-size: 26px;
    font-weight: 600;
    color: #303133;
  }
  .stat-label {
    font-size: 13px;
    color: #909399;
    margin-top: 4px;
  }
}
</style>
