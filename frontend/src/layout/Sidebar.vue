<template>
  <div class="sidebar">
    <div class="logo">
      <span class="logo-title">数据标注平台</span>
    </div>
    <el-scrollbar wrap-class="scrollbar-wrapper">
      <el-menu
        :default-active="activeMenu"
        mode="vertical"
        :collapse="false"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        :unique-opened="true"
        :router="true"
      >
        <sidebar-item
          v-for="route in menus"
          :key="route.path"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script>
import { constantRoutes, asyncRoutes } from '@/router'
import { mapGetters } from 'vuex'
import SidebarItem from './SidebarItem.vue'

export default {
  name: 'Sidebar',
  components: { SidebarItem },
  computed: {
    ...mapGetters(['roles']),
    activeMenu() {
      const route = this.$route
      const { meta, path } = route
      if (meta.activeMenu) {
        return meta.activeMenu
      }
      return path
    },
    menus() {
      const routes = [...constantRoutes, ...asyncRoutes]
      return this.filterRoutes(routes)
    }
  },
  methods: {
    filterRoutes(routes) {
      const res = []
      routes.forEach(route => {
        if (route.hidden) return
        const tmp = { ...route }
        if (this.hasPermission(tmp)) {
          if (tmp.children) {
            tmp.children = this.filterRoutes(tmp.children)
          }
          res.push(tmp)
        }
      })
      return res
    },
    hasPermission(route) {
      if (route.meta && route.meta.roles) {
        return this.roles.some(role => route.meta.roles.includes(role))
      }
      return true
    }
  }
}
</script>

<style lang="scss" scoped>
.sidebar {
  height: 100%;
  width: 210px;
  background-color: #304156;
  overflow: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #2b2f3a;
  overflow: hidden;

  .logo-title {
    font-size: 18px;
    font-weight: 600;
    color: #fff;
    white-space: nowrap;
  }
}

.el-menu-vertical:not(.el-menu--collapse) {
  width: 210px;
}

.el-scrollbar {
  height: calc(100% - 60px);
}

.scrollbar-wrapper {
  overflow-x: hidden !important;
}
</style>
