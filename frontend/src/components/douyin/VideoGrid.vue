<template>
  <div>
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p>视频加载中...</p>
    </div>
    
    <div v-else-if="error" class="error-container">
      <p>视频加载失败</p>
      <button class="retry-button" @click="emit('retry')">重试</button>
    </div>
    
    <div v-else class="douyin-videos-grid">
      <div 
        v-for="(video, index) in videos" 
        :key="video.videoId || index"
        class="douyin-video-card"
        @click="emit('play', video)">
        <div class="douyin-video-thumbnail">
          <img :src="video.thumbnail" :alt="getFriendlyTitle(video, index)" />
          <div class="play-button">
            <span>▶</span>
          </div>
          <div class="favorite-button-container">
            <FavoriteButton 
              :item="{
                id: video.videoId,
                title: getFriendlyTitle(video, index),
                description: video.author,
                type: 'video',
                link: video.url
              }"
            />
          </div>
        </div>
        <div class="douyin-video-info">
          <h3 class="douyin-video-title">{{ getFriendlyTitle(video, index) }}</h3>
          <p class="douyin-video-author">{{ video.author }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import FavoriteButton from '../FavoriteButton.vue';

const props = defineProps({
  videos: {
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
  }
});

const emit = defineEmits(['play', 'retry']);

const titleCache = ref({});

const seededRandom = (seed) => {
  const x = Math.sin(seed) * 10000;
  return x - Math.floor(x);
};

const getFriendlyTitle = (video, index) => {
  const title = video.title;
  const seedKey = video.videoId || `video-${index}`;
  
  if (titleCache.value[seedKey]) {
    return titleCache.value[seedKey];
  }
  
  const dynasties = ['原始社会', '夏商周', '春秋战国', '秦汉', '魏晋南北朝', '隋唐', '宋元', '明清', '民国', '现代'];
  const costumeTypes = ['汉服', '唐装', '宋服', '明服', '清服', '旗袍', '马褂', '中山装', '传统服饰', '民族服饰'];
  const prefixes = [
    '华裳之美', '锦绣中华', '霓裳羽衣', '衣冠楚楚', '锦衣玉食',
    '衣锦还乡', '衣冠礼乐', '衣香鬓影', '衣冠南渡', '华服盛典',
    '传统服饰', '民族衣冠', '古典霓裳', '中华服饰', '服饰演变'
  ];
  const suffixes = [
    '传统服饰展示', '服饰文化传承', '古典服饰之美', '传统服饰赏析',
    '古代服饰文化', '传统服饰演变', '服饰文化探索', '服饰历史回顾',
    '服饰工艺展示', '服饰美学欣赏'
  ];
  
  let result = '';
  const seed = index * 9973 + 7919;
  
  if (!title) {
    const prefixIdx = Math.floor(seededRandom(seed + 1) * prefixes.length);
    const suffixIdx = Math.floor(seededRandom(seed + 2) * suffixes.length);
    const dynastyIdx = Math.floor(seededRandom(seed + 3) * dynasties.length);
    const costumeIdx = Math.floor(seededRandom(seed + 4) * costumeTypes.length);
    const variationIdx = Math.floor(seededRandom(seed + 5) * 5);
    
    const prefix = prefixes[prefixIdx];
    const suffix = suffixes[suffixIdx];
    const dynasty = dynasties[dynastyIdx];
    const costumeType = costumeTypes[costumeIdx];
    
    const titleVariations = [
      `${prefix} - ${dynasty}${costumeType}${suffix}`,
      `${dynasty}${costumeType} - ${prefix}`,
      `${prefix} - ${costumeType}${suffix}`,
      `${dynasty}服饰文化 - ${prefix}`,
      `${prefix} - ${dynasty}服饰历史`
    ];
    
    result = titleVariations[variationIdx] + (index ? ` ${index + 1}` : '');
  } else if (title.startsWith('http')) {
    const parts = title.split('/');
    let lastPart = parts[parts.length - 1];
    lastPart = lastPart.replace(/\.[^/.]+$/, '');
    lastPart = lastPart.replace(/-/g, ' ');
    lastPart = lastPart.split(' ').map(word => {
      return word.charAt(0).toUpperCase() + word.slice(1);
    }).join(' ');
    
    if (!lastPart || lastPart.length < 3) {
      const prefixIdx = Math.floor(seededRandom(seed + 1) * prefixes.length);
      const suffixIdx = Math.floor(seededRandom(seed + 2) * suffixes.length);
      const dynastyIdx = Math.floor(seededRandom(seed + 3) * dynasties.length);
      const costumeIdx = Math.floor(seededRandom(seed + 4) * costumeTypes.length);
      const variationIdx = Math.floor(seededRandom(seed + 5) * 5);
      
      const prefix = prefixes[prefixIdx];
      const suffix = suffixes[suffixIdx];
      const dynasty = dynasties[dynastyIdx];
      const costumeType = costumeTypes[costumeIdx];
      
      const titleVariations = [
        `${prefix} - ${dynasty}${costumeType}${suffix}`,
        `${dynasty}${costumeType} - ${prefix}`,
        `${prefix} - ${costumeType}${suffix}`,
        `${dynasty}服饰文化 - ${prefix}`,
        `${prefix} - ${dynasty}服饰历史`
      ];
      
      result = titleVariations[variationIdx] + (index ? ` ${index + 1}` : '');
    } else {
      result = lastPart + (index ? ` ${index + 1}` : '');
    }
  } else {
    const isChinese = /[\u4e00-\u9fa5]/.test(title);
    if (!isChinese) {
      const prefixIdx = Math.floor(seededRandom(seed + 1) * prefixes.length);
      const suffixIdx = Math.floor(seededRandom(seed + 2) * suffixes.length);
      const dynastyIdx = Math.floor(seededRandom(seed + 3) * dynasties.length);
      const costumeIdx = Math.floor(seededRandom(seed + 4) * costumeTypes.length);
      const variationIdx = Math.floor(seededRandom(seed + 5) * 5);
      
      const prefix = prefixes[prefixIdx];
      const suffix = suffixes[suffixIdx];
      const dynasty = dynasties[dynastyIdx];
      const costumeType = costumeTypes[costumeIdx];
      
      const titleVariations = [
        `${prefix} - ${dynasty}${costumeType}${suffix}`,
        `${dynasty}${costumeType} - ${prefix}`,
        `${prefix} - ${costumeType}${suffix}`,
        `${dynasty}服饰文化 - ${prefix}`,
        `${prefix} - ${dynasty}服饰历史`
      ];
      
      result = titleVariations[variationIdx] + (index ? ` ${index + 1}` : '');
    } else {
      result = title + (index ? ` ${index + 1}` : '');
    }
  }
  
  titleCache.value[seedKey] = result;
  return result;
};
</script>

<style scoped>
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