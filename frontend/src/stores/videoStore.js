import { defineStore } from 'pinia';
import localStorageService from '../services/localStorageService';

export const useVideoStore = defineStore('video', {
  state: () => ({
    videos: [],
    loading: false,
    error: false,
    currentVideo: null,
    currentIndex: -1,
    preloadedVideos: [],
    isNetworkFast: true,
    videoCache: {},
    playHistory: []
  }),
  
  getters: {
    allVideos: (state) => state.videos,
    isLoading: (state) => state.loading,
    hasError: (state) => state.error,
    currentPlayingVideo: (state) => state.currentVideo,
    playHistoryList: (state) => state.playHistory
  },
  
  actions: {
    detectNetworkSpeed() {
      if (navigator.connection) {
        const connection = navigator.connection;
        const effectiveType = connection.effectiveType;
        this.isNetworkFast = effectiveType === '4g' || effectiveType === '3g';
      } else {
        const startTime = Date.now();
        const testImage = new Image();
        testImage.onload = () => {
          const endTime = Date.now();
          const loadTime = endTime - startTime;
          this.isNetworkFast = loadTime < 1000;
        };
        testImage.onerror = () => {
          this.isNetworkFast = true;
        };
        testImage.src = '/favicon.svg?' + new Date().getTime();
      }
    },
    
    preloadVideo(video) {
      if (!video || !video.url) return;
      
      const isPreloaded = this.preloadedVideos.some(v => v.src === video.url);
      if (isPreloaded) return;
      
      const videoElement = document.createElement('video');
      videoElement.src = video.url;
      videoElement.preload = this.isNetworkFast ? 'auto' : 'metadata';
      videoElement.addEventListener('loadedmetadata', () => {
      });
      videoElement.addEventListener('error', (e) => {
        this.preloadedVideos = this.preloadedVideos.filter(v => v.src !== video.url);
      });
      
      this.preloadedVideos.push(videoElement);
      
      // 根据网络速度动态调整预加载池大小
      const maxPreload = this.isNetworkFast ? 5 : 3;
      if (this.preloadedVideos.length > maxPreload) {
        const oldestVideo = this.preloadedVideos.shift();
        oldestVideo.src = '';
      }
    },
    
    // 批量预加载视频
    preloadVideos(videos) {
      if (!videos || videos.length === 0) return;
      
      const count = this.isNetworkFast ? 3 : 2;
      const videosToPreload = videos.slice(0, count);
      
      videosToPreload.forEach(video => {
        this.preloadVideo(video);
      });
    },
    
    async loadVideos() {
      this.loading = true;
      this.error = false;
      this.videos = [];
      
      try {
        // 尝试从后端加载数据
        const timestamp = new Date().getTime();
        let url = '/api/douyin/videos';
        url += '?t=' + timestamp;
        
        await new Promise((resolve, reject) => {
          const eventSource = new EventSource(url);
          
          eventSource.onmessage = (event) => {
            try {
              const video = JSON.parse(event.data);
              if (video) {
                this.videos.push(video);
                if (this.videos.length === 1) {
                  this.loading = false;
                }
                if (this.videos.length <= 3) {
                  this.preloadVideo(video);
                }
              }
            } catch (error) {
            }
          };
          
          eventSource.addEventListener('end', (event) => {
            eventSource.close();
            if (this.loading) {
              this.loading = false;
            }
            // 保存到本地存储
            localStorageService.storeVideos(this.videos).catch(err => {
              console.error('保存视频到本地存储失败:', err);
            });
            resolve();
          });
          
          eventSource.onerror = (error) => {
            this.error = true;
            this.loading = false;
            eventSource.close();
            // 尝试从本地存储加载
            this.loadVideosFromLocal().then(() => {
              resolve();
            }).catch(() => {
              reject(error);
            });
          };
        });
      } catch (error) {
        this.error = true;
        this.loading = false;
        // 尝试从本地存储加载
        await this.loadVideosFromLocal();
      }
    },
    
    // 从本地存储加载视频
    async loadVideosFromLocal() {
      try {
        const localVideos = await localStorageService.getVideos();
        if (localVideos && localVideos.length > 0) {
          this.videos = localVideos;
          this.error = false;
          this.loading = false;
        }
      } catch (error) {
        console.error('从本地存储加载视频失败:', error);
      }
    },
    
    playVideo(video) {
      if (this.videoCache[video.videoId]) {
        video = this.videoCache[video.videoId];
      }
      
      this.currentVideo = video;
      this.currentIndex = this.videos.findIndex(v => v.videoId === video.videoId);
      
      this.cacheVideo(video);
      this.addToPlayHistory(video);
      this.saveToLocalStorage();
      
      if (this.currentIndex < this.videos.length - 1) {
        const nextVideo = this.videos[this.currentIndex + 1];
        this.preloadVideo(nextVideo);
      }
    },
    
    closeVideo() {
      this.currentVideo = null;
      this.currentIndex = -1;
    },
    
    prevVideo() {
      if (this.currentIndex > 0) {
        this.currentIndex--;
        this.currentVideo = this.videos[this.currentIndex];
      }
    },
    
    nextVideo() {
      if (this.currentIndex < this.videos.length - 1) {
        this.currentIndex++;
        this.currentVideo = this.videos[this.currentIndex];
      }
    },
    
    cacheVideo(video) {
      if (!video || !video.videoId) return;
      
      this.videoCache[video.videoId] = {
        ...video,
        timestamp: Date.now()
      };
      
      if (Object.keys(this.videoCache).length > 30) {
        const oldestVideoId = Object.keys(this.videoCache)
          .sort((a, b) => this.videoCache[a].timestamp - this.videoCache[b].timestamp)[0];
        delete this.videoCache[oldestVideoId];
      }
    },
    
    addToPlayHistory(video) {
      if (!video || !video.videoId) return;
      
      this.playHistory = this.playHistory.filter(item => item.videoId !== video.videoId);
      
      this.playHistory.unshift({
        ...video,
        timestamp: Date.now()
      });
      
      if (this.playHistory.length > 50) {
        this.playHistory = this.playHistory.slice(0, 50);
      }
    },
    
    loadFromLocalStorage() {
      try {
        const videoCache = localStorage.getItem('videoCache');
        const playHistory = localStorage.getItem('playHistory');
        if (videoCache) {
          this.videoCache = JSON.parse(videoCache);
        }
        if (playHistory) {
          this.playHistory = JSON.parse(playHistory);
        }
      } catch (error) {
      }
    },
    
    saveToLocalStorage() {
      try {
        const recentVideos = Object.keys(this.videoCache)
          .sort((a, b) => this.videoCache[b].timestamp - this.videoCache[a].timestamp)
          .slice(0, 20);
        
        const limitedCache = {};
        recentVideos.forEach(videoId => {
          limitedCache[videoId] = this.videoCache[videoId];
        });
        
        localStorage.setItem('videoCache', JSON.stringify(limitedCache));
        localStorage.setItem('playHistory', JSON.stringify(this.playHistory.slice(0, 50)));
      } catch (error) {
      }
    }
  }
});