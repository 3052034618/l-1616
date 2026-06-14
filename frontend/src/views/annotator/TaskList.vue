<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">我的任务</h3>
    </div>

    <el-tabs v-model="activeTab" type="card" class="task-tabs">
      <el-tab-pane label="全部" name="ALL">
        <span class="tab-count">({{ getCountByStatus('ALL') }})</span>
      </el-tab-pane>
      <el-tab-pane label="待领取" name="ASSIGNED">
        <span class="tab-count">({{ getCountByStatus('ASSIGNED') }})</span>
      </el-tab-pane>
      <el-tab-pane label="进行中" name="IN_PROGRESS">
        <span class="tab-count">({{ getCountByStatus('IN_PROGRESS') }})</span>
      </el-tab-pane>
      <el-tab-pane label="待审核" name="SUBMITTED">
        <span class="tab-count">({{ getCountByStatus('SUBMITTED') }})</span>
      </el-tab-pane>
      <el-tab-pane label="已通过" name="PASSED">
        <span class="tab-count">({{ getCountByStatus('PASSED') }})</span>
      </el-tab-pane>
      <el-tab-pane label="已退回" name="REJECTED">
        <span class="tab-count">({{ getCountByStatus('REJECTED') }})</span>
      </el-tab-pane>
    </el-tabs>

    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="项目">
          <el-select v-model="searchForm.projectId" placeholder="全部项目" clearable style="width: 200px;">
            <el-option label="图像分类标注项目" :value="1" />
            <el-option label="目标检测标注项目" :value="2" />
            <el-option label="情感分析文本标注" :value="3" />
            <el-option label="文本转写标注项目" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据类型">
          <el-select v-model="searchForm.dataType" placeholder="全部类型" clearable style="width: 150px;">
            <el-option label="图片" value="IMAGE" />
            <el-option label="文本" value="TEXT" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="filteredTaskList" style="width: 100%" border>
      <el-table-column prop="id" label="任务ID" width="100" />
      <el-table-column prop="projectName" label="所属项目" min-width="180" />
      <el-table-column prop="dataName" label="数据名称" min-width="160" />
      <el-table-column prop="dataType" label="数据类型" width="100">
        <template slot-scope="scope">
          <el-tag size="mini" :type="scope.row.dataType === 'IMAGE' ? '' : 'warning'">
            {{ scope.row.dataType === 'IMAGE' ? '图片' : '文本' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="110">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)" size="mini">
            {{ getStatusLabel(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="assignTime" label="分配时间" width="170" />
      <el-table-column prop="submitTime" label="提交时间" width="170">
        <template slot-scope="scope">
          {{ scope.row.submitTime || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="retryCount" label="重试次数" width="90">
        <template slot-scope="scope">
          <span :style="{ color: scope.row.retryCount > 0 ? '#F56C6C' : '#909399' }">
            {{ scope.row.retryCount }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="scope">
          <template v-if="scope.row.status === 'ASSIGNED' || scope.row.status === 'PENDING'">
            <el-button size="mini" type="primary" icon="el-icon-goods" @click="handleClaim(scope.row)">
              领取任务
            </el-button>
          </template>
          <template v-else-if="scope.row.status === 'IN_PROGRESS'">
            <el-button size="mini" type="primary" icon="el-icon-edit" @click="handleAnnotate(scope.row)">
              开始标注
            </el-button>
          </template>
          <template v-else-if="scope.row.status === 'REJECTED'">
            <el-button size="mini" type="warning" icon="el-icon-view" @click="handleViewRejectReason(scope.row)">
              查看原因
            </el-button>
            <el-button size="mini" type="primary" icon="el-icon-refresh" @click="handleAnnotate(scope.row)">
              重新标注
            </el-button>
          </template>
          <template v-else-if="scope.row.status === 'PASSED' || scope.row.status === 'COMPLETED'">
            <el-button size="mini" type="text" icon="el-icon-document" @click="handleViewResult(scope.row)">
              查看结果
            </el-button>
          </template>
          <template v-else>
            <el-button size="mini" type="text" icon="el-icon-document" @click="handleViewResult(scope.row)">
              查看详情
            </el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
      />
    </div>

    <el-dialog title="退回原因" :visible.sync="rejectDialogVisible" width="500px">
      <div v-if="currentRejectTask" class="reject-reason-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="任务ID">{{ currentRejectTask.id }}</el-descriptions-item>
          <el-descriptions-item label="数据名称">{{ currentRejectTask.dataName }}</el-descriptions-item>
          <el-descriptions-item label="退回时间">{{ currentRejectTask.rejectTime }}</el-descriptions-item>
          <el-descriptions-item label="审核员">{{ currentRejectTask.rejectAuditor }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top: 15px;">
          <div style="font-weight: 500; margin-bottom: 8px; color: #F56C6C;">退回原因：</div>
          <div style="padding: 12px; background: #fef0f0; border-radius: 4px; color: #606266; line-height: 1.6;">
            {{ currentRejectTask.rejectReason }}
          </div>
        </div>
      </div>
      <div slot="footer">
        <el-button type="primary" @click="rejectDialogVisible = false">我知道了</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
const TASK_STATUS = {
  PENDING: 'PENDING',
  ASSIGNED: 'ASSIGNED',
  IN_PROGRESS: 'IN_PROGRESS',
  SUBMITTED: 'SUBMITTED',
  PASSED: 'PASSED',
  REJECTED: 'REJECTED',
  COMPLETED: 'COMPLETED'
}

const STATUS_LABEL = {
  PENDING: '待分配',
  ASSIGNED: '待领取',
  IN_PROGRESS: '进行中',
  SUBMITTED: '待审核',
  PASSED: '已通过',
  REJECTED: '已退回',
  COMPLETED: '已完成'
}

export default {
  name: 'AnnotatorTaskList',
  data() {
    return {
      activeTab: 'ALL',
      searchForm: {
        projectId: '',
        dataType: ''
      },
      pageSize: 10,
      total: 12,
      rejectDialogVisible: false,
      currentRejectTask: null,
      taskList: [
        { id: 1001, projectName: '图像分类标注项目', dataName: 'image_001.jpg', dataType: 'IMAGE', status: 'ASSIGNED', assignTime: '2024-01-15 09:00:00', submitTime: null, retryCount: 0 },
        { id: 1002, projectName: '图像分类标注项目', dataName: 'image_002.jpg', dataType: 'IMAGE', status: 'ASSIGNED', assignTime: '2024-01-15 09:00:00', submitTime: null, retryCount: 0 },
        { id: 1003, projectName: '目标检测标注项目', dataName: 'image_015.jpg', dataType: 'IMAGE', status: 'IN_PROGRESS', assignTime: '2024-01-14 14:30:00', submitTime: null, retryCount: 0 },
        { id: 1004, projectName: '目标检测标注项目', dataName: 'image_016.jpg', dataType: 'IMAGE', status: 'IN_PROGRESS', assignTime: '2024-01-14 14:30:00', submitTime: null, retryCount: 0 },
        { id: 1005, projectName: '情感分析文本标注', dataName: 'text_001.txt', dataType: 'TEXT', status: 'SUBMITTED', assignTime: '2024-01-13 10:00:00', submitTime: '2024-01-14 16:20:00', retryCount: 0 },
        { id: 1006, projectName: '情感分析文本标注', dataName: 'text_002.txt', dataType: 'TEXT', status: 'SUBMITTED', assignTime: '2024-01-13 10:00:00', submitTime: '2024-01-14 16:30:00', retryCount: 0 },
        { id: 1007, projectName: '图像分类标注项目', dataName: 'image_005.jpg', dataType: 'IMAGE', status: 'PASSED', assignTime: '2024-01-10 09:00:00', submitTime: '2024-01-11 15:00:00', retryCount: 0 },
        { id: 1008, projectName: '图像分类标注项目', dataName: 'image_006.jpg', dataType: 'IMAGE', status: 'PASSED', assignTime: '2024-01-10 09:00:00', submitTime: '2024-01-11 15:10:00', retryCount: 0 },
        { id: 1009, projectName: '文本转写标注项目', dataName: 'text_010.txt', dataType: 'TEXT', status: 'REJECTED', assignTime: '2024-01-12 11:00:00', submitTime: '2024-01-13 14:00:00', retryCount: 1, rejectReason: '转写内容有误，第3行文字识别错误，请仔细核对原文重新转写。另外标点符号需要按照原文格式保留。', rejectTime: '2024-01-13 17:30:00', rejectAuditor: '王审核' },
        { id: 1010, projectName: '目标检测标注项目', dataName: 'image_020.jpg', dataType: 'IMAGE', status: 'REJECTED', assignTime: '2024-01-11 15:00:00', submitTime: '2024-01-12 10:00:00', retryCount: 1, rejectReason: '边界框标注不准确，有遗漏的目标物体，请重新检查并补全标注。', rejectTime: '2024-01-12 14:20:00', rejectAuditor: '李审核' },
        { id: 1011, projectName: '情感分析文本标注', dataName: 'text_005.txt', dataType: 'TEXT', status: 'COMPLETED', assignTime: '2024-01-08 10:00:00', submitTime: '2024-01-09 11:00:00', retryCount: 0 },
        { id: 1012, projectName: '图像分类标注项目', dataName: 'image_010.jpg', dataType: 'IMAGE', status: 'COMPLETED', assignTime: '2024-01-08 09:00:00', submitTime: '2024-01-08 16:00:00', retryCount: 0 }
      ]
    }
  },
  computed: {
    filteredTaskList() {
      let list = this.taskList
      if (this.activeTab !== 'ALL') {
        list = list.filter(item => item.status === this.activeTab)
      }
      if (this.searchForm.projectId) {
        list = list.filter(() => true)
      }
      if (this.searchForm.dataType) {
        list = list.filter(item => item.dataType === this.searchForm.dataType)
      }
      return list
    }
  },
  methods: {
    getCountByStatus(status) {
      if (status === 'ALL') return this.taskList.length
      return this.taskList.filter(item => item.status === status).length
    },
    getStatusType(status) {
      const map = {
        PENDING: 'info',
        ASSIGNED: 'warning',
        IN_PROGRESS: 'primary',
        SUBMITTED: 'warning',
        PASSED: 'success',
        REJECTED: 'danger',
        COMPLETED: 'success'
      }
      return map[status] || 'info'
    },
    getStatusLabel(status) {
      return STATUS_LABEL[status] || status
    },
    handleSearch() {
      this.$message.info('搜索任务')
    },
    handleReset() {
      this.searchForm = { projectId: '', dataType: '' }
      this.$message.info('已重置')
    },
    handleClaim(row) {
      this.$confirm(`确定领取任务「${row.dataName}」吗？`, '领取确认', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(() => {
        row.status = 'IN_PROGRESS'
        this.$message.success('领取成功，开始标注吧！')
      }).catch(() => {})
    },
    handleAnnotate(row) {
      this.$router.push('/annotator/workspace?id=' + row.id)
    },
    handleViewRejectReason(row) {
      this.currentRejectTask = row
      this.rejectDialogVisible = true
    },
    handleViewResult(row) {
      this.$message.info('查看标注结果: ' + row.dataName)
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
    margin-bottom: 15px;
  }
}

.task-tabs {
  margin-bottom: 15px;

  ::v-deep .el-tabs__item {
    padding: 0 20px;

    .tab-count {
      color: #909399;
      font-size: 12px;
      margin-left: 2px;
    }
  }
}

.search-bar {
  margin-bottom: 15px;
  padding: 15px;
  background: #fff;
  border-radius: 4px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.reject-reason-content {
  padding: 10px 0;
}
</style>
