<!-- 服饰时期列表组件，展示不同时期的中国服饰分类，每个时期卡片点击后可以跳转到详情页面 -->
<template>
  <div class="period-list">
    <!-- 背景效果 -->
    <div class="page-background">
      <div class="bg-gradient"></div>
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
      <div class="bg-grid"></div>
      <div class="bg-particles"></div>
    </div>

    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="title-badge">历史时期</div>
        <h1 class="page-title font-art gold-gradient-text">华夏衣冠</h1>
        <p class="page-subtitle">纵览千年服饰演变 · 领略中华文明之美</p>
        <div class="title-decoration">
          <span class="deco-line"></span>
          <span class="deco-icon">◆</span>
          <span class="deco-line"></span>
        </div>
      </div>
    </div>

    <!-- 时期网格 -->
    <div class="periods-container">
      <div class="period-grid">
        <div 
          v-for="(period, index) in sortedPeriods" 
          :key="period.id"
          class="period-card"
          :class="`period-${index + 1}`"
          :style="{ animationDelay: `${index * 0.1}s` }"
          @click="navigateToDetail(period.id)"
        >
          <!-- 卡片光效 -->
          <div class="card-shine"></div>
          <div class="card-glow"></div>
          
          <!-- 卡片内容 -->
          <div class="card-content">
            <!-- 时期编号 -->
            <div class="period-number">
              <span class="number-main">{{ String(index + 1).padStart(2, '0') }}</span>
              <span class="number-total">/ 10</span>
            </div>
            
            <!-- 时期名称 -->
            <h3 class="period-name font-display">{{ period.period }}</h3>
            
            <!-- 分隔线 -->
            <div class="period-divider">
              <span class="divider-dot"></span>
              <span class="divider-line"></span>
              <span class="divider-dot"></span>
            </div>
            
            <!-- 时期描述 -->
            <p class="period-description">{{ getShortDescription(period.period) }}</p>
            
            <!-- 特色标签 -->
            <div class="feature-tags">
              <span 
                v-for="(tag, tagIndex) in getPeriodTags(period.period)" 
                :key="tagIndex"
                class="feature-tag"
                :class="`tag-${tagIndex + 1}`"
              >
                {{ tag }}
              </span>
            </div>
            
            <!-- 探索按钮 -->
            <div class="explore-btn">
              <span class="btn-text">探索详情</span>
              <span class="btn-arrow">→</span>
            </div>
          </div>
          
          <!-- 角落装饰 -->
          <div class="corner corner-tl"></div>
          <div class="corner corner-tr"></div>
          <div class="corner corner-bl"></div>
          <div class="corner corner-br"></div>
        </div>
      </div>
    </div>

    <!-- 底部装饰 -->
    <div class="page-footer">
      <div class="footer-line"></div>
      <p class="footer-text">千年传承 · 衣冠上国</p>
      <div class="footer-line"></div>
    </div>
  </div>
</template>

<script>
import { fetchCostumePeriods } from '../services/api.js';

export default {
  name: 'PeriodList',
  data() {
    return {
      periods: []
    };
  },
  computed: {
    sortedPeriods() {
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
      return [...this.periods].sort((a, b) => {
        return periodOrder.indexOf(a.period) - periodOrder.indexOf(b.period);
      });
    }
  },
  async mounted() {
    this.periods = await fetchCostumePeriods();
  },
  methods: {
    navigateToDetail(id) {
      this.$router.push(`/period/${id}`);
    },
    getShortDescription(period) {
      const descMap = {
        '原始社会时期': '文明起源，衣之始也',
        '夏商周时期': '礼仪之邦，衣冠制度',
        '春秋战国时期': '百家争鸣，服饰变革',
        '秦汉时期': '大一统，汉服定型',
        '魏晋南北朝时期': '民族融合，风尚多元',
        '隋唐时期': '盛世华章，万国来朝',
        '宋元时期': '理学兴盛，素雅为美',
        '明清时期': '传统巅峰，满汉交融',
        '民国时期': '中西合璧，革故鼎新',
        '现代时期': '多元发展，传承创新'
      };
      return descMap[period] || '探索服饰文化';
    },
    getPeriodTags(period) {
      const tagMap = {
        '原始社会时期': ['兽皮', '草裙', '自然'],
        '夏商周时期': ['冕服', '礼制', '丝绸'],
        '春秋战国时期': ['深衣', '胡服', '变革'],
        '秦汉时期': ['袍服', '曲裾', '统一'],
        '魏晋南北朝时期': ['宽袖', '融合', '飘逸'],
        '隋唐时期': ['襦裙', '开放', '华丽'],
        '宋元时期': ['背子', '素雅', '理学'],
        '明清时期': ['旗袍', '马褂', '等级'],
        '民国时期': ['中山装', '旗袍', '革新'],
        '现代时期': ['时尚', '多元', '创新']
      };
      return tagMap[period] || ['服饰', '文化', '历史'];
    }
  }
};
</script>

<style scoped>
.period-list {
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
  background: 
    radial-gradient(ellipse at 0% 50%, rgba(155, 89, 182, 0.3) 0%, transparent 50%),
    radial-gradient(ellipse at 100% 50%, rgba(191, 149, 63, 0.3) 0%, transparent 50%),
    radial-gradient(ellipse at 50% 0%, rgba(191, 149, 63, 0.2) 0%, transparent 60%),
    radial-gradient(ellipse at 50% 100%, rgba(108, 52, 131, 0.2) 0%, transparent 50%),
    linear-gradient(135deg, 
      #1a0a2e 0%, 
      #2d1b4e 15%, 
      #4a2c6a 30%, 
      #6b3a7d 45%, 
      #8b5a9b 55%, 
      #c9a227 70%, 
      #bf953f 85%, 
      #b38728 100%
    );
}

.bg-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  opacity: 0.4;
  animation: float 8s ease-in-out infinite;
}

.orb-1 {
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.3) 0%, transparent 70%);
  top: -200px;
  right: -200px;
  animation-delay: 0s;
}

.orb-2 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(179, 135, 40, 0.25) 0%, transparent 70%);
  bottom: -100px;
  left: -100px;
  animation-delay: -3s;
}

.orb-3 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(252, 246, 186, 0.15) 0%, transparent 70%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -6s;
}

.bg-grid {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    linear-gradient(rgba(191, 149, 63, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(191, 149, 63, 0.03) 1px, transparent 1px);
  background-size: 60px 60px;
}

.bg-particles {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    radial-gradient(circle, rgba(191, 149, 63, 0.3) 1px, transparent 1px);
  background-size: 120px 120px;
  opacity: 0.3;
  animation: particleFloat 20s linear infinite;
}

@keyframes particleFloat {
  0% { transform: translateY(0); }
  100% { transform: translateY(-120px); }
}

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-30px) scale(1.05); }
}

/* 页面头部 */
.page-header {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: 4rem 0 3rem;
}

.header-content {
  display: inline-block;
}

.title-badge {
  display: inline-block;
  padding: 0.4rem 1.2rem;
  background: linear-gradient(135deg, rgba(191, 149, 63, 0.2), rgba(179, 135, 40, 0.1));
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 30px;
  color: #bf953f;
  font-size: 0.85rem;
  letter-spacing: 0.2em;
  margin-bottom: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  animation: fadeInDown 0.8s ease-out;
}

.page-title {
  font-size: clamp(3rem, 8vw, 5rem);
  font-weight: 900;
  letter-spacing: 0.2em;
  margin: 0 0 1rem;
  filter: drop-shadow(0 0 30px rgba(191, 149, 63, 0.4));
  animation: fadeInUp 0.8s ease-out 0.2s both;
}

.page-subtitle {
  color: #888;
  font-size: 1.1rem;
  letter-spacing: 0.15em;
  margin-bottom: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  animation: fadeInUp 0.8s ease-out 0.4s both;
}

.title-decoration {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  animation: fadeIn 1s ease-out 0.6s both;
}

.deco-line {
  width: 60px;
  height: 1px;
  background: linear-gradient(90deg, transparent, #bf953f, transparent);
}

.deco-icon {
  color: #bf953f;
  font-size: 0.8rem;
  animation: pulse 2s ease-in-out infinite;
}

/* 时期容器 */
.periods-container {
  position: relative;
  z-index: 1;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 1rem;
}

.period-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 2rem;
}

/* 时期卡片 */
.period-card {
  position: relative;
  background: linear-gradient(145deg, rgba(20, 20, 24, 0.9), rgba(15, 15, 18, 0.95));
  border: 1px solid rgba(191, 149, 63, 0.15);
  border-radius: 1.5rem;
  padding: 2rem;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
}

/* 卡片光效 */
.card-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(191, 149, 63, 0.1),
    transparent
  );
  transition: left 0.7s ease;
  pointer-events: none;
}

.card-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 50% 0%, rgba(191, 149, 63, 0.1) 0%, transparent 60%);
  opacity: 0;
  transition: opacity 0.3s ease;
  pointer-events: none;
}

/* 角落装饰 */
.corner {
  position: absolute;
  width: 20px;
  height: 20px;
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

.corner-tl {
  top: 15px;
  left: 15px;
  border-top-color: rgba(191, 149, 63, 0.3);
  border-left-color: rgba(191, 149, 63, 0.3);
}

.corner-tr {
  top: 15px;
  right: 15px;
  border-top-color: rgba(191, 149, 63, 0.3);
  border-right-color: rgba(191, 149, 63, 0.3);
}

.corner-bl {
  bottom: 15px;
  left: 15px;
  border-bottom-color: rgba(191, 149, 63, 0.3);
  border-left-color: rgba(191, 149, 63, 0.3);
}

.corner-br {
  bottom: 15px;
  right: 15px;
  border-bottom-color: rgba(191, 149, 63, 0.3);
  border-right-color: rgba(191, 149, 63, 0.3);
}

/* 卡片内容 */
.card-content {
  position: relative;
  z-index: 2;
}

.period-number {
  display: flex;
  align-items: baseline;
  gap: 0.3rem;
  margin-bottom: 1rem;
}

.number-main {
  font-size: 2.5rem;
  font-weight: 900;
  color: rgba(191, 149, 63, 0.3);
  font-family: 'ZCOOL XiaoWei', serif;
  line-height: 1;
}

.number-total {
  font-size: 0.9rem;
  color: rgba(191, 149, 63, 0.2);
  font-family: 'ZCOOL XiaoWei', serif;
}

.period-name {
  font-size: 1.6rem;
  font-weight: 700;
  color: #f5f5f5;
  margin: 0 0 1rem;
  letter-spacing: 0.1em;
  transition: color 0.3s ease;
}

.period-divider {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.divider-dot {
  width: 6px;
  height: 6px;
  background: #bf953f;
  border-radius: 50%;
}

.divider-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, #bf953f, transparent);
}

.period-description {
  color: #888;
  font-size: 0.95rem;
  line-height: 1.6;
  margin-bottom: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

/* 特色标签 */
.feature-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.feature-tag {
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
  transition: all 0.3s ease;
}

.tag-1 {
  background: rgba(191, 149, 63, 0.15);
  color: #bf953f;
  border: 1px solid rgba(191, 149, 63, 0.3);
}

.tag-2 {
  background: rgba(252, 246, 186, 0.1);
  color: #fcf6ba;
  border: 1px solid rgba(252, 246, 186, 0.2);
}

.tag-3 {
  background: rgba(179, 135, 40, 0.15);
  color: #b38728;
  border: 1px solid rgba(179, 135, 40, 0.3);
}

/* 探索按钮 */
.explore-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.6rem 1.2rem;
  background: transparent;
  border: 1px solid rgba(191, 149, 63, 0.4);
  border-radius: 30px;
  color: #bf953f;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
  transition: all 0.3s ease;
}

.btn-arrow {
  transition: transform 0.3s ease;
}

/* 悬停效果 */
.period-card:hover {
  transform: translateY(-10px) scale(1.02);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 
    0 25px 50px rgba(0, 0, 0, 0.4),
    0 0 40px rgba(191, 149, 63, 0.15);
}

.period-card:hover .card-shine {
  left: 100%;
}

.period-card:hover .card-glow {
  opacity: 1;
}

.period-card:hover .corner {
  width: 30px;
  height: 30px;
  border-color: rgba(191, 149, 63, 0.6);
}

.period-card:hover .period-name {
  color: #bf953f;
}

.period-card:hover .number-main {
  color: rgba(191, 149, 63, 0.5);
}

.period-card:hover .feature-tag {
  transform: translateY(-2px);
}

.period-card:hover .explore-btn {
  background: linear-gradient(135deg, #bf953f, #b38728);
  color: #000;
  border-color: transparent;
  box-shadow: 0 5px 20px rgba(191, 149, 63, 0.3);
}

.period-card:hover .btn-arrow {
  transform: translateX(5px);
}

/* 页面底部 */
.page-footer {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2rem;
  padding: 4rem 0 2rem;
}

.footer-line {
  flex: 1;
  max-width: 150px;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(191, 149, 63, 0.3), transparent);
}

.footer-text {
  color: #666;
  font-size: 0.9rem;
  letter-spacing: 0.2em;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* 动画 */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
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

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 不同时期的特殊颜色 */
.period-1:hover { border-color: rgba(139, 90, 43, 0.5); }
.period-2:hover { border-color: rgba(191, 149, 63, 0.5); }
.period-3:hover { border-color: rgba(179, 135, 40, 0.5); }
.period-4:hover { border-color: rgba(220, 20, 60, 0.4); }
.period-5:hover { border-color: rgba(147, 112, 219, 0.4); }
.period-6:hover { border-color: rgba(255, 215, 0, 0.5); }
.period-7:hover { border-color: rgba(70, 130, 180, 0.4); }
.period-8:hover { border-color: rgba(220, 20, 60, 0.5); }
.period-9:hover { border-color: rgba(100, 149, 237, 0.4); }
.period-10:hover { border-color: rgba(50, 205, 50, 0.4); }

/* 响应式设计 */
@media (max-width: 768px) {
  .period-list {
    padding: 1rem;
  }

  .page-header {
    padding: 2rem 0 1.5rem;
  }

  .page-title {
    font-size: 2.5rem;
  }

  .period-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }

  .period-card {
    padding: 1.5rem;
  }

  .period-name {
    font-size: 1.3rem;
  }

  .number-main {
    font-size: 2rem;
  }
}
</style>
