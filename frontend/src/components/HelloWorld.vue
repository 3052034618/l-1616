<template>
  <div class="hello-component">
    <h3>公共组件示例</h3>
    <p>{{ message }}</p>
  </div>
</template>

<script>
export default {
  name: 'HelloWorld',
  props: {
    msg: {
      type: String,
      default: 'Hello World'
    }
  },
  data() {
    return {
      message: this.msg
    }
  }
}
</script>

<style lang="scss" scoped>
.hello-component {
  padding: 20px;
  text-align: center;

  h3 {
    color: #409EFF;
  }
}
</style>
