<template>
  <div v-if="video" class="video-player-overlay" @click="emit('close')">
    <div class="video-player-container" @click.stop>
      <button class="close-button" @click="emit('close')">×</button>
      <div class="video-player-wrapper">
        <video 
          ref="videoPlayer" 
          :src="video.url" 
          controls 
          autoplay 
          preload="auto"
          :buffered="true"
          :crossorigin="'anonymous'"
          class="video-player"
          @error="handleVideoError"
          @loadedmetadata="handleVideoLoaded"
          @canplay="handleVideoCanPlay"
          @stalled="handleVideoStalled"
          @waiting="handleVideoWaiting">
          您的浏览器不支持视频播放
        </video>
      </div>
      <div class="video-info">
        <h3 class="video-title">{{ video.title }}</h3>
        <p class="video-author">{{ video.author }}</p>
        <span class="video-keyword">{{ video.keyword }}</span>
        <div class="video-actions">
          <ShareButton :item="video" />
          <button class="action-button" @click="toggleFavorite">
            <span class="favorite-icon">{{ isFavorite ? '♥' : '♡' }}</span>
            <span>收藏</span>
          </button>
        </div>
      </div>
      <div class="video-navigation">
        <button class="nav-button prev-button" @click="emit('prev')">上一个</button>
        <button class="nav-button next-button" @click="emit('next')">下一个</button>
      </div>
      <CommentSection 
        :item-id="video.videoId"
        :initial-comments="comments"
        @add-comment="addComment"
        @like-comment="likeComment"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import ShareButton from './ShareButton.vue';
import CommentSection from './CommentSection.vue';

const props = defineProps({
  video: {
    type: Object,
    default: null
  }
});

const emit = defineEmits(['close', 'prev', 'next']);

const retryCount = ref(0);
const maxRetries = 3;
const isFavorite = ref(false);
const comments = ref([]);
const videoPlayer = ref(null);

// 监听视频变化，重置评论等状态
watch(
  () => props.video?.videoId,
  (newVideoId, oldVideoId) => {
    if (newVideoId && newVideoId !== oldVideoId) {
      // 当视频切换时，加载新视频的评论
      loadComments();
      retryCount.value = 0;
      // 检查新视频的收藏状态
      checkFavorite();
    }
  }
);

const handleVideoError = (e) => {
  if (retryCount.value < maxRetries) {
    retryCount.value++;
    setTimeout(() => {
      const videoElement = videoPlayer.value;
      if (videoElement && props.video) {
        videoElement.src = props.video.url + '?t=' + new Date().getTime();
        videoElement.load();
      }
    }, 1000);
  } else {
    retryCount.value = 0;
  }
};

const handleVideoLoaded = () => {
  retryCount.value = 0;
};

const handleVideoCanPlay = () => {
};

const handleVideoStalled = () => {
};

const handleVideoWaiting = () => {
};

const getLocalFavorites = () => {
  const saved = localStorage.getItem('favorites');
  return saved ? JSON.parse(saved) : [];
};

const saveLocalFavorites = (favorites) => {
  localStorage.setItem('favorites', JSON.stringify(favorites));
};

const checkFavorite = () => {
  if (!props.video) {
    isFavorite.value = false;
    return;
  }
  const favorites = getLocalFavorites();
  isFavorite.value = favorites.some(fav => (fav.itemId || fav.id) === props.video.videoId);
};

const loadComments = () => {
  if (!props.video) return;
  const videoId = props.video.videoId;
  const savedComments = localStorage.getItem(`comments_${videoId}`);
  if (savedComments) {
    try {
      comments.value = JSON.parse(savedComments);
    } catch (error) {
      comments.value = [];
    }
  } else {
    comments.value = [];
  }
};

const saveComments = () => {
  if (!props.video) return;
  const videoId = props.video.videoId;
  localStorage.setItem(`comments_${videoId}`, JSON.stringify(comments.value));
};

const toggleFavorite = () => {
  if (!props.video) return;
  const favorites = getLocalFavorites();
  
  if (isFavorite.value) {
    // 取消收藏
    const index = favorites.findIndex(fav => (fav.itemId || fav.id) === props.video.videoId);
    if (index > -1) {
      favorites.splice(index, 1);
    }
    isFavorite.value = false;
  } else {
    // 添加收藏
    favorites.push({
      itemId: props.video.videoId,
      title: props.video.title,
      description: props.video.author,
      type: 'video',
      link: props.video.url,
      savedAt: new Date().toISOString()
    });
    isFavorite.value = true;
  }
  
  saveLocalFavorites(favorites);
};

const addComment = (comment) => {
  comments.value.unshift(comment);
  saveComments();
};

// 组件挂载时检查收藏状态和加载评论
checkFavorite();
loadComments();

const likeComment = (index) => {
  // 这里可以添加评论点赞逻辑
};
</script>

<style scoped>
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

.video-keyword {
  display: inline-block;
  padding: 0.2rem 0.8rem;
  background: rgba(191, 149, 63, 0.2);
  color: #bf953f;
  border-radius: 10px;
  font-size: 0.8rem;
  margin-top: 0.5rem;
}

.video-actions {
  display: flex;
  gap: 10px;
  margin-top: 1rem;
}

.action-button {
  padding: 0.6rem 1.5rem;
  border: 1px solid rgba(191, 149, 63, 0.3);
  background: rgba(30, 30, 40, 0.7);
  color: #f5f5f5;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 1rem;
  display: flex;
  align-items: center;
  gap: 5px;
}

.action-button:hover {
  border-color: rgba(191, 149, 63, 0.6);
  background: rgba(191, 149, 63, 0.1);
}

.favorite-icon {
  font-size: 1.2rem;
  color: #ff4757;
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
</style>