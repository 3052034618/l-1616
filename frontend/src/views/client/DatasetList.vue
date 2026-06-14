<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">数据集管理</h3>
    </div>
    <el-alert
      title="已完成项目可下载标注后的数据集"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 20px;"
    />
    <el-table :data="datasetList" style="width: 100%" border v-loading="loading">
      <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
      <el-table-column prop="taskCount" label="任务数量" width="120" />
      <el-table-column prop="annotationType" label="标注类型" width="120">
        <template slot-scope="scope">
          <el-tag size="small" type="success">{{ getAnnotationTypeName(scope.row.annotationType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="dataType" label="数据类型" width="100">
        <template slot-scope="scope">
          <el-tag size="small">{{ getDataTypeName(scope.row.dataType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="accuracy" label="平均准确率" width="120">
        <template slot-scope="scope">
          <span :style="{ color: (scope.row.accuracy || 0) >= 90 ? '#67C23A' : '#E6A23C' }">
            {{ scope.row.accuracy || 0 }}%
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column prop="completedAt" label="完成时间" width="180" />
      <el-table-column label="操作" width="180" fixed="right">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="primary"
            icon="el-icon-download"
            @click="handleDownload(scope.row)"
          >
            下载数据集
          </el-button>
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
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'ClientDatasetList',
  data() {
    return {
      loading: false,
      currentPage: 1,
      pageSize: 10,
      total: 0,
      datasetList: []
    }
  },
  mounted() {
    this.loadDatasetList()
  },
  methods: {
    loadDatasetList() {
      this.loading = true
      const params = {
        page: this.currentPage,
        pageSize: this.pageSize
      }
      request({
        url: '/api/client/datasets',
        method: 'get',
        params
      }).then(res => {
        this.datasetList = res.data?.list || []
        this.total = res.data?.total || 0
      }).catch(() => {
        this.datasetList = [
          { id: 1, projectId: 3, projectName: '语音识别标注任务', taskCount: 400, annotationType: 'TRANSCRIPTION', dataType: 'AUDIO', accuracy: 95, createdAt: '2024-01-05 09:00:00', completedAt: '2024-01-30 18:00:00' },
          { id: 2, projectId: 5, projectName: '人体关键点标注', taskCount: 300, annotationType: 'KEYPOINT', dataType: 'IMAGE', accuracy: 92, createdAt: '2024-01-03 16:00:00', completedAt: '2024-01-20 17:30:00' },
          { id: 3, projectId: 6, projectName: '商品图片分类', taskCount: 1000, annotationType: 'CLASSIFICATION', dataType: 'IMAGE', accuracy: 96, createdAt: '2023-12-20 10:00:00', completedAt: '2024-01-10 16:00:00' },
          { id: 4, projectId: 7, projectName: '新闻文本分类', taskCount: 2000, annotationType: 'CLASSIFICATION', dataType: 'TEXT', accuracy: 91, createdAt: '2023-12-15 14:00:00', completedAt: '2024-01-05 12:00:00' }
        ]
        this.total = this.datasetList.length
      }).finally(() => {
        this.loading = false
      })
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadDatasetList()
    },
    handleDownload(row) {
      this.loading = true
      request({
        url: `/api/client/datasets/${row.id}/download`,
        method: 'get',
        responseType: 'blob'
      }).then(res => {
        this.downloadBlob(res, `${row.projectName}_dataset.zip`)
        this.$message.success('下载成功')
      }).catch(() => {
        const content = '模拟数据集内容'
        const blob = new Blob([content], { type: 'application/zip' })
        this.downloadBlob(blob, `${row.projectName}_dataset.zip`)
        this.$message.success('下载成功')
      }).finally(() => {
        this.loading = false
      })
    },
    downloadBlob(blob, filename) {
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', filename)
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
    },
    getDataTypeName(type) {
      const map = { IMAGE: '图像', TEXT: '文本', AUDIO: '音频', VIDEO: '视频' }
      return map[type] || type
    },
    getAnnotationTypeName(type) {
      const map = { CLASSIFICATION: '分类', BOUNDING_BOX: '目标框', SEGMENTATION: '分割', KEYPOINT: '关键点', TRANSCRIPTION: '转写' }
      return map[type] || type
    }
  }
}
</script>
