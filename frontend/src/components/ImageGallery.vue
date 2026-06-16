<!-- 图片展示组件，用于展示特定时期和类型的服饰图片 -->
<template>
  <div class="image-gallery">
    <!-- 背景效果 -->
    <div class="page-background">
      <div class="bg-gradient" :style="getPeriodGradient()"></div>
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
      <div class="bg-grid"></div>
    </div>

    <!-- 头部区域 -->
    <div class="gallery-header">
      <button class="back-btn" @click="goBack">
        <span class="btn-icon">←</span>
        <span class="btn-text">返回详情</span>
      </button>
      
      <div class="header-content">
        <div class="period-badge">图片展示</div>
        <h1 class="gallery-title font-art gold-gradient-text">{{ period }} - {{ type }}</h1>
        <div class="title-decoration">
          <span class="deco-line"></span>
          <span class="deco-icon">◆</span>
          <span class="deco-line"></span>
        </div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>加载图片中...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-state">
      <div class="error-icon">⚠️</div>
      <p>{{ error }}</p>
      <button class="retry-btn" @click="fetchImages">重试</button>
    </div>

    <!-- 图片网格 -->
    <div v-else class="gallery-content">
      <div class="image-grid">
        <div v-for="(image, index) in images" :key="index" class="image-item" :style="{ animationDelay: `${index * 0.1}s` }">
          <div class="image-container" @click="openImageViewer(image)">
            <img 
              :src="getImageUrl(image.path)" 
              :alt="image.name"
              @load="handleImageLoad"
              @error="handleImageError($event, image)"
            >
            <div v-if="imageError === image.path" class="image-error">
              <span class="error-icon">⚠️</span>
              <span class="error-text">加载失败</span>
            </div>
            <div class="image-overlay">
              <div class="image-info">
                <span class="image-name">{{ image.name }}</span>
                <span class="image-description" v-if="image.description">{{ image.description }}</span>
              </div>
              <div class="image-action">
                <span class="action-text">点击查看</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 无图片提示 -->
      <div v-if="images.length === 0" class="empty-state">
        <div class="empty-icon">🖼️</div>
        <p>暂无相关图片</p>
      </div>
    </div>

    <!-- 底部导航 -->
    <div class="gallery-footer">
      <div class="footer-content">
        <div class="footer-line"></div>
        <p class="footer-text">{{ period }} · {{ type }} · 华夏衣冠</p>
        <div class="footer-line"></div>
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
import { fetchImagesByDynastyAndType, fetchAllImages, API_BASE_URL } from '../services/api.js';
import ImageViewer from './ImageViewer.vue';

export default {
  name: 'ImageGallery',
  components: {
    ImageViewer
  },
  data() {
    return {
      period: '',
      type: '',
      category: '',
      images: [],
      loading: true,
      error: null,
      imageError: null,
      printedUrls: new Set(), // 用于跟踪已打印的图片地址，避免重复打印
      imageViewerVisible: false,
      selectedImageUrl: '',
      selectedImageAlt: '',
      selectedImageName: '',
      selectedImageDescription: ''
    };
  },
  async mounted() {
    // 获取路由参数
    this.period = this.$route.query.period || '';
    this.type = this.$route.query.type || '';
    this.category = this.$route.query.category || '';
    
    if (!this.period || !this.type) {
      this.error = '缺少必要参数';
      this.loading = false;
      return;
    }
    
    await this.fetchImages();
  },
  methods: {
    async fetchImages() {
      this.loading = true;
      this.error = null;
      
      try {
        // 添加时间戳参数，确保每次请求都不同，避免浏览器缓存
        const timestamp = new Date().getTime();
        let allImages = [];
        
        // console.log('=== 图片加载信息 ===');
        // console.log('当前时期:', this.period);
        // console.log('当前类型:', this.type);
        // console.log('当前分类:', this.category);
        
        // 处理现代时期的特殊情况 - 直接查询购物图片
        if (this.period === '现代时期') {
          // console.log('处理现代时期，查询购物图片');
          
          // 直接查询购物图片，不指定类型
          const requestUrl = `${API_BASE_URL}/images/dynasty/购物?timestamp=${timestamp}`;
          // console.log('准备发送购物API请求:', requestUrl);
          
          const response = await fetch(requestUrl, {
            headers: {
              'Cache-Control': 'no-cache, no-store, must-revalidate',
              'Pragma': 'no-cache',
              'Expires': '0'
            },
            // 强制不使用缓存
            cache: 'no-store'
          });
          
          // console.log('购物API请求URL:', requestUrl);
          // console.log('购物API响应状态:', response.status);
          // console.log('购物API响应头:', response.headers);
          
          if (response.ok) {
            const data = await response.json();
            // console.log('购物图片数量:', data.length);
            // console.log('从后端获取的原始购物图片数据:', data);
            
            // 打印每个图片的路径和名称
            data.forEach((image, index) => {
              // console.log(`购物图片 ${index + 1}:`, {
              //   id: image.id,
              //   name: image.name,
              //   path: image.path,
              //   description: image.description
              // });
            });
            
            allImages = data;
          } else {
            const errorText = await response.text();
            // console.error('购物API请求失败:', errorText);
          }
        } else if (this.period === '明清时期') {
          // console.log('处理明清时期，需要查询明代和清代的图片');
          
          // 固定type为costume，因为数据库中所有图片的type都是costume
          const imageType = 'costume';
          
          // 查询明代图片
          const mingResponse = await fetch(`${API_BASE_URL}/images/dynasty/明代/type/${imageType}?timestamp=${timestamp}`, {
            headers: {
              'Cache-Control': 'no-cache, no-store, must-revalidate',
              'Pragma': 'no-cache',
              'Expires': '0'
            },
            // 强制不使用缓存
            cache: 'no-store'
          });
          // console.log('明代API请求URL:', `${API_BASE_URL}/images/dynasty/明代/type/${imageType}?timestamp=${timestamp}`);
          // console.log('明代API响应状态:', mingResponse.status);
          
          if (mingResponse.ok) {
            const mingData = await mingResponse.json();
            // console.log('明代图片数量:', mingData.length);
            allImages = allImages.concat(mingData);
          }
          
          // 查询清代图片
          const qingResponse = await fetch(`${API_BASE_URL}/images/dynasty/清代/type/${imageType}?timestamp=${timestamp}`, {
            headers: {
              'Cache-Control': 'no-cache, no-store, must-revalidate',
              'Pragma': 'no-cache',
              'Expires': '0'
            },
            // 强制不使用缓存
            cache: 'no-store'
          });
          // console.log('清代API请求URL:', `${API_BASE_URL}/images/dynasty/清代/type/${imageType}?timestamp=${timestamp}`);
          // console.log('清代API响应状态:', qingResponse.status);
          
          if (qingResponse.ok) {
            const qingData = await qingResponse.json();
            // console.log('清代图片数量:', qingData.length);
            allImages = allImages.concat(qingData);
          }
        } else {
          // 其他时期正常查询
          const dynasty = this.getDynastyFromPeriod(this.period);
          // console.log('转换后的朝代:', dynasty);
          
          // 固定type为costume，因为数据库中所有图片的type都是costume
          const imageType = 'costume';
          
          const response = await fetch(`${API_BASE_URL}/images/dynasty/${dynasty}/type/${imageType}?timestamp=${timestamp}`, {
            headers: {
              'Cache-Control': 'no-cache, no-store, must-revalidate',
              'Pragma': 'no-cache',
              'Expires': '0'
            },
            // 强制不使用缓存
            cache: 'no-store'
          });
          // console.log('API请求URL:', `${API_BASE_URL}/images/dynasty/${dynasty}/type/${imageType}?timestamp=${timestamp}`);
          // console.log('API响应状态:', response.status);
          
          if (response.ok) {
            const data = await response.json();
            // console.log('图片数量:', data.length);
            allImages = data;
          }
        }
        
        // 处理无图片的情况
        if (allImages.length === 0) {
          // console.log('API没有返回数据');
          this.error = '暂无相关图片';
        }
        
        // 根据分类过滤图片（如果有分类）
        if (this.category) {
          // console.log('根据分类过滤图片:', this.category);
          // 这里可以根据不同的分类过滤图片
          // 由于数据库中没有分类字段，我们暂时返回所有图片
          // 后续可以根据需要添加分类过滤逻辑
        }
        
        // console.log('总图片数量:', allImages.length);
        this.images = allImages;
        // console.log('=== 图片加载完成 ===');
      } catch (err) {
        // console.error('Error fetching images:', err);
        this.error = '加载图片失败，请重试';
      } finally {
        this.loading = false;
      }
    },

    goBack() {
      this.$router.back();
    },
    getDynastyFromPeriod(period) {
      // 映射时期到朝代，确保与数据库中的朝代名称一致
      const dynastyMap = {
        '原始社会时期': '原始', // 对应frontend/image/原始
        '夏商周时期': '夏商周', // 对应frontend/image/夏商周
        '春秋战国时期': '春秋战国', // 对应frontend/image/春秋战国
        '秦汉时期': '汉代', // 对应frontend/image/汉代
        '魏晋南北朝时期': '魏晋南北朝', // 对应frontend/image/魏晋南北朝
        '隋唐时期': '唐代', // 对应frontend/image/唐代
        '宋元时期': '宋代', // 对应frontend/image/宋代
        '明清时期': '明代', // 明清时期特殊处理，会同时查询明代和清代
        '清代时期': '清代', // 对应frontend/image/清代
        '民国时期': '民国', // 对应frontend/image/民国
        '现代时期': '购物' // 对应frontend/image/购物
      };
      // console.log('时期映射:', { period, dynasty: dynastyMap[period] || period });
      return dynastyMap[period] || period;
    },
    getTypeFromFeature(feature) {
      // 映射特点类型到图片类型
      const typeMap = {
        '主要款式': 'style',
        '材质工艺': 'material',
        '色彩特点': 'color'
      };
      return typeMap[feature] || 'style';
    },
    getPeriodGradient() {
      const gradients = {
        '原始社会时期': 'radial-gradient(ellipse at 0% 0%, rgba(139, 90, 43, 0.2) 0%, transparent 50%)',
        '夏商周时期': 'radial-gradient(ellipse at 0% 0%, rgba(191, 149, 63, 0.2) 0%, transparent 50%)',
        '春秋战国时期': 'radial-gradient(ellipse at 0% 0%, rgba(179, 135, 40, 0.2) 0%, transparent 50%)',
        '秦汉时期': 'radial-gradient(ellipse at 0% 0%, rgba(220, 20, 60, 0.15) 0%, transparent 50%)',
        '魏晋南北朝时期': 'radial-gradient(ellipse at 0% 0%, rgba(147, 112, 219, 0.15) 0%, transparent 50%)',
        '隋唐时期': 'radial-gradient(ellipse at 0% 0%, rgba(255, 215, 0, 0.2) 0%, transparent 50%)',
        '宋元时期': 'radial-gradient(ellipse at 0% 0%, rgba(70, 130, 180, 0.15) 0%, transparent 50%)',
        '明清时期': 'radial-gradient(ellipse at 0% 0%, rgba(220, 20, 60, 0.2) 0%, transparent 50%)',
        '民国时期': 'radial-gradient(ellipse at 0% 0%, rgba(100, 149, 237, 0.15) 0%, transparent 50%)',
        '现代时期': 'radial-gradient(ellipse at 0% 0%, rgba(50, 205, 50, 0.15) 0%, transparent 50%)'
      };
      return {
        background: `${gradients[this.period] || gradients['夏商周时期']}, radial-gradient(ellipse at 100% 100%, rgba(179, 135, 40, 0.1) 0%, transparent 50%), radial-gradient(ellipse at 50% 50%, rgba(20, 20, 30, 0.8) 0%, #0a0a0c 70%), linear-gradient(180deg, #0d0d10 0%, #0a0a0c 50%, #0d0d10 100%)`
      };
    },
    handleImageLoad() {
      this.imageError = null;
    },
    handleImageError(event, image) {
      this.imageError = image.path;
      // console.error('Image load error:', event.target.src);
      // console.error('Image path:', image.path);
      // console.error('Backend provided path:', image.path);
      // console.error('Error status:', event.target.status || 'Image load failed');
    },
    // 获取图片URL，添加时间戳避免缓存
    getImageUrl(path) {
      if (!path) return '';
      
      // 修正路径，将'images'替换为'image'
      let correctedPath = path.replace('images/', 'image/');
      
      // 对路径中的特殊字符进行URL编码
      const pathParts = correctedPath.split('/');
      const encodedParts = pathParts.map(part => encodeURIComponent(part));
      correctedPath = encodedParts.join('/');
      
      // 确保路径以/开头
      const imagePath = correctedPath.startsWith('/') ? correctedPath : '/' + correctedPath;
      
      // 添加时间戳，确保每次请求都不同，避免浏览器缓存
      const timestamp = new Date().getTime();
      
      // 检查路径是否已经包含查询参数
      if (imagePath.includes('?')) {
        return `${imagePath}&t=${timestamp}`;
      } else {
        return `${imagePath}?t=${timestamp}`;
      }
    },

    // 打开图片查看器
    openImageViewer(image) {
      this.selectedImageUrl = this.getImageUrl(image.path);
      this.selectedImageAlt = image.name;
      this.selectedImageName = image.name;
      this.selectedImageDescription = image.description || '';
      this.imageViewerVisible = true;
    },

    // 关闭图片查看器
    closeImageViewer() {
      this.imageViewerVisible = false;
      this.selectedImageUrl = '';
      this.selectedImageAlt = '';
      this.selectedImageName = '';
      this.selectedImageDescription = '';
    },

  }
};
</script>

<style scoped>
.image-gallery {
  min-height: 100vh;
  position: relative;
  padding: 2rem;
  overflow: hidden;
}

/* 背景效果 */
.page-background {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 0;
}

.bg-gradient {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.bg-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
  opacity: 0.3;
  animation: float 10s ease-in-out infinite;
}

.orb-1 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.4) 0%, transparent 70%);
  top: -150px;
  right: -100px;
}

.orb-2 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(179, 135, 40, 0.3) 0%, transparent 70%);
  bottom: -100px;
  left: -100px;
  animation-delay: -5s;
}

.orb-3 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(252, 246, 186, 0.2) 0%, transparent 70%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -8s;
}

.bg-grid {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    linear-gradient(rgba(191, 149, 63, 0.02) 1px, transparent 1px),
    linear-gradient(90deg, rgba(191, 149, 63, 0.02) 1px, transparent 1px);
  background-size: 50px 50px;
}

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-30px) scale(1.05); }
}

/* 头部区域 */
.gallery-header {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 2rem 0 3rem;
  max-width: 1400px;
  margin: 0 auto;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.8rem 1.5rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 30px;
  color: #bf953f;
  font-size: 0.95rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
}

.back-btn:hover {
  background: rgba(191, 149, 63, 0.2);
  transform: translateX(-5px);
  box-shadow: 0 5px 20px rgba(191, 149, 63, 0.2);
}

.btn-icon {
  font-size: 1.1rem;
  transition: transform 0.3s ease;
}

.back-btn:hover .btn-icon {
  transform: translateX(-3px);
}

.header-content {
  text-align: center;
  flex: 1;
}

.period-badge {
  display: inline-block;
  padding: 0.3rem 1rem;
  background: rgba(191, 149, 63, 0.15);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  color: #bf953f;
  font-size: 0.8rem;
  letter-spacing: 0.15em;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.gallery-title {
  font-size: clamp(2rem, 5vw, 3.5rem);
  font-weight: 900;
  letter-spacing: 0.15em;
  margin: 0 0 0.5rem;
  filter: drop-shadow(0 0 30px rgba(191, 149, 63, 0.4));
}

.title-decoration {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
}

.deco-line {
  width: 80px;
  height: 1px;
  background: linear-gradient(90deg, transparent, #bf953f, transparent);
}

.deco-icon {
  color: #bf953f;
  font-size: 0.8rem;
  animation: pulse 2s ease-in-out infinite;
}



@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  color: #888;
  font-family: 'ZCOOL XiaoWei', serif;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 3px solid rgba(191, 149, 63, 0.2);
  border-top-color: #bf953f;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 错误状态 */
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  color: #ef4444;
  font-family: 'ZCOOL XiaoWei', serif;
}

.error-state .error-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.error-state p {
  font-size: 1.1rem;
  margin-bottom: 1.5rem;
}

.retry-btn {
  padding: 0.8rem 1.5rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 30px;
  color: #bf953f;
  font-size: 0.95rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
}

.retry-btn:hover {
  background: rgba(191, 149, 63, 0.2);
  box-shadow: 0 5px 20px rgba(191, 149, 63, 0.2);
}

/* 内容区域 */
.gallery-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
}

/* 图片网格 */
.image-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 2rem;
  margin-bottom: 4rem;
}

.image-item {
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.image-container {
  position: relative;
  border-radius: 1rem;
  overflow: hidden;
  background: linear-gradient(145deg, rgba(20, 20, 24, 0.9), rgba(15, 15, 18, 0.95));
  border: 1px solid rgba(191, 149, 63, 0.2);
  transition: all 0.3s ease;
  cursor: pointer;
}

.image-container:hover {
  transform: translateY(-5px);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.3), 0 0 20px rgba(191, 149, 63, 0.1);
}

.image-container:active {
  transform: translateY(-2px);
}

.image-container img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  display: block;
  transition: transform 0.5s ease;
}

.image-container:hover img {
  transform: scale(1.05);
}

/* 图片错误提示 */
.image-error {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.8);
  padding: 1.5rem;
  border-radius: 0.5rem;
  border: 1px solid rgba(239, 68, 68, 0.5);
  z-index: 10;
}

.image-error .error-icon {
  font-size: 2rem;
  margin-bottom: 0.5rem;
}

.image-error .error-text {
  color: #ef4444;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* 图片覆盖层 */
.image-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  padding: 1.5rem;
  transform: translateY(100%);
  transition: transform 0.3s ease;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.image-container:hover .image-overlay {
  transform: translateY(0);
}

.image-info {
  color: #f5f5f5;
}

.image-action {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 0.5rem;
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

.image-name {
  display: block;
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.image-description {
  display: block;
  font-size: 0.8rem;
  color: #aaa;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 40vh;
  color: #888;
  font-family: 'ZCOOL XiaoWei', serif;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.empty-state p {
  font-size: 1.1rem;
}

/* 底部导航 */
.gallery-footer {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 4rem auto 0;
  padding-top: 2rem;
}

.footer-content {
  text-align: center;
}

.footer-line {
  width: 200px;
  height: 1px;
  background: linear-gradient(90deg, transparent, #bf953f, transparent);
  margin: 0 auto 1rem;
}

.footer-text {
  color: #888;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .image-gallery {
    padding: 1rem;
  }
  
  .gallery-header {
    flex-direction: column;
    gap: 1.5rem;
    text-align: center;
  }
  
  .back-btn {
    order: 1;
  }
  
  .header-content {
    order: 2;
  }
  
  .image-grid {
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 1rem;
  }
  
  .image-container img {
    height: 150px;
  }
}
</style>