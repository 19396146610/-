<template>
  <div v-if="video" class="video-player-overlay" @click="$emit('close')">
    <div class="video-player-container" @click.stop>
      <button class="close-button" @click="$emit('close')">×</button>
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
      </div>
      <div class="video-navigation">
        <button class="nav-button prev-button" @click="$emit('prev')">上一个</button>
        <button class="nav-button next-button" @click="$emit('next')">下一个</button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'VideoPlayer',
  props: {
    video: {
      type: Object,
      default: null
    }
  },
  emits: ['close', 'prev', 'next'],
  data() {
    return {
      retryCount: 0,
      maxRetries: 3
    };
  },
  methods: {
    handleVideoError(e) {
      if (this.retryCount < this.maxRetries) {
        this.retryCount++;
        setTimeout(() => {
          const videoElement = this.$refs.videoPlayer;
          if (videoElement && this.video) {
            videoElement.src = this.video.url + '?t=' + new Date().getTime();
            videoElement.load();
          }
        }, 1000);
      } else {
        this.retryCount = 0;
      }
    },
    handleVideoLoaded() {
      this.retryCount = 0;
    },
    handleVideoCanPlay() {
    },
    handleVideoStalled() {
    },
    handleVideoWaiting() {
    }
  }
}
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