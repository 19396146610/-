<template>
  <div class="favorite-manager">
    <h2 class="favorite-title">我的收藏</h2>
    <div class="favorite-tabs">
      <button 
        class="tab-button" 
        :class="{ active: activeTab === 'videos' }" 
        @click="activeTab = 'videos'">
        视频收藏
      </button>
      <button 
        class="tab-button" 
        :class="{ active: activeTab === 'images' }" 
        @click="activeTab = 'images'">
        图片收藏
      </button>
    </div>
    
    <div v-if="activeTab === 'videos'" class="favorite-content">
      <div v-if="favoriteVideos.length === 0" class="empty-state">
        <p>暂无视频收藏</p>
      </div>
      <div v-else class="favorite-grid">
        <div 
          v-for="(video, index) in favoriteVideos" 
          :key="video.id"
          class="favorite-card video-card"
          @click="playVideo(video)">
          <div class="favorite-thumbnail">
            <img :src="video.thumbnail || '/placeholder.svg'" :alt="video.title" />
            <div class="play-button">
              <span>▶</span>
            </div>
            <button class="remove-button" @click.stop="removeFavorite(video.id)">×</button>
          </div>
          <div class="favorite-info">
            <h3 class="favorite-title">{{ video.title }}</h3>
            <p class="favorite-description">{{ video.description }}</p>
          </div>
        </div>
      </div>
    </div>
    
    <div v-if="activeTab === 'images'" class="favorite-content">
      <div v-if="favoriteImages.length === 0" class="empty-state">
        <p>暂无图片收藏</p>
      </div>
      <div v-else class="favorite-grid">
        <div 
          v-for="(image, index) in favoriteImages" 
          :key="image.id"
          class="favorite-card image-card"
          @click="viewImage(image)">
          <div class="favorite-thumbnail">
            <img :src="image.link" :alt="image.title" />
            <button class="remove-button" @click.stop="removeFavorite(image.id)">×</button>
          </div>
          <div class="favorite-info">
            <h3 class="favorite-title">{{ image.title }}</h3>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';

const props = defineProps({
  favorites: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(['play-video', 'view-image', 'remove-favorite']);

const activeTab = ref('videos');

const favoriteVideos = computed(() => {
  return props.favorites.filter(item => item.type === 'video');
});

const favoriteImages = computed(() => {
  return props.favorites.filter(item => item.type === 'image');
});

const playVideo = (video) => {
  emit('play-video', video);
};

const viewImage = (image) => {
  emit('view-image', image.link);
};

const removeFavorite = (id) => {
  emit('remove-favorite', id);
};
</script>

<style scoped>
.favorite-manager {
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
}

.favorite-title {
  font-size: 2rem;
  margin-bottom: 2rem;
  color: #fcf6ba;
  text-align: center;
}

.favorite-tabs {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 2rem;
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

.favorite-content {
  min-height: 400px;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 400px;
  background: rgba(30, 30, 40, 0.5);
  border-radius: 15px;
  color: #888;
  font-size: 1.2rem;
}

.favorite-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 2rem;
}

.favorite-card {
  background: rgba(30, 30, 40, 0.7);
  border-radius: 15px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(191, 149, 63, 0.2);
  position: relative;
}

.favorite-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(191, 149, 63, 0.1);
  border-color: rgba(191, 149, 63, 0.4);
}

.favorite-thumbnail {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.favorite-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.favorite-card:hover .favorite-thumbnail img {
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

.video-card:hover .play-button {
  opacity: 1;
  transform: translate(-50%, -50%) scale(1.1);
}

.remove-button {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(255, 0, 0, 0.7);
  border: none;
  color: #fff;
  font-size: 1.2rem;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  cursor: pointer;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  opacity: 0;
}

.favorite-card:hover .remove-button {
  opacity: 1;
}

.remove-button:hover {
  background: rgba(255, 0, 0, 0.9);
  transform: scale(1.1);
}

.favorite-info {
  padding: 1.5rem;
}

.favorite-info .favorite-title {
  font-size: 1.2rem;
  margin-bottom: 0.5rem;
  color: #fcf6ba;
  font-weight: bold;
  text-align: left;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.favorite-description {
  font-size: 0.9rem;
  color: #888;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

@media (max-width: 768px) {
  .favorite-manager {
    padding: 1rem;
  }
  
  .favorite-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 1.5rem;
  }
  
  .favorite-tabs {
    flex-direction: column;
    align-items: center;
  }
  
  .tab-button {
    width: 80%;
    text-align: center;
  }
}
</style>