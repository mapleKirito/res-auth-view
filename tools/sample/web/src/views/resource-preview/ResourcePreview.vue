<template>
  <div v-if="visible" class="preview-modal">
    <div class="modal-overlay" @click="close"></div>
    <div class="modal-content">
      <div class="modal-header">
        <span>资源预览</span>
        <button @click="close" class="close-btn">×</button>
      </div>
      <div class="modal-body">
        <div v-if="loading" class="loading-container">
          <a-spin tip="加载中..." size="large">
            <div class="loading-indicator"></div>
          </a-spin>
        </div>
        <iframe v-else :src="previewUrl" frameborder="0"></iframe>
      </div>
    </div>
  </div>
</template>

<script>
import { getOneTimePreviewUrl } from '@/api/resource/preview';

export default {
  name: 'ResourcePreview',
  data() {
    return {
      visible: false,
      previewUrl: '',
      loading: false
    };
  },
  methods: {
    async openPreview(url) {
      this.visible = true;
      this.loading = true;
      
      try {
        if (url.startsWith('auth://')) {
          // 鉴权字符串，调用后端接口获取一次性预览地址
          const resourceId = url.replace('auth://', '');
          getOneTimePreviewUrl({resourceId}).then(res=>{
            console.log(res)
            if(res.code === 0){
              this.previewUrl = res.data;
            }
          })
        } else {
          // 普通URL，直接加载
          this.previewUrl = url;
        }
      } catch (error) {
        console.error('获取预览地址失败:', error);
        this.close();
      } finally {
        this.loading = false;
      }
    },
    close() {
      this.visible = false;
      this.previewUrl = '';
      this.loading = false;
    }
  }
};
</script>

<style scoped>
.preview-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 9999;
}

.modal-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
}

.modal-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 90%;
  height: 90%;
  background: white;
  border-radius: 8px;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
}

.close-btn:hover {
  color: #666;
}

.modal-body {
  width: 100%;
  height: calc(100% - 60px);
  position: relative;
}

.modal-body iframe {
  width: 100%;
  height: 100%;
}

.loading-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: white;
}

.loading-indicator {
  width: 100px;
  height: 100px;
}
</style>
