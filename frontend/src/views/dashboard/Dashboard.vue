<template>
  <div class="dashboard-container">
    <div v-if="loading" class="loading-container">
      <el-loading fullscreen text="加载中..."></el-loading>
    </div>
    <template v-else>
      <div v-if="isClient" class="page-container">
        <div class="page-header">
          <h3 class="page-title">客户概览</h3>
        </div>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-folder-opened" style="color: #409EFF; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ clientStats.projectCount }}</div>
                  <div class="stat-label">我的项目</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-document" style="color: #67C23A; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ clientStats.datasetCount }}</div>
                  <div class="stat-label">数据集</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-s-order" style="color: #E6A23C; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ clientStats.taskCount }}</div>
                  <div class="stat-label">进行中任务</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-data-line" style="color: #F56C6C; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ clientStats.completionRate }}%</div>
                  <div class="stat-label">完成率</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card>
              <div slot="header" class="card-header">
                <span>最近项目</span>
                <el-button type="text" @click="$router.push('/client/projects')">查看全部</el-button>
              </div>
              <el-table :data="recentProjects" style="width: 100%">
                <el-table-column prop="name" label="项目名称" />
                <el-table-column prop="status" label="状态" width="100">
                  <template slot-scope="scope">
                    <el-tag :type="scope.row.status === '进行中' ? 'success' : 'info'">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="progress" label="进度" width="120">
                  <template slot-scope="scope">
                    <el-progress :percentage="scope.row.progress" :status="scope.row.progress === 100 ? 'success' : ''" />
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <div slot="header">系统公告</div>
              <el-timeline>
                <el-timeline-item
                  v-for="(notice, index) in notices"
                  :key="index"
                  :timestamp="notice.time"
                  placement="top"
                >
                  <el-card>
                    <h4>{{ notice.title }}</h4>
                    <p>{{ notice.content }}</p>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div v-else-if="isAdmin" class="page-container">
        <div class="page-header">
          <h3 class="page-title">平台概览</h3>
        </div>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-folder-opened" style="color: #409EFF; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ adminStats.projectCount }}</div>
                  <div class="stat-label">项目总数</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-document" style="color: #67C23A; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ adminStats.taskCount }}</div>
                  <div class="stat-label">任务总数</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-user" style="color: #E6A23C; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ adminStats.userCount }}</div>
                  <div class="stat-label">用户总数</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-data-line" style="color: #F56C6C; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ adminStats.completionRate }}%</div>
                  <div class="stat-label">完成率</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card>
              <div slot="header" class="card-header">
                <span>最近项目</span>
                <el-button type="text" @click="$router.push('/admin/projects')">查看全部</el-button>
              </div>
              <el-table :data="recentProjects" style="width: 100%">
                <el-table-column prop="name" label="项目名称" />
                <el-table-column prop="status" label="状态" width="100">
                  <template slot-scope="scope">
                    <el-tag :type="scope.row.status === '进行中' ? 'success' : 'info'">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="progress" label="进度" width="120">
                  <template slot-scope="scope">
                    <el-progress :percentage="scope.row.progress" :status="scope.row.progress === 100 ? 'success' : ''" />
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <div slot="header">系统公告</div>
              <el-timeline>
                <el-timeline-item
                  v-for="(notice, index) in notices"
                  :key="index"
                  :timestamp="notice.time"
                  placement="top"
                >
                  <el-card>
                    <h4>{{ notice.title }}</h4>
                    <p>{{ notice.content }}</p>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div v-else-if="isAnnotator" class="page-container">
        <div class="page-header">
          <h3 class="page-title">标注工作台</h3>
        </div>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-s-order" style="color: #409EFF; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ annotatorStats.pendingTasks }}</div>
                  <div class="stat-label">待标注任务</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-edit" style="color: #67C23A; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ annotatorStats.completedTasks }}</div>
                  <div class="stat-label">已完成</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-view" style="color: #E6A23C; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ annotatorStats.reviewingTasks }}</div>
                  <div class="stat-label">审核中</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-data-line" style="color: #F56C6C; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ annotatorStats.todayCount }}</div>
                  <div class="stat-label">今日完成</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card>
              <div slot="header" class="card-header">
                <span>待处理任务</span>
                <el-button type="primary" size="small" @click="$router.push('/annotator/workspace')">开始标注</el-button>
              </div>
              <el-table :data="myTasks" style="width: 100%">
                <el-table-column prop="name" label="任务名称" />
                <el-table-column prop="project" label="所属项目" />
                <el-table-column prop="type" label="类型" width="100" />
                <el-table-column label="操作" width="100">
                  <template slot-scope="scope">
                    <el-button type="text" size="small" @click="$router.push('/annotator/workspace')">处理</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <div slot="header">系统公告</div>
              <el-timeline>
                <el-timeline-item
                  v-for="(notice, index) in notices"
                  :key="index"
                  :timestamp="notice.time"
                  placement="top"
                >
                  <el-card>
                    <h4>{{ notice.title }}</h4>
                    <p>{{ notice.content }}</p>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div v-else-if="isAuditor" class="page-container">
        <div class="page-header">
          <h3 class="page-title">审核概览</h3>
        </div>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-view" style="color: #409EFF; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ auditorStats.pendingReview }}</div>
                  <div class="stat-label">待审核</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-check" style="color: #67C23A; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ auditorStats.approved }}</div>
                  <div class="stat-label">已通过</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-close" style="color: #F56C6C; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ auditorStats.rejected }}</div>
                  <div class="stat-label">已驳回</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-item">
                <i class="el-icon-data-line" style="color: #E6A23C; font-size: 32px;"></i>
                <div class="stat-info">
                  <div class="stat-value">{{ auditorStats.todayReviewed }}</div>
                  <div class="stat-label">今日审核</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card>
              <div slot="header" class="card-header">
                <span>待审核任务</span>
                <el-button type="primary" size="small" @click="$router.push('/auditor/review')">开始审核</el-button>
              </div>
              <el-table :data="reviewTasks" style="width: 100%">
                <el-table-column prop="name" label="任务名称" />
                <el-table-column prop="annotator" label="标注员" width="100" />
                <el-table-column prop="submitTime" label="提交时间" />
                <el-table-column label="操作" width="100">
                  <template slot-scope="scope">
                    <el-button type="text" size="small" @click="$router.push('/auditor/review')">审核</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <div slot="header">系统公告</div>
              <el-timeline>
                <el-timeline-item
                  v-for="(notice, index) in notices"
                  :key="index"
                  :timestamp="notice.time"
                  placement="top"
                >
                  <el-card>
                    <h4>{{ notice.title }}</h4>
                    <p>{{ notice.content }}</p>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </template>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Dashboard',
  data() {
    return {
      loading: true,
      clientStats: {
        projectCount: 0,
        datasetCount: 0,
        taskCount: 0,
        completionRate: 0
      },
      adminStats: {
        projectCount: 0,
        taskCount: 0,
        userCount: 0,
        completionRate: 0
      },
      annotatorStats: {
        pendingTasks: 0,
        completedTasks: 0,
        reviewingTasks: 0,
        todayCount: 0
      },
      auditorStats: {
        pendingReview: 0,
        approved: 0,
        rejected: 0,
        todayReviewed: 0
      },
      recentProjects: [
        { name: '图像分类标注项目', status: '进行中', progress: 65 },
        { name: '情感分析文本标注', status: '进行中', progress: 40 },
        { name: '语音识别标注任务', status: '已完成', progress: 100 }
      ],
      myTasks: [
        { name: '图片分类任务-001', project: '图像分类标注项目', type: '图像' },
        { name: '文本情感标注-002', project: '情感分析文本标注', type: '文本' },
        { name: '语音转写任务-003', project: '语音识别标注任务', type: '语音' }
      ],
      reviewTasks: [
        { name: '图片分类任务-001', annotator: '张三', submitTime: '2024-01-15 10:30' },
        { name: '文本情感标注-002', annotator: '李四', submitTime: '2024-01-15 09:15' },
        { name: '语音转写任务-003', annotator: '王五', submitTime: '2024-01-14 16:45' }
      ],
      notices: [
        { title: '系统升级通知', content: '平台将于本周六凌晨进行系统维护升级', time: '2024-01-15' },
        { title: '新功能上线', content: '批量导入功能已上线，欢迎使用', time: '2024-01-10' }
      ]
    }
  },
  computed: {
    ...mapGetters(['roles']),
    isClient() {
      return this.roles && this.roles.includes('CLIENT')
    },
    isAdmin() {
      return this.roles && this.roles.includes('ADMIN')
    },
    isAnnotator() {
      return this.roles && this.roles.includes('ANNOTATOR')
    },
    isAuditor() {
      return this.roles && this.roles.includes('AUDITOR')
    }
  },
  watch: {
    roles: {
      immediate: true,
      handler(newRoles) {
        if (newRoles && newRoles.length > 0) {
          this.loading = false
          this.redirectByRole(newRoles)
        }
      }
    }
  },
  mounted() {
    if (this.roles && this.roles.length > 0) {
      this.loading = false
    }
    this.loadStats()
  },
  methods: {
    redirectByRole(roles) {
      if (roles.includes('ADMIN')) {
        this.$router.replace('/admin/dashboard')
      } else if (roles.includes('CLIENT')) {
        this.$router.replace('/client/dashboard')
      } else if (roles.includes('ANNOTATOR')) {
        this.$router.replace('/annotator/dashboard')
      } else if (roles.includes('AUDITOR')) {
        this.$router.replace('/auditor/dashboard')
      }
    },
    loadStats() {
      this.clientStats = {
        projectCount: 5,
        datasetCount: 12,
        taskCount: 8,
        completionRate: 68
      }
      this.adminStats = {
        projectCount: 12,
        taskCount: 256,
        userCount: 48,
        completionRate: 72
      }
      this.annotatorStats = {
        pendingTasks: 15,
        completedTasks: 128,
        reviewingTasks: 6,
        todayCount: 12
      }
      this.auditorStats = {
        pendingReview: 25,
        approved: 86,
        rejected: 8,
        todayReviewed: 18
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 20px;
}

.loading-container {
  min-height: 400px;
}

.page-header {
  margin-bottom: 20px;

  .page-title {
    font-size: 20px;
    font-weight: 600;
    color: #303133;
    margin: 0;
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-info {
  .stat-value {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
  }
  .stat-label {
    font-size: 14px;
    color: #909399;
    margin-top: 4px;
  }
}
</style>
