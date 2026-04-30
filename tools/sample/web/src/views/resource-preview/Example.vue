<template>
  <div class="example-container">
    <h1>资源预览组件示例</h1>
    <div class="example-section">
      <h2>普通URL预览</h2>
      <p>点击按钮预览普通URL资源</p>
      <a-button type="primary" @click="handleNormalUrlPreview">
        预览普通URL
      </a-button>
    </div>
    <div class="example-section">
      <h2>鉴权URL预览</h2>
      <p>点击按钮预览需要鉴权的资源</p>
      <a-button type="primary" @click="handleAuthUrlPreview">
        预览鉴权URL
      </a-button>
    </div>
    <ResourcePreview ref="previewModal" />
  </div>
</template>

<script>
import ResourcePreview from './ResourcePreview.vue';

export default {
  name: 'ResourcePreviewExample',
  components: {
    ResourcePreview
  },
  methods: {
    // 预览普通URL
    handleNormalUrlPreview() {
      const normalUrl = 'https://cdn.example.com/files/demo/test.pdf';
      this.$refs.previewModal.openPreview(normalUrl);
    },
    // 预览鉴权URL
    handleAuthUrlPreview() {
      const authUrl = 'auth://demo/%E6%B5%8B%E8%AF%95.pdf';
      this.$refs.previewModal.openPreview(authUrl);
    }
  }
};
</script>

<style scoped>
.example-container {
  padding: 20px;
  background: #f5f5f5;
  min-height: 100vh;
}

.example-section {
  background: white;
  padding: 20px;
  margin-bottom: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

h1 {
  color: #333;
  margin-bottom: 30px;
}

h2 {
  color: #666;
  margin-bottom: 15px;
}

p {
  color: #999;
  margin-bottom: 20px;
}
</style>
