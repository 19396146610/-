<template>
  <div>
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p>图片加载中...</p>
    </div>
    
    <div v-else-if="error" class="error-container">
      <p>图片加载失败</p>
      <button class="retry-button" @click="emit('retry')">重试</button>
    </div>
    
    <div v-else class="douyin-images-container">
      <div class="douyin-images-grid">
        <div 
          v-for="(image, index) in images" 
          :key="index"
          class="douyin-image-card" 
          @click="emit('view', image, index)">
          <div class="douyin-image-thumbnail">
            <img 
              ref="imageRefs"
              :data-src="image" 
              :alt="'中国服饰图片 ' + index" 
              src="/placeholder.svg"
              @error="emit('image-error', $event, index)"
            />
            <div v-if="imageErrors[index]" class="image-error">
              <span>图片加载失败</span>
            </div>
            <div class="favorite-button-container">
              <FavoriteButton 
                :item="{
                  id: 'image-' + index,
                  title: '中国服饰图片 ' + index,
                  description: image,
                  type: 'image',
                  link: image
                }"
              />
            </div>
            <div class="image-action">
              <span class="action-text">点击查看</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue';
import FavoriteButton from '../FavoriteButton.vue';

const props = defineProps({
  images: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  error: {
    type: Boolean,
    default: false
  },
  imageErrors: {
    type: Object,
    default: () => {}
  }
});

const emit = defineEmits(['view', 'retry', 'image-error']);

const imageRefs = ref([]);
let observer = null;

onMounted(() => {
  // 实现基于IntersectionObserver的图片懒加载
  observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const img = entry.target;
        const src = img.dataset.src;
        if (src) {
          img.src = src;
          img.removeAttribute('data-src');
          observer.unobserve(img);
        }
      }
    });
  }, {
    rootMargin: '200px', // 提前200px开始加载
    threshold: 0.1
  });
  
  // 观察所有图片元素
  setTimeout(() => {
    imageRefs.value.forEach(img => {
      if (img) {
        observer.observe(img);
      }
    });
  }, 100);
});

onBeforeUnmount(() => {
  if (observer) {
    observer.disconnect();
  }
});
</script>

<style scoped>
.douyin-images-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 1.5rem;
  max-width: 1200px;
  margin: 0 auto;
}

.douyin-image-card {
  background: rgba(30, 30, 40, 0.7);
  border-radius: 15px;
  overflow: hidden;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(191, 149, 63, 0.2);
  position: relative;
}

.douyin-image-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(191, 149, 63, 0.1);
  border-color: rgba(191, 149, 63, 0.4);
}

.douyin-image-thumbnail {
  position: relative;
  height: 200px;
  overflow: hidden;
  cursor: pointer;
}

.douyin-image-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.douyin-image-card:hover .douyin-image-thumbnail img {
  transform: scale(1.1);
}

.image-error {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(30, 30, 40, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #888;
  font-size: 0.9rem;
}

.image-action {
  position: absolute;
  bottom: 10px;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-text {
  background: rgba(191, 149, 63, 0.8);
  color: #000;
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  font-family: 'ZCOOL XiaoWei', serif;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

.douyin-images-container {
  max-width: 1200px;
  margin: 0 auto;
}

.favorite-button-container {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 10;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem;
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
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem;
}

.retry-button {
  background: linear-gradient(135deg, #bf953f, #b38728);
  color: #000;
  border: none;
  padding: 0.8rem 2rem;
  border-radius: 25px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: bold;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  margin-top: 1rem;
}

.retry-button:hover {
  background: linear-gradient(135deg, #fcf6ba, #bf953f);
  transform: scale(1.05);
}
</style>