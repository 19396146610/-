<template>
  <button 
    class="favorite-button"
    :class="{ favorited: isFavorited }"
    @click="toggleFavorite"
    :title="isFavorited ? '取消收藏' : '添加收藏'"
  >
    <span class="heart-icon">{{ isFavorited ? '❤️' : '🤍' }}</span>
  </button>
</template>

<script>
export default {
  name: 'FavoriteButton',
  props: {
    item: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      isFavorited: false,
      loading: false
    };
  },
  mounted() {
    this.checkFavorite();
    // 监听localStorage中favorites变化
    window.addEventListener('storage', this.handleStorageChange);
  },
  beforeUnmount() {
    window.removeEventListener('storage', this.handleStorageChange);
  },
  methods: {
    async checkFavorite() {
      // 获取当前登录用户
      const user = localStorage.getItem('user');
      if (!user) {
        // 如果未登录，使用localStorage作为fallback
        this.checkLocalStorageFavorite();
        return;
      }

      try {
        const username = JSON.parse(user).username;
        const response = await fetch(`/api/favorites/user/${username}/item/${this.item.id}`);
        if (response.ok) {
          const isFav = await response.json();
          this.isFavorited = isFav;
        } else {
          // 如果API失败，使用localStorage作为fallback
          this.checkLocalStorageFavorite();
        }
      } catch (error) {
        // console.error('检查收藏状态失败:', error);
        // 如果出错，使用localStorage作为fallback
        this.checkLocalStorageFavorite();
      }
    },
    checkLocalStorageFavorite() {
      const favorites = this.getLocalFavorites();
      this.isFavorited = favorites.some(fav => (fav.itemId || fav.id) === this.item.id);
    },
    getLocalFavorites() {
      const saved = localStorage.getItem('favorites');
      return saved ? JSON.parse(saved) : [];
    },
    saveLocalFavorites(favorites) {
      localStorage.setItem('favorites', JSON.stringify(favorites));
    },
    async toggleFavorite() {
      // 获取当前登录用户
      const user = localStorage.getItem('user');
      if (!user) {
        // 如果未登录，使用localStorage
        this.toggleLocalFavorite();
        return;
      }

      this.loading = true;
      try {
        const username = JSON.parse(user).username;
        
        if (this.isFavorited) {
          // 取消收藏
          const response = await fetch(`/api/favorites/user/${username}/item/${this.item.id}`, {
            method: 'DELETE'
          });
          if (response.ok) {
            this.isFavorited = false;
          }
        } else {
          // 添加收藏
          const favorite = {
            itemId: this.item.id,
            title: this.item.title || this.item.period || this.item.name,
            description: this.item.description || '',
            type: this.item.type || 'period',
            link: this.item.link || `/period/${this.item.id}`,
            username: username
          };
          
          const response = await fetch('/api/favorites', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json'
            },
            body: JSON.stringify(favorite)
          });
          
          if (response.ok) {
            this.isFavorited = true;
          }
        }
      } catch (error) {
        // console.error('切换收藏状态失败:', error);
        // 如果API失败，使用localStorage作为fallback
        this.toggleLocalFavorite();
      } finally {
        this.loading = false;
      }
    },
    toggleLocalFavorite() {
      const favorites = this.getLocalFavorites();
      
      if (this.isFavorited) {
        // 使用itemId或id来查找并删除
        const index = favorites.findIndex(fav => (fav.itemId || fav.id) === this.item.id);
        if (index > -1) {
          favorites.splice(index, 1);
        }
        this.isFavorited = false;
      } else {
        favorites.push({
          itemId: this.item.id,
          title: this.item.title || this.item.period || this.item.name,
          description: this.item.description || '',
          type: this.item.type || 'period',
          link: this.item.link || `/period/${this.item.id}`,
          savedAt: new Date().toISOString()
        });
        this.isFavorited = true;
      }
      
      this.saveLocalFavorites(favorites);
    },
    handleStorageChange(event) {
      if (event.key === 'favorites') {
        this.checkLocalStorageFavorite();
      }
    }
  }
};
</script>

<style scoped>
.favorite-button {
  background: rgba(30, 30, 40, 0.8);
  border: 2px solid var(--border);
  border-radius: 50%;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.favorite-button:hover {
  transform: scale(1.1);
  border-color: rgba(191, 149, 63, 0.5);
  box-shadow: 0 0 20px rgba(191, 149, 63, 0.2);
}

.favorite-button.favorited {
  border-color: rgba(239, 68, 68, 0.5);
  box-shadow: 0 0 20px rgba(239, 68, 68, 0.2);
}

.heart-icon {
  font-size: 1.5rem;
  transition: transform 0.3s ease;
}

.favorite-button:hover .heart-icon {
  transform: scale(1.1);
}

.favorite-button.favorited .heart-icon {
  animation: heartbeat 0.5s ease;
}

@keyframes heartbeat {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.3); }
}
</style>
