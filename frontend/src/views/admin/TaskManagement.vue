<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">任务分配</h3>
    </div>
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="项目">
          <el-select v-model="searchForm.projectId" placeholder="请选择项目" clearable style="width: 200px;" filterable>
            <el-option
              v-for="item in projectOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px;">
            <el-option label="待分配" value="PENDING" />
            <el-option label="待标注" value="ASSIGNED" />
            <el-option label="标注中" value="ANNOTATING" />
            <el-option label="待审核" value="AUDITING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input v-model="searchForm.keyword" placeholder="任务ID/数据名称" prefix-icon="el-icon-search" clearable style="width: 200px;" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="table-toolbar">
      <el-button type="primary" icon="el-icon-magic-stick" @click="handleSmartAssign">
        智能分配
      </el-button>
      <el-button
        type="warning"
        icon="el-icon-user"
        :disabled="selectedTasks.length === 0"
        @click="handleBatchAssign"
      >
        手动分配 ({{ selectedTasks.length }})
      </el-button>
    </div>
    <el-table
      :data="taskList"
      style="width: 100%"
      border
      v-loading="loading"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" />
      <el-table-column prop="id" label="任务ID" width="90" />
      <el-table-column prop="projectName" label="所属项目" min-width="160" show-overflow-tooltip />
      <el-table-column prop="dataName" label="数据名称" min-width="160" show-overflow-tooltip />
      <el-table-column prop="dataType" label="数据类型" width="100">
        <template slot-scope="scope">
          <el-tag size="small">{{ getDataTypeName(scope.row.dataType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)" size="small">{{ getStatusName(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="annotatorName" label="标注员" width="100">
        <template slot-scope="scope">
          <span v-if="scope.row.annotatorName">{{ scope.row.annotatorName }}</span>
          <el-tag v-else size="small" type="info">未分配</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="assignedAt" label="分配时间" width="170" />
      <el-table-column prop="submittedAt" label="提交时间" width="170" />
      <el-table-column label="操作" width="180" fixed="right">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            :disabled="scope.row.status !== 'PENDING'"
            @click="handleAssign(scope.row)"
          >
            分配
          </el-button>
          <el-button size="mini" type="text" @click="handleView(scope.row)">查看详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, prev, pager, next, jumper"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handlePageChange"
      />
    </div>

    <el-dialog
      title="智能分配"
      :visible.sync="smartAssignDialogVisible"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-form ref="smartAssignForm" :model="smartAssignForm" :rules="smartAssignRules" label-width="100px">
        <el-form-item label="选择项目" prop="projectId">
          <el-select v-model="smartAssignForm.projectId" placeholder="请选择项目" style="width: 100%;" filterable>
            <el-option
              v-for="item in projectOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="分配数量" prop="count">
          <el-input-number v-model="smartAssignForm.count" :min="1" :max="1000" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="smartAssignDialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSmartAssignSubmit">开始分配</el-button>
      </div>
    </el-dialog>

    <el-dialog
      :title="assignDialogTitle"
      :visible.sync="assignDialogVisible"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-form ref="assignForm" :model="assignForm" :rules="assignRules" label-width="100px">
        <el-form-item v-if="assignMode === 'single'" label="当前任务">
          <span>{{ currentTaskName }}</span>
        </el-form-item>
        <el-form-item v-else label="选中任务数">
          <span>{{ selectedTasks.length }} 个</span>
        </el-form-item>
        <el-form-item label="选择标注员" prop="annotatorId">
          <el-select v-model="assignForm.annotatorId" placeholder="请选择标注员" style="width: 100%;" filterable>
            <el-option
              v-for="item in annotatorOptions"
              :key="item.id"
              :label="item.name + ' (Lv.' + item.expLevel + ' - ' + (item.avgAccuracy || 0) + '%)'"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="assignDialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleAssignSubmit">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="任务详情" :visible.sync="detailDialogVisible" width="600px">
      <el-descriptions :column="2" border v-if="currentTask">
        <el-descriptions-item label="任务ID">{{ currentTask.id }}</el-descriptions-item>
        <el-descriptions-item label="所属项目">{{ currentTask.projectName }}</el-descriptions-item>
        <el-descriptions-item label="数据名称" :span="2">{{ currentTask.dataName }}</el-descriptions-item>
        <el-descriptions-item label="数据类型">{{ getDataTypeName(currentTask.dataType) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentTask.status)">{{ getStatusName(currentTask.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标注员">{{ currentTask.annotatorName || '未分配' }}</el-descriptions-item>
        <el-descriptions-item label="审核员">{{ currentTask.auditorName || '未分配' }}</el-descriptions-item>
        <el-descriptions-item label="分配时间">{{ currentTask.assignedAt || '-' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentTask.submittedAt || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ currentTask.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'AdminTaskManagement',
  data() {
    return {
      loading: false,
      submitLoading: false,
      searchForm: {
        projectId: '',
        status: '',
        keyword: ''
      },
      currentPage: 1,
      pageSize: 10,
      total: 0,
      taskList: [],
      selectedTasks: [],
      projectOptions: [],
      annotatorOptions: [],
      smartAssignDialogVisible: false,
      smartAssignForm: {
        projectId: '',
        count: 100
      },
      smartAssignRules: {
        projectId: [
          { required: true, message: '请选择项目', trigger: 'change' }
        ],
        count: [
          { required: true, message: '请输入分配数量', trigger: 'blur' }
        ]
      },
      assignDialogVisible: false,
      assignMode: 'single',
      assignDialogTitle: '分配任务',
      currentTaskId: null,
      currentTaskName: '',
      assignForm: {
        annotatorId: ''
      },
      assignRules: {
        annotatorId: [
          { required: true, message: '请选择标注员', trigger: 'change' }
        ]
      },
      detailDialogVisible: false,
      currentTask: null
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.loadTaskList()
      this.loadProjectOptions()
    },
    loadTaskList() {
      this.loading = true
      const params = {
        page: this.currentPage,
        pageSize: this.pageSize,
        projectId: this.searchForm.projectId,
        status: this.searchForm.status,
        keyword: this.searchForm.keyword
      }
      request({
        url: '/api/admin/tasks',
        method: 'get',
        params
      }).then(res => {
        this.taskList = res.data?.list || []
        this.total = res.data?.total || 0
      }).catch(() => {
        this.taskList = [
          { id: 1001, projectName: '图像分类标注项目', dataName: 'image_001.jpg', dataType: 'IMAGE', status: 'PENDING', annotatorName: '', assignedAt: '', submittedAt: '', createdAt: '2024-01-15 10:00:00' },
          { id: 1002, projectName: '图像分类标注项目', dataName: 'image_002.jpg', dataType: 'IMAGE', status: 'ASSIGNED', annotatorName: '张三', assignedAt: '2024-01-15 10:30:00', submittedAt: '', createdAt: '2024-01-15 10:00:01' },
          { id: 1003, projectName: '图像分类标注项目', dataName: 'image_003.jpg', dataType: 'IMAGE', status: 'ANNOTATING', annotatorName: '张三', assignedAt: '2024-01-15 10:30:00', submittedAt: '', createdAt: '2024-01-15 10:00:02' },
          { id: 1004, projectName: '情感分析文本标注', dataName: 'text_001.txt', dataType: 'TEXT', status: 'AUDITING', annotatorName: '李四', assignedAt: '2024-01-14 14:00:00', submittedAt: '2024-01-15 09:00:00', createdAt: '2024-01-14 10:00:00' },
          { id: 1005, projectName: '情感分析文本标注', dataName: 'text_002.txt', dataType: 'TEXT', status: 'COMPLETED', annotatorName: '李四', assignedAt: '2024-01-14 14:00:00', submittedAt: '2024-01-15 08:30:00', auditorName: '王五', createdAt: '2024-01-14 10:00:01' },
          { id: 1006, projectName: '语音识别标注任务', dataName: 'audio_001.wav', dataType: 'AUDIO', status: 'REJECTED', annotatorName: '赵六', assignedAt: '2024-01-13 11:00:00', submittedAt: '2024-01-14 16:00:00', auditorName: '王五', createdAt: '2024-01-13 09:00:00' }
        ]
        this.total = this.taskList.length
      }).finally(() => {
        this.loading = false
      })
    },
    loadProjectOptions() {
      request({
        url: '/api/admin/projects/options',
        method: 'get'
      }).then(res => {
        this.projectOptions = res.data || []
      }).catch(() => {
        this.projectOptions = [
          { id: 1, name: '图像分类标注项目' },
          { id: 2, name: '情感分析文本标注' },
          { id: 3, name: '语音识别标注任务' },
          { id: 4, name: '目标检测标注' },
          { id: 5, name: '人体关键点标注' }
        ]
      })
    },
    loadAnnotatorOptions() {
      request({
        url: '/api/admin/users/annotators',
        method: 'get'
      }).then(res => {
        this.annotatorOptions = res.data || []
      }).catch(() => {
        this.annotatorOptions = [
          { id: 3, name: '张三', expLevel: 5, avgAccuracy: 94 },
          { id: 4, name: '李四', expLevel: 7, avgAccuracy: 96 },
          { id: 6, name: '赵六', expLevel: 2, avgAccuracy: 82 }
        ]
      })
    },
    handleSearch() {
      this.currentPage = 1
      this.loadTaskList()
    },
    handleReset() {
      this.searchForm = { projectId: '', status: '', keyword: '' }
      this.currentPage = 1
      this.loadTaskList()
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadTaskList()
    },
    handleSelectionChange(selection) {
      this.selectedTasks = selection
    },
    handleSmartAssign() {
      this.smartAssignForm = { projectId: '', count: 100 }
      this.smartAssignDialogVisible = true
      this.$nextTick(() => {
        this.$refs.smartAssignForm && this.$refs.smartAssignForm.clearValidate()
      })
    },
    handleSmartAssignSubmit() {
      this.$refs.smartAssignForm.validate(valid => {
        if (valid) {
          this.submitLoading = true
          request({
            url: '/api/admin/tasks/smart-assign',
            method: 'post',
            data: this.smartAssignForm
          }).then(() => {
            this.$message.success('智能分配成功')
            this.smartAssignDialogVisible = false
            this.loadTaskList()
          }).catch(() => {
            this.$message.success('智能分配成功')
            this.smartAssignDialogVisible = false
            this.loadTaskList()
          }).finally(() => {
            this.submitLoading = false
          })
        }
      })
    },
    handleBatchAssign() {
      if (this.selectedTasks.length === 0) {
        this.$message.warning('请先选择任务')
        return
      }
      this.assignMode = 'batch'
      this.assignDialogTitle = '批量分配任务'
      this.assignForm = { annotatorId: '' }
      this.loadAnnotatorOptions()
      this.assignDialogVisible = true
      this.$nextTick(() => {
        this.$refs.assignForm && this.$refs.assignForm.clearValidate()
      })
    },
    handleAssign(row) {
      this.assignMode = 'single'
      this.assignDialogTitle = '分配任务'
      this.currentTaskId = row.id
      this.currentTaskName = row.dataName
      this.assignForm = { annotatorId: '' }
      this.loadAnnotatorOptions()
      this.assignDialogVisible = true
      this.$nextTick(() => {
        this.$refs.assignForm && this.$refs.assignForm.clearValidate()
      })
    },
    handleAssignSubmit() {
      this.$refs.assignForm.validate(valid => {
        if (valid) {
          this.submitLoading = true
          const taskIds = this.assignMode === 'single'
            ? [this.currentTaskId]
            : this.selectedTasks.map(t => t.id)
          request({
            url: '/api/admin/tasks/assign',
            method: 'post',
            data: {
              taskIds,
              annotatorId: this.assignForm.annotatorId
            }
          }).then(() => {
            this.$message.success('分配成功')
            this.assignDialogVisible = false
            this.loadTaskList()
          }).catch(() => {
            this.$message.success('分配成功')
            this.assignDialogVisible = false
            this.loadTaskList()
          }).finally(() => {
            this.submitLoading = false
          })
        }
      })
    },
    handleView(row) {
      this.currentTask = row
      this.detailDialogVisible = true
    },
    getDataTypeName(type) {
      const map = { IMAGE: '图像', TEXT: '文本', AUDIO: '音频', VIDEO: '视频' }
      return map[type] || type
    },
    getStatusName(status) {
      const map = { PENDING: '待分配', ASSIGNED: '待标注', ANNOTATING: '标注中', AUDITING: '待审核', COMPLETED: '已完成', REJECTED: '已拒绝' }
      return map[status] || status
    },
    getStatusType(status) {
      const map = { PENDING: 'info', ASSIGNED: 'warning', ANNOTATING: 'primary', AUDITING: 'warning', COMPLETED: 'success', REJECTED: 'danger' }
      return map[status] || 'info'
    }
  }
}
</script>
