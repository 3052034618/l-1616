<template>
  <div class="review-container">
    <div class="review-header">
      <div class="header-left">
        <el-button icon="el-icon-arrow-left" @click="goBack">返回</el-button>
        <span class="task-title">{{ currentTask ? currentTask.dataName : '未选择任务' }}</span>
        <el-tag v-if="currentTask" size="small" :type="currentTask.dataType === 'IMAGE' ? '' : 'warning'" style="margin-left: 10px;">
          {{ currentTask.dataType === 'IMAGE' ? '图片' : '文本' }}
        </el-tag>
      </div>
      <div class="header-right">
        <el-button type="primary" icon="el-icon-arrow-left" @click="prevTask">上一个</el-button>
        <el-button type="primary" icon="el-icon-arrow-right" @click="nextTask">下一个</el-button>
      </div>
    </div>

    <div class="review-body">
      <div class="sidebar">
        <el-card class="sidebar-card" shadow="never">
          <div slot="header" class="sidebar-header">
            <span>待审核任务</span>
            <el-tag size="mini" type="warning">{{ pendingTasks.length }} 个</el-tag>
          </div>
          <div class="task-list-sidebar">
            <div
              v-for="(task, index) in pendingTasks" :key="task.id"
              class="task-item"
              :class="{ active: currentTask && currentTask.id === task.id }"
              @click="selectTask(task)"
            >
              <div class="task-item-name">{{ task.dataName }}</div>
              <div class="task-item-meta">
                <el-avatar :size="18" style="background: #409EFF; margin-right: 4px;">
                  {{ task.annotator.charAt(0) }}
                </el-avatar>
                <span class="task-item-annotator">{{ task.annotator }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <div class="main-content">
        <el-card class="preview-card" shadow="never">
          <div slot="header" class="preview-header">
            <span>数据预览 + 标注结果</span>
            <span v-if="currentTask" class="preview-subtitle">{{ currentTask.projectName }}</span>
          </div>

          <div class="preview-content">
            <div v-if="!currentTask" style="width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;">
              <el-empty description="请从左侧列表选择一个审核任务" />
            </div>

            <div v-else-if="currentTask.dataType === 'IMAGE'" class="image-preview-wrapper">
              <div class="image-container" ref="imageContainer">
                <img
                  :src="currentTask.previewUrl"
                  class="preview-image"
                  draggable="false"
                />
                <div
                  v-for="(box, idx) in currentTask.annotationResult.boxes"
                  :key="idx"
                  class="bounding-box"
                  :style="{
                    left: box.x + 'px',
                    top: box.y + 'px',
                    width: box.width + 'px',
                    height: box.height + 'px',
                    borderColor: box.color
                  }"
                >
                  <span class="box-label" :style="{ background: box.color }">{{ box.label }}</span>
                </div>
                <div
                  v-if="currentTask.annotationResult.classification && currentTask.annotationType === 'CLASSIFICATION'"
                  class="classification-overlay"
                >
                  <el-tag size="medium" type="success" effect="dark">
                    <i class="el-icon-check"></i> 标注分类: {{ currentTask.annotationResult.classification }}
                  </el-tag>
                </div>
              </div>
            </div>

            <div v-else-if="currentTask.dataType === 'TEXT'" class="text-preview-wrapper">
              <div class="text-content">
                <div class="text-label">原始文本内容：</div>
                <div class="text-body">{{ currentTask.content }}</div>
              </div>
              <div class="annotation-result-block" v-if="currentTask.annotationResult.classification">
                <div style="font-weight: 500; margin-bottom: 8px; color: #606266;">标注结果：</div>
                <el-tag size="medium" type="primary">
                  <i class="el-icon-price-tag"></i> {{ currentTask.annotationResult.classification }}
                </el-tag>
              </div>
              <div class="annotation-result-block" v-if="currentTask.annotationResult.transcription">
                <div style="font-weight: 500; margin-bottom: 8px; color: #606266;">转写内容：</div>
                <div style="background: #ecf5ff; padding: 12px; border-radius: 4px; line-height: 1.8; color: #303133;">
                  {{ currentTask.annotationResult.transcription }}
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <div class="review-panel">
        <el-card class="panel-card" shadow="never">
          <div slot="header" class="panel-header">
            <span>审核操作</span>
          </div>

          <div v-if="currentTask">
            <div class="annotator-info">
              <div class="section-title">
                <i class="el-icon-user"></i>
                标注员信息
              </div>
              <div class="annotator-card">
                <el-avatar :size="48" style="background: #409EFF; margin-right: 12px;">
                  {{ currentTask.annotator.charAt(0) }}
                </el-avatar>
                <div class="annotator-detail">
                  <div class="annotator-name">{{ currentTask.annotator }}</div>
                  <div class="annotator-stats">
                    <span>历史准确率：</span>
                    <span :style="{ color: getAccuracyColor(currentTask.annotatorAccuracy), fontWeight: 600 }">
                      {{ currentTask.annotatorAccuracy }}%
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <el-divider />

            <div class="annotation-detail">
              <div class="section-title">
                <i class="el-icon-document"></i>
                标注结果详情
              </div>
              <el-descriptions :column="1" border size="small">
                <el-descriptions-item label="标注类型">{{ getAnnotationTypeLabel(currentTask.annotationType) }}</el-descriptions-item>
                <el-descriptions-item label="提交时间">{{ currentTask.submitTime }}</el-descriptions-item>
                <el-descriptions-item label="标注耗时">{{ currentTask.costTime }}</el-descriptions-item>
                <el-descriptions-item label="标签数量" v-if="currentTask.annotationResult.boxes">
                  {{ currentTask.annotationResult.boxes.length }} 个
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <el-divider />

            <div class="review-options">
              <div class="section-title">
                <i class="el-icon-s-check"></i>
                审核选项
              </div>
              <el-form :model="reviewForm" label-position="top">
                <el-form-item label="审核结果" required>
                  <el-radio-group v-model="reviewForm.result" class="result-radio-group">
                    <el-radio-button label="PASSED">
                      <i class="el-icon-circle-check" style="color: #67C23A;"></i> 通过
                    </el-radio-button>
                    <el-radio-button label="REJECTED">
                      <i class="el-icon-circle-close" style="color: #F56C6C;"></i> 拒绝
                    </el-radio-button>
                    <el-radio-button label="NEED_REVIEW">
                      <i class="el-icon-warning-outline" style="color: #E6A23C;"></i> 需复核
                    </el-radio-button>
                  </el-radio-group>
                </el-form-item>

                <el-form-item label="准确率评分" required>
                  <div class="slider-wrapper">
                    <el-slider
                      v-model="reviewForm.accuracy"
                      :min="0"
                      :max="100"
                      :step="5"
                      show-input
                      :marks="{ 0: '0', 50: '50', 100: '100' }"
                    />
                  </div>
                </el-form-item>

                <el-form-item label="审核意见" :required="reviewForm.result === 'REJECTED'">
                  <el-input
                    type="textarea"
                    v-model="reviewForm.comment"
                    :rows="4"
                    :placeholder="reviewForm.result === 'REJECTED' ? '请详细描述标注存在的问题和修改建议（必填）' : '请输入审核意见（选填）'"
                  />
                </el-form-item>

                <el-form-item label="缺陷描述（JSON格式，支持多个缺陷点）">
                  <el-input
                    type="textarea"
                    v-model="reviewForm.defects"
                    :rows="5"
                    placeholder='例如: [{"type": "标签错误", "description": "猫被错误标注为狗", "position": "左上区域"}, {"type": "漏标", "description": "右下角有一个物体未标注"}]'
                  />
                  <div class="json-hint">
                    <el-button type="text" size="mini" @click="addDefectPreset">+ 添加示例缺陷</el-button>
                    <el-button type="text" size="mini" @click="validateDefectsJson">校验JSON格式</el-button>
                  </div>
                </el-form-item>
              </el-form>
            </div>
          </div>

          <div v-else class="empty-panel">
            <el-empty description="请选择任务开始审核" />
          </div>
        </el-card>
      </div>
    </div>

    <div class="review-footer">
      <div class="footer-left">
        <span v-if="currentTask" style="font-size: 14px; color: #606266;">
          当前进度：{{ currentIndex + 1 }} / {{ pendingTasks.length }}
        </span>
      </div>
      <div class="footer-right">
        <el-button type="primary" icon="el-icon-arrow-left" @click="prevTask">上一个</el-button>
        <el-button type="success" icon="el-icon-check" @click="handleSubmit">提交审核</el-button>
        <el-button type="primary" icon="el-icon-arrow-right" @click="nextTask">下一个</el-button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AuditorReview',
  data() {
    return {
      currentTask: null,
      currentIndex: 0,
      reviewForm: {
        result: 'PASSED',
        accuracy: 95,
        comment: '',
        defects: ''
      },
      pendingTasks: [
        {
          id: 1001,
          dataName: 'image_001.jpg',
          projectName: '图像分类标注项目',
          dataType: 'IMAGE',
          annotationType: 'CLASSIFICATION',
          previewUrl: 'https://images.unsplash.com/photo-1543466835-00a7907e9421?w=800',
          content: '',
          annotator: '张三',
          annotatorAccuracy: 94.5,
          submitTime: '2024-01-15 10:30:00',
          costTime: '2分15秒',
          annotationResult: {
            classification: 'cat',
            boxes: []
          }
        },
        {
          id: 1002,
          dataName: 'image_002.jpg',
          projectName: '图像分类标注项目',
          dataType: 'IMAGE',
          annotationType: 'CLASSIFICATION',
          previewUrl: 'https://images.unsplash.com/photo-1518791841217-8f162f1e1131?w=800',
          content: '',
          annotator: '张三',
          annotatorAccuracy: 94.5,
          submitTime: '2024-01-15 10:35:00',
          costTime: '1分58秒',
          annotationResult: {
            classification: 'dog',
            boxes: []
          }
        },
        {
          id: 1003,
          dataName: 'image_015.jpg',
          projectName: '目标检测标注项目',
          dataType: 'IMAGE',
          annotationType: 'BOUNDING_BOX',
          previewUrl: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=800',
          content: '',
          annotator: '李四',
          annotatorAccuracy: 91.2,
          submitTime: '2024-01-15 11:00:00',
          costTime: '6分42秒',
          annotationResult: {
            boxes: [
              { label: '猫', x: 80, y: 50, width: 280, height: 220, color: '#409EFF' }
            ]
          }
        },
        {
          id: 2001,
          dataName: 'text_001.txt',
          projectName: '情感分析文本标注',
          dataType: 'TEXT',
          annotationType: 'CLASSIFICATION',
          previewUrl: '',
          content: '这家餐厅的服务态度非常好，菜品也很美味，环境优雅，是一次非常愉快的用餐体验，下次还会再来的！强烈推荐给大家！',
          annotator: '王五',
          annotatorAccuracy: 96.8,
          submitTime: '2024-01-15 14:00:00',
          costTime: '1分20秒',
          annotationResult: {
            classification: '正面情感'
          }
        },
        {
          id: 2002,
          dataName: 'text_002.txt',
          projectName: '情感分析文本标注',
          dataType: 'TEXT',
          annotationType: 'CLASSIFICATION',
          previewUrl: '',
          content: '这个产品质量很差，完全不符合预期，用了两天就坏了，售后服务也很糟糕，我非常失望，不建议大家购买。',
          annotator: '王五',
          annotatorAccuracy: 96.8,
          submitTime: '2024-01-15 14:10:00',
          costTime: '1分45秒',
          annotationResult: {
            classification: '负面情感'
          }
        },
        {
          id: 3001,
          dataName: 'text_010.txt',
          projectName: '文本转写标注项目',
          dataType: 'TEXT',
          annotationType: 'TEXT_TRANSCRIPTION',
          previewUrl: '',
          content: '今天天气真的很好，阳光明媚，微风拂面，是一个适合外出散步的好日子。',
          annotator: '李四',
          annotatorAccuracy: 91.2,
          submitTime: '2024-01-15 15:00:00',
          costTime: '3分10秒',
          annotationResult: {
            transcription: '今天天气真的很好，阳光明媚，微风拂面，是一个适合外出散步的好日子。'
          }
        }
      ]
    }
  },
  computed: {
    currentTaskId() {
      return this.$route.query.id
    }
  },
  mounted() {
    if (this.currentTaskId) {
      const idx = this.pendingTasks.findIndex(t => t.id === Number(this.currentTaskId))
      if (idx !== -1) {
        this.selectTask(this.pendingTasks[idx], idx)
      } else if (this.pendingTasks.length > 0) {
        this.selectTask(this.pendingTasks[0], 0)
      }
    } else if (this.pendingTasks.length > 0) {
      this.selectTask(this.pendingTasks[0], 0)
    }
  },
  methods: {
    getAnnotationTypeLabel(type) {
      const map = {
        CLASSIFICATION: '分类标注',
        BOUNDING_BOX: '边界框标注',
        TEXT_TRANSCRIPTION: '文本转写'
      }
      return map[type] || type
    },
    getAccuracyColor(accuracy) {
      if (accuracy >= 90) return '#67C23A'
      if (accuracy >= 70) return '#E6A23C'
      return '#F56C6C'
    },
    selectTask(task, index) {
      this.currentTask = task
      this.currentIndex = index !== undefined ? index : this.pendingTasks.findIndex(t => t.id === task.id)
      this.reviewForm = {
        result: 'PASSED',
        accuracy: 95,
        comment: '',
        defects: ''
      }
      this.$router.replace({ query: { id: task.id } })
    },
    goBack() {
      this.$router.back()
    },
    prevTask() {
      if (this.currentIndex > 0) {
        this.selectTask(this.pendingTasks[this.currentIndex - 1], this.currentIndex - 1)
      } else {
        this.$message.warning('已经是第一个任务了')
      }
    },
    nextTask() {
      if (this.currentIndex < this.pendingTasks.length - 1) {
        this.selectTask(this.pendingTasks[this.currentIndex + 1], this.currentIndex + 1)
      } else {
        this.$message.warning('已经是最后一个任务了')
      }
    },
    addDefectPreset() {
      const preset = '[\n  {\n    "type": "标签错误",\n    "description": "标签类别判断错误",\n    "position": "目标区域"\n  },\n  {\n    "type": "漏标",\n    "description": "存在未标注的目标",\n    "position": "图片右下角"\n  }\n]'
      this.reviewForm.defects = preset
    },
    validateDefectsJson() {
      if (!this.reviewForm.defects.trim()) {
        this.$message.info('未输入缺陷描述')
        return
      }
      try {
        JSON.parse(this.reviewForm.defects)
        this.$message.success('JSON格式正确')
      } catch (e) {
        this.$message.error('JSON格式错误：' + e.message)
      }
    },
    validateReview() {
      if (!this.currentTask) {
        this.$message.warning('请选择任务')
        return false
      }
      if (this.reviewForm.result === 'REJECTED' && !this.reviewForm.comment.trim()) {
        this.$message.warning('拒绝时必须填写审核意见')
        return false
      }
      return true
    },
    handleSubmit() {
      if (!this.validateReview()) return
      const resultMap = {
        PASSED: '通过',
        REJECTED: '拒绝',
        NEED_REVIEW: '需复核'
      }
      this.$confirm(`确定将该任务审核为「${resultMap[this.reviewForm.result]}」吗？`, '审核确认', {
        confirmButtonText: '确定提交',
        cancelButtonText: '取消',
        type: this.reviewForm.result === 'PASSED' ? 'success' : (this.reviewForm.result === 'REJECTED' ? 'warning' : 'info')
      }).then(() => {
        this.$message.success('审核提交成功')
        this.pendingTasks.splice(this.currentIndex, 1)
        if (this.pendingTasks.length > 0) {
          const nextIndex = Math.min(this.currentIndex, this.pendingTasks.length - 1)
          this.selectTask(this.pendingTasks[nextIndex], nextIndex)
        } else {
          this.currentTask = null
          this.currentIndex = 0
        }
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.review-container {
  height: calc(100vh - 60px);
  display: flex;
  flex-direction: column;
  background: #f0f2f5;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  flex-shrink: 0;

  .header-left {
    display: flex;
    align-items: center;

    .task-title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-left: 12px;
    }
  }

  .header-right {
    display: flex;
    gap: 8px;
  }
}

.review-body {
  flex: 1;
  display: flex;
  padding: 15px;
  gap: 15px;
  overflow: hidden;
  min-height: 0;
}

.sidebar {
  width: 220px;
  flex-shrink: 0;
  overflow-y: auto;

  .sidebar-card {
    height: 100%;
    display: flex;
    flex-direction: column;

    .sidebar-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .task-list-sidebar {
    flex: 1;
    overflow-y: auto;
    margin: 0 -15px;
  }

  .task-item {
    padding: 10px 15px;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    transition: all 0.2s;

    &:hover {
      background: #f5f7fa;
    }

    &.active {
      background: #ecf5ff;
      border-left: 3px solid #409EFF;
    }

    .task-item-name {
      font-size: 14px;
      color: #303133;
      margin-bottom: 6px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .task-item-meta {
      display: flex;
      align-items: center;

      .task-item-annotator {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}

.main-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;

  .preview-card {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;

    .preview-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .preview-subtitle {
        font-size: 13px;
        color: #909399;
      }
    }
  }

  .preview-content {
    flex: 1;
    min-height: 0;
    overflow: auto;
  }
}

.review-panel {
  width: 420px;
  flex-shrink: 0;
  overflow-y: auto;

  .panel-card {
    height: 100%;

    .panel-header {
      font-weight: 500;
    }
  }

  .section-title {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
    margin-bottom: 12px;

    i {
      color: #409EFF;
      margin-right: 6px;
    }
  }

  .annotator-card {
    display: flex;
    align-items: center;
    padding: 12px;
    background: #f5f7fa;
    border-radius: 6px;

    .annotator-name {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 4px;
    }

    .annotator-stats {
      font-size: 13px;
      color: #606266;
    }
  }

  .result-radio-group {
    display: flex;
    width: 100%;

    ::v-deep .el-radio-button__inner {
      flex: 1;
      text-align: center;
    }
  }

  .slider-wrapper {
    padding: 0 10px;
  }

  .json-hint {
    display: flex;
    gap: 10px;
    margin-top: 5px;
  }

  .empty-panel {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 400px;
  }
}

.review-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 20px;
  background: #fff;
  border-top: 1px solid #ebeef5;
  flex-shrink: 0;

  .footer-right {
    display: flex;
    gap: 8px;
  }
}

.image-preview-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.image-container {
  position: relative;
  display: inline-block;
  user-select: none;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
  max-width: 100%;
}

.preview-image {
  display: block;
  max-width: 100%;
  max-height: 450px;
  pointer-events: none;
}

.bounding-box {
  position: absolute;
  border: 2px solid #409EFF;
  box-sizing: border-box;

  .box-label {
    position: absolute;
    top: -22px;
    left: -2px;
    padding: 2px 8px;
    color: #fff;
    font-size: 12px;
    border-radius: 3px 3px 0 0;
    white-space: nowrap;
  }
}

.classification-overlay {
  position: absolute;
  top: 12px;
  right: 12px;
}

.text-preview-wrapper {
  padding: 20px;
}

.text-content {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 6px;
  border: 1px solid #ebeef5;

  .text-label {
    font-size: 13px;
    color: #909399;
    margin-bottom: 10px;
  }

  .text-body {
    font-size: 16px;
    line-height: 1.8;
    color: #303133;
  }
}

.annotation-result-block {
  margin-top: 20px;
  padding: 15px;
  background: #f0f9eb;
  border-radius: 6px;
  border: 1px solid #e1f3d8;
}
</style>
