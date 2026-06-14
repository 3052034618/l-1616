<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">待审核任务</h3>
    </div>

    <el-tabs v-model="activeTab" type="card" class="task-tabs">
      <el-tab-pane label="全部" name="ALL">
        <span class="tab-count">({{ getCountByStatus('ALL') }})</span>
      </el-tab-pane>
      <el-tab-pane label="待审核" name="SUBMITTED">
        <span class="tab-count">({{ getCountByStatus('SUBMITTED') }})</span>
      </el-tab-pane>
      <el-tab-pane label="审核中" name="IN_REVIEW">
        <span class="tab-count">({{ getCountByStatus('IN_REVIEW') }})</span>
      </el-tab-pane>
      <el-tab-pane label="已完成" name="COMPLETED">
        <span class="tab-count">({{ getCountByStatus('COMPLETED') }})</span>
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
        <el-form-item label="标注员">
          <el-select v-model="searchForm.annotatorId" placeholder="全部标注员" clearable style="width: 150px;">
            <el-option label="张三" :value="1" />
            <el-option label="李四" :value="2" />
            <el-option label="王五" :value="3" />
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
      <el-table-column prop="annotator" label="标注员" width="110">
        <template slot-scope="scope">
          <div style="display: flex; align-items: center;">
            <el-avatar :size="24" style="margin-right: 6px; background: #409EFF;">
              {{ scope.row.annotator.charAt(0) }}
            </el-avatar>
            <span>{{ scope.row.annotator }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="submitTime" label="提交时间" width="170" />
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="scope">
          <template v-if="scope.row.status === 'SUBMITTED' || scope.row.status === 'IN_REVIEW'">
            <el-button size="mini" type="primary" icon="el-icon-view" @click="handleReview(scope.row)">
              开始审核
            </el-button>
          </template>
          <el-button size="mini" type="text" icon="el-icon-document" @click="handleViewResult(scope.row)">
            查看标注结果
          </el-button>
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
  </div>
</template>

<script>
export default {
  name: 'AuditorTaskList',
  data() {
    return {
      activeTab: 'ALL',
      searchForm: {
        projectId: '',
        annotatorId: ''
      },
      pageSize: 10,
      total: 12,
      taskList: [
        { id: 1001, projectName: '图像分类标注项目', dataName: 'image_001.jpg', dataType: 'IMAGE', annotator: '张三', status: 'SUBMITTED', submitTime: '2024-01-15 10:30:00' },
        { id: 1002, projectName: '图像分类标注项目', dataName: 'image_002.jpg', dataType: 'IMAGE', annotator: '张三', status: 'SUBMITTED', submitTime: '2024-01-15 10:35:00' },
        { id: 1003, projectName: '目标检测标注项目', dataName: 'image_015.jpg', dataType: 'IMAGE', annotator: '李四', status: 'IN_REVIEW', submitTime: '2024-01-15 11:00:00' },
        { id: 1004, projectName: '目标检测标注项目', dataName: 'image_016.jpg', dataType: 'IMAGE', annotator: '李四', status: 'SUBMITTED', submitTime: '2024-01-15 11:05:00' },
        { id: 2001, projectName: '情感分析文本标注', dataName: 'text_001.txt', dataType: 'TEXT', annotator: '王五', status: 'SUBMITTED', submitTime: '2024-01-15 14:00:00' },
        { id: 2002, projectName: '情感分析文本标注', dataName: 'text_002.txt', dataType: 'TEXT', annotator: '王五', status: 'SUBMITTED', submitTime: '2024-01-15 14:10:00' },
        { id: 2003, projectName: '情感分析文本标注', dataName: 'text_003.txt', dataType: 'TEXT', annotator: '张三', status: 'SUBMITTED', submitTime: '2024-01-15 14:20:00' },
        { id: 3001, projectName: '文本转写标注项目', dataName: 'text_010.txt', dataType: 'TEXT', annotator: '李四', status: 'COMPLETED', submitTime: '2024-01-14 16:00:00' },
        { id: 3002, projectName: '文本转写标注项目', dataName: 'text_011.txt', dataType: 'TEXT', annotator: '李四', status: 'COMPLETED', submitTime: '2024-01-14 16:10:00' },
        { id: 1007, projectName: '图像分类标注项目', dataName: 'image_005.jpg', dataType: 'IMAGE', annotator: '张三', status: 'COMPLETED', submitTime: '2024-01-14 15:00:00' },
        { id: 1008, projectName: '图像分类标注项目', dataName: 'image_006.jpg', dataType: 'IMAGE', annotator: '张三', status: 'COMPLETED', submitTime: '2024-01-14 15:10:00' },
        { id: 1010, projectName: '目标检测标注项目', dataName: 'image_020.jpg', dataType: 'IMAGE', annotator: '王五', status: 'COMPLETED', submitTime: '2024-01-14 12:00:00' }
      ]
    }
  },
  computed: {
    filteredTaskList() {
      let list = this.taskList
      if (this.activeTab !== 'ALL') {
        list = list.filter(item => item.status === this.activeTab)
      }
      return list
    }
  },
  methods: {
    getCountByStatus(status) {
      if (status === 'ALL') return this.taskList.length
      return this.taskList.filter(item => item.status === status).length
    },
    handleSearch() {
      this.$message.info('搜索任务')
    },
    handleReset() {
      this.searchForm = { projectId: '', annotatorId: '' }
    },
    handleReview(row) {
      row.status = 'IN_REVIEW'
      this.$router.push('/auditor/review?id=' + row.id)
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
</style>
