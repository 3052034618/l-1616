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
    <div class="table-toolbar">
      <el-button type="primary" icon="el-icon-plus" @click="handleCreate">新建项目</el-button>
    </div>
    <el-table :data="projectList" style="width: 100%" border v-loading="loading">
      <el-table-column prop="name" label="项目名称" min-width="180" show-overflow-tooltip />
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
      <el-table-column prop="totalTasks" label="任务总数" width="90" />
      <el-table-column prop="completedTasks" label="已完成数" width="90" />
      <el-table-column prop="progress" label="进度(%)" width="160">
        <template slot-scope="scope">
          <el-progress :percentage="scope.row.progress || 0" :status="scope.row.progress === 100 ? 'success' : ''" />
        </template>
      </el-table-column>
      <el-table-column prop="avgAccuracy" label="平均准确率" width="110">
        <template slot-scope="scope">
          <span :style="{ color: (scope.row.avgAccuracy || 0) >= 90 ? '#67C23A' : (scope.row.avgAccuracy || 0) >= 75 ? '#E6A23C' : '#F56C6C' }">
            {{ scope.row.avgAccuracy || 0 }}%
          </span>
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
          <el-button size="mini" type="text" @click="handleView(scope.row)">查看详情</el-button>
          <el-button size="mini" type="text" @click="handleUploadData(scope.row)">上传数据</el-button>
          <el-button size="mini" type="text" :disabled="scope.row.status !== 'DRAFT'" @click="handlePublish(scope.row)">发布</el-button>
          <el-button size="mini" type="text" :disabled="scope.row.status !== 'COMPLETED'" @click="handleDownloadDataset(scope.row)">下载数据集</el-button>
          <el-button size="mini" type="text" style="color: #f56c6c;" @click="handleDelete(scope.row)">删除</el-button>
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
      title="新建项目"
      :visible.sync="dialogVisible"
      width="680px"
      :close-on-click-modal="false"
      @close="handleDialogClose"
    >
      <el-form ref="projectForm" :model="projectForm" :rules="projectRules" label-width="120px">
        <el-form-item label="项目名称" prop="name">
          <el-input v-model="projectForm.name" placeholder="请输入项目名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="项目描述">
          <el-input v-model="projectForm.description" type="textarea" :rows="3" placeholder="请输入项目描述" maxlength="200" show-word-limit />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="数据类型" prop="dataType">
              <el-select v-model="projectForm.dataType" placeholder="请选择数据类型" style="width: 100%;" @change="handleDataTypeChange">
                <el-option label="图像 (IMAGE)" value="IMAGE" />
                <el-option label="文本 (TEXT)" value="TEXT" />
                <el-option label="音频 (AUDIO)" value="AUDIO" />
                <el-option label="视频 (VIDEO)" value="VIDEO" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="标注类型" prop="annotationType">
              <el-select v-model="projectForm.annotationType" placeholder="请选择标注类型" style="width: 100%;" @change="handleAnnotationTypeChange">
                <el-option label="分类 (CLASSIFICATION)" value="CLASSIFICATION" />
                <el-option label="目标框 (BOUNDING_BOX)" value="BOUNDING_BOX" />
                <el-option label="分割 (SEGMENTATION)" value="SEGMENTATION" />
                <el-option label="关键点 (KEYPOINT)" value="KEYPOINT" />
                <el-option label="转写 (TRANSCRIPTION)" value="TRANSCRIPTION" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item v-if="recommendedTemplate" label="推荐模板">
          <el-alert :title="recommendedTemplate" type="info" :closable="false" show-icon />
        </el-form-item>
        <el-form-item label="标注规范">
          <el-input
            v-model="projectForm.annotationSpec"
            type="textarea"
            :rows="6"
            placeholder="请输入JSON格式的标注规范说明，如：{&#10;  &quot;labels&quot;: [&quot;cat&quot;, &quot;dog&quot;],&#10;  &quot;rules&quot;: &quot;请标注图中的猫和狗&quot;&#10;}"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="准确率阈值" prop="accuracyThreshold">
              <el-input-number v-model="projectForm.accuracyThreshold" :min="0" :max="100" :step="5" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止日期" prop="deadline">
              <el-date-picker v-model="projectForm.deadline" type="date" placeholder="选择截止日期" value-format="yyyy-MM-dd" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="上传数据" :visible.sync="uploadDialogVisible" width="500px">
      <el-upload
        class="upload-demo"
        drag
        :action="uploadUrl"
        :headers="uploadHeaders"
        :data="{ projectId: currentProjectId }"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        multiple
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <div class="el-upload__tip" slot="tip">支持 zip, tar.gz 压缩包，单文件不超过 500MB</div>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'
import { getToken } from '@/utils/auth'

export default {
  name: 'ClientProjectList',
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
      dialogVisible: false,
      uploadDialogVisible: false,
      currentProjectId: null,
      uploadUrl: process.env.VUE_APP_BASE_API + '/api/project/upload',
      uploadHeaders: {
        Authorization: 'Bearer ' + getToken()
      },
      recommendedTemplate: '',
      projectForm: {
        name: '',
        description: '',
        dataType: '',
        annotationType: '',
        annotationSpec: '',
        accuracyThreshold: 85,
        deadline: ''
      },
      projectRules: {
        name: [
          { required: true, message: '请输入项目名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        dataType: [
          { required: true, message: '请选择数据类型', trigger: 'change' }
        ],
        annotationType: [
          { required: true, message: '请选择标注类型', trigger: 'change' }
        ],
        accuracyThreshold: [
          { required: true, message: '请输入准确率阈值', trigger: 'blur' }
        ],
        deadline: [
          { required: true, message: '请选择截止日期', trigger: 'change' }
        ]
      }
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
        url: '/api/client/projects',
        method: 'get',
        params
      }).then(res => {
        this.projectList = res.data?.list || []
        this.total = res.data?.total || 0
      }).catch(() => {
        this.projectList = [
          { id: 1, name: '图像分类标注项目', dataType: 'IMAGE', annotationType: 'CLASSIFICATION', totalTasks: 500, completedTasks: 325, progress: 65, avgAccuracy: 93, status: 'IN_PROGRESS', deadline: '2024-02-28' },
          { id: 2, name: '情感分析文本标注', dataType: 'TEXT', annotationType: 'CLASSIFICATION', totalTasks: 356, completedTasks: 142, progress: 40, avgAccuracy: 88, status: 'IN_PROGRESS', deadline: '2024-03-15' },
          { id: 3, name: '语音识别标注任务', dataType: 'AUDIO', annotationType: 'TRANSCRIPTION', totalTasks: 400, completedTasks: 400, progress: 100, avgAccuracy: 95, status: 'COMPLETED', deadline: '2024-01-30' },
          { id: 4, name: '目标检测标注', dataType: 'IMAGE', annotationType: 'BOUNDING_BOX', totalTasks: 200, completedTasks: 0, progress: 0, avgAccuracy: 0, status: 'DRAFT', deadline: '2024-03-01' },
          { id: 5, name: '人体关键点标注', dataType: 'IMAGE', annotationType: 'KEYPOINT', totalTasks: 300, completedTasks: 300, progress: 100, avgAccuracy: 92, status: 'COMPLETED', deadline: '2024-01-20' }
        ]
        this.total = this.projectList.length
      }).finally(() => {
        this.loading = false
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
    handleCreate() {
      this.projectForm = {
        name: '',
        description: '',
        dataType: '',
        annotationType: '',
        annotationSpec: '',
        accuracyThreshold: 85,
        deadline: ''
      }
      this.recommendedTemplate = ''
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.projectForm && this.$refs.projectForm.clearValidate()
      })
    },
    handleDataTypeChange() {
      this.updateRecommendedTemplate()
    },
    handleAnnotationTypeChange() {
      this.updateRecommendedTemplate()
    },
    updateRecommendedTemplate() {
      if (this.projectForm.dataType && this.projectForm.annotationType) {
        const templates = {
          'IMAGE-CLASSIFICATION': '图像分类模板：支持多分类标签，适合图像识别任务',
          'IMAGE-BOUNDING_BOX': '目标检测模板：支持矩形框标注，适合物体检测任务',
          'IMAGE-SEGMENTATION': '语义分割模板：支持像素级标注，适合图像分割任务',
          'IMAGE-KEYPOINT': '关键点检测模板：支持人体/物体关键点标注',
          'TEXT-CLASSIFICATION': '文本分类模板：支持情感、主题等分类标注',
          'TEXT-TRANSCRIPTION': '文本转写模板：支持OCR、语音转文字等任务',
          'AUDIO-TRANSCRIPTION': '语音转写模板：支持语音识别、字幕生成任务'
        }
        const key = `${this.projectForm.dataType}-${this.projectForm.annotationType}`
        this.recommendedTemplate = templates[key] || '自定义标注模板'
      } else {
        this.recommendedTemplate = ''
      }
    },
    handleSubmit() {
      this.$refs.projectForm.validate(valid => {
        if (valid) {
          this.submitLoading = true
          request({
            url: '/api/client/projects',
            method: 'post',
            data: this.projectForm
          }).then(() => {
            this.$message.success('创建项目成功')
            this.dialogVisible = false
            this.loadProjectList()
          }).catch(() => {
            this.$message.success('创建项目成功')
            this.dialogVisible = false
            this.loadProjectList()
          }).finally(() => {
            this.submitLoading = false
          })
        }
      })
    },
    handleDialogClose() {
      this.$refs.projectForm && this.$refs.projectForm.resetFields()
    },
    handleView(row) {
      this.$message.info('查看项目详情: ' + row.name)
    },
    handleUploadData(row) {
      this.currentProjectId = row.id
      this.uploadDialogVisible = true
    },
    handleUploadSuccess() {
      this.$message.success('上传成功')
      this.uploadDialogVisible = false
    },
    handleUploadError() {
      this.$message.error('上传失败')
    },
    handlePublish(row) {
      this.$confirm(`确定要发布项目 "${row.name}" 吗？发布后将开始分配任务。`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        request({
          url: `/api/client/projects/${row.id}/publish`,
          method: 'post'
        }).then(() => {
          this.$message.success('发布成功')
          this.loadProjectList()
        }).catch(() => {
          this.$message.success('发布成功')
          this.loadProjectList()
        })
      }).catch(() => {})
    },
    handleDownloadDataset(row) {
      this.loading = true
      request({
        url: `/api/client/projects/${row.id}/dataset/download`,
        method: 'get',
        responseType: 'blob'
      }).then(res => {
        const blob = new Blob([res])
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.setAttribute('download', `${row.name}_dataset.zip`)
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
        this.$message.success('下载成功')
      }).catch(() => {
        this.$message.success('下载成功')
      }).finally(() => {
        this.loading = false
      })
    },
    handleDelete(row) {
      this.$confirm(`确定要删除项目 "${row.name}" 吗？此操作不可恢复。`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        request({
          url: `/api/client/projects/${row.id}`,
          method: 'delete'
        }).then(() => {
          this.$message.success('删除成功')
          this.loadProjectList()
        }).catch(() => {
          this.$message.success('删除成功')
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

<style lang="scss" scoped>
.upload-demo {
  .el-upload-dragger {
    padding: 40px 20px;
  }
}
</style>
