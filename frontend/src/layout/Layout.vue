<template>
  <div class="app-wrapper">
    <sidebar class="sidebar-container" />
    <div class="main-container">
      <navbar />
      <section class="app-main">
        <router-view v-slot="{ Component }">
          <keep-alive>
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </section>
    </div>
  </div>
</template>

<script>
import Navbar from './Navbar.vue'
import Sidebar from './Sidebar.vue'

export default {
  name: 'Layout',
  components: { Navbar, Sidebar }
}
</script>

<style lang="scss" scoped>
.app-wrapper {
  position: relative;
  height: 100%;
  width: 100%;
}

.sidebar-container {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: 210px;
  z-index: 1001;
  overflow: hidden;
}

.main-container {
  min-height: 100%;
  margin-left: 210px;
  position: relative;
  overflow: hidden;
}

.app-main {
  min-height: calc(100vh - 60px);
  width: 100%;
  position: relative;
  overflow: auto;
  padding: 20px;
  background-color: #f0f2f5;
}
</style>
