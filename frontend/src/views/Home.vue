<!-- 首页视图，展示项目介绍、特色功能和民族服饰预览 -->
<template>
  <div class="home">
    <!-- Hero Section with Dynamic Background -->
    <div class="hero-section">
      <!-- 轮播图 -->
      <div class="carousel-container">
        <div class="carousel" :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
          <div 
            v-for="(image, index) in carouselImages" 
            :key="index" 
            class="carousel-item"
          >
            <img 
              :src="image" 
              :alt="`轮播图 ${index + 1}`" 
              class="carousel-image"
              @load="handleImageLoad(index, image)"
              @error="handleImageError(index, image, $event)"
            />
            <div v-if="imageLoadErrors[index]" class="image-error-overlay">
              <span class="error-icon">⚠️</span>
              <span class="error-text">图片加载失败</span>
            </div>
          </div>
        </div>
      </div>
      <!-- 左右切换按钮 -->
      <button class="carousel-btn carousel-btn-prev" @click="prevImage" v-if="carouselImages.length > 1">
        <span>‹</span>
      </button>
      <button class="carousel-btn carousel-btn-next" @click="nextImage" v-if="carouselImages.length > 1">
        <span>›</span>
      </button>
      
      <!-- 轮播指示器 - 当图片太多时不显示指示器 -->
      <div class="carousel-indicators" v-if="carouselImages.length <= 20 && carouselImages.length > 1">
        <div 
          v-for="(image, index) in carouselImages" 
          :key="index" 
          class="indicator" 
          :class="{ active: index === currentIndex }"
          @click="currentIndex = index"
        ></div>
      </div>
      <div class="hero-bg-effects">
        <div class="glow-orb orb-1"></div>
        <div class="glow-orb orb-2"></div>
        <div class="glow-orb orb-3"></div>
        <div class="grid-overlay"></div>
      </div>
      <div class="hero-content">
        <div class="title-wrapper">
          <h1 class="font-art gold-gradient-text">华裳千年</h1>
          <div class="title-underline"></div>
        </div>
        <p class="subtitle">中国传统服饰发展沉浸展</p>
        <p class="hero-desc">穿越千年时光，领略华夏衣冠之美</p>
        <div class="cta-wrapper">
          <router-link to="/periods" class="cta-btn pulse-glow">
            <span>开始探索</span>
            <span class="arrow">→</span>
          </router-link>
        </div>
        <div class="scroll-indicator">
          <div class="mouse">
            <div class="wheel"></div>
          </div>
          <span>向下滚动</span>
        </div>
      </div>
    </div>
    
    <!-- Feature Section -->
    <div class="feature-section">
      <div class="section-header">
        <h2 class="font-display">探索特色</h2>
        <div class="section-line"></div>
      </div>
      <div class="feature-container">
        <div class="feature-item" v-for="(feature, index) in features" :key="index" :style="{ animationDelay: `${index * 0.15}s` }">
          <div class="feature-icon-wrapper">
            <div class="feature-icon">{{ feature.icon }}</div>
            <div class="icon-glow"></div>
          </div>
          <h3>{{ feature.title }}</h3>
          <p>{{ feature.desc }}</p>
          <div class="feature-number">0{{ index + 1 }}</div>
        </div>
      </div>
    </div>
    
    <!-- Period Preview Section -->
    <div class="period-preview">
      <div class="section-header">
        <h2 class="font-display">历史时期</h2>
        <p class="section-subtitle">纵览千年服饰演变历程</p>
        <div class="section-line"></div>
      </div>
      <div class="preview-grid">
        <div 
          v-for="(period, index) in featuredPeriods" 
          :key="period.id"
          class="preview-card"
          :style="{ animationDelay: `${index * 0.1}s` }"
          @click="navigateToDetail(period.id)"
        >
          <div class="card-glow"></div>
          <div class="card-content">
            <div class="card-number">{{ String(index + 1).padStart(2, '0') }}</div>
            <h3 class="card-title font-display">{{ period.period }}</h3>
            <div class="card-divider"></div>
            <p class="card-desc">探索服饰文化</p>
            <span class="btn-enter">
              <span>进入探索</span>
              <span class="arrow">→</span>
            </span>
          </div>
        </div>
      </div>
    </div>
    

  </div>
</template>

<script>
import { fetchCostumePeriods } from '../services/api.js';

export default {
  name: 'Home',
  data() {
    return {
      featuredPeriods: [],
      carouselImages: [],
      currentIndex: 0,
      carouselInterval: null,
      imageLoadErrors: [], // 记录图片加载错误状态
      features: [
        { icon: '📚', title: '丰富的服饰文化', desc: '了解中国不同时期的服饰特色和文化背景' },
        { icon: '🕰️', title: '历史演变', desc: '探索中国服饰从古代到现代的演变过程' },
        { icon: '🎨', title: '视觉盛宴', desc: '欣赏中国传统服饰的精美设计和工艺' }
      ]
    };
  },

  async mounted() {
    // 获取轮播图片 - 等待图片加载完成后再启动轮播
    await this.fetchCarouselImages();
    
    // 启动轮播（只有在有图片的情况下）
    if (this.carouselImages.length > 0) {
      this.startCarousel();
    }
    
    // 从后端获取中国服饰时期数据
    await this.fetchPeriodsFallback();
  },

  methods: {
    async fetchCarouselImages() {
      try {
        // 从后端获取图片列表，添加时间戳参数，确保每次请求都不同，避免浏览器缓存
        const timestamp = new Date().getTime();
        const requestUrl = `/api/images?timestamp=${timestamp}`;
        
        const response = await fetch(requestUrl, {
          headers: {
            'Cache-Control': 'no-cache, no-store, must-revalidate',
            'Pragma': 'no-cache',
            'Expires': '0'
          },
          // 强制不使用缓存
          cache: 'no-store'
        });
        
        if (response.ok) {
          const images = await response.json();
          
          if (images.length === 0) {
            this.useDefaultCarouselImages();
            return;
          }
          
          // 处理图片并按朝代分组
          const dynastyGroups = {};
          
          images.forEach((image) => {
            if (!image.path) {
              return;
            }
            
            // 构建图片URL，将'images'替换为'image'
            let correctedPath = image.path.replace('images/', 'image/');
            // 对路径中的特殊字符进行URL编码
            const correctedPathParts = correctedPath.split('/');
            const encodedParts = correctedPathParts.map(part => encodeURIComponent(part));
            correctedPath = encodedParts.join('/');
            // 确保路径是正确的相对路径
            const imageUrl = (correctedPath.startsWith('/') ? correctedPath : '/' + correctedPath) + '?t=' + timestamp;
            
            // 提取朝代信息
            const pathParts = image.path.split('/');
            const dynasty = pathParts.length > 1 ? pathParts[1] : '';
            
            if (!dynastyGroups[dynasty]) {
              dynastyGroups[dynasty] = [];
            }
            dynastyGroups[dynasty].push(imageUrl);
          });
          
          // 朝代排序顺序（从现代到古代）
          const dynastyOrder = [
            '购物', // 现代
            '民国',
            '清代',
            '明代',
            '宋代',
            '唐代',
            '魏晋南北朝',
            '汉代',
            '春秋战国',
            '夏商周',
            '原始'
          ];
          
          // 生成最终的轮播图片列表
          const finalImages = [];
          
          // 按照朝代顺序处理
          dynastyOrder.forEach(dynasty => {
            if (dynastyGroups[dynasty]) {
              // 对每个朝代的图片进行随机排序
              const shuffledImages = this.shuffleArray([...dynastyGroups[dynasty]]);
              // 将随机排序后的图片添加到最终列表
              finalImages.push(...shuffledImages);
              // 从dynastyGroups中删除已处理的朝代，避免重复处理
              delete dynastyGroups[dynasty];
            }
          });
          
          // 处理剩余的朝代（不在预定义列表中的朝代）
          Object.keys(dynastyGroups).forEach(dynasty => {
            if (dynastyGroups[dynasty] && dynastyGroups[dynasty].length > 0) {
              // 对剩余朝代的图片进行随机排序
              const shuffledImages = this.shuffleArray([...dynastyGroups[dynasty]]);
              // 将随机排序后的图片添加到最终列表
              finalImages.push(...shuffledImages);
            }
          });
          
          this.carouselImages = finalImages;
          
          if (this.carouselImages.length === 0) {
            this.useDefaultCarouselImages();
          }
        } else {
          this.useDefaultCarouselImages();
        }
      } catch (error) {
        this.useDefaultCarouselImages();
      }
    },
    useDefaultCarouselImages() {
      this.carouselImages = [];
    },
    handleImageLoad(index, imageSrc) {
      // 确保错误状态数组长度足够
      while (this.imageLoadErrors.length <= index) {
        this.imageLoadErrors.push(false);
      }
      this.imageLoadErrors[index] = false;
      
      // 强制刷新视图，确保图片显示
      this.$forceUpdate();
    },
    handleImageError(index, imageSrc, event) {
      // 确保错误状态数组长度足够
      while (this.imageLoadErrors.length <= index) {
        this.imageLoadErrors.push(false);
      }
      this.imageLoadErrors[index] = true;
    },
    prevImage() {
      if (this.carouselImages.length === 0) return;
      this.currentIndex = (this.currentIndex - 1 + this.carouselImages.length) % this.carouselImages.length;
    },
    nextImage() {
      if (this.carouselImages.length === 0) return;
      this.currentIndex = (this.currentIndex + 1) % this.carouselImages.length;
    },
    startCarousel() {
      // 每隔3秒切换一张图片
      this.carouselInterval = setInterval(() => {
        this.currentIndex = (this.currentIndex + 1) % this.carouselImages.length;
      }, 3000);
    },
    sortPeriodsByHistory(periods) {
      // 按照历史顺序排序
      const periodOrder = [
        '原始社会时期',
        '夏商周时期',
        '春秋战国时期',
        '秦汉时期',
        '魏晋南北朝时期',
        '隋唐时期',
        '宋元时期',
        '明清时期',
        '民国时期',
        '现代时期'
      ];
      
      return periods.sort((a, b) => {
        return periodOrder.indexOf(a.period) - periodOrder.indexOf(b.period);
      });
    },
    navigateToDetail(id) {
      this.$router.push(`/period/${id}`);
    },
    getPeriodFolder(period) {
      const folderMap = {
        '原始社会时期': 'primitive',
        '夏商周时期': 'xia-shang-zhou',
        '春秋战国时期': 'spring-autumn',
        '秦汉时期': 'qin-han',
        '魏晋南北朝时期': 'wei-jin',
        '隋唐时期': 'sui-tang',
        '宋元时期': 'song-yuan',
        '明清时期': 'ming-qing',
        '民国时期': 'republic',
        '现代时期': 'modern'
      };
      return folderMap[period] || 'default';
    },
    // 随机排序数组的方法
    shuffleArray(array) {
      for (let i = array.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [array[i], array[j]] = [array[j], array[i]];
      }
      return array;
    },

    // 传统方式获取时期数据（作为SSE的fallback）
    async fetchPeriodsFallback() {
      try {
        const periods = await fetchCostumePeriods();
        if (periods && periods.length > 0) {
          this.featuredPeriods = this.sortPeriodsByHistory(periods);
        }
      } catch (error) {
        // 静默处理错误
      }
    }
  },
  beforeUnmount() {
    // 清理轮播定时器
    if (this.carouselInterval) {
      clearInterval(this.carouselInterval);
    }
  }
};
</script>

<style scoped>
.home {
  min-height: 100vh;
  position: relative;
}

/* Hero Section */
.hero-section {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  padding: 2rem;
}

/* 轮播图样式 */
.carousel-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 0;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0a0a0c;
}

/* 轮播图容器 - 确保正确的宽度和层级 */
.carousel {
  display: flex;
  width: 100%;
  height: 100%;
  transition: transform 0.5s ease-in-out;
  align-items: center;
  justify-content: flex-start; /* 改为flex-start确保图片从左到右排列 */
  position: relative;
  z-index: 1;
}

.carousel-item {
  flex: 0 0 100%;
  height: 100%;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: brightness(0.6);
}

/* 图片加载错误提示 */
.image-error-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.7);
  padding: 2rem;
  border-radius: 1rem;
  border: 1px solid rgba(239, 68, 68, 0.5);
  z-index: 10;
}

.error-icon {
  font-size: 3rem;
  margin-bottom: 0.5rem;
}

.error-text {
  color: #ef4444;
  font-size: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* 图片计数器样式（当图片太多时显示） */
.carousel-counter {
  position: absolute;
  bottom: 5rem;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.6);
  padding: 0.5rem 1.5rem;
  border-radius: 20px;
  border: 1px solid rgba(191, 149, 63, 0.3);
  color: #bf953f;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 1rem;
  z-index: 100;
}

/* 左右切换按钮样式 */
.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  border: 2px solid rgba(191, 149, 63, 0.5);
  color: #bf953f;
  font-size: 2rem;
  cursor: pointer;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.carousel-btn:hover {
  background: rgba(191, 149, 63, 0.3);
  border-color: #bf953f;
  transform: translateY(-50%) scale(1.1);
}

.carousel-btn-prev {
  left: 2rem;
}

.carousel-btn-next {
  right: 2rem;
}

.carousel-btn span {
  line-height: 1;
  margin-top: -5px;
}

.carousel-indicators {
  position: absolute;
  bottom: 5rem;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 0.8rem;
  z-index: 100;
  pointer-events: auto;
}

.indicator {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid rgba(191, 149, 63, 0.3);
}

.indicator:hover {
  background: rgba(255, 255, 255, 0.8);
  transform: scale(1.1);
}

.indicator.active {
  background: #bf953f;
  transform: scale(1.3);
  box-shadow: 0 0 15px rgba(191, 149, 63, 0.8);
  border-color: #bf953f;
}

.hero-bg-effects {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 1;
}

.glow-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.4;
  animation: float 8s ease-in-out infinite;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.4) 0%, transparent 70%);
  top: -100px;
  left: -100px;
  animation-delay: 0s;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.3) 0%, transparent 70%);
  bottom: -50px;
  right: -50px;
  animation-delay: -3s;
}

.orb-3 {
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(252, 246, 186, 0.2) 0%, transparent 70%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -6s;
}

.grid-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    linear-gradient(rgba(191, 149, 63, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(191, 149, 63, 0.03) 1px, transparent 1px);
  background-size: 50px 50px;
}

.hero-content {
  text-align: center;
  z-index: 1;
  position: relative;
}

.title-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 1.5rem;
}

.hero-content h1 {
  font-size: clamp(4rem, 12vw, 8rem);
  font-weight: 900;
  letter-spacing: 0.2em;
  margin: 0;
  filter: drop-shadow(0 0 40px rgba(191, 149, 63, 0.5));
}

.title-underline {
  width: 60%;
  height: 2px;
  background: linear-gradient(90deg, transparent, #bf953f, transparent);
  margin: 1rem auto 0;
  position: relative;
}

.title-underline::before {
  content: '';
  position: absolute;
  top: -2px;
  left: 50%;
  transform: translateX(-50%);
  width: 100px;
  height: 6px;
  background: linear-gradient(90deg, transparent, #fcf6ba, transparent);
  border-radius: 3px;
}

.subtitle {
  color: #bf953f;
  letter-spacing: 0.3em;
  font-size: 1.4rem;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.hero-desc {
  color: #888;
  font-size: 1.1rem;
  letter-spacing: 0.15em;
  margin-bottom: 3rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.cta-wrapper {
  margin-bottom: 4rem;
}

.cta-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.8rem;
  padding: 1rem 2.5rem;
  background: linear-gradient(135deg, #bf953f, #b38728);
  border: none;
  border-radius: 50px;
  font-size: 1.1rem;
  color: #000;
  text-decoration: none;
  transition: all 0.4s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  font-weight: bold;
  letter-spacing: 0.1em;
  position: relative;
  overflow: hidden;
}

.cta-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transition: left 0.5s ease;
}

.cta-btn:hover::before {
  left: 100%;
}

.cta-btn:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 40px rgba(191, 149, 63, 0.5);
}

.cta-btn .arrow {
  transition: transform 0.3s ease;
}

.cta-btn:hover .arrow {
  transform: translateX(5px);
}

/* Scroll Indicator */
.scroll-indicator {
  position: absolute;
  bottom: 3rem;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  color: #666;
  font-size: 0.85rem;
  letter-spacing: 0.1em;
  animation: fadeIn 1s ease-out 1s forwards;
  opacity: 0;
}

.mouse {
  width: 26px;
  height: 40px;
  border: 2px solid #bf953f;
  border-radius: 13px;
  position: relative;
}

.wheel {
  width: 4px;
  height: 8px;
  background: #bf953f;
  border-radius: 2px;
  position: absolute;
  top: 8px;
  left: 50%;
  transform: translateX(-50%);
  animation: scrollWheel 1.5s ease-in-out infinite;
}

@keyframes scrollWheel {
  0%, 100% { opacity: 1; top: 8px; }
  50% { opacity: 0.3; top: 18px; }
}

/* Section Header */
.section-header {
  text-align: center;
  margin-bottom: 4rem;
}

.section-header h2 {
  font-size: 2.5rem;
  color: #f5f5f5;
  margin-bottom: 0.5rem;
  letter-spacing: 0.15em;
}

.section-subtitle {
  color: #888;
  font-size: 1rem;
  letter-spacing: 0.1em;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.section-line {
  width: 80px;
  height: 3px;
  background: linear-gradient(90deg, transparent, #bf953f, transparent);
  margin: 0 auto;
  border-radius: 2px;
}

/* Feature Section */
.feature-section {
  padding: 6rem 2rem;
  position: relative;
}

.feature-container {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 2.5rem;
}

.feature-item {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: 1.5rem;
  padding: 3rem 2rem;
  text-align: center;
  transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  position: relative;
  overflow: hidden;
  opacity: 0;
  animation: fadeInUp 0.8s ease-out forwards;
}

.feature-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(191, 149, 63, 0.5), transparent);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.feature-item:hover {
  transform: translateY(-15px);
  border-color: rgba(191, 149, 63, 0.3);
  box-shadow: 
    0 30px 60px rgba(0, 0, 0, 0.4),
    0 0 40px rgba(191, 149, 63, 0.1);
}

.feature-item:hover::before {
  opacity: 1;
}

.feature-icon-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 1.5rem;
}

.feature-icon {
  font-size: 3.5rem;
  position: relative;
  z-index: 1;
}

.icon-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.3) 0%, transparent 70%);
  border-radius: 50%;
  filter: blur(10px);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.feature-item:hover .icon-glow {
  opacity: 1;
}

.feature-item h3 {
  font-size: 1.4rem;
  font-weight: bold;
  margin-bottom: 1rem;
  color: #bf953f;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.feature-item p {
  font-size: 1rem;
  color: #888;
  line-height: 1.8;
}

.feature-number {
  position: absolute;
  bottom: 1rem;
  right: 1.5rem;
  font-size: 3rem;
  font-weight: 900;
  color: rgba(191, 149, 63, 0.1);
  font-family: 'ZCOOL XiaoWei', serif;
  line-height: 1;
}

/* Period Preview Section */
.period-preview {
  padding: 6rem 2rem;
  position: relative;
}

.preview-grid {
  max-width: 1400px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 2rem;
}

.preview-card {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: 1.5rem;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  position: relative;
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
}

.card-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 50% 0%, rgba(191, 149, 63, 0.1) 0%, transparent 70%);
  opacity: 0;
  transition: opacity 0.3s ease;
  pointer-events: none;
}

.preview-card:hover {
  transform: translateY(-15px) scale(1.02);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 
    0 30px 60px rgba(0, 0, 0, 0.4),
    0 0 50px rgba(191, 149, 63, 0.15);
}

.preview-card:hover .card-glow {
  opacity: 1;
}

.card-content {
  padding: 2.5rem;
  position: relative;
  z-index: 2;
}

.card-number {
  position: absolute;
  top: 1.5rem;
  right: 1.5rem;
  font-size: 0.9rem;
  color: rgba(191, 149, 63, 0.5);
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.card-title {
  font-size: 1.6rem;
  font-weight: 700;
  margin-bottom: 1rem;
  color: #f5f5f5;
  transition: color 0.3s;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.preview-card:hover .card-title {
  color: #bf953f;
}

.card-divider {
  width: 40px;
  height: 2px;
  background: linear-gradient(90deg, #bf953f, transparent);
  margin-bottom: 1rem;
  transition: width 0.3s ease;
}

.preview-card:hover .card-divider {
  width: 80px;
}

.card-desc {
  color: #666;
  font-size: 0.95rem;
  line-height: 1.6;
  margin-bottom: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.btn-enter {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.6rem 1.5rem;
  border: 1px solid rgba(191, 149, 63, 0.5);
  border-radius: 2rem;
  font-size: 0.9rem;
  color: #bf953f;
  transition: all 0.3s;
  font-family: 'ZCOOL XiaoWei', serif;
}

.btn-enter .arrow {
  transition: transform 0.3s ease;
}

.preview-card:hover .btn-enter {
  background: linear-gradient(135deg, #bf953f, #b38728);
  color: #000;
  border-color: transparent;
  box-shadow: 0 5px 20px rgba(191, 149, 63, 0.3);
}

.preview-card:hover .btn-enter .arrow {
  transform: translateX(5px);
}

/* Responsive Design */
@media (max-width: 768px) {
  .hero-section {
    min-height: 90vh;
    padding: 1.5rem;
  }

  .hero-content h1 {
    font-size: clamp(3rem, 15vw, 5rem);
  }

  .subtitle {
    font-size: 1.1rem;
    letter-spacing: 0.2em;
  }

  .feature-section,
  .period-preview {
    padding: 4rem 1.5rem;
  }

  .feature-container {
    grid-template-columns: 1fr;
  }

  .preview-grid {
    grid-template-columns: 1fr;
  }

  .section-header h2 {
    font-size: 2rem;
  }
}
</style>
