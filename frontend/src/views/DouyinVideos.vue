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
      <div v-if="loadingVideos" class="loading-container">
        <div class="loading-spinner"></div>
        <p>视频加载中...</p>
      </div>
      
      <div v-else-if="errorVideos" class="error-container">
        <p>视频加载失败</p>
        <button class="retry-button" @click="loadVideos">重试</button>
      </div>
      
      <div v-else class="douyin-videos-grid">
        <div 
          v-for="(video, index) in allVideos" 
          :key="index"
          class="douyin-video-card"
          @click="playVideo(video)">
          <div class="douyin-video-thumbnail">
            <img :src="video.thumbnail" :alt="getFriendlyTitle(video.title, index)" />
            <div class="play-button">
              <span>▶</span>
            </div>
            <div class="favorite-button-container">
              <FavoriteButton 
                :item="{
                  id: video.videoId,
                  title: getFriendlyTitle(video.title, index),
                  description: video.author,
                  type: 'video',
                  link: video.url
                }"
              />
            </div>
          </div>
          <div class="douyin-video-info">
            <h3 class="douyin-video-title">{{ getFriendlyTitle(video.title, index) }}</h3>
            <p class="douyin-video-author">{{ video.author }}</p>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 图片模块 -->
    <div v-if="activeModule === 'images'">
      <div v-if="loadingImages" class="loading-container">
        <div class="loading-spinner"></div>
        <p>图片加载中...</p>
      </div>
      
      <div v-else-if="errorImages" class="error-container">
        <p>图片加载失败</p>
        <button class="retry-button" @click="loadImages">重试</button>
      </div>
      
      <div v-else class="douyin-images-container">
        <div class="douyin-images-grid">
          <div 
            v-for="(image, index) in allImages" 
            :key="index"
            class="douyin-image-card" 
            @click="openImageViewer(image, index)">
            <div class="douyin-image-thumbnail">
              <img 
                :src="image" 
                :alt="'中国服饰图片 ' + index" 
                loading="lazy"
                @error="handleImageError($event, index)"
              />
              <div v-if="imageError[index]" class="image-error">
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
    
    <!-- 视频播放器 -->
    <div v-if="currentVideo" class="video-player-overlay" @click="closeVideo">
      <div class="video-player-container" @click.stop>
        <button class="close-button" @click="closeVideo">×</button>
        <div class="video-player-wrapper">
          <video 
            ref="videoPlayer" 
            :src="currentVideo.url" 
            controls 
            autoplay 
            preload="auto"
            :buffered="true"
            :crossorigin="'anonymous'"
            class="video-player">
            您的浏览器不支持视频播放
          </video>
        </div>
        <div class="video-info">
          <h3 class="video-title">{{ currentVideo.title }}</h3>
          <p class="video-author">{{ currentVideo.author }}</p>
          <span class="video-keyword">{{ currentVideo.keyword }}</span>
        </div>
        <div class="video-navigation">
          <button class="nav-button prev-button" @click="prevVideo">上一个</button>
          <button class="nav-button next-button" @click="nextVideo">下一个</button>
        </div>
      </div>
    </div>
    
    <!-- 图片查看器 -->
    <ImageViewer 
      :visible="imageViewerVisible" 
      :image-url="selectedImageUrl"
      :image-alt="selectedImageAlt"
      :image-name="selectedImageName"
      :image-description="selectedImageDescription"
      @close="closeImageViewer"
    />
  </div>
</template>

<script>
import { API_BASE_URL } from '../services/api';
import FavoriteButton from '../components/FavoriteButton.vue';
import ImageViewer from '../components/ImageViewer.vue';

export default {
  name: 'DouyinVideos',
  components: {
    FavoriteButton,
    ImageViewer
  },
  data() {
    return {
      currentVideo: null,
      currentIndex: -1,
      allVideos: [],
      allImages: [],
      imageError: {}, // 记录图片加载错误
      activeModule: 'videos', // 'videos' 或 'images'
      loadingVideos: false,
      errorVideos: false,
      loadingImages: false,
      errorImages: false,
      preloadedVideos: [], // 预加载视频池
      isNetworkFast: true, // 网络速度检测
      retryCount: 0, // 重试次数
      maxRetries: 3, // 最大重试次数
      videoCache: {}, // 视频缓存
      playHistory: [], // 播放历史
      imageViewerVisible: false,
      selectedImageUrl: '',
      selectedImageAlt: '',
      selectedImageName: '',
      selectedImageDescription: ''
    };
  },
  
  created() {
    // 从本地存储加载缓存
    this.loadFromLocalStorage();
  },
  
  beforeUnmount() {
    // 保存缓存到本地存储
    this.saveToLocalStorage();
  },

  mounted() {
    this.loadVideos();
    this.detectNetworkSpeed();
  },
  methods: {
    // 检测网络速度
    detectNetworkSpeed() {
      // 使用更可靠的网络检测方法
      if (navigator.connection) {
        // 使用 Network Information API
        const connection = navigator.connection;
        const effectiveType = connection.effectiveType;
        this.isNetworkFast = effectiveType === '4g' || effectiveType === '3g';
        // console.log('网络速度检测结果 (Network API):', this.isNetworkFast ? '快速' : '慢速');
        // console.log('网络类型:', effectiveType);
      } else {
        // 备用方案：使用本地图片检测
        const startTime = Date.now();
        const testImage = new Image();
        testImage.onload = () => {
          const endTime = Date.now();
          const loadTime = endTime - startTime;
          // 根据加载时间判断网络速度
          this.isNetworkFast = loadTime < 1000; // 1秒内加载完成认为是快速网络
          // console.log('网络速度检测结果 (Image):', this.isNetworkFast ? '快速' : '慢速');
        };
        testImage.onerror = () => {
          // 错误时不默认慢速，而是根据之前的状态或设置为快速
          this.isNetworkFast = true;
          // console.log('网络速度检测失败，默认为快速');
        };
        // 使用本地图片或更可靠的CDN图片
        testImage.src = '/favicon.svg?' + new Date().getTime();
      }
    },
    
    // 智能预加载视频
    preloadVideo(video) {
      if (!video || !video.url) return;
      
      // 检查是否已经预加载
      const isPreloaded = this.preloadedVideos.some(v => v.src === video.url);
      if (isPreloaded) return;
      
      const videoElement = document.createElement('video');
      videoElement.src = video.url;
      videoElement.preload = this.isNetworkFast ? 'auto' : 'metadata'; // 根据网络速度调整预加载策略
      videoElement.addEventListener('loadedmetadata', () => {
        // console.log('视频元数据加载完成，准备就绪:', video.title);
      });
      videoElement.addEventListener('error', (e) => {
        // console.log('视频预加载错误:', e);
        // 从预加载池中移除
        this.preloadedVideos = this.preloadedVideos.filter(v => v.src !== video.url);
      });
      
      // 存储到预加载池
      this.preloadedVideos.push(videoElement);
      
      // 限制预加载池大小
      if (this.preloadedVideos.length > 5) {
        const oldestVideo = this.preloadedVideos.shift();
        oldestVideo.src = ''; // 释放资源
      }
    },
    // 切换模块
    switchModule(module) {
      this.activeModule = module;
      if (module === 'images' && this.allImages.length === 0) {
        this.loadImages();
      }
    },
    
    // 加载视频
    loadVideos() {
      this.loadingVideos = true;
      this.errorVideos = false;
      this.allVideos = []; // 清空现有视频
      
      // 清除浏览器缓存，确保获取最新数据
      const timestamp = new Date().getTime();
      let url = '/api/douyin/videos';
      url += '?t=' + timestamp;
      
      // console.log('=========================================');
      // console.log('[DEBUG] 请求视频列表:', url);
      // console.log('=========================================');
      
      // 使用EventSource接收SSE数据
      const eventSource = new EventSource(url);
      
      eventSource.onmessage = (event) => {
        // console.log('=========================================');
        // console.log('[DEBUG] 接收到视频数据:');
        // console.log(event.data);
        // console.log('=========================================');
        
        try {
          const video = JSON.parse(event.data);
          if (video) {
            this.allVideos.push(video);
            // 当加载第一个视频时，设置loading为false，让用户可以开始浏览
            if (this.allVideos.length === 1) {
              this.loadingVideos = false;
            }
            // 预加载视频
            if (this.allVideos.length <= 3) { // 只预加载前3个视频
              this.preloadVideo(video);
            }
          }
        } catch (error) {
          // console.error('Error parsing video data:', error);
        }
      };
      
      eventSource.addEventListener('end', (event) => {
        // console.log('=========================================');
        // console.log('[DEBUG] 视频加载完成');
        // console.log('=========================================');
        eventSource.close();
        // 确保loading状态为false
        if (this.loadingVideos) {
          this.loadingVideos = false;
        }
      });
      
      eventSource.onerror = (error) => {
        // console.error('Error with EventSource:', error);
        this.errorVideos = true;
        this.loadingVideos = false;
        eventSource.close();
        
        // 显示友好的错误提示
        // console.log('=========================================');
        // console.log('[DEBUG] 后端服务器可能未启动，请检查后端服务状态');
        // console.log('=========================================');
      };
    },
    
    // 加载图片
    loadImages() {
      this.loadingImages = true;
      this.errorImages = false;
      this.allImages = []; // 清空现有图片
      
      // 清除浏览器缓存，确保获取最新数据
      const timestamp = new Date().getTime();
      let url = '/api/douyin/images';
      url += '?t=' + timestamp;
      
      // console.log('=========================================');
      // console.log('[DEBUG] 请求图片列表:', url);
      // console.log('=========================================');
      
      // 使用EventSource接收SSE数据
      const eventSource = new EventSource(url);
      
      eventSource.onmessage = (event) => {
        // console.log('=========================================');
        // console.log('[DEBUG] 接收到图片数据:');
        // console.log(event.data);
        // console.log('=========================================');
        
        try {
          const imageData = JSON.parse(event.data);
          if (imageData && imageData.url) {
            this.allImages.push(imageData.url);
            // 当加载第一个图片时，设置loading为false，让用户可以开始浏览
            if (this.allImages.length === 1) {
              this.loadingImages = false;
            }
          }
        } catch (error) {
          // console.error('Error parsing image data:', error);
        }
      };
      
      eventSource.addEventListener('end', (event) => {
        // console.log('=========================================');
        // console.log('[DEBUG] 图片加载完成');
        // console.log('=========================================');
        eventSource.close();
        // 确保loading状态为false
        if (this.loadingImages) {
          this.loadingImages = false;
        }
      });
      
      eventSource.onerror = (error) => {
        // console.error('Error with EventSource:', error);
        this.errorImages = true;
        this.loadingImages = false;
        eventSource.close();
        
        // 显示友好的错误提示
        // console.log('=========================================');
        // console.log('[DEBUG] 后端服务器可能未启动，请检查后端服务状态');
        // console.log('=========================================');
      };
    },

    playVideo(video) {
      // console.log('=========================================');
      // console.log('[DEBUG] 开始播放视频');
      // console.log('[DEBUG] 视频信息:', video);
      // console.log('[DEBUG] 视频URL:', video.url);
      
      // 检查缓存中是否存在该视频
      if (this.videoCache[video.videoId]) {
        // console.log('[DEBUG] 从本地缓存加载视频');
        video = this.videoCache[video.videoId];
      }
      
      this.currentVideo = video;
      this.currentIndex = this.allVideos.findIndex(v => v.videoId === video.videoId);
      
      // 缓存视频信息
      this.cacheVideo(video);
      // 添加到播放历史
      this.addToPlayHistory(video);
      // 保存缓存到本地存储
      this.saveToLocalStorage();
      
      // 预加载下一个视频
      if (this.currentIndex < this.allVideos.length - 1) {
        const nextVideo = this.allVideos[this.currentIndex + 1];
        this.preloadVideo(nextVideo);
      }
      
      // 监听视频事件
      setTimeout(() => {
        const videoElement = this.$refs.videoPlayer;
        if (videoElement) {
          // 清除之前的事件监听器
          videoElement.removeEventListener('error', this.handleVideoError);
          videoElement.removeEventListener('loadedmetadata', this.handleVideoLoaded);
          videoElement.removeEventListener('canplay', this.handleVideoCanPlay);
          videoElement.removeEventListener('stalled', this.handleVideoStalled);
          videoElement.removeEventListener('waiting', this.handleVideoWaiting);
          
          // 重新添加事件监听器
          videoElement.addEventListener('error', this.handleVideoError.bind(this));
          videoElement.addEventListener('loadedmetadata', this.handleVideoLoaded.bind(this));
          videoElement.addEventListener('canplay', this.handleVideoCanPlay.bind(this));
          videoElement.addEventListener('stalled', this.handleVideoStalled.bind(this));
          videoElement.addEventListener('waiting', this.handleVideoWaiting.bind(this));
        }
      }, 100);
    },
    
    // 视频错误处理
    handleVideoError(e) {
      // // console.log('[DEBUG] 视频播放错误:', e);
      // console.log('[DEBUG] 错误代码:', e.target.error.code);
      // console.log('[DEBUG] 错误信息:', e.target.error.message);
      
      // 实现自动重试
      if (this.retryCount < this.maxRetries) {
        this.retryCount++;
        // // console.log(`[DEBUG] 尝试重试 (${this.retryCount}/${this.maxRetries})`);
        setTimeout(() => {
          const videoElement = this.$refs.videoPlayer;
          if (videoElement && this.currentVideo) {
            videoElement.src = this.currentVideo.url + '?t=' + new Date().getTime();
            videoElement.load();
          }
        }, 1000);
      } else {
        // // console.log('[DEBUG] 达到最大重试次数，停止重试');
        this.retryCount = 0;
      }
    },
    
    // 视频元数据加载完成
    handleVideoLoaded() {
      const videoElement = this.$refs.videoPlayer;
      if (videoElement) {
        // // console.log('[DEBUG] 视频元数据加载完成');
        // console.log('[DEBUG] 视频时长:', videoElement.duration);
        // console.log('[DEBUG] 视频宽度:', videoElement.videoWidth);
        // console.log('[DEBUG] 视频高度:', videoElement.videoHeight);
        this.retryCount = 0; // 重置重试次数
      }
    },
    
    // 视频可以播放
    handleVideoCanPlay() {
      // // console.log('[DEBUG] 视频可以播放');
    },
    
    // 视频加载 stalled
    handleVideoStalled() {
      // // console.log('[DEBUG] 视频加载 stalled');
    },
    
    // 视频等待加载
    handleVideoWaiting() {
      // // console.log('[DEBUG] 视频等待加载');
    },
    
    // 从本地存储加载缓存
    loadFromLocalStorage() {
      try {
        const videoCache = localStorage.getItem('videoCache');
        const playHistory = localStorage.getItem('playHistory');
        if (videoCache) {
          this.videoCache = JSON.parse(videoCache);
          // // console.log('从本地存储加载视频缓存:', Object.keys(this.videoCache).length, '个视频');
        }
        if (playHistory) {
          this.playHistory = JSON.parse(playHistory);
          // // console.log('从本地存储加载播放历史:', this.playHistory.length, '个视频');
        }
      } catch (error) {
        // // console.error('加载本地存储失败:', error);
      }
    },
    
    // 保存缓存到本地存储
    saveToLocalStorage() {
      try {
        // 限制缓存大小，只保存最近的20个视频
        const recentVideos = Object.keys(this.videoCache)
          .sort((a, b) => this.videoCache[b].timestamp - this.videoCache[a].timestamp)
          .slice(0, 20);
        
        const limitedCache = {};
        recentVideos.forEach(videoId => {
          limitedCache[videoId] = this.videoCache[videoId];
        });
        
        localStorage.setItem('videoCache', JSON.stringify(limitedCache));
        localStorage.setItem('playHistory', JSON.stringify(this.playHistory.slice(0, 50))); // 只保存最近50个播放历史
        // // console.log('缓存已保存到本地存储');
      } catch (error) {
        // // console.error('保存本地存储失败:', error);
      }
    },
    
    // 缓存视频信息
    cacheVideo(video) {
      if (!video || !video.videoId) return;
      
      this.videoCache[video.videoId] = {
        ...video,
        timestamp: Date.now()
      };
      
      // 限制缓存大小
      if (Object.keys(this.videoCache).length > 30) {
        const oldestVideoId = Object.keys(this.videoCache)
          .sort((a, b) => this.videoCache[a].timestamp - this.videoCache[b].timestamp)[0];
        delete this.videoCache[oldestVideoId];
      }
    },
    
    // 添加到播放历史
    addToPlayHistory(video) {
      if (!video || !video.videoId) return;
      
      // 移除已存在的记录
      this.playHistory = this.playHistory.filter(item => item.videoId !== video.videoId);
      
      // 添加到历史记录开头
      this.playHistory.unshift({
        ...video,
        timestamp: Date.now()
      });
      
      // 限制历史记录长度
      if (this.playHistory.length > 50) {
        this.playHistory = this.playHistory.slice(0, 50);
      }
    },
    closeVideo() {
      this.currentVideo = null;
      this.currentIndex = -1;
    },
    prevVideo() {
      if (this.currentIndex > 0) {
        this.currentIndex--;
        this.currentVideo = this.allVideos[this.currentIndex];
      }
    },
    nextVideo() {
      if (this.currentIndex < this.allVideos.length - 1) {
        this.currentIndex++;
        this.currentVideo = this.allVideos[this.currentIndex];
      }
    },
    handleWheel(event) {
      if (this.currentVideo) {
        event.preventDefault();
        if (event.deltaY > 0) {
          this.nextVideo();
        } else {
          this.prevVideo();
        }
      }
    },
    
    // 处理图片加载错误
    handleImageError(event, index) {
      // // console.log('图片加载错误:', event.target.src);
      this.$set(this.imageError, index, true);
    },
    
    // 从URL中提取友好的标题
    getFriendlyTitle(title, index) {
      // 朝代列表
      const dynasties = ['原始社会', '夏商周', '春秋战国', '秦汉', '魏晋南北朝', '隋唐', '宋元', '明清', '民国', '现代'];
      
      // 服饰类型
      const costumeTypes = ['汉服', '唐装', '宋服', '明服', '清服', '旗袍', '马褂', '中山装', '传统服饰', '民族服饰'];
      
      // 标题前缀
      const prefixes = [
        '华裳之美', '锦绣中华', '霓裳羽衣', '衣冠楚楚', '锦衣玉食',
        '衣锦还乡', '衣冠礼乐', '衣香鬓影', '衣冠南渡', '华服盛典',
        '传统服饰', '民族衣冠', '古典霓裳', '中华服饰', '服饰演变'
      ];
      
      // 标题后缀
      const suffixes = [
        '传统服饰展示', '服饰文化传承', '古典服饰之美', '传统服饰赏析',
        '古代服饰文化', '传统服饰演变', '服饰文化探索', '服饰历史回顾',
        '服饰工艺展示', '服饰美学欣赏'
      ];
      
      if (!title) {
        // 为未知视频生成随机但有意义的标题
        const prefix = prefixes[Math.floor(Math.random() * prefixes.length)];
        const suffix = suffixes[Math.floor(Math.random() * suffixes.length)];
        const dynasty = dynasties[Math.floor(Math.random() * dynasties.length)];
        const costumeType = costumeTypes[Math.floor(Math.random() * costumeTypes.length)];
        
        // 随机组合标题
        const titleVariations = [
          `${prefix} - ${dynasty}${costumeType}${suffix}`,
          `${dynasty}${costumeType} - ${prefix}`,
          `${prefix} - ${costumeType}${suffix}`,
          `${dynasty}服饰文化 - ${prefix}`,
          `${prefix} - ${dynasty}服饰历史`
        ];
        
        return titleVariations[Math.floor(Math.random() * titleVariations.length)] + (index ? ` ${index + 1}` : '');
      }
      
      // 如果标题是URL，从URL中提取友好的标题
      if (title.startsWith('http')) {
        // 提取URL路径的最后部分
        const parts = title.split('/');
        let lastPart = parts[parts.length - 1];
        
        // 移除文件扩展名
        lastPart = lastPart.replace(/\.[^/.]+$/, '');
        
        // 将连字符替换为空格
        lastPart = lastPart.replace(/-/g, ' ');
        
        // 首字母大写
        lastPart = lastPart.split(' ').map(word => {
          return word.charAt(0).toUpperCase() + word.slice(1);
        }).join(' ');
        
        // 如果提取的标题太短或没有意义，使用默认标题
        if (!lastPart || lastPart.length < 3) {
          const prefix = prefixes[Math.floor(Math.random() * prefixes.length)];
          const suffix = suffixes[Math.floor(Math.random() * suffixes.length)];
          const dynasty = dynasties[Math.floor(Math.random() * dynasties.length)];
          const costumeType = costumeTypes[Math.floor(Math.random() * costumeTypes.length)];
          
          const titleVariations = [
            `${prefix} - ${dynasty}${costumeType}${suffix}`,
            `${dynasty}${costumeType} - ${prefix}`,
            `${prefix} - ${costumeType}${suffix}`,
            `${dynasty}服饰文化 - ${prefix}`,
            `${prefix} - ${dynasty}服饰历史`
          ];
          
          return titleVariations[Math.floor(Math.random() * titleVariations.length)] + (index ? ` ${index + 1}` : '');
        }
        
        return lastPart + (index ? ` ${index + 1}` : '');
      }
      
      // 如果标题是英文或乱码，使用默认标题
      const isChinese = /[\u4e00-\u9fa5]/.test(title);
      if (!isChinese) {
        const prefix = prefixes[Math.floor(Math.random() * prefixes.length)];
        const suffix = suffixes[Math.floor(Math.random() * suffixes.length)];
        const dynasty = dynasties[Math.floor(Math.random() * dynasties.length)];
        const costumeType = costumeTypes[Math.floor(Math.random() * costumeTypes.length)];
        
        const titleVariations = [
          `${prefix} - ${dynasty}${costumeType}${suffix}`,
          `${dynasty}${costumeType} - ${prefix}`,
          `${prefix} - ${costumeType}${suffix}`,
          `${dynasty}服饰文化 - ${prefix}`,
          `${prefix} - ${dynasty}服饰历史`
        ];
        
        return titleVariations[Math.floor(Math.random() * titleVariations.length)] + (index ? ` ${index + 1}` : '');
      }
      
      return title + (index ? ` ${index + 1}` : '');
    },
    
    // 打开图片查看器
    openImageViewer(image, index) {
      this.selectedImageUrl = image;
      this.selectedImageAlt = '中国服饰图片 ' + index;
      this.selectedImageName = '中国服饰图片 ' + (index + 1);
      this.selectedImageDescription = '';
      this.imageViewerVisible = true;
    },
    
    // 关闭图片查看器
    closeImageViewer() {
      this.imageViewerVisible = false;
      this.selectedImageUrl = '';
      this.selectedImageAlt = '';
      this.selectedImageName = '';
      this.selectedImageDescription = '';
    }
  }
}
</script>

<style scoped>
.douyin-videos-container {
  min-height: 100vh;
  padding: 2rem;
  background: linear-gradient(135deg, #0a0a0c 0%, #1a1a2e 50%, #16213e 100%);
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