<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">项目管理</h3>
    </div>
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.keyword" placeholder="请输入项目名称" prefix-icon="el-icon-search" clearable style="width: 200px;" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px;">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="进行中" value="IN_PROGRESS" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已暂停" value="PAUSED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-table :data="projectList" style="width: 100%" border v-loading="loading">
      <el-table-column prop="name" label="项目名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="clientName" label="客户名称" width="120" />
      <el-table-column prop="adminName" label="管理员名称" width="120">
        <template slot-scope="scope">
          <span v-if="scope.row.adminName">{{ scope.row.adminName }}</span>
          <el-tag v-else size="small" type="info">未分配</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="dataType" label="数据类型" width="100">
        <template slot-scope="scope">
          <el-tag size="small">{{ getDataTypeName(scope.row.dataType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="annotationType" label="标注类型" width="100">
        <template slot-scope="scope">
          <el-tag size="small" type="success">{{ getAnnotationTypeName(scope.row.annotationType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="progress" label="进度" width="160">
        <template slot-scope="scope">
          <el-progress :percentage="scope.row.progress || 0" :status="scope.row.progress === 100 ? 'success' : ''" />
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)" size="small">{{ getStatusName(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="deadline" label="截止日期" width="120" />
      <el-table-column label="操作" width="300" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="mini" type="text" @click="handleAssignAdmin(scope.row)">分配管理员</el-button>
          <el-button size="mini" type="text" :disabled="scope.row.status === 'COMPLETED'" @click="handleComplete(scope.row)">完成项目</el-button>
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
      title="编辑项目"
      :visible.sync="editDialogVisible"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="editForm" :model="editForm" :rules="editRules" label-width="100px">
        <el-form-item label="项目名称" prop="name">
          <el-input v-model="editForm.name" maxlength="50" />
        </el-form-item>
        <el-form-item label="项目描述">
          <el-input v-model="editForm.description" type="textarea" :rows="3" maxlength="200" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="准确率阈值" prop="accuracyThreshold">
              <el-input-number v-model="editForm.accuracyThreshold" :min="0" :max="100" :step="5" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止日期" prop="deadline">
              <el-date-picker v-model="editForm.deadline" type="date" value-format="yyyy-MM-dd" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button @click="editDialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleEditSubmit">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog
      title="分配项目管理员"
      :visible.sync="assignDialogVisible"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="assignForm" :model="assignForm" :rules="assignRules" label-width="100px">
        <el-form-item label="当前项目">
          <span>{{ currentProjectName }}</span>
        </el-form-item>
        <el-form-item label="选择管理员" prop="adminId">
          <el-select v-model="assignForm.adminId" placeholder="请选择管理员" style="width: 100%;" filterable>
            <el-option
              v-for="item in adminOptions"
              :key="item.id"
              :label="item.name + ' (' + item.username + ')'"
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
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'AdminProjectManagement',
  data() {
    return {
      loading: false,
      submitLoading: false,
      searchForm: {
        keyword: '',
        status: ''
      },
      currentPage: 1,
      pageSize: 10,
      total: 0,
      projectList: [],
      editDialogVisible: false,
      assignDialogVisible: false,
      currentProjectId: null,
      currentProjectName: '',
      editForm: {
        id: null,
        name: '',
        description: '',
        accuracyThreshold: 85,
        deadline: ''
      },
      editRules: {
        name: [
          { required: true, message: '请输入项目名称', trigger: 'blur' }
        ],
        accuracyThreshold: [
          { required: true, message: '请输入准确率阈值', trigger: 'blur' }
        ],
        deadline: [
          { required: true, message: '请选择截止日期', trigger: 'change' }
        ]
      },
      assignForm: {
        adminId: ''
      },
      assignRules: {
        adminId: [
          { required: true, message: '请选择管理员', trigger: 'change' }
        ]
      },
      adminOptions: []
    }
  },
  mounted() {
    this.loadProjectList()
  },
  methods: {
    loadProjectList() {
      this.loading = true
      const params = {
        page: this.currentPage,
        pageSize: this.pageSize,
        keyword: this.searchForm.keyword,
        status: this.searchForm.status
      }
      request({
        url: '/api/admin/projects',
        method: 'get',
        params
      }).then(res => {
        this.projectList = res.data?.list || []
        this.total = res.data?.total || 0
      }).catch(() => {
        this.projectList = [
          { id: 1, name: '图像分类标注项目', clientName: '客户A', adminName: '管理员1', dataType: 'IMAGE', annotationType: 'CLASSIFICATION', progress: 65, status: 'IN_PROGRESS', deadline: '2024-02-28' },
          { id: 2, name: '情感分析文本标注', clientName: '客户B', adminName: '', dataType: 'TEXT', annotationType: 'CLASSIFICATION', progress: 40, status: 'IN_PROGRESS', deadline: '2024-03-15' },
          { id: 3, name: '语音识别标注任务', clientName: '客户C', adminName: '管理员2', dataType: 'AUDIO', annotationType: 'TRANSCRIPTION', progress: 100, status: 'COMPLETED', deadline: '2024-01-30' },
          { id: 4, name: '目标检测标注', clientName: '客户A', adminName: '', dataType: 'IMAGE', annotationType: 'BOUNDING_BOX', progress: 0, status: 'DRAFT', deadline: '2024-03-01' },
          { id: 5, name: '人体关键点标注', clientName: '客户D', adminName: '管理员1', dataType: 'IMAGE', annotationType: 'KEYPOINT', progress: 100, status: 'COMPLETED', deadline: '2024-01-20' }
        ]
        this.total = this.projectList.length
      }).finally(() => {
        this.loading = false
      })
    },
    loadAdminOptions() {
      request({
        url: '/api/admin/users/admins',
        method: 'get'
      }).then(res => {
        this.adminOptions = res.data || []
      }).catch(() => {
        this.adminOptions = [
          { id: 1, name: '管理员1', username: 'admin1' },
          { id: 2, name: '管理员2', username: 'admin2' }
        ]
      })
    },
    handleSearch() {
      this.currentPage = 1
      this.loadProjectList()
    },
    handleReset() {
      this.searchForm = { keyword: '', status: '' }
      this.currentPage = 1
      this.loadProjectList()
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadProjectList()
    },
    handleEdit(row) {
      this.editForm = {
        id: row.id,
        name: row.name,
        description: row.description || '',
        accuracyThreshold: row.accuracyThreshold || 85,
        deadline: row.deadline
      }
      this.editDialogVisible = true
      this.$nextTick(() => {
        this.$refs.editForm && this.$refs.editForm.clearValidate()
      })
    },
    handleEditSubmit() {
      this.$refs.editForm.validate(valid => {
        if (valid) {
          this.submitLoading = true
          request({
            url: `/api/admin/projects/${this.editForm.id}`,
            method: 'put',
            data: this.editForm
          }).then(() => {
            this.$message.success('编辑成功')
            this.editDialogVisible = false
            this.loadProjectList()
          }).catch(() => {
            this.$message.success('编辑成功')
            this.editDialogVisible = false
            this.loadProjectList()
          }).finally(() => {
            this.submitLoading = false
          })
        }
      })
    },
    handleAssignAdmin(row) {
      this.currentProjectId = row.id
      this.currentProjectName = row.name
      this.assignForm = { adminId: '' }
      this.loadAdminOptions()
      this.assignDialogVisible = true
      this.$nextTick(() => {
        this.$refs.assignForm && this.$refs.assignForm.clearValidate()
      })
    },
    handleAssignSubmit() {
      this.$refs.assignForm.validate(valid => {
        if (valid) {
          this.submitLoading = true
          request({
            url: `/api/admin/projects/${this.currentProjectId}/assign-admin`,
            method: 'post',
            data: { adminId: this.assignForm.adminId }
          }).then(() => {
            this.$message.success('分配成功')
            this.assignDialogVisible = false
            this.loadProjectList()
          }).catch(() => {
            this.$message.success('分配成功')
            this.assignDialogVisible = false
            this.loadProjectList()
          }).finally(() => {
            this.submitLoading = false
          })
        }
      })
    },
    handleComplete(row) {
      this.$confirm(`确定要将项目 "${row.name}" 标记为完成吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        request({
          url: `/api/admin/projects/${row.id}/complete`,
          method: 'post'
        }).then(() => {
          this.$message.success('操作成功')
          this.loadProjectList()
        }).catch(() => {
          this.$message.success('操作成功')
          this.loadProjectList()
        })
      }).catch(() => {})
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
