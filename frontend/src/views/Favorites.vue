<template>
  <div class="favorites-container">
    <div class="favorites-header">
      <h1 class="favorites-title">我的收藏</h1>
      <p class="favorites-subtitle">查看您收藏的服饰文化内容</p>
    </div>
    
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p>加载收藏中...</p>
    </div>
    
    <div v-else-if="error" class="error-container">
      <p>加载收藏失败</p>
      <button class="retry-button" @click="loadFavorites">重试</button>
    </div>
    
    <div v-else-if="favorites.length === 0" class="empty-container">
      <div class="empty-icon">📂</div>
      <h3>暂无收藏</h3>
      <p>浏览服饰文化内容并添加到收藏</p>
      <router-link to="/periods" class="browse-button">开始浏览</router-link>
    </div>
    
    <div v-else class="favorites-content">
      <!-- 收藏分类标签 -->
      <div class="favorites-tabs">
        <button 
          class="tab-button" 
          :class="{ active: activeTab === 'all' }" 
          @click="activeTab = 'all'">
          全部
        </button>
        <button 
          class="tab-button" 
          :class="{ active: activeTab === 'video' }" 
          @click="activeTab = 'video'">
          视频
        </button>
        <button 
          class="tab-button" 
          :class="{ active: activeTab === 'image' }" 
          @click="activeTab = 'image'">
          图片
        </button>
        <button 
          class="tab-button" 
          :class="{ active: activeTab === 'period' }" 
          @click="activeTab = 'period'">
          服饰时期
        </button>
        <button 
          class="tab-button" 
          :class="{ active: activeTab === 'seller' }" 
          @click="activeTab = 'seller'">
          关注商家
        </button>
      </div>
      
      <!-- 收藏列表 -->
      <div class="favorites-grid">
        <!-- 商家卡片 -->
        <div 
          v-for="(seller, index) in filteredFavorites" 
          :key="seller.name || index"
          class="favorite-card"
          @click="navigateToItem(seller)"
        >
          <!-- 商家卡片 -->
          <div v-if="activeTab === 'seller'" class="seller-card-content">
            <div class="seller-card-header">
              <div class="seller-avatar">
                <img :src="seller.avatar" :alt="seller.name" />
              </div>
              <div class="seller-info">
                <h3 class="seller-name">{{ seller.name }}</h3>
                <div class="seller-rating">
                  <span class="stars">{{ '⭐'.repeat(Math.floor(seller.rating)) }}{{ seller.rating % 1 >= 0.5 ? '⭐' : '' }}</span>
                  <span class="rating-text">{{ seller.rating }}分</span>
                </div>
              </div>
              <button 
                class="remove-button" 
                @click.stop="removeFavorite(seller)"
                :title="'取消关注'"
              >
                ×
              </button>
            </div>
            <div class="seller-card-footer">
              <span class="favorite-card-type">商家</span>
            </div>
          </div>
          
          <!-- 普通收藏卡片 -->
          <div v-else class="favorite-card-content">
            <div class="favorite-card-header">
              <h3 class="favorite-card-title">{{ seller.title }}</h3>
              <div class="card-actions">
                <button 
                  v-if="canDownload(seller)"
                  class="download-button" 
                  @click.stop="downloadItem(seller)"
                  :title="'下载'"
                >
                  💾
                </button>
                <button 
                  class="remove-button" 
                  @click.stop="removeFavorite(seller)"
                  :title="'移除收藏'"
                >
                  ×
                </button>
              </div>
            </div>
            <p class="favorite-card-description">{{ seller.description }}</p>
            <div class="favorite-card-footer">
              <span class="favorite-card-type">{{ getTypeLabel(seller.type) }}</span>
              <span class="favorite-card-date">{{ formatDate(seller.savedAt) }}</span>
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
            :src="currentVideo.link" 
            controls 
            autoplay 
            preload="auto"
            class="video-player">
            您的浏览器不支持视频播放
          </video>
        </div>
        <div class="video-info">
          <h3 class="video-title">{{ currentVideo.title }}</h3>
          <p class="video-author">{{ currentVideo.description }}</p>
        </div>
        <div class="video-navigation">
          <button class="nav-button prev-button" @click="prevVideo">上一个</button>
          <button class="nav-button next-button" @click="nextVideo">下一个</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Favorites',
  data() {
    return {
      favorites: [],
      favoriteSellers: [],
      loading: false,
      error: false,
      activeTab: 'all',
      currentVideo: null,
      currentIndex: -1
    };
  },
  computed: {
    filteredFavorites() {
      if (this.activeTab === 'all') {
        return this.favorites;
      } else if (this.activeTab === 'seller') {
        return this.favoriteSellers;
      }
      return this.favorites.filter(fav => fav.type === this.activeTab);
    }
  },
  mounted() {
    this.loadFavorites();
    this.loadFavoriteSellers();
  },
  methods: {
    async loadFavorites() {
      // 获取当前登录用户
      const user = localStorage.getItem('user');
      if (!user) {
        // 如果未登录，使用localStorage
        this.loadLocalFavorites();
        return;
      }

      this.loading = true;
      this.error = false;

      try {
        const username = JSON.parse(user).username;
        const response = await fetch(`/api/favorites/user/${username}`);
        
        if (response.ok) {
          const data = await response.json();
          this.favorites = data;
        } else {
          // 如果API失败，使用localStorage
          this.loadLocalFavorites();
        }
      } catch (error) {
        // console.error('加载收藏失败:', error);
        // 如果出错，使用localStorage
        this.loadLocalFavorites();
      } finally {
        this.loading = false;
      }
    },
    loadLocalFavorites() {
      const saved = localStorage.getItem('favorites');
      this.favorites = saved ? JSON.parse(saved) : [];
    },
    loadFavoriteSellers() {
      const saved = localStorage.getItem('favoriteSellers');
      this.favoriteSellers = saved ? JSON.parse(saved) : [];
    },
    async removeFavorite(favorite) {
      // 检查是否是商家
      if (this.activeTab === 'seller') {
        this.removeFavoriteSeller(favorite);
        return;
      }
      
      // 获取当前登录用户
      const user = localStorage.getItem('user');
      if (!user) {
        // 如果未登录，使用localStorage
        this.removeLocalFavorite(favorite);
        return;
      }

      try {
        const username = JSON.parse(user).username;
        // 获取正确的itemId，优先使用itemId，如果没有则使用id
        const itemId = favorite.itemId || favorite.id;
        
        // // console.log('删除收藏:', { username, itemId, favorite });
        
        const response = await fetch(`/api/favorites/user/${username}/item/${itemId}`, {
          method: 'DELETE'
        });
        
        if (response.ok) {
          // 从列表中移除，使用itemId作为唯一标识
          this.favorites = this.favorites.filter(fav => (fav.itemId || fav.id) !== itemId);
          // // console.log('删除成功，已从前端列表移除');
        } else {
          const errorText = await response.text();
          // // console.error('删除失败:', errorText);
          alert('删除收藏失败: ' + errorText);
        }
      } catch (error) {
        // // console.error('移除收藏失败:', error);
        alert('删除收藏失败，请检查网络连接');
      }
    },
    removeFavoriteSeller(seller) {
      const saved = localStorage.getItem('favoriteSellers');
      if (saved) {
        let favoriteSellers = JSON.parse(saved);
        favoriteSellers = favoriteSellers.filter(s => s.name !== seller.name);
        localStorage.setItem('favoriteSellers', JSON.stringify(favoriteSellers));
        this.favoriteSellers = favoriteSellers;
        // console.log('关注的商家已删除:', seller.name);
      }
    },
    removeLocalFavorite(favorite) {
      const saved = localStorage.getItem('favorites');
      if (saved) {
        let favorites = JSON.parse(saved);
        const itemId = favorite.itemId || favorite.id;
        favorites = favorites.filter(fav => (fav.itemId || fav.id) !== itemId);
        localStorage.setItem('favorites', JSON.stringify(favorites));
        this.favorites = favorites;
        // console.log('本地收藏已删除:', itemId);
      }
    },
    navigateToItem(favorite) {
      // 检查是否是商家
      if (this.activeTab === 'seller') {
        // 跳转到购物页面，带上商家参数
        this.$router.push(`/shopping?seller=${encodeURIComponent(favorite.name)}`);
        return;
      }
      
      if (favorite.link) {
        // 对于视频类型，使用内置播放器
        if (favorite.type === 'video') {
          this.playVideo(favorite);
        } else if (favorite.link.startsWith('http://') || favorite.link.startsWith('https://')) {
          // 其他外部链接在新标签页中打开
          window.open(favorite.link, '_blank');
        } else {
          // 内部路由使用router.push
          this.$router.push(favorite.link);
        }
      }
    },
    getTypeLabel(type) {
      const typeMap = {
        'video': '视频',
        'image': '图片',
        'period': '服饰时期',
        'culture': '服饰文化',
        'seller': '商家'
      };
      return typeMap[type] || type;
    },
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return date.toLocaleString();
    },
    canDownload(favorite) {
      // 只有视频和图片可以下载
      return favorite.type === 'video' || favorite.type === 'image';
    },
    downloadItem(favorite) {
      if (!favorite.link) return;
      
      // 创建一个隐藏的<a>标签来触发下载
      const link = document.createElement('a');
      link.href = favorite.link;
      link.target = '_blank';
      
      // 对于图片，设置download属性
      if (favorite.type === 'image') {
        // 提取文件名或使用默认文件名
        const fileName = this.getFileName(favorite.link) || 'download.jpg';
        link.download = fileName;
      }
      
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    },
    getFileName(url) {
      // 从URL中提取文件名
      const parts = url.split('/');
      const lastPart = parts[parts.length - 1];
      return lastPart || null;
    },
    playVideo(video) {
      this.currentVideo = video;
      this.currentIndex = this.filteredFavorites.findIndex(v => v.itemId === video.itemId);
    },
    closeVideo() {
      this.currentVideo = null;
      this.currentIndex = -1;
    },
    prevVideo() {
      if (this.currentIndex > 0) {
        this.currentIndex--;
        this.currentVideo = this.filteredFavorites[this.currentIndex];
      }
    },
    nextVideo() {
      if (this.currentIndex < this.filteredFavorites.length - 1) {
        this.currentIndex++;
        this.currentVideo = this.filteredFavorites[this.currentIndex];
      }
    }
  }
};
</script>

<style scoped>
.favorites-container {
  min-height: 100vh;
  padding: 2rem;
  color: #f5f5f5;
  font-family: 'ZCOOL XiaoWei', serif;
}

.favorites-header {
  text-align: center;
  margin-bottom: 2rem;
  padding-top: 2rem;
}

.favorites-title {
  font-size: 3rem;
  margin-bottom: 1rem;
  background: linear-gradient(90deg, #bf953f, #fcf6ba, #b38728);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 0.1em;
}

.favorites-subtitle {
  font-size: 1.2rem;
  color: #888;
  margin-bottom: 2rem;
  letter-spacing: 0.05em;
}

/* 标签样式 */
.favorites-tabs {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-bottom: 3rem;
  flex-wrap: wrap;
}

.tab-button {
  padding: 0.6rem 1.5rem;
  border: 1px solid rgba(191, 149, 63, 0.3);
  background: rgba(30, 30, 40, 0.7);
  color: #f5f5f5;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 1rem;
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

/* 收藏网格 */
.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 2rem;
  max-width: 1200px;
  margin: 0 auto;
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

.favorite-card-content {
  padding: 1.5rem;
}

/* 商家卡片样式 */
.seller-card-content {
  padding: 1.5rem;
}

.seller-card-header {
  display: flex;
  align-items: center;
  margin-bottom: 1rem;
}

.seller-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  overflow: hidden;
  margin-right: 1.5rem;
}

.seller-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.seller-info {
  flex: 1;
}

.seller-name {
  font-size: 1.2rem;
  margin: 0 0 0.5rem 0;
  color: #fcf6ba;
  font-weight: bold;
}

.seller-rating {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #888;
  font-size: 0.9rem;
}

.seller-rating .stars {
  color: #bf953f;
}

.seller-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.8rem;
  color: #666;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(191, 149, 63, 0.1);
}

.favorite-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.card-actions {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.download-button {
  background: rgba(59, 130, 246, 0.2);
  border: 1px solid rgba(59, 130, 246, 0.4);
  color: #3b82f6;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.9rem;
  line-height: 1;
}

.download-button:hover {
  background: rgba(59, 130, 246, 0.4);
  transform: scale(1.1);
}

.favorite-card-title {
  font-size: 1.2rem;
  margin: 0;
  color: #fcf6ba;
  font-weight: bold;
  flex: 1;
  margin-right: 1rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.remove-button {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.8) 0%, rgba(220, 38, 38, 0.8) 100%);
  border: 2px solid rgba(255, 255, 255, 0.3);
  color: #ffffff;
  border-radius: 50%;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 1.3rem;
  line-height: 1;
  font-weight: bold;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.4);
  z-index: 10;
  position: relative;
}

.remove-button:hover {
  background: linear-gradient(135deg, rgba(239, 68, 68, 1) 0%, rgba(220, 38, 38, 1) 100%);
  transform: scale(1.15);
  box-shadow: 0 4px 15px rgba(239, 68, 68, 0.6);
}

.favorite-card-description {
  font-size: 0.9rem;
  color: #888;
  margin-bottom: 1rem;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.favorite-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.8rem;
  color: #666;
}

.favorite-card-type {
  background: rgba(191, 149, 63, 0.2);
  color: #bf953f;
  padding: 0.2rem 0.8rem;
  border-radius: 10px;
}

/* 空状态 */
.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem;
  text-align: center;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.empty-container h3 {
  font-size: 1.5rem;
  margin-bottom: 0.5rem;
  color: #f5f5f5;
}

.empty-container p {
  font-size: 1.1rem;
  color: #888;
  margin-bottom: 2rem;
}

.browse-button {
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
  text-decoration: none;
  display: inline-block;
}

.browse-button:hover {
  background: linear-gradient(135deg, #fcf6ba, #bf953f);
  transform: scale(1.05);
}

/* 加载和错误样式 */
.loading-container,
.error-container {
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

/* 响应式设计 */
@media (max-width: 768px) {
  .favorites-container {
    padding: 1rem;
  }
  
  .favorites-title {
    font-size: 2rem;
  }
  
  .favorites-tabs {
    flex-direction: column;
    align-items: center;
  }
  
  .tab-button {
    width: 80%;
    text-align: center;
  }
  
  .favorites-grid {
    grid-template-columns: 1fr;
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