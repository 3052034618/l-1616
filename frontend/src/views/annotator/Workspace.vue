<template>
  <div class="workspace-container">
    <div class="workspace-header">
      <div class="header-left">
        <el-button icon="el-icon-arrow-left" @click="goBack">返回</el-button>
        <span class="task-title">{{ currentTask ? currentTask.dataName : '未选择任务' }}</span>
        <el-tag v-if="currentTask" size="small" :type="currentTask.annotationType === 'CLASSIFICATION' ? '' : 'warning'" style="margin-left: 10px;">
          {{ currentTask.annotationType === 'CLASSIFICATION' ? '分类标注' : (currentTask.annotationType === 'BOUNDING_BOX' ? '边界框' : (currentTask.annotationType === 'TEXT_TRANSCRIPTION' ? '文本转写' : '情感分析')) }}
        </el-tag>
      </div>
      <div class="header-right">
        <div class="timer-box">
          <i class="el-icon-time"></i>
          <span>当前标注耗时：{{ formatTime(currentTimer) }}</span>
        </div>
      </div>
    </div>

    <div class="workspace-body">
      <div class="sidebar">
        <el-card class="sidebar-card" shadow="never">
          <div slot="header" class="sidebar-header">
            <span>我的进行中任务</span>
            <el-tag size="mini" type="info">{{ inProgressTasks.length }} 个</el-tag>
          </div>
          <div class="task-list-sidebar">
            <div
              v-for="(task, index) in inProgressTasks" :key="task.id"
              class="task-item"
              :class="{ active: currentTask && currentTask.id === task.id }"
              @click="selectTask(task)"
            >
              <div class="task-item-name">{{ task.dataName }}</div>
              <div class="task-item-meta">
                <el-tag size="mini" :type="task.dataType === 'IMAGE' ? '' : 'warning'">
                  {{ task.dataType === 'IMAGE' ? '图片' : '文本' }}
                </el-tag>
                <span class="task-item-time">{{ formatTaskTime(task) }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <div class="main-content">
        <el-card class="preview-card" shadow="never">
          <div slot="header" class="preview-header">
            <span>数据预览</span>
            <span v-if="currentTask" class="preview-subtitle">{{ currentTask.projectName }}</span>
          </div>

          <div class="preview-content">
            <div v-if="!currentTask" style="width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;">
              <el-empty description="请从左侧列表选择一个标注任务" />
            </div>

            <div v-else-if="currentTask.dataType === 'IMAGE'" class="image-preview-wrapper">
              <div
                class="image-container"
                ref="imageContainer"
                @mousedown="handleMouseDown"
                @mousemove="handleMouseMove"
                @mouseup="handleMouseUp"
                @mouseleave="handleMouseUp"
              >
                <img
                  v-if="currentTask"
                  :src="currentTask.previewUrl"
                  class="preview-image"
                  draggable="false"
                />
                <div
                  v-for="(box, idx) in boundingBoxes"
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
                  <i class="el-icon-close box-close" @click.stop="deleteBox(idx)"></i>
                </div>
                <div
                  v-if="drawingBox"
                  class="bounding-box drawing"
                  :style="{
                    left: drawingBox.x + 'px',
                    top: drawingBox.y + 'px',
                    width: drawingBox.width + 'px',
                    height: drawingBox.height + 'px'
                  }"
                ></div>
              </div>

              <div v-if="currentTask.annotationType === 'CLASSIFICATION'" class="classification-tips">
                <div style="font-size: 14px; color: #606266;">点击下方标签进行分类标注</div>
              </div>
            </div>

            <div v-else-if="currentTask.dataType === 'TEXT'" class="text-preview-wrapper">
              <div class="text-content">
                <div class="text-label">原始文本内容：</div>
                <div class="text-body">{{ currentTask.content }}</div>
              </div>
              <div v-if="currentTask.annotationType === 'CLASSIFICATION'" class="classification-tips">
                <div style="font-size: 14px; color: #606266;">选择下方标签进行文本分类标注</div>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <div class="annotation-panel">
        <el-card class="panel-card" shadow="never">
          <div slot="header" class="panel-header">
            <span>标注操作</span>
          </div>

          <el-form label-position="top" v-if="currentTask">
            <div class="spec-section">
              <div class="section-title">
              <i class="el-icon-document"></i>
              标注规范
              </div>
              <div class="spec-content">{{ currentTask.spec || '请按照项目要求进行准确标注，确保标注质量，如有疑问请联系管理员。' }}</div>
            </div>

            <el-divider />

            <div class="labels-section">
              <div class="section-title">
              <i class="el-icon-price-tag"></i>
              推荐标签
              </div>
              <div class="recommend-tags">
                <el-tag
                  v-for="tag in currentTask.recommendTags"
                  :key="tag.value"
                  size="small"
                  style="margin: 3px;"
                  effect="plain"
                >
                  {{ tag.label }}
                </el-tag>
              </div>
            </div>

            <el-divider />

            <template v-if="currentTask.annotationType === 'CLASSIFICATION'">
              <div class="section-title">
                <i class="el-icon-s-check"></i>
                分类标注
              </div>
              <el-form-item label="请选择分类标签" required>
                <div class="classification-buttons">
                  <el-button
                    v-for="tag in currentTask.classificationTags"
                    :key="tag.value"
                    :type="selectedClassification === tag.value ? 'primary' : 'default'"
                    size="medium"
                    @click="selectClassification(tag.value)"
                  >
                    {{ tag.label }}
                  </el-button>
                </div>
              </el-form-item>
            </template>

            <template v-else-if="currentTask.annotationType === 'BOUNDING_BOX'">
              <div class="section-title">
                <i class="el-icon-crop"></i>
                边界框标注
              </div>
              <el-form-item label="选择标签后在图片上拖动鼠标画框" required>
                <el-select v-model="selectedBoxLabel" placeholder="请选择框标签" style="width: 100%; margin-bottom: 10px;">
                  <el-option
                    v-for="tag in currentTask.boxLabels"
                    :key="tag.value"
                    :label="tag.label"
                    :value="tag.value"
                  />
                </el-select>
                <div class="drawing-tip" v-if="!selectedBoxLabel">
                  <el-alert
                    title="请先选择一个标签，然后在图片上拖动鼠标绘制边界框"
                    type="info"
                    :closable="false"
                    show-icon
                  />
                </div>
              </el-form-item>
              <el-form-item label="已绘制的框" v-if="boundingBoxes.length > 0">
                <div class="boxes-list">
                  <div v-for="(box, idx) in boundingBoxes" :key="idx" class="box-list-item">
                    <span class="box-list-label" :style="{ background: box.color }">{{ box.label }}</span>
                    <span class="box-list-size">{{ Math.round(box.width) }} x {{ Math.round(box.height) }}</span>
                    <el-button type="text" icon="el-icon-close" @click="deleteBox(idx)">删除</el-button>
                  </div>
                </div>
              </el-form-item>
              <el-form-item v-if="boundingBoxes.length === 0">
                <el-empty description="暂无绘制的边界框" :image-size="60" />
              </el-form-item>
            </template>

            <template v-else-if="currentTask.annotationType === 'TEXT_TRANSCRIPTION'">
              <div class="section-title">
                <i class="el-icon-edit"></i>
                文本转写
              </div>
              <el-form-item label="请输入转写文本" required>
                <el-input
                  type="textarea"
                  v-model="transcriptionText"
                  :rows="8"
                  placeholder="请将图片或音频中的文字内容准确转写..."
                  resize="none"
                />
              </el-form-item>
            </template>
          </el-form>

          <div v-else class="empty-panel">
            <el-empty description="请选择任务开始标注" />
          </div>
        </el-card>
      </div>
    </div>

    <div class="workspace-footer">
      <div class="footer-left">
        <el-tag type="info" size="small">
          <i class="el-icon-keyboard"></i> 快捷键提示
        </el-tag>
        <span class="shortcut-item"><kbd>Ctrl</kbd>+<kbd>S</kbd> 保存草稿</span>
        <span class="shortcut-item"><kbd>Ctrl</kbd>+<kbd>Enter</kbd> 提交标注</span>
        <span class="shortcut-item"><kbd>←</kbd> 上一任务</span>
        <span class="shortcut-item"><kbd>→</kbd> 下一任务</span>
      </div>
      <div class="footer-right">
        <el-button icon="el-icon-s-order" @click="handleSaveDraft">保存草稿</el-button>
        <el-button type="primary" icon="el-icon-check" @click="handleSubmit">提交标注</el-button>
      </div>
    </div>
  </div>
</template>

<script>
const BOX_COLORS = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#9b59b6']

export default {
  name: 'AnnotatorWorkspace',
  data() {
    return {
      currentTaskId: null,
      currentTask: null,
      currentTimer: 0,
      timerInterval: null,
      selectedClassification: '',
      selectedBoxLabel: '',
      boundingBoxes: [],
      transcriptionText: '',
      drawing: false,
      drawingBox: null,
      startX: 0,
      startY: 0,
      inProgressTasks: [
        {
          id: 1003,
          dataName: 'image_015.jpg',
          projectName: '目标检测标注项目',
          dataType: 'IMAGE',
          annotationType: 'BOUNDING_BOX',
          previewUrl: 'https://images.unsplash.com/photo-1543466835-00a7907e9421?w=800',
          content: '',
          spec: '请准确标注图片中的所有物体，使用对应标签标注，确保框选准确，包含物体边界。',
          recommendTags: [
            { label: '汽车', value: 'car' },
            { label: '行人', value: 'person' },
            { label: '动物', value: 'animal' }
          ],
          boxLabels: [
            { label: '汽车', value: 'car' },
            { label: '行人', value: 'person' },
            { label: '交通标志', value: 'traffic_sign' },
            { label: '动物', value: 'animal' }
          ]
        },
        {
          id: 1004,
          dataName: 'image_016.jpg',
          projectName: '目标检测标注项目',
          dataType: 'IMAGE',
          annotationType: 'BOUNDING_BOX',
          previewUrl: 'https://images.unsplash.com/photo-1518791841217-8f162f1e1131?w=800',
          content: '',
          spec: '请准确标注图片中的所有物体，使用对应标签标注。',
          recommendTags: [
            { label: '猫', value: 'cat' },
            { label: '狗', value: 'dog' }
          ],
          boxLabels: [
            { label: '猫', value: 'cat' },
            { label: '狗', value: 'dog' },
            { label: '其他动物', value: 'other' }
          ]
        },
        {
          id: 2001,
          dataName: 'text_020.txt',
          projectName: '情感分析文本标注',
          dataType: 'TEXT',
          annotationType: 'CLASSIFICATION',
          previewUrl: '',
          content: '这家餐厅的服务态度非常好，菜品也很美味，环境优雅，是一次非常愉快的用餐体验，下次还会再来的！强烈推荐给大家！',
          spec: '请根据文本内容判断情感倾向。',
          recommendTags: [
            { label: '正面', value: 'positive' },
            { label: '负面', value: 'negative' },
            { label: '中性', value: 'neutral' }
          ],
          classificationTags: [
            { label: '正面情感', value: 'positive' },
            { label: '负面情感', value: 'negative' },
            { label: '中性情感', value: 'neutral' }
          ]
        },
        {
          id: 3001,
          dataName: 'image_050.jpg',
          projectName: '图像分类标注项目',
          dataType: 'IMAGE',
          annotationType: 'CLASSIFICATION',
          previewUrl: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=800',
          content: '',
          spec: '请判断图片中的动物类别。',
          recommendTags: [
            { label: '猫', value: 'cat' },
            { label: '狗', value: 'dog' },
            { label: '鸟', value: 'bird' }
          ],
          classificationTags: [
            { label: '猫', value: 'cat' },
            { label: '狗', value: 'dog' },
            { label: '鸟', value: 'bird' },
            { label: '其他', value: 'other' }
          ]
        }
      ]
    }
  },
  mounted() {
    this.currentTaskId = this.$route.query.id
    if (this.currentTaskId) {
      const task = this.inProgressTasks.find(t => t.id === Number(this.currentTaskId))
      if (task) {
        this.selectTask(task)
      } else if (this.inProgressTasks.length > 0) {
        this.selectTask(this.inProgressTasks[0])
      }
    } else if (this.inProgressTasks.length > 0) {
      this.selectTask(this.inProgressTasks[0])
    }
    this.startTimer()
    this.bindKeyboardShortcuts()
  },
  beforeDestroy() {
    this.stopTimer()
    this.unbindKeyboardShortcuts()
  },
  methods: {
    formatTime(seconds) {
      const h = Math.floor(seconds / 3600)
      const m = Math.floor((seconds % 3600) / 60)
      const s = seconds % 60
      return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
    },
    formatTaskTime(task) {
      return '已分配'
    },
    startTimer() {
      this.timerInterval = setInterval(() => {
        this.currentTimer++
      }, 1000)
    },
    stopTimer() {
      if (this.timerInterval) {
        clearInterval(this.timerInterval)
        this.timerInterval = null
      }
    },
    bindKeyboardShortcuts() {
      document.addEventListener('keydown', this.handleKeydown)
    },
    unbindKeyboardShortcuts() {
      document.removeEventListener('keydown', this.handleKeydown)
    },
    handleKeydown(e) {
      if (e.ctrlKey && e.key === 's') {
        e.preventDefault()
        this.handleSaveDraft()
      }
      if (e.ctrlKey && e.key === 'Enter') {
        e.preventDefault()
        this.handleSubmit()
      }
      if (e.key === 'ArrowLeft') {
        this.prevTask()
      }
      if (e.key === 'ArrowRight') {
        this.nextTask()
      }
    },
    selectTask(task) {
      this.currentTask = task
      this.currentTimer = 0
      this.selectedClassification = ''
      this.selectedBoxLabel = ''
      this.boundingBoxes = []
      this.transcriptionText = ''
      this.$router.replace({ query: { id: task.id } })
    },
    goBack() {
      this.$router.back()
    },
    prevTask() {
      if (!this.currentTask) return
      const idx = this.inProgressTasks.findIndex(t => t.id === this.currentTask.id)
      if (idx > 0) {
        this.selectTask(this.inProgressTasks[idx - 1])
      } else {
        this.$message.warning('已经是第一个任务了')
      }
    },
    nextTask() {
      if (!this.currentTask) return
      const idx = this.inProgressTasks.findIndex(t => t.id === this.currentTask.id)
      if (idx < this.inProgressTasks.length - 1) {
        this.selectTask(this.inProgressTasks[idx + 1])
      } else {
        this.$message.warning('已经是最后一个任务了')
      }
    },
    selectClassification(value) {
      this.selectedClassification = value
    },
    getBoxColor(label) {
      const idx = this.currentTask.boxLabels.findIndex(t => t.value === label)
      return BOX_COLORS[idx % BOX_COLORS.length] || '#409EFF'
    },
    handleMouseDown(e) {
      if (!this.currentTask || this.currentTask.annotationType !== 'BOUNDING_BOX') return
      if (!this.selectedBoxLabel) {
        this.$message.warning('请先选择一个标签')
        return
      }
      const container = this.$refs.imageContainer
      if (!container) return
      const rect = container.getBoundingClientRect()
      this.drawing = true
      this.startX = e.clientX - rect.left
      this.startY = e.clientY - rect.top
      this.drawingBox = {
        x: this.startX,
        y: this.startY,
        width: 0,
        height: 0
      }
    },
    handleMouseMove(e) {
      if (!this.drawing && this.$refs.imageContainer) {
        const container = this.$refs.imageContainer
        const rect = container.getBoundingClientRect()
        const currentX = e.clientX - rect.left
        const currentY = e.clientY - rect.top
        this.drawingBox.width = Math.abs(currentX - this.startX)
        this.drawingBox.height = Math.abs(currentY - this.startY)
        this.drawingBox.x = Math.min(currentX, this.startX)
        this.drawingBox.y = Math.min(currentY, this.startY)
      }
    },
    handleMouseUp() {
      if (this.drawing && this.drawingBox && this.drawingBox.width > 10 && this.drawingBox.height > 10) {
        const labelInfo = this.currentTask.boxLabels.find(t => t.value === this.selectedBoxLabel)
        this.boundingBoxes.push({
          ...this.drawingBox,
          label: labelInfo ? labelInfo.label : this.selectedBoxLabel,
          labelValue: this.selectedBoxLabel,
          color: this.getBoxColor(this.selectedBoxLabel)
        })
      }
      this.drawing = false
      this.drawingBox = null
    },
    deleteBox(index) {
      this.boundingBoxes.splice(index, 1)
    },
    validateAnnotation() {
      if (!this.currentTask) {
        this.$message.warning('请选择任务')
        return false
      }
      if (this.currentTask.annotationType === 'CLASSIFICATION' && !this.selectedClassification) {
        this.$message.warning('请选择分类标签')
        return false
      }
      if (this.currentTask.annotationType === 'BOUNDING_BOX' && this.boundingBoxes.length === 0) {
        this.$message.warning('请至少绘制一个边界框')
        return false
      }
      if (this.currentTask.annotationType === 'TEXT_TRANSCRIPTION' && !this.transcriptionText.trim()) {
        this.$message.warning('请输入转写文本')
        return false
      }
      return true
    },
    handleSaveDraft() {
      this.$message.success('草稿保存成功')
    },
    handleSubmit() {
      if (!this.validateAnnotation()) return
      this.$confirm('确定提交该标注结果进行审核吗？提交后将无法修改。', '提交确认', {
        confirmButtonText: '确定提交',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message.success('标注提交成功，等待审核')
        const idx = this.inProgressTasks.findIndex(t => t.id === this.currentTask.id)
        if (idx !== -1) {
          this.inProgressTasks.splice(idx, 1)
        }
        if (this.inProgressTasks.length > 0) {
          this.selectTask(this.inProgressTasks[0])
        } else {
          this.currentTask = null
        }
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.workspace-container {
  height: calc(100vh - 60px);
  display: flex;
  flex-direction: column;
  background: #f0f2f5;
}

.workspace-header {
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

  .timer-box {
    font-size: 14px;
    color: #606266;
    background: #ecf5ff;
    padding: 6px 14px;
    border-radius: 4px;

    i {
      color: #409EFF;
      margin-right: 6px;
    }
  }
}

.workspace-body {
  flex: 1;
  display: flex;
  padding: 15px;
  gap: 15px;
  overflow: hidden;
  min-height: 0;
}

.sidebar {
  width: 240px;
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
      justify-content: space-between;
      align-items: center;

      .task-item-time {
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

.annotation-panel {
  width: 380px;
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
    margin-bottom: 10px;

    i {
      color: #409EFF;
      margin-right: 6px;
    }
  }

  .spec-section {
    .spec-content {
      font-size: 13px;
      color: #606266;
      background: #f5f7fa;
      padding: 10px 12px;
      border-radius: 4px;
      line-height: 1.6;
    }
  }

  .labels-section {
    .recommend-tags {
      display: flex;
      flex-wrap: wrap;
    }
  }

  .classification-buttons {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }

  .boxes-list {
    max-height: 200px;
    overflow-y: auto;

    .box-list-item {
      display: flex;
      align-items: center;
      padding: 8px 0;
      border-bottom: 1px solid #f0f0f0;

      &:last-child {
        border-bottom: none;
      }

      .box-list-label {
        padding: 2px 8px;
        color: #fff;
        border-radius: 3px;
        font-size: 12px;
        margin-right: 10px;
      }

      .box-list-size {
        flex: 1;
        font-size: 12px;
        color: #909399;
      }
    }
  }

  .empty-panel {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 300px;
  }
}

.workspace-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 20px;
  background: #fff;
  border-top: 1px solid #ebeef5;
  flex-shrink: 0;

  .footer-left {
    display: flex;
    align-items: center;
    gap: 15px;

    .shortcut-item {
      font-size: 13px;
      color: #606266;

      kbd {
        display: inline-block;
        padding: 2px 6px;
        background: #f5f7fa;
        border: 1px solid #dcdfe6;
        border-radius: 3px;
        font-family: monospace;
        font-size: 12px;
      }
    }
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
  cursor: crosshair;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
  max-width: 100%;
}

.preview-image {
  display: block;
  max-width: 100%;
  max-height: 500px;
  pointer-events: none;
}

.bounding-box {
  position: absolute;
  border: 2px solid #409EFF;
  box-sizing: border-box;

  &.drawing {
    border-style: dashed;
    background: rgba(64, 158, 255, 0.1);
  }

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

  .box-close {
    position: absolute;
    top: -2px;
    right: -2px;
    width: 18px;
    height: 18px;
    background: #F56C6C;
    color: #fff;
    font-size: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    border-radius: 0 0 0 4px;

    &:hover {
      background: #f78989;
    }
  }
}

.classification-tips {
  margin-top: 15px;
  padding: 10px 16px;
  background: #f0f9eb;
  border-radius: 4px;
  width: 100%;
  box-sizing: border-box;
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
</style>
