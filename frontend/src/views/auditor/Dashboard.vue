<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">审核概览</h3>
    </div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card-wrapper">
          <div class="stat-card">
            <div class="stat-icon" style="background: #E6A23C;">
              <i class="el-icon-time"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingCount }}</div>
              <div class="stat-label">待审核任务</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card-wrapper">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409EFF;">
              <i class="el-icon-s-order"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayCount }}</div>
              <div class="stat-label">今日已审核</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card-wrapper">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67C23A;">
              <i class="el-icon-circle-check"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.monthCount }}</div>
              <div class="stat-label">本月已审核</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card-wrapper">
          <div class="stat-card">
            <div class="stat-icon" style="background: #9b59b6;">
              <i class="el-icon-data-line"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.passRate }}%</div>
              <div class="stat-label">我的审核通过率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <div slot="header" class="card-header">
            <span>近7日审核量</span>
          </div>
          <div ref="chartWeeklyAudit" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header" class="card-header">
            <span>审核结果分布</span>
          </div>
          <div ref="chartAuditDistribution" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <div slot="header" class="card-header">
            <span>快捷操作</span>
          </div>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-button type="primary" size="large" icon="el-icon-view" style="width: 100%; margin-bottom: 15px;" @click="$router.push('/auditor/tasks')">
                开始审核
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button type="success" size="large" icon="el-icon-notebook-2" style="width: 100%; margin-bottom: 15px;" @click="$router.push('/auditor/records')">
                审核记录
              </el-button>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header" class="card-header">
            <span>审核绩效</span>
          </div>
          <div class="performance-info">
            <div class="performance-item">
              <div class="performance-label">今日审核效率</div>
              <el-progress :percentage="performance.efficiency" :status="performance.efficiency >= 80 ? 'success' : ''" />
            </div>
            <el-divider />
            <div class="performance-item">
              <div class="performance-label">平均审核时长</div>
              <div class="performance-value">{{ performance.avgTime }}</div>
            </div>
            <el-divider />
            <div class="performance-item">
              <div class="performance-label">累计审核任务</div>
              <div class="performance-value">{{ performance.totalAudited }} 个</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'AuditorDashboard',
  data() {
    return {
      stats: {
        pendingCount: 56,
        todayCount: 42,
        monthCount: 1284,
        passRate: 96.2
      },
      performance: {
        efficiency: 85,
        avgTime: '1分42秒',
        totalAudited: 5680
      },
      chartWeeklyAudit: null,
      chartAuditDistribution: null
    }
  },
  mounted() {
    this.initCharts()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    initCharts() {
      this.$nextTick(() => {
        this.chartWeeklyAudit = echarts.init(this.$refs.chartWeeklyAudit)
        this.chartWeeklyAudit.setOption({
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          legend: {
            data: ['通过数', '拒绝数', '需复核数'],
            bottom: 0
          },
          xAxis: {
            type: 'category',
            data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
          },
          yAxis: {
            type: 'value',
            name: '任务数'
          },
          series: [
            {
              name: '通过数',
              type: 'bar',
              stack: 'total',
              data: [35, 42, 38, 48, 45, 28, 18],
              itemStyle: { color: '#67C23A' }
            },
            {
              name: '拒绝数',
              type: 'bar',
              stack: 'total',
              data: [3, 2, 5, 2, 4, 2, 1],
              itemStyle: { color: '#F56C6C' }
            },
            {
              name: '需复核数',
              type: 'bar',
              stack: 'total',
              data: [1, 0, 2, 1, 0, 1, 0],
              itemStyle: { color: '#E6A23C' }
            }
          ]
        })

        this.chartAuditDistribution = echarts.init(this.$refs.chartAuditDistribution)
        this.chartAuditDistribution.setOption({
          tooltip: {
            trigger: 'item',
            formatter: '{b}: {c} ({d}%)'
          },
          legend: {
            orient: 'vertical',
            left: 'left',
            bottom: '0%'
          },
          series: [{
            name: '审核结果',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: true,
              formatter: '{b}: {d}%'
            },
            data: [
              { value: 5450, name: '通过(PASSED)', itemStyle: { color: '#67C23A' } },
              { value: 180, name: '拒绝(REJECTED)', itemStyle: { color: '#F56C6C' } },
              { value: 50, name: '需复核(NEED_REVIEW)', itemStyle: { color: '#E6A23C' } }
            ]
          }]
        })
      })
    },
    handleResize() {
      this.chartWeeklyAudit && this.chartWeeklyAudit.resize()
      this.chartAuditDistribution && this.chartAuditDistribution.resize()
    }
  }
}
</script>

<style lang="scss" scoped>
.page-container {
  .page-header {
    .page-title {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
      color: #303133;
    }
    margin-bottom: 20px;
  }
}

.stat-card-wrapper {
  padding: 0;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  flex-shrink: 0;
}

.stat-info {
  min-width: 0;
  .stat-value {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    line-height: 1.2;
  }
  .stat-label {
    font-size: 13px;
    color: #909399;
    margin-top: 3px;
  }
}

.card-header {
  font-weight: 500;
}

.performance-info {
  padding: 10px 0;

  .performance-item {
    padding: 5px 0;

    .performance-label {
      font-size: 14px;
      color: #606266;
      margin-bottom: 8px;
    }

    .performance-value {
      font-size: 20px;
      font-weight: 600;
      color: #303133;
    }
  }
}
</style>
