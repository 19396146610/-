<!-- 抖音视频页面，展示中国服饰相关的抖音视频和图片 -->
<template>
  <div class="douyin-videos-container" @wheel="handleWheel">
    <div class="douyin-videos-header">
      <h1 class="douyin-videos-title">华裳影像</h1>
      <p class="douyin-videos-subtitle">探索中国服饰的魅力瞬间</p>
    </div>
    
    <!-- 模块切换 -->
    <div class="module-tabs">
      <button 
        class="tab-button" 
        :class="{ active: activeModule === 'videos' }" 
        @click="switchModule('videos')">
        视频
      </button>
      <button 
        class="tab-button" 
        :class="{ active: activeModule === 'images' }" 
        @click="switchModule('images')">
        图片
      </button>
    </div>
    
    <!-- 视频模块 -->
    <div v-if="activeModule === 'videos'">
      <VideoGrid 
        :videos="videoStore.videos"
        :loading="videoStore.loading"
        :error="videoStore.error"
        @play="playVideo"
        @retry="videoStore.loadVideos"
      />
    </div>
    
    <!-- 图片模块 -->
    <div v-if="activeModule === 'images'">
      <ImageGrid 
        :images="imageStore.images"
        :loading="imageStore.loading"
        :error="imageStore.error"
        :image-errors="imageStore.imageErrors"
        @view="openImageViewer"
        @retry="imageStore.loadImages"
        @image-error="handleImageError"
      />
    </div>
    
    <!-- 视频播放器 -->
    <VideoPlayer 
      :video="videoStore.currentVideo"
      @close="closeVideo"
      @prev="prevVideo"
      @next="nextVideo"
    />
    
    <!-- 图片查看器 -->
    <ImageViewer 
      :visible="imageStore.imageViewerVisible" 
      :image-url="imageStore.selectedImageUrl"
      :image-alt="imageStore.selectedImageAlt"
      :image-name="imageStore.selectedImageName"
      :image-description="imageStore.selectedImageDescription"
      @close="closeImageViewer"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue';
import FavoriteButton from '../components/FavoriteButton.vue';
import ImageViewer from '../components/ImageViewer.vue';
import VideoGrid from '../components/douyin/VideoGrid.vue';
import ImageGrid from '../components/douyin/ImageGrid.vue';
import VideoPlayer from '../components/douyin/VideoPlayer.vue';
import { useVideoStore } from '../stores/videoStore';
import { useImageStore } from '../stores/imageStore';

const videoStore = useVideoStore();
const imageStore = useImageStore();

const activeModule = ref('videos');

onMounted(() => {
  videoStore.loadFromLocalStorage();
  videoStore.detectNetworkSpeed();
  videoStore.loadVideos();
});

onBeforeUnmount(() => {
  videoStore.saveToLocalStorage();
});

const switchModule = (module) => {
  activeModule.value = module;
  if (module === 'images' && imageStore.images.length === 0) {
    imageStore.loadImages();
  }
};

const playVideo = (video) => {
  videoStore.playVideo(video);
};

const closeVideo = () => {
  videoStore.closeVideo();
};

const prevVideo = () => {
  videoStore.prevVideo();
};

const nextVideo = () => {
  videoStore.nextVideo();
};

const handleWheel = (event) => {
  if (videoStore.currentVideo) {
    event.preventDefault();
    if (event.deltaY > 0) {
      videoStore.nextVideo();
    } else {
      videoStore.prevVideo();
    }
  }
};

const openImageViewer = (image, index) => {
  imageStore.openImageViewer(image, index);
};

const closeImageViewer = () => {
  imageStore.closeImageViewer();
};

const handleImageError = (event, index) => {
  imageStore.handleImageError(event, index);
};
</script>

<style scoped>
.douyin-videos-container {
  min-height: 100vh;
  padding: 2rem;
  color: #f5f5f5;
  font-family: 'ZCOOL XiaoWei', serif;
}

.douyin-videos-header {
  text-align: center;
  margin-bottom: 2rem;
  padding-top: 2rem;
}

/* 模块切换样式 */
.module-tabs {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 3rem;
}

.tab-button {
  padding: 0.8rem 2rem;
  border: 1px solid rgba(191, 149, 63, 0.3);
  background: rgba(30, 30, 40, 0.7);
  color: #f5f5f5;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 1.1rem;
}

.tab-button:hover {
  border-color: rgba(191, 149, 63, 0.6);
  background: rgba(191, 149, 63, 0.1);
}

.tab-button.active {
  background: linear-gradient(135deg, #bf953f, #b38728);
  color: #000;
  border-color: #bf953f;
}

.video-keyword {
  display: inline-block;
  padding: 0.2rem 0.8rem;
  background: rgba(191, 149, 63, 0.2);
  color: #bf953f;
  border-radius: 10px;
  font-size: 0.8rem;
  margin-top: 0.5rem;
}

.douyin-videos-title {
  font-size: 3rem;
  margin-bottom: 1rem;
  background: linear-gradient(90deg, #bf953f, #fcf6ba, #b38728);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 0.1em;
}

.douyin-videos-subtitle {
  font-size: 1.2rem;
  color: #888;
  margin-bottom: 2rem;
  letter-spacing: 0.05em;
}

/* 视频网格样式 */
.douyin-videos-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 2rem;
  max-width: 1200px;
  margin: 0 auto;
}

.douyin-video-card {
  background: rgba(30, 30, 40, 0.7);
  border-radius: 15px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(191, 149, 63, 0.2);
  position: relative;
}

.douyin-video-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(191, 149, 63, 0.1);
  border-color: rgba(191, 149, 63, 0.4);
}

.douyin-video-thumbnail {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.douyin-video-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.douyin-video-card:hover .douyin-video-thumbnail img {
  transform: scale(1.1);
}

.play-button {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: rgba(0, 0, 0, 0.7);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  color: #fff;
  opacity: 0;
  transition: all 0.3s ease;
}

.douyin-video-card:hover .play-button {
  opacity: 1;
  transform: translate(-50%, -50%) scale(1.1);
}

.favorite-button-container {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 10;
}

.douyin-image-card .favorite-button-container {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 10;
}

.douyin-video-info {
  padding: 1.5rem;
}

.douyin-video-title {
  font-size: 1.2rem;
  margin-bottom: 0.5rem;
  color: #fcf6ba;
  font-weight: bold;
}

.douyin-video-author {
  font-size: 0.9rem;
  color: #888;
}

/* 图片网格样式 */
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

.loading-more {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  margin-top: 1rem;
}

.loading-more .loading-spinner {
  width: 40px;
  height: 40px;
  margin-bottom: 0.5rem;
}

.loading-more p {
  font-size: 1rem;
  color: #888;
}

/* 视频播放器样式 */
.video-player-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
}

.video-player-container {
  position: relative;
  width: 90%;
  max-width: 800px;
  background: #0a0a0c;
  border-radius: 15px;
  overflow: hidden;
  border: 1px solid rgba(191, 149, 63, 0.3);
  padding: 2rem;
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

.video-player-wrapper {
  position: relative;
  padding-bottom: 56.25%; /* 16:9 比例 */
  height: 0;
  margin-bottom: 1.5rem;
}

.video-player {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border: none;
  border-radius: 10px;
}

.video-info {
  margin-bottom: 1.5rem;
  text-align: center;
}

.video-title {
  font-size: 1.5rem;
  color: #fcf6ba;
  margin-bottom: 0.5rem;
  font-weight: bold;
}

.video-author {
  font-size: 1rem;
  color: #888;
}

.video-navigation {
  display: flex;
  justify-content: space-between;
  margin-top: 1.5rem;
}

.nav-button {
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
}

.nav-button:hover {
  background: linear-gradient(135deg, #fcf6ba, #bf953f);
  transform: scale(1.05);
}

/* 加载和错误样式 */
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

/* 响应式设计 */
@media (max-width: 768px) {
  .douyin-videos-container {
    padding: 1rem;
  }
  
  .douyin-videos-title {
    font-size: 2rem;
  }
  
  .module-tabs {
    flex-direction: column;
    align-items: center;
  }
  
  .tab-button {
    width: 80%;
    text-align: center;
  }
  
  .douyin-videos-grid,
  .douyin-images-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 1.5rem;
  }
  
  .video-player-container {
    width: 95%;
    padding: 1rem;
  }
  
  .nav-button {
    padding: 0.6rem 1.5rem;
    font-size: 0.9rem;
  }
}
</style>