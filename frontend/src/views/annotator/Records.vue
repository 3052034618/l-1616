<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">标注记录</h3>
    </div>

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
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 150px;">
            <el-option label="待审核" value="SUBMITTED" />
            <el-option label="已通过" value="PASSED" />
            <el-option label="已退回" value="REJECTED" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="filteredRecords" style="width: 100%" border @row-click="handleRowClick">
      <el-table-column prop="id" label="任务ID" width="100" />
      <el-table-column prop="projectName" label="项目名称" min-width="180" />
      <el-table-column prop="dataName" label="数据名称" min-width="160" />
      <el-table-column prop="annotationType" label="标注类型" width="110">
        <template slot-scope="scope">
          <el-tag size="mini" :type="getAnnotationTypeColor(scope.row.annotationType)">
            {{ getAnnotationTypeLabel(scope.row.annotationType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="submitTime" label="提交时间" width="170" />
      <el-table-column prop="auditStatus" label="审核状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getAuditStatusType(scope.row.auditStatus)" size="mini">
            {{ getAuditStatusLabel(scope.row.auditStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="accuracy" label="准确率" width="100">
        <template slot-scope="scope">
          <span v-if="scope.row.accuracy !== null" :style="{ color: getAccuracyColor(scope.row.accuracy) }">
            {{ scope.row.accuracy }}%
          </span>
          <span v-else style="color: #909399;">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="auditComment" label="审核意见" min-width="180" show-overflow-tooltip>
        <template slot-scope="scope">
          {{ scope.row.auditComment || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="costTime" label="耗时" width="100" />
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

    <el-dialog title="标注详情" :visible.sync="detailDialogVisible" width="700px" top="10vh">
      <div v-if="currentRecord" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="任务ID">{{ currentRecord.id }}</el-descriptions-item>
          <el-descriptions-item label="项目名称">{{ currentRecord.projectName }}</el-descriptions-item>
          <el-descriptions-item label="数据名称">{{ currentRecord.dataName }}</el-descriptions-item>
          <el-descriptions-item label="标注类型">{{ getAnnotationTypeLabel(currentRecord.annotationType) }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ currentRecord.submitTime }}</el-descriptions-item>
          <el-descriptions-item label="耗时">{{ currentRecord.costTime }}</el-descriptions-item>
          <el-descriptions-item label="审核状态">
            <el-tag :type="getAuditStatusType(currentRecord.auditStatus)">
              {{ getAuditStatusLabel(currentRecord.auditStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="准确率">
            <span v-if="currentRecord.accuracy !== null" :style="{ color: getAccuracyColor(currentRecord.accuracy) }">
              {{ currentRecord.accuracy }}%
            </span>
            <span v-else style="color: #909399;">-</span>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">标注结果</el-divider>
        <div class="annotation-result">
          <template v-if="currentRecord.dataType === 'IMAGE'">
            <img :src="currentRecord.previewUrl" class="detail-image" />
            <div class="result-tags" v-if="currentRecord.result.classification">
              <strong>分类标签：</strong>
              <el-tag type="primary" size="medium">{{ currentRecord.result.classification }}</el-tag>
            </div>
            <div class="result-boxes" v-if="currentRecord.result.boxes && currentRecord.result.boxes.length > 0">
              <strong>边界框：</strong>
              <el-tag
                v-for="(box, idx) in currentRecord.result.boxes"
                :key="idx"
                size="small"
                style="margin: 3px;"
              >
                {{ box.label }} ({{ Math.round(box.width) }}x{{ Math.round(box.height) }})
              </el-tag>
            </div>
          </template>
          <template v-else-if="currentRecord.dataType === 'TEXT'">
            <div class="original-text">
              <div style="font-weight: 500; margin-bottom: 8px; color: #606266;">原始文本：</div>
              <div style="background: #f5f7fa; padding: 12px; border-radius: 4px; line-height: 1.8;">
                {{ currentRecord.originalText }}
              </div>
            </div>
            <div v-if="currentRecord.result.classification" style="margin-top: 15px;">
              <strong>分类标签：</strong>
              <el-tag type="primary" size="medium">{{ currentRecord.result.classification }}</el-tag>
            </div>
            <div v-if="currentRecord.result.transcription" style="margin-top: 15px;">
              <div style="font-weight: 500; margin-bottom: 8px; color: #606266;">转写内容：</div>
              <div style="background: #ecf5ff; padding: 12px; border-radius: 4px; line-height: 1.8;">
                {{ currentRecord.result.transcription }}
              </div>
            </div>
          </template>
        </div>

        <el-divider content-position="left" v-if="currentRecord.auditStatus === 'PASSED' || currentRecord.auditStatus === 'REJECTED'">审核反馈</el-divider>
        <div v-if="currentRecord.auditStatus === 'PASSED'" style="padding: 12px; background: #f0f9eb; border-radius: 4px; color: #67C23A;">
          <i class="el-icon-circle-check"></i> 审核通过，标注质量良好
        </div>
        <div v-if="currentRecord.auditStatus === 'REJECTED'" style="padding: 12px; background: #fef0f0; border-radius: 4px; color: #F56C6C;">
          <div style="font-weight: 500; margin-bottom: 6px;">
            <i class="el-icon-circle-close"></i> 审核意见
          </div>
          <div style="line-height: 1.6;">{{ currentRecord.auditComment }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'AnnotatorRecords',
  data() {
    return {
      searchForm: {
        projectId: '',
        status: '',
        dateRange: []
      },
      pageSize: 10,
      total: 10,
      detailDialogVisible: false,
      currentRecord: null,
      recordList: [
        {
          id: 1007, projectName: '图像分类标注项目', dataName: 'image_005.jpg', dataType: 'IMAGE',
          annotationType: 'CLASSIFICATION', submitTime: '2024-01-11 15:00:00',
          auditStatus: 'PASSED', accuracy: 100, auditComment: '', costTime: '2分15秒',
          previewUrl: 'https://images.unsplash.com/photo-1543466835-00a7907e9421?w=400',
          result: { classification: 'cat' }
        },
        {
          id: 1008, projectName: '图像分类标注项目', dataName: 'image_006.jpg', dataType: 'IMAGE',
          annotationType: 'CLASSIFICATION', submitTime: '2024-01-11 15:10:00',
          auditStatus: 'PASSED', accuracy: 100, auditComment: '', costTime: '1分58秒',
          previewUrl: 'https://images.unsplash.com/photo-1518791841217-8f162f1e1131?w=400',
          result: { classification: 'dog' }
        },
        {
          id: 1009, projectName: '文本转写标注项目', dataName: 'text_010.txt', dataType: 'TEXT',
          annotationType: 'TEXT_TRANSCRIPTION', submitTime: '2024-01-13 14:00:00',
          auditStatus: 'REJECTED', accuracy: 72, auditComment: '转写内容有误，第3行文字识别错误，请仔细核对原文重新转写。另外标点符号需要按照原文格式保留。', costTime: '5分32秒',
          originalText: '今天天气真的很好，阳光明媚，微风拂面，是一个适合外出散步的好日子。我决定去公园走走，欣赏大自然的美景。',
          result: { transcription: '今天天气真的很好，阳光明媚，微风抚面，是一个适合外出散步的好日子。我决定去公园走走欣赏大自然的美景。' }
        },
        {
          id: 1010, projectName: '目标检测标注项目', dataName: 'image_020.jpg', dataType: 'IMAGE',
          annotationType: 'BOUNDING_BOX', submitTime: '2024-01-12 10:00:00',
          auditStatus: 'REJECTED', accuracy: 65, auditComment: '边界框标注不准确，有遗漏的目标物体，请重新检查并补全标注。', costTime: '8分45秒',
          previewUrl: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=400',
          result: {
            boxes: [
              { label: '猫', x: 50, y: 30, width: 200, height: 180 }
            ]
          }
        },
        {
          id: 1011, projectName: '情感分析文本标注', dataName: 'text_005.txt', dataType: 'TEXT',
          annotationType: 'CLASSIFICATION', submitTime: '2024-01-09 11:00:00',
          auditStatus: 'COMPLETED', accuracy: 100, auditComment: '', costTime: '1分20秒',
          originalText: '这家餐厅的服务态度非常好，菜品也很美味，环境优雅，是一次非常愉快的用餐体验。',
          result: { classification: '正面情感' }
        },
        {
          id: 1012, projectName: '图像分类标注项目', dataName: 'image_010.jpg', dataType: 'IMAGE',
          annotationType: 'CLASSIFICATION', submitTime: '2024-01-08 16:00:00',
          auditStatus: 'COMPLETED', accuracy: 100, auditComment: '', costTime: '2分05秒',
          previewUrl: 'https://images.unsplash.com/photo-1543466835-00a7907e9421?w=400',
          result: { classification: 'bird' }
        },
        {
          id: 1005, projectName: '情感分析文本标注', dataName: 'text_001.txt', dataType: 'TEXT',
          annotationType: 'CLASSIFICATION', submitTime: '2024-01-14 16:20:00',
          auditStatus: 'SUBMITTED', accuracy: null, auditComment: '', costTime: '1分45秒',
          originalText: '这是一段待审核的文本内容。',
          result: { classification: '中性情感' }
        },
        {
          id: 1006, projectName: '情感分析文本标注', dataName: 'text_002.txt', dataType: 'TEXT',
          annotationType: 'CLASSIFICATION', submitTime: '2024-01-14 16:30:00',
          auditStatus: 'SUBMITTED', accuracy: null, auditComment: '', costTime: '2分10秒',
          originalText: '这个产品质量很差，完全不符合预期，我很失望。',
          result: { classification: '负面情感' }
        }
      ]
    }
  },
  computed: {
    filteredRecords() {
      let list = [...this.recordList]
      if (this.searchForm.status) {
        list = list.filter(item => item.auditStatus === this.searchForm.status)
      }
      return list
    }
  },
  methods: {
    getAnnotationTypeLabel(type) {
      const map = {
        CLASSIFICATION: '分类标注',
        BOUNDING_BOX: '边界框',
        TEXT_TRANSCRIPTION: '文本转写'
      }
      return map[type] || type
    },
    getAnnotationTypeColor(type) {
      const map = {
        CLASSIFICATION: '',
        BOUNDING_BOX: 'warning',
        TEXT_TRANSCRIPTION: 'success'
      }
      return map[type] || 'info'
    },
    getAuditStatusLabel(status) {
      const map = {
        SUBMITTED: '待审核',
        PASSED: '已通过',
        REJECTED: '已退回',
        COMPLETED: '已完成'
      }
      return map[status] || status
    },
    getAuditStatusType(status) {
      const map = {
        SUBMITTED: 'warning',
        PASSED: 'success',
        REJECTED: 'danger',
        COMPLETED: 'success'
      }
      return map[status] || 'info'
    },
    getAccuracyColor(accuracy) {
      if (accuracy >= 90) return '#67C23A'
      if (accuracy >= 70) return '#E6A23C'
      return '#F56C6C'
    },
    handleSearch() {
      this.$message.info('搜索记录')
    },
    handleReset() {
      this.searchForm = { projectId: '', status: '', dateRange: [] }
    },
    handleRowClick(row) {
      this.currentRecord = row
      this.detailDialogVisible = true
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

.detail-content {
  .detail-image {
    max-width: 400px;
    max-height: 300px;
    border-radius: 4px;
    margin-bottom: 15px;
  }

  .result-tags, .result-boxes {
    margin-top: 10px;

    strong {
      margin-right: 10px;
    }
  }

  .original-text {
    margin-bottom: 10px;
  }
}

::v-deep .el-table__row {
  cursor: pointer;

  &:hover > td {
    background-color: #f5f7fa !important;
  }
}
</style>
