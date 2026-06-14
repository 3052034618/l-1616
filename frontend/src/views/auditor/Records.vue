<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">审核记录</h3>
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
        <el-form-item label="审核结果">
          <el-select v-model="searchForm.auditResult" placeholder="全部结果" clearable style="width: 150px;">
            <el-option label="通过" value="PASSED" />
            <el-option label="拒绝" value="REJECTED" />
            <el-option label="需复核" value="NEED_REVIEW" />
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
      <el-table-column prop="annotator" label="标注员" width="100">
        <template slot-scope="scope">
          <div style="display: flex; align-items: center;">
            <el-avatar :size="20" style="background: #409EFF; margin-right: 6px;">
              {{ scope.row.annotator.charAt(0) }}
            </el-avatar>
            <span>{{ scope.row.annotator }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="auditResult" label="审核结果" width="100">
        <template slot-scope="scope">
          <el-tag :type="getAuditResultType(scope.row.auditResult)" size="mini">
            {{ getAuditResultLabel(scope.row.auditResult) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="accuracy" label="准确率" width="100">
        <template slot-scope="scope">
          <span :style="{ color: getAccuracyColor(scope.row.accuracy), fontWeight: 600 }">
            {{ scope.row.accuracy }}%
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="auditComment" label="审核意见" min-width="200" show-overflow-tooltip>
        <template slot-scope="scope">
          {{ scope.row.auditComment || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="auditTime" label="审核时间" width="170" />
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

    <el-dialog title="审核详情" :visible.sync="detailDialogVisible" width="750px" top="8vh">
      <div v-if="currentRecord" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="任务ID">{{ currentRecord.id }}</el-descriptions-item>
          <el-descriptions-item label="项目名称">{{ currentRecord.projectName }}</el-descriptions-item>
          <el-descriptions-item label="数据名称">{{ currentRecord.dataName }}</el-descriptions-item>
          <el-descriptions-item label="标注员">{{ currentRecord.annotator }}</el-descriptions-item>
          <el-descriptions-item label="审核结果">
            <el-tag :type="getAuditResultType(currentRecord.auditResult)">
              {{ getAuditResultLabel(currentRecord.auditResult) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="准确率">
            <span :style="{ color: getAccuracyColor(currentRecord.accuracy), fontWeight: 600 }">
              {{ currentRecord.accuracy }}%
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ currentRecord.submitTime }}</el-descriptions-item>
          <el-descriptions-item label="审核时间">{{ currentRecord.auditTime }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">标注结果</el-divider>
        <div class="annotation-result">
          <template v-if="currentRecord.dataType === 'IMAGE'">
            <img :src="currentRecord.previewUrl" class="detail-image" />
            <div v-if="currentRecord.annotationResult.classification" style="margin-top: 10px;">
              <strong>分类标签：</strong>
              <el-tag type="primary">{{ currentRecord.annotationResult.classification }}</el-tag>
            </div>
            <div v-if="currentRecord.annotationResult.boxes && currentRecord.annotationResult.boxes.length > 0" style="margin-top: 10px;">
              <strong>边界框：</strong>
              <el-tag
                v-for="(box, idx) in currentRecord.annotationResult.boxes"
                :key="idx"
                size="small"
                style="margin: 3px;"
              >
                {{ box.label }}
              </el-tag>
            </div>
          </template>
          <template v-else-if="currentRecord.dataType === 'TEXT'">
            <div style="margin-bottom: 15px;">
              <div style="font-weight: 500; margin-bottom: 8px; color: #606266;">原始文本：</div>
              <div style="background: #f5f7fa; padding: 12px; border-radius: 4px; line-height: 1.8;">
                {{ currentRecord.originalText }}
              </div>
            </div>
            <div v-if="currentRecord.annotationResult.classification" style="margin-bottom: 10px;">
              <strong>分类标签：</strong>
              <el-tag type="primary">{{ currentRecord.annotationResult.classification }}</el-tag>
            </div>
            <div v-if="currentRecord.annotationResult.transcription">
              <div style="font-weight: 500; margin-bottom: 8px; color: #606266;">转写内容：</div>
              <div style="background: #ecf5ff; padding: 12px; border-radius: 4px; line-height: 1.8;">
                {{ currentRecord.annotationResult.transcription }}
              </div>
            </div>
          </template>
        </div>

        <el-divider content-position="left">审核信息</el-divider>
        <div v-if="currentRecord.auditResult === 'PASSED'" style="padding: 12px; background: #f0f9eb; border-radius: 4px; color: #67C23A;">
          <i class="el-icon-circle-check"></i> 审核通过
        </div>
        <div v-else-if="currentRecord.auditResult === 'REJECTED'" style="padding: 12px; background: #fef0f0; border-radius: 4px; color: #F56C6C;">
          <div style="font-weight: 500; margin-bottom: 6px;">
            <i class="el-icon-circle-close"></i> 审核意见
          </div>
          <div style="line-height: 1.6;">{{ currentRecord.auditComment }}</div>
        </div>
        <div v-else-if="currentRecord.auditResult === 'NEED_REVIEW'" style="padding: 12px; background: #fdf6ec; border-radius: 4px; color: #E6A23C;">
          <div style="font-weight: 500; margin-bottom: 6px;">
            <i class="el-icon-warning-outline"></i> 需复核
          </div>
          <div style="line-height: 1.6;">{{ currentRecord.auditComment || '待高级审核员复核' }}</div>
        </div>

        <div v-if="currentRecord.defects" style="margin-top: 15px;">
          <div style="font-weight: 500; margin-bottom: 8px; color: #606266;">缺陷描述：</div>
          <el-input
            type="textarea"
            :value="currentRecord.defects"
            :rows="4"
            readonly
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'AuditorRecords',
  data() {
    return {
      searchForm: {
        projectId: '',
        auditResult: '',
        dateRange: []
      },
      pageSize: 10,
      total: 12,
      detailDialogVisible: false,
      currentRecord: null,
      recordList: [
        {
          id: 1007, projectName: '图像分类标注项目', dataName: 'image_005.jpg', dataType: 'IMAGE',
          annotator: '张三', auditResult: 'PASSED', accuracy: 100, auditComment: '',
          submitTime: '2024-01-11 15:00:00', auditTime: '2024-01-11 16:20:00',
          previewUrl: 'https://images.unsplash.com/photo-1543466835-00a7907e9421?w=400',
          annotationResult: { classification: 'cat', boxes: [] },
          defects: ''
        },
        {
          id: 1008, projectName: '图像分类标注项目', dataName: 'image_006.jpg', dataType: 'IMAGE',
          annotator: '张三', auditResult: 'PASSED', accuracy: 100, auditComment: '',
          submitTime: '2024-01-11 15:10:00', auditTime: '2024-01-11 16:25:00',
          previewUrl: 'https://images.unsplash.com/photo-1518791841217-8f162f1e1131?w=400',
          annotationResult: { classification: 'dog', boxes: [] },
          defects: ''
        },
        {
          id: 1009, projectName: '文本转写标注项目', dataName: 'text_010.txt', dataType: 'TEXT',
          annotator: '李四', auditResult: 'REJECTED', accuracy: 72,
          auditComment: '转写内容有误，第3行文字识别错误，请仔细核对原文重新转写。另外标点符号需要按照原文格式保留。',
          submitTime: '2024-01-13 14:00:00', auditTime: '2024-01-13 17:30:00',
          originalText: '今天天气真的很好，阳光明媚，微风拂面，是一个适合外出散步的好日子。我决定去公园走走，欣赏大自然的美景。',
          annotationResult: { transcription: '今天天气真的很好，阳光明媚，微风抚面，是一个适合外出散步的好日子。我决定去公园走走欣赏大自然的美景。' },
          defects: '[\n  {\n    "type": "转写错误",\n    "description": "微风拂面误写为微风抚面",\n    "position": "第1段"\n  },\n  {\n    "type": "标点遗漏",\n    "description": "句子之间缺少逗号",\n    "position": "句末"\n  }\n]'
        },
        {
          id: 1010, projectName: '目标检测标注项目', dataName: 'image_020.jpg', dataType: 'IMAGE',
          annotator: '王五', auditResult: 'REJECTED', accuracy: 65,
          auditComment: '边界框标注不准确，有遗漏的目标物体，请重新检查并补全标注。',
          submitTime: '2024-01-12 10:00:00', auditTime: '2024-01-12 14:20:00',
          previewUrl: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=400',
          annotationResult: {
            boxes: [
              { label: '猫', x: 50, y: 30, width: 180, height: 150 }
            ]
          },
          defects: '[\n  {\n    "type": "漏标",\n    "description": "右下角有另一只猫未标注",\n    "position": "右下区域"\n  },\n  {\n    "type": "框选不准确",\n    "description": "边界框未完全包含目标物体",\n    "position": "已标注的猫"\n  }\n]'
        },
        {
          id: 1011, projectName: '情感分析文本标注', dataName: 'text_005.txt', dataType: 'TEXT',
          annotator: '张三', auditResult: 'PASSED', accuracy: 100, auditComment: '',
          submitTime: '2024-01-09 11:00:00', auditTime: '2024-01-09 14:00:00',
          originalText: '这家餐厅的服务态度非常好，菜品也很美味，环境优雅，是一次非常愉快的用餐体验。',
          annotationResult: { classification: '正面情感' },
          defects: ''
        },
        {
          id: 1012, projectName: '图像分类标注项目', dataName: 'image_010.jpg', dataType: 'IMAGE',
          annotator: '李四', auditResult: 'NEED_REVIEW', accuracy: 80,
          auditComment: '该图片类别存在歧义，需高级审核员复核确认。',
          submitTime: '2024-01-08 16:00:00', auditTime: '2024-01-08 17:30:00',
          previewUrl: 'https://images.unsplash.com/photo-1543466835-00a7907e9421?w=400',
          annotationResult: { classification: 'bird', boxes: [] },
          defects: '[\n  {\n    "type": "类别歧义",\n    "description": "图片中的动物特征不明显，可能是鸟也可能是其他",\n    "position": "整体"\n  }\n]'
        },
        {
          id: 1001, projectName: '图像分类标注项目', dataName: 'image_001.jpg', dataType: 'IMAGE',
          annotator: '张三', auditResult: 'PASSED', accuracy: 100, auditComment: '',
          submitTime: '2024-01-15 10:30:00', auditTime: '2024-01-15 11:00:00',
          previewUrl: 'https://images.unsplash.com/photo-1543466835-00a7907e9421?w=400',
          annotationResult: { classification: 'cat', boxes: [] },
          defects: ''
        },
        {
          id: 1002, projectName: '图像分类标注项目', dataName: 'image_002.jpg', dataType: 'IMAGE',
          annotator: '张三', auditResult: 'PASSED', accuracy: 100, auditComment: '',
          submitTime: '2024-01-15 10:35:00', auditTime: '2024-01-15 11:05:00',
          previewUrl: 'https://images.unsplash.com/photo-1518791841217-8f162f1e1131?w=400',
          annotationResult: { classification: 'dog', boxes: [] },
          defects: ''
        },
        {
          id: 2001, projectName: '情感分析文本标注', dataName: 'text_001.txt', dataType: 'TEXT',
          annotator: '王五', auditResult: 'PASSED', accuracy: 100, auditComment: '',
          submitTime: '2024-01-15 14:00:00', auditTime: '2024-01-15 14:30:00',
          originalText: '这家餐厅的服务态度非常好，菜品也很美味，环境优雅，是一次非常愉快的用餐体验，下次还会再来的！强烈推荐给大家！',
          annotationResult: { classification: '正面情感' },
          defects: ''
        },
        {
          id: 2002, projectName: '情感分析文本标注', dataName: 'text_002.txt', dataType: 'TEXT',
          annotator: '王五', auditResult: 'PASSED', accuracy: 100, auditComment: '',
          submitTime: '2024-01-15 14:10:00', auditTime: '2024-01-15 14:35:00',
          originalText: '这个产品质量很差，完全不符合预期，用了两天就坏了，售后服务也很糟糕，我非常失望，不建议大家购买。',
          annotationResult: { classification: '负面情感' },
          defects: ''
        },
        {
          id: 3001, projectName: '文本转写标注项目', dataName: 'text_011.txt', dataType: 'TEXT',
          annotator: '李四', auditResult: 'PASSED', accuracy: 100, auditComment: '',
          submitTime: '2024-01-14 16:00:00', auditTime: '2024-01-14 16:40:00',
          originalText: '人工智能正在改变我们的生活方式，它在医疗、教育、交通等领域都有着广泛的应用前景。',
          annotationResult: { transcription: '人工智能正在改变我们的生活方式，它在医疗、教育、交通等领域都有着广泛的应用前景。' },
          defects: ''
        },
        {
          id: 1003, projectName: '目标检测标注项目', dataName: 'image_015.jpg', dataType: 'IMAGE',
          annotator: '李四', auditResult: 'PASSED', accuracy: 95, auditComment: '',
          submitTime: '2024-01-15 11:00:00', auditTime: '2024-01-15 11:40:00',
          previewUrl: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=400',
          annotationResult: {
            boxes: [
              { label: '猫', x: 80, y: 50, width: 280, height: 220 }
            ]
          },
          defects: ''
        }
      ]
    }
  },
  computed: {
    filteredRecords() {
      let list = [...this.recordList]
      if (this.searchForm.auditResult) {
        list = list.filter(item => item.auditResult === this.searchForm.auditResult)
      }
      return list
    }
  },
  methods: {
    getAuditResultLabel(result) {
      const map = {
        PASSED: '通过',
        REJECTED: '拒绝',
        NEED_REVIEW: '需复核'
      }
      return map[result] || result
    },
    getAuditResultType(result) {
      const map = {
        PASSED: 'success',
        REJECTED: 'danger',
        NEED_REVIEW: 'warning'
      }
      return map[result] || 'info'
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
      this.searchForm = { projectId: '', auditResult: '', dateRange: [] }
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
    margin-bottom: 10px;
  }

  .annotation-result {
    padding: 5px 0;
  }
}

::v-deep .el-table__row {
  cursor: pointer;

  &:hover > td {
    background-color: #f5f7fa !important;
  }
}
</style>
