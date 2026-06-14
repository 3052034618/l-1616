<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">工作台概览</h3>
    </div>
    <el-row :gutter="20">
      <el-col :span="4">
        <el-card shadow="hover" class="stat-card-wrapper">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409EFF;">
              <i class="el-icon-s-order"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingCount }}</div>
              <div class="stat-label">待标注任务</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="stat-card-wrapper">
          <div class="stat-card">
            <div class="stat-icon" style="background: #E6A23C;">
              <i class="el-icon-edit-outline"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.inProgressCount }}</div>
              <div class="stat-label">进行中任务</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="stat-card-wrapper">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67C23A;">
              <i class="el-icon-circle-check"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.completedCount }}</div>
              <div class="stat-label">已完成任务</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="stat-card-wrapper">
          <div class="stat-card">
            <div class="stat-icon" style="background: #909399;">
              <i class="el-icon-data-line"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.avgAccuracy }}%</div>
              <div class="stat-label">我的平均准确率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="stat-card-wrapper">
          <div class="stat-card">
            <div class="stat-icon" style="background: #F56C6C;">
              <i class="el-icon-star-on"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.creditScore }}</div>
              <div class="stat-label">我的信用分</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="stat-card-wrapper">
          <div class="stat-card">
            <div class="stat-icon" style="background: #9b59b6;">
              <i class="el-icon-medal"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.expLevel }}</div>
              <div class="stat-label">经验等级</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <div slot="header" class="card-header">
            <span>近7日完成任务数</span>
          </div>
          <div ref="chartWeeklyTasks" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header" class="card-header">
            <span>审核结果统计</span>
          </div>
          <div ref="chartAuditResult" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <div slot="header" class="card-header">
            <span>我的绩效</span>
          </div>
          <div class="performance-info">
            <div class="performance-item">
              <div class="performance-label">经验等级</div>
              <el-progress :percentage="performance.expProgress" :status="performance.expLevel >= 100 ? 'success' : ''">
                <span style="font-size: 14px; color: #303133;">Lv.{{ performance.expLevel }} ({{ performance.expPoints }}/{{ performance.expNext }}pts)</span>
              </el-progress>
            </div>
            <el-divider />
            <div class="performance-item">
              <div class="performance-label">总任务数</div>
              <div class="performance-value">{{ performance.totalTasks }} 个</div>
            </div>
            <el-divider />
            <div class="performance-item">
              <div class="performance-label">平均耗时</div>
              <div class="performance-value">{{ performance.avgTime }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header" class="card-header">
            <span>快捷操作</span>
          </div>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-button type="primary" size="large" icon="el-icon-edit" style="width: 100%; margin-bottom: 15px;" @click="$router.push('/annotator/workspace')">
                开始标注
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button type="success" size="large" icon="el-icon-notebook-2" style="width: 100%; margin-bottom: 15px;" @click="$router.push('/annotator/tasks')">
                我的任务
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button type="warning" size="large" icon="el-icon-document" style="width: 100%; margin-bottom: 15px;" @click="$router.push('/annotator/records')">
                标注记录
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button type="info" size="large" icon="el-icon-goods" style="width: 100%; margin-bottom: 15px;" @click="handleClaimTask">
                领取新任务
              </el-button>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'AnnotatorDashboard',
  data() {
    return {
      stats: {
        pendingCount: 128,
        inProgressCount: 15,
        completedCount: 856,
        avgAccuracy: 94.5,
        creditScore: 98,
        expLevel: 'Lv.8'
      },
      performance: {
        expLevel: 8,
        expPoints: 2450,
        expNext: 3000,
        expProgress: 82,
        totalTasks: 1024,
        avgTime: '3分28秒'
      },
      chartWeeklyTasks: null,
      chartAuditResult: null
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
        this.chartWeeklyTasks = echarts.init(this.$refs.chartWeeklyTasks)
        this.chartWeeklyTasks.setOption({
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
          xAxis: {
            type: 'category',
            data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
          },
          yAxis: {
            type: 'value',
            name: '任务数'
          },
          series: [{
            name: '完成任务数',
            type: 'bar',
            data: [32, 45, 38, 52, 48, 28, 18],
            itemStyle: {
              color: '#409EFF'
            },
            barWidth: '40%'
          }]
        })

        this.chartAuditResult = echarts.init(this.$refs.chartAuditResult)
        this.chartAuditResult.setOption({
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
              { value: 812, name: '通过', itemStyle: { color: '#67C23A' } },
              { value: 44, name: '拒绝', itemStyle: { color: '#F56C6C' } }
            ]
          }]
        })
      })
    },
    handleResize() {
      this.chartWeeklyTasks && this.chartWeeklyTasks.resize()
      this.chartAuditResult && this.chartAuditResult.resize()
    },
    handleClaimTask() {
      this.$message.success('领取任务成功！')
      this.$router.push('/annotator/tasks')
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
  flex-shrink: 0;
}

.stat-info {
  min-width: 0;
  .stat-value {
    font-size: 22px;
    font-weight: 600;
    color: #303133;
    line-height: 1.2;
  }
  .stat-label {
    font-size: 12px;
    color: #909399;
    margin-top: 2px;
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
