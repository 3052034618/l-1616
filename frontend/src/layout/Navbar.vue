<template>
  <div class="navbar">
    <div class="navbar-left">
      <span class="breadcrumb">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item v-for="(item, index) in breadcrumbs" :key="index">
            {{ item }}
          </el-breadcrumb-item>
        </el-breadcrumb>
      </span>
    </div>
    <div class="navbar-right">
      <el-popover
        placement="bottom-end"
        width="380"
        trigger="click"
        v-model="notificationVisible"
        popper-class="notification-popover"
        @show="handleNotificationShow"
      >
        <div class="notification-container">
          <div class="notification-header">
            <span>通知消息</span>
            <el-button type="text" size="small" @click="handleMarkAllRead">全部已读</el-button>
          </div>
          <div class="notification-list" v-loading="notificationLoading">
            <div
              v-for="item in notifications"
              :key="item.id"
              class="notification-item"
              :class="{ unread: !item.read }"
              @click="handleNotificationClick(item)"
            >
              <div class="notification-icon">
                <i :class="getNotificationIcon(item.type)"></i>
              </div>
              <div class="notification-content">
                <div class="notification-title">{{ item.title }}</div>
                <div class="notification-desc">{{ item.content }}</div>
                <div class="notification-time">{{ item.createTime }}</div>
              </div>
              <div v-if="!item.read" class="unread-dot"></div>
            </div>
            <el-empty v-if="notifications.length === 0 && !notificationLoading" description="暂无消息" />
          </div>
        </div>
        <el-badge
          :value="unreadCount"
          :hidden="unreadCount === 0"
          class="notification-badge"
          slot="reference"
        >
          <i class="el-icon-bell notification-icon-btn"></i>
        </el-badge>
      </el-popover>

      <el-dropdown trigger="click" class="user-dropdown">
        <div class="user-info">
          <i class="el-icon-user-solid"></i>
          <span class="username">{{ name }}</span>
          <i class="el-icon-caret-bottom"></i>
        </div>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item>
            <i class="el-icon-user"></i>
            <span>个人中心</span>
          </el-dropdown-item>
          <el-dropdown-item divided @click.native="handleLogout">
            <i class="el-icon-switch-button"></i>
            <span>退出登录</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import request from '@/utils/request'

export default {
  name: 'Navbar',
  data() {
    return {
      notificationVisible: false,
      notificationLoading: false,
      unreadCount: 0,
      notifications: []
    }
  },
  computed: {
    ...mapGetters(['name', 'avatar']),
    breadcrumbs() {
      const matched = this.$route.matched.filter(item => item.name)
      return matched.map(item => item.meta.title)
    }
  },
  mounted() {
    this.fetchUnreadCount()
  },
  methods: {
    getNotificationIcon(type) {
      const iconMap = {
        system: 'el-icon-message',
        task: 'el-icon-s-order',
        notice: 'el-icon-bell'
      }
      return iconMap[type] || 'el-icon-message'
    },
    async fetchUnreadCount() {
      try {
        const res = await request({
          url: '/api/notifications/unread-count',
          method: 'get'
        })
        if (res.code === 200 || res.code === 0) {
          this.unreadCount = res.data || 0
        }
      } catch (error) {
        console.error('获取未读消息数量失败', error)
      }
    },
    async fetchNotifications() {
      this.notificationLoading = true
      try {
        const res = await request({
          url: '/api/notifications',
          method: 'get'
        })
        if (res.code === 200 || res.code === 0) {
          this.notifications = res.data || []
        }
      } catch (error) {
        console.error('获取通知列表失败', error)
      } finally {
        this.notificationLoading = false
      }
    },
    handleNotificationShow() {
      this.fetchNotifications()
    },
    async handleNotificationClick(item) {
      if (!item.read) {
        try {
          await request({
            url: `/api/notifications/${item.id}/read`,
            method: 'put'
          })
          item.read = true
          if (this.unreadCount > 0) {
            this.unreadCount--
          }
        } catch (error) {
          console.error('标记已读失败', error)
        }
      }
    },
    async handleMarkAllRead() {
      try {
        await request({
          url: '/api/notifications/read-all',
          method: 'put'
        })
        this.notifications.forEach(item => {
          item.read = true
        })
        this.unreadCount = 0
        this.$message.success('已全部标记为已读')
      } catch (error) {
        console.error('标记全部已读失败', error)
        this.$message.error('操作失败')
      }
    },
    handleLogout() {
      this.$confirm('确定要退出登录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$store.dispatch('user/logout').then(() => {
          this.$router.push(`/login?redirect=${this.$route.fullPath}`)
          this.$message.success('退出成功')
        })
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.navbar {
  height: 60px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: relative;
  z-index: 10;
}

.navbar-left {
  flex: 1;
}

.breadcrumb {
  font-size: 14px;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.notification-badge {
  cursor: pointer;

  .notification-icon-btn {
    font-size: 20px;
    color: #606266;
    cursor: pointer;

    &:hover {
      color: #409EFF;
    }
  }
}

.notification-popover {
  padding: 0 !important;
}

.notification-container {
  max-height: 400px;
  display: flex;
  flex-direction: column;
}

.notification-header {
  padding: 12px 16px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #303133;
}

.notification-list {
  flex: 1;
  overflow-y: auto;
  max-height: 340px;
}

.notification-item {
  display: flex;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f2f5;
  cursor: pointer;
  position: relative;
  align-items: flex-start;
  gap: 12px;

  &:hover {
    background: #f5f7fa;
  }

  &.unread {
    background: #ecf5ff;
  }

  .notification-icon {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    background: #409EFF;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 16px;
    flex-shrink: 0;
  }

  .notification-content {
    flex: 1;
    min-width: 0;

    .notification-title {
      font-size: 14px;
      font-weight: 500;
      color: #303133;
      margin-bottom: 4px;
    }

    .notification-desc {
      font-size: 13px;
      color: #606266;
      line-height: 1.4;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }

    .notification-time {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }

  .unread-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #f56c6c;
    flex-shrink: 0;
    margin-top: 8px;
  }
}

.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 10px;

  .el-icon-user-solid {
    font-size: 20px;
    color: #409EFF;
  }

  .username {
    font-size: 14px;
    color: #606266;
  }

  .el-icon-caret-bottom {
    font-size: 12px;
    color: #606266;
  }
}
</style>
