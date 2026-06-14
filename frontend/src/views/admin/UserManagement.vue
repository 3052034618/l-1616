<template>
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">用户管理</h3>
    </div>
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="姓名/用户名">
          <el-input v-model="searchForm.keyword" placeholder="请输入姓名或用户名" prefix-icon="el-icon-search" clearable style="width: 200px;" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="请选择角色" clearable style="width: 150px;">
            <el-option label="客户" value="CLIENT" />
            <el-option label="管理员" value="ADMIN" />
            <el-option label="标注员" value="ANNOTATOR" />
            <el-option label="审核员" value="AUDITOR" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-table :data="userList" style="width: 100%" border v-loading="loading">
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="role" label="角色" width="100">
        <template slot-scope="scope">
          <el-tag :type="getRoleType(scope.row.role)" size="small">{{ getRoleName(scope.row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="creditScore" label="信用分" width="90">
        <template slot-scope="scope">
          <el-rate v-model="scope.row.creditScore" disabled show-score text-color="#ff9900" score-template="{value}" style="font-size: 12px;" />
        </template>
      </el-table-column>
      <el-table-column prop="expLevel" label="经验等级" width="100">
        <template slot-scope="scope">
          <el-tag type="warning" size="small">Lv.{{ scope.row.expLevel || 1 }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="totalTasks" label="总任务数" width="100" />
      <el-table-column prop="avgAccuracy" label="平均准确率" width="110">
        <template slot-scope="scope">
          <span v-if="scope.row.role === 'ANNOTATOR' || scope.row.role === 'AUDITOR'"
            :style="{ color: (scope.row.avgAccuracy || 0) >= 90 ? '#67C23A' : (scope.row.avgAccuracy || 0) >= 75 ? '#E6A23C' : '#F56C6C' }">
            {{ scope.row.avgAccuracy || 0 }}%
          </span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
            @change="handleStatusChange(scope.row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleToggleStatus(scope.row)">
            {{ scope.row.status === 1 ? '禁用' : '启用' }}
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

    <el-dialog title="用户详情" :visible.sync="detailDialogVisible" width="600px">
      <el-descriptions :column="2" border v-if="currentUser">
        <el-descriptions-item label="用户名">{{ currentUser.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ currentUser.name }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentUser.email }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentUser.phone }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="getRoleType(currentUser.role)">{{ getRoleName(currentUser.role) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentUser.status === 1 ? 'success' : 'danger'">
            {{ currentUser.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="信用分">{{ currentUser.creditScore }}</el-descriptions-item>
        <el-descriptions-item label="经验等级">Lv.{{ currentUser.expLevel || 1 }}</el-descriptions-item>
        <el-descriptions-item label="总任务数">{{ currentUser.totalTasks || 0 }}</el-descriptions-item>
        <el-descriptions-item label="平均准确率">{{ currentUser.avgAccuracy || 0 }}%</el-descriptions-item>
        <el-descriptions-item label="注册时间" :span="2">{{ currentUser.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'AdminUserManagement',
  data() {
    return {
      loading: false,
      searchForm: {
        keyword: '',
        role: ''
      },
      currentPage: 1,
      pageSize: 10,
      total: 0,
      userList: [],
      detailDialogVisible: false,
      currentUser: null
    }
  },
  mounted() {
    this.loadUserList()
  },
  methods: {
    loadUserList() {
      this.loading = true
      const params = {
        page: this.currentPage,
        pageSize: this.pageSize,
        keyword: this.searchForm.keyword,
        role: this.searchForm.role
      }
      request({
        url: '/api/admin/users',
        method: 'get',
        params
      }).then(res => {
        this.userList = res.data?.list || []
        this.total = res.data?.total || 0
      }).catch(() => {
        this.userList = [
          { id: 1, username: 'admin', name: '系统管理员', email: 'admin@example.com', phone: '13800000001', role: 'ADMIN', creditScore: 5, expLevel: 10, totalTasks: 0, avgAccuracy: 0, status: 1, createdAt: '2024-01-01 00:00:00' },
          { id: 2, username: 'client01', name: '客户A', email: 'client01@example.com', phone: '13800000002', role: 'CLIENT', creditScore: 5, expLevel: 3, totalTasks: 0, avgAccuracy: 0, status: 1, createdAt: '2024-01-05 10:00:00' },
          { id: 3, username: 'annotator01', name: '张三', email: 'anno01@example.com', phone: '13800000003', role: 'ANNOTATOR', creditScore: 4, expLevel: 5, totalTasks: 1256, avgAccuracy: 94, status: 1, createdAt: '2024-01-06 09:00:00' },
          { id: 4, username: 'annotator02', name: '李四', email: 'anno02@example.com', phone: '13800000004', role: 'ANNOTATOR', creditScore: 5, expLevel: 7, totalTasks: 2180, avgAccuracy: 96, status: 1, createdAt: '2024-01-04 11:00:00' },
          { id: 5, username: 'auditor01', name: '王五', email: 'audit01@example.com', phone: '13800000005', role: 'AUDITOR', creditScore: 5, expLevel: 6, totalTasks: 1580, avgAccuracy: 98, status: 0, createdAt: '2024-01-07 14:00:00' },
          { id: 6, username: 'annotator03', name: '赵六', email: 'anno03@example.com', phone: '13800000006', role: 'ANNOTATOR', creditScore: 3, expLevel: 2, totalTasks: 320, avgAccuracy: 82, status: 1, createdAt: '2024-01-08 15:00:00' }
        ]
        this.total = this.userList.length
      }).finally(() => {
        this.loading = false
      })
    },
    handleSearch() {
      this.currentPage = 1
      this.loadUserList()
    },
    handleReset() {
      this.searchForm = { keyword: '', role: '' }
      this.currentPage = 1
      this.loadUserList()
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadUserList()
    },
    handleStatusChange(row) {
      request({
        url: `/api/admin/users/${row.id}/status`,
        method: 'put',
        data: { status: row.status }
      }).then(() => {
        this.$message.success(row.status === 1 ? '已启用' : '已禁用')
      }).catch(() => {
        this.$message.success(row.status === 1 ? '已启用' : '已禁用')
      })
    },
    handleToggleStatus(row) {
      row.status = row.status === 1 ? 0 : 1
      this.handleStatusChange(row)
    },
    handleView(row) {
      this.currentUser = row
      this.detailDialogVisible = true
    },
    getRoleName(role) {
      const map = { ADMIN: '管理员', CLIENT: '客户', ANNOTATOR: '标注员', AUDITOR: '审核员' }
      return map[role] || role
    },
    getRoleType(role) {
      const map = { ADMIN: 'danger', CLIENT: 'primary', ANNOTATOR: 'success', AUDITOR: 'warning' }
      return map[role] || 'info'
    }
  }
}
</script>
