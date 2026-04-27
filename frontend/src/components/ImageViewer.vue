<!-- 图片查看器组件，用于实现图片点击放大和下载功能 -->
<template>
  <div v-if="visible" class="image-viewer-overlay" @click="close">
    <div class="image-viewer-container" @click.stop>
      <button class="close-button" @click="close">×</button>
      
      <div class="image-viewer-content">
        <img 
          :src="imageUrl" 
          :alt="imageAlt"
          @load="handleImageLoad"
          @error="handleImageError"
        >
        <div v-if="loading" class="image-loading">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>
        <div v-if="error" class="image-error">
          <span class="error-icon">⚠️</span>
          <span class="error-text">图片加载失败</span>
          <button class="retry-btn" @click="retryLoad">重试</button>
        </div>
      </div>
      
      <div class="image-viewer-info" v-if="imageName">
        <h3 class="image-name">{{ imageName }}</h3>
        <p class="image-description" v-if="imageDescription">{{ imageDescription }}</p>
      </div>
      
      <div class="image-viewer-actions">
        <button class="action-button download-button" @click="downloadImage">
          <span class="button-icon">⬇️</span>
          <span class="button-text">下载</span>
        </button>
        <button class="action-button zoom-in-button" @click="zoomIn" :disabled="zoom >= 2">
          <span class="button-icon">🔍+</span>
          <span class="button-text">放大</span>
        </button>
        <button class="action-button zoom-out-button" @click="zoomOut" :disabled="zoom <= 0.5">
          <span class="button-icon">🔍-</span>
          <span class="button-text">缩小</span>
        </button>
        <button class="action-button reset-button" @click="resetZoom">
          <span class="button-icon">🔄</span>
          <span class="button-text">重置</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ImageViewer',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    imageUrl: {
      type: String,
      required: true
    },
    imageAlt: {
      type: String,
      default: ''
    },
    imageName: {
      type: String,
      default: ''
    },
    imageDescription: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      loading: true,
      error: false,
      zoom: 1
    };
  },
  watch: {
    imageUrl() {
      this.loading = true;
      this.error = false;
      this.zoom = 1;
    }
  },
  methods: {
    close() {
      this.$emit('close');
    },
    handleImageLoad() {
      this.loading = false;
      this.error = false;
    },
    handleImageError() {
      this.loading = false;
      this.error = true;
    },
    retryLoad() {
      this.loading = true;
      this.error = false;
      // 重新加载图片
      const img = document.querySelector('.image-viewer-content img');
      if (img) {
        img.src = this.imageUrl + '?t=' + new Date().getTime();
      }
    },
    downloadImage() {
      const link = document.createElement('a');
      link.href = this.imageUrl;
      link.download = this.imageName || 'image.jpg';
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    },
    zoomIn() {
      this.zoom += 0.2;
      this.updateImageTransform();
    },
    zoomOut() {
      this.zoom -= 0.2;
      this.updateImageTransform();
    },
    resetZoom() {
      this.zoom = 1;
      this.updateImageTransform();
    },
    updateImageTransform() {
      const img = document.querySelector('.image-viewer-content img');
      if (img) {
        img.style.transform = `scale(${this.zoom})`;
      }
    }
  }
};
</script>

<style scoped>
.image-viewer-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 3000;
  backdrop-filter: blur(10px);
}

.image-viewer-container {
  position: relative;
  width: 90%;
  max-width: 900px;
  max-height: 90vh;
  background: #0a0a0c;
  border-radius: 15px;
  overflow: hidden;
  border: 1px solid rgba(191, 149, 63, 0.3);
  padding: 2rem;
  display: flex;
  flex-direction: column;
}

.close-button {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(0, 0, 0, 0.7);
  border: none;
  color: #fff;
  font-size: 1.5rem;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  cursor: pointer;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.close-button:hover {
  background: rgba(255, 0, 0, 0.7);
  transform: scale(1.1);
}

.image-viewer-content {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  margin-bottom: 1.5rem;
  max-height: 60vh;
}

.image-viewer-content img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  transition: transform 0.3s ease;
  cursor: zoom-in;
}

.image-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.8);
  z-index: 5;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 3px solid rgba(191, 149, 63, 0.3);
  border-top: 3px solid #bf953f;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.image-error {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.8);
  z-index: 5;
  color: #ef4444;
}

.image-error .error-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.image-error .error-text {
  font-size: 1.1rem;
  margin-bottom: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.retry-btn {
  padding: 0.6rem 1.2rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 25px;
  color: #bf953f;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
}

.retry-btn:hover {
  background: rgba(191, 149, 63, 0.2);
  box-shadow: 0 5px 20px rgba(191, 149, 63, 0.2);
}

.image-viewer-info {
  text-align: center;
  margin-bottom: 1.5rem;
}

.image-name {
  font-size: 1.2rem;
  color: #fcf6ba;
  margin-bottom: 0.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.image-description {
  font-size: 0.9rem;
  color: #888;
  font-family: 'ZCOOL XiaoWei', serif;
}

.image-viewer-actions {
  display: flex;
  justify-content: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.action-button {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.8rem 1.5rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 25px;
  color: #bf953f;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
}

.action-button:hover:not(:disabled) {
  background: rgba(191, 149, 63, 0.2);
  transform: translateY(-3px);
  box-shadow: 0 5px 20px rgba(191, 149, 63, 0.2);
}

.action-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.download-button:hover {
  background: linear-gradient(135deg, #bf953f, #b38728);
  color: #000;
  border-color: #bf953f;
}

.zoom-in-button:hover:not(:disabled),
.zoom-out-button:hover:not(:disabled),
.reset-button:hover:not(:disabled) {
  background: rgba(191, 149, 63, 0.2);
}

.button-icon {
  font-size: 1.1rem;
}

.button-text {
  font-size: 0.9rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .image-viewer-container {
    width: 95%;
    padding: 1rem;
  }
  
  .image-viewer-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .action-button {
    width: 80%;
    justify-content: center;
  }
}
</style>