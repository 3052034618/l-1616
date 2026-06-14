<template>
  <div v-if="visible">
    <template v-if="hasChildren">
      <el-submenu :index="resolvePath(item.path)">
        <template slot="title">
          <i v-if="item.meta && item.meta.icon" :class="item.meta.icon"></i>
          <span>{{ item.meta && item.meta.title }}</span>
        </template>
        <sidebar-item
          v-for="child in item.children"
          :key="resolvePath(child.path)"
          :item="child"
          :base-path="resolvePath(child.path)"
        />
      </el-submenu>
    </template>
    <template v-else>
      <el-menu-item :index="resolvePath(item.path)">
        <i v-if="item.meta && item.meta.icon" :class="item.meta.icon"></i>
        <span slot="title">{{ item.meta && item.meta.title }}</span>
      </el-menu-item>
    </template>
  </div>
</template>

<script>
export default {
  name: 'SidebarItem',
  props: {
    item: {
      type: Object,
      required: true
    },
    basePath: {
      type: String,
      default: ''
    }
  },
  computed: {
    visible() {
      return !this.item.hidden
    },
    hasChildren() {
      return this.item.children && this.item.children.filter(child => !child.hidden).length > 0
    }
  },
  methods: {
    resolvePath(routePath) {
      if (!routePath) return this.basePath
      if (routePath.startsWith('/')) {
        return routePath
      }
      const base = this.basePath.endsWith('/') ? this.basePath.slice(0, -1) : this.basePath
      return base + '/' + routePath
    }
  }
}
</script>
