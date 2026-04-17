<!-- 服饰时期详情页面，展示每个时期中国服饰的详细信息和演变过程 -->
<template>
  <div class="period-detail">
    <!-- 背景效果 -->
    <div class="page-background">
      <div class="bg-gradient" :style="getPeriodGradient()"></div>
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
      <div class="bg-grid"></div>
    </div>

    <!-- 头部区域 -->
    <div class="detail-header" v-if="period">
      <button class="back-btn" @click="goBack">
        <span class="btn-icon">←</span>
        <span class="btn-text">返回列表</span>
      </button>
      
      <div class="header-content">
        <div class="period-badge">历史时期</div>
        <h1 class="detail-title font-art gold-gradient-text">{{ period.period }}</h1>
        <p class="period-epoch">{{ getPeriodEpoch(period.period) }}</p>
        <div class="title-decoration">
          <span class="deco-line"></span>
          <span class="deco-icon">◆</span>
          <span class="deco-line"></span>
        </div>
      </div>
      
      <div class="favorite-button-container">
        <FavoriteButton 
          :item="{
            id: period.id,
            title: period.period,
            description: period.description,
            type: 'period',
            link: `/period/${period.id}`
          }"
        />
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-else class="loading-state">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>

    <!-- 内容区域 -->
    <div v-if="period" class="detail-content">
      <!-- 简介卡片 -->
      <div class="content-section intro-section">
        <div class="section-header">
          <div class="section-icon">📜</div>
          <h2 class="section-title font-display">时期简介</h2>
          <div class="section-line"></div>
        </div>
        <div class="intro-card">
          <div class="card-glow"></div>
          <p class="intro-text">{{ period.description }}</p>
          <div class="intro-quote">
            <span class="quote-mark">"</span>
            <span class="quote-text">{{ getPeriodQuote(period.period) }}</span>
            <span class="quote-mark">"</span>
          </div>
        </div>
      </div>

      <!-- 服饰特点 -->
      <div class="content-section features-section">
        <div class="section-header">
          <div class="section-icon">👘</div>
          <h2 class="section-title font-display">服饰特点</h2>
          <div class="section-line"></div>
        </div>
        <div class="features-grid">
          <div class="feature-card" v-for="(feature, index) in getCostumeFeaturesList(period.period)" :key="index" :style="{ animationDelay: `${index * 0.15}s` }" @click="navigateToFeatureDetail(feature.name)">
            <div class="feature-icon-wrapper">
              <span class="feature-icon">{{ feature.icon }}</span>
              <div class="icon-glow"></div>
            </div>
            <h3 class="feature-name">{{ feature.name }}</h3>
            <p class="feature-desc">{{ feature.desc }}</p>
            <div class="feature-highlight">{{ feature.highlight }}</div>
            <div class="card-overlay"></div>
          </div>
        </div>
      </div>

      <!-- 典型服饰展示 -->
      <div class="content-section showcase-section">
        <div class="section-header">
          <div class="section-icon">🎨</div>
          <h2 class="section-title font-display">典型服饰</h2>
          <div class="section-line"></div>
        </div>
        <div class="showcase-card">
          <div class="showcase-image-wrapper">
          <div class="image-frame">
            <img 
              :src="currentImageSrc" 
              :alt="period.period + '服饰'"
              @load="handleDetailImageLoad"
              @error="handleDetailImageError"
            >
            <div v-if="detailImageError" class="detail-image-error">
              <span class="error-icon">⚠️</span>
              <span class="error-text">图片加载失败</span>
              <button class="retry-btn" @click="retryLoadImage()">重试</button>
            </div>
              <div class="image-overlay"></div>
              <div class="image-corner tl"></div>
              <div class="image-corner tr"></div>
              <div class="image-corner bl"></div>
              <div class="image-corner br"></div>
            </div>
          </div>
          <div class="showcase-info">
            <h3 class="showcase-title">{{ getCostumeFeatures(period.period).typical }}</h3>
            <div class="info-divider"></div>
            <div class="info-tags">
              <span class="info-tag">{{ getCostumeFeatures(period.period).styles }}</span>
              <span class="info-tag highlight">{{ getCostumeFeatures(period.period).materials }}</span>
              <span class="info-tag">{{ getCostumeFeatures(period.period).colors }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 数据可视化区域 - 大量图表展示 -->
      <div class="content-section data-visualization-section">
        <div class="section-header">
          <div class="section-icon">📊</div>
          <h2 class="section-title font-display">数据洞察</h2>
          <div class="section-line"></div>
        </div>
        
        <!-- 图表网格 -->
        <div class="charts-grid">
          <!-- 服饰数量统计 -->
          <div class="chart-card">
            <div class="chart-header">
              <span class="chart-icon">📈</span>
              <h3 class="chart-title">服饰发展指数</h3>
            </div>
            <div :ref="el => setChartRef(el, 'development')" class="chart-container"></div>
          </div>
          
          <!-- 材质使用占比 -->
          <div class="chart-card">
            <div class="chart-header">
              <span class="chart-icon">🥧</span>
              <h3 class="chart-title">材质构成</h3>
            </div>
            <div :ref="el => setChartRef(el, 'materials')" class="chart-container"></div>
          </div>
          
          <!-- 工艺水平雷达图 -->
          <div class="chart-card">
            <div class="chart-header">
              <span class="chart-icon">🕸️</span>
              <h3 class="chart-title">工艺维度</h3>
            </div>
            <div :ref="el => setChartRef(el, 'craft')" class="chart-container"></div>
          </div>
          
          <!-- 色彩使用趋势 -->
          <div class="chart-card">
            <div class="chart-header">
              <span class="chart-icon">🌈</span>
              <h3 class="chart-title">色彩演变</h3>
            </div>
            <div :ref="el => setChartRef(el, 'colors')" class="chart-container"></div>
          </div>
          
          <!-- 社会阶层分布 -->
          <div class="chart-card">
            <div class="chart-header">
              <span class="chart-icon">👥</span>
              <h3 class="chart-title">阶层分布</h3>
            </div>
            <div :ref="el => setChartRef(el, 'social')" class="chart-container"></div>
          </div>
          
          <!-- 地理传播范围 -->
          <div class="chart-card">
            <div class="chart-header">
              <span class="chart-icon">🗺️</span>
              <h3 class="chart-title">影响范围</h3>
            </div>
            <div :ref="el => setChartRef(el, 'influence')" class="chart-container"></div>
          </div>
        </div>
        
        <!-- 数据指标卡片 -->
        <div class="metrics-grid">
          <div class="metric-card" v-for="(metric, index) in getPeriodMetrics(period.period)" :key="index">
            <div class="metric-icon">{{ metric.icon }}</div>
            <div class="metric-value">{{ metric.value }}</div>
            <div class="metric-label">{{ metric.label }}</div>
            <div class="metric-trend" :class="metric.trend">
              {{ metric.trend === 'up' ? '↑' : metric.trend === 'down' ? '↓' : '→' }}
              {{ metric.change }}
            </div>
          </div>
        </div>
      </div>

      <!-- 文化影响 -->
      <div class="content-section culture-section">
        <div class="section-header">
          <div class="section-icon">✨</div>
          <h2 class="section-title font-display">文化影响</h2>
          <div class="section-line"></div>
        </div>
        <div class="culture-content">
          <div class="culture-text">
            <p v-for="(paragraph, index) in getCultureInfluence(period.period)" :key="index">
              {{ paragraph }}
            </p>
          </div>
          <div class="culture-stats">
            <div class="stat-item" v-for="(stat, index) in getPeriodStats(period.period)" :key="index">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部导航 -->
    <div v-if="period" class="detail-footer">
      <div class="footer-content">
        <div class="footer-line"></div>
        <p class="footer-text">{{ period.period }} · 华夏衣冠</p>
        <div class="footer-line"></div>
      </div>
    </div>
  </div>
</template>

<script>
import { fetchCostumePeriodById } from '../services/api.js';
import FavoriteButton from './FavoriteButton.vue';
import * as echarts from 'echarts';

export default {
  components: {
    FavoriteButton
  },
  name: 'PeriodDetail',
  data() {
    return {
      period: null,
      currentImageSrc: '', // 当前显示的图片路径
      detailImageError: false, // 详情页图片加载错误状态
      imageLoadAttempts: 0, // 图片加载尝试次数
      chartInstances: {},
      chartRefs: {},
      resizeHandler: null // 窗口大小变化事件处理函数
    };
  },
  async mounted() {
    const id = parseInt(this.$route.params.id);
    await this.getPeriodDetail(id);
    await this.fetchPeriodImage();
    this.$nextTick(() => {
      this.initCharts();
    });
  },
  beforeUnmount() {
    // 销毁所有图表实例
    Object.values(this.chartInstances).forEach(chart => {
      if (chart) {
        try {
          chart.dispose();
        } catch (e) {
          // console.log('Chart already disposed:', e);
        }
      }
    });
    
    // 移除 resize 事件监听器
    if (this.resizeHandler) {
      window.removeEventListener('resize', this.resizeHandler);
      this.resizeHandler = null;
    }
    
    // 清空图表实例对象
    this.chartInstances = {};
  },
  methods: {
    async getPeriodDetail(id) {
      this.period = await fetchCostumePeriodById(id);
    },
    goBack() {
      this.$router.push('/periods');
    },
    navigateToFeatureDetail(featureName) {
      // 根据不同的特点类型执行不同的操作
      switch (featureName) {
        case '主要款式':
          // 跳转到款式相关的图片展示
          this.$router.push({
            path: '/image-gallery',
            query: {
              period: this.period.period,
              type: featureName
            }
          });
          break;
        case '材质工艺':
          // 跳转到材质工艺详情页面
          this.$router.push({
            path: '/material-craft',
            query: {
              period: this.period.period
            }
          });
          break;
        case '色彩特点':
          // 跳转到色彩特点详情页面
          this.$router.push({
            path: '/color-feature',
            query: {
              period: this.period.period
            }
          });
          break;
        default:
          // 默认跳转到图片展示
          this.$router.push({
            path: '/image-gallery',
            query: {
              period: this.period.period,
              type: featureName
            }
          });
      }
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
    getPeriodEpoch(period) {
      const epochMap = {
        '原始社会时期': '约前170万年 - 前21世纪',
        '夏商周时期': '约前2070年 - 前256年',
        '春秋战国时期': '前770年 - 前221年',
        '秦汉时期': '前221年 - 220年',
        '魏晋南北朝时期': '220年 - 589年',
        '隋唐时期': '581年 - 907年',
        '宋元时期': '960年 - 1368年',
        '明清时期': '1368年 - 1912年',
        '民国时期': '1912年 - 1949年',
        '现代时期': '1949年 - 至今'
      };
      return epochMap[period] || '';
    },
    getPeriodQuote(period) {
      const quoteMap = {
        '原始社会时期': '衣被天下，文明之始',
        '夏商周时期': '礼仪三百，威仪三千',
        '春秋战国时期': '变古易常，衣冠改制',
        '秦汉时期': '衣冠文物，一统天下',
        '魏晋南北朝时期': '褒衣博带，风度翩翩',
        '隋唐时期': '霓裳羽衣，盛世华章',
        '宋元时期': '理学衣冠，素雅为美',
        '明清时期': '补服等级，满汉交融',
        '民国时期': '中西合璧，革故鼎新',
        '现代时期': '传承创新，多元发展'
      };
      return quoteMap[period] || '';
    },
    getCostumeFeatures(period) {
      const featuresMap = {
        '原始社会时期': {
          styles: '兽皮围裙',
          materials: '兽皮树叶',
          colors: '自然本色',
          typical: '原始服饰'
        },
        '夏商周时期': {
          styles: '冕服玄端',
          materials: '丝绸麻葛',
          colors: '五色正色',
          typical: '冕服制度'
        },
        '春秋战国时期': {
          styles: '深衣胡服',
          materials: '丝麻锦绣',
          colors: '多彩绚丽',
          typical: '深衣制'
        },
        '秦汉时期': {
          styles: '袍服曲裾',
          materials: '丝棉麻布',
          colors: '黑红为主',
          typical: '汉代袍服'
        },
        '魏晋南北朝时期': {
          styles: '宽袖飘逸',
          materials: '丝毛麻棉',
          colors: '淡雅清新',
          typical: '大袖衫'
        },
        '隋唐时期': {
          styles: '襦裙开放',
          materials: '丝绸锦缎',
          colors: '艳丽多彩',
          typical: '唐代襦裙'
        },
        '宋元时期': {
          styles: '背子袄裙',
          materials: '棉麻丝绸',
          colors: '素雅淡净',
          typical: '宋代背子'
        },
        '明清时期': {
          styles: '旗袍马褂',
          materials: '绸缎锦罗',
          colors: '丰富华贵',
          typical: '明代袍服'
        },
        '民国时期': {
          styles: '中西融合',
          materials: '呢绒绸缎',
          colors: '多样时尚',
          typical: '民国旗袍'
        },
        '现代时期': {
          styles: '多元创新',
          materials: '各种面料',
          colors: '无限可能',
          typical: '现代汉服'
        }
      };
      return featuresMap[period] || {
        styles: '未知',
        materials: '未知',
        colors: '未知',
        typical: '未知'
      };
    },
    getCostumeFeaturesList(period) {
      const features = this.getCostumeFeatures(period);
      return [
        { 
          icon: '👔', 
          name: '主要款式', 
          desc: '代表性服饰形制',
          highlight: features.styles
        },
        { 
          icon: '🧵', 
          name: '材质工艺', 
          desc: '面料与制作技艺',
          highlight: features.materials
        },
        { 
          icon: '🎨', 
          name: '色彩特点', 
          desc: '用色风格与象征',
          highlight: features.colors
        }
      ];
    },
    getCultureInfluence(period) {
      const influenceMap = {
        '原始社会时期': [
          '原始社会时期是中华服饰文明的萌芽阶段。先民们以兽皮、树叶为衣，开启了人类着装的先河。',
          '这一时期的服饰主要功能是御寒和保护身体，体现了人类对自然环境的适应与改造。'
        ],
        '夏商周时期': [
          '夏商周时期确立了中华服饰的礼制基础。冕服制度的建立，使服饰成为等级秩序的重要标志。',
          '上衣下裳的形制、十二章纹的使用，奠定了后世服饰制度的基本框架，影响深远。'
        ],
        '春秋战国时期': [
          '春秋战国时期是服饰变革的重要阶段。深衣的流行、胡服的引入，体现了文化的交流与融合。',
          '百家争鸣的思想繁荣也反映在服饰上，各诸侯国形成了各具特色的服饰风格。'
        ],
        '秦汉时期': [
          '秦汉时期服饰制度趋于完善。袍服成为主流，曲裾、直裾等形制丰富多样。',
          '丝绸之路的开通促进了中外服饰文化的交流，为中华服饰注入了新的活力。'
        ],
        '魏晋南北朝时期': [
          '魏晋南北朝时期服饰风格飘逸洒脱。受玄学影响，宽衣博带成为时尚。',
          '民族大融合带来了服饰的多元化，胡汉服饰相互影响，形成了独特的时代风格。'
        ],
        '隋唐时期': [
          '隋唐时期是中华服饰的辉煌时代。开放的国策使服饰呈现出前所未有的繁荣景象。',
          '女装袒露、胡服流行，体现了盛唐的气度与包容，对周边国家产生了深远影响。'
        ],
        '宋元时期': [
          '宋元时期服饰趋于素雅。理学兴起影响了审美取向，简洁成为时尚。',
          '棉花的普及改变了服饰材质结构，为后世服饰发展奠定了基础。'
        ],
        '明清时期': [
          '明清时期是传统服饰的集大成者。补子制度完善了等级标识，旗袍、马褂成为代表。',
          '满汉服饰的融合创造了新的服饰形态，传统技艺达到巅峰。'
        ],
        '民国时期': [
          '民国时期服饰发生革命性变化。中西合璧成为主流，旗袍、中山装成为时代标志。',
          '这一时期的变革开启了中国服饰现代化进程，影响延续至今。'
        ],
        '现代时期': [
          '现代时期服饰呈现多元化发展。传统与时尚并存，汉服复兴运动兴起。',
          '中国服饰正在走向世界，在保持民族特色的同时与国际时尚接轨。'
        ]
      };
      return influenceMap[period] || ['这一时期对中国服饰发展产生了重要影响。'];
    },
    getPeriodStats(period) {
      const statsMap = {
        '原始社会时期': [
          { value: '170万', label: '年历史' },
          { value: '原始', label: '文明阶段' },
          { value: '自然', label: '材质来源' }
        ],
        '夏商周时期': [
          { value: '1800', label: '年历程' },
          { value: '礼制', label: '服饰制度' },
          { value: '五色', label: '正色体系' }
        ],
        '春秋战国时期': [
          { value: '549', label: '年变革' },
          { value: '百家', label: '思想争鸣' },
          { value: '深衣', label: '主要形制' }
        ],
        '秦汉时期': [
          { value: '441', label: '年统一' },
          { value: '丝绸', label: '主要材质' },
          { value: '袍服', label: '主流款式' }
        ],
        '魏晋南北朝时期': [
          { value: '369', label: '年融合' },
          { value: '飘逸', label: '风格特点' },
          { value: '宽袖', label: '典型特征' }
        ],
        '隋唐时期': [
          { value: '326', label: '年盛世' },
          { value: '开放', label: '时代特征' },
          { value: '华丽', label: '审美风格' }
        ],
        '宋元时期': [
          { value: '408', label: '年发展' },
          { value: '素雅', label: '审美取向' },
          { value: '理学', label: '思想影响' }
        ],
        '明清时期': [
          { value: '544', label: '年传承' },
          { value: '等级', label: '制度严格' },
          { value: '满汉', label: '文化融合' }
        ],
        '民国时期': [
          { value: '37', label: '年变革' },
          { value: '中西', label: '合璧风格' },
          { value: '革新', label: '时代主题' }
        ],
        '现代时期': [
          { value: '70+', label: '年发展' },
          { value: '多元', label: '发展态势' },
          { value: '创新', label: '时代精神' }
        ]
      };
      return statsMap[period] || [
        { value: '-', label: '历史' },
        { value: '-', label: '特点' },
        { value: '-', label: '影响' }
      ];
    },

    handleDetailImageLoad() {
      this.detailImageError = false;
    },
    handleDetailImageError() {
      this.detailImageError = true;
    },
    retryLoadImage() {
      this.detailImageError = false;
      this.currentImageSrc = '';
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
        background: `${gradients[this.period?.period] || gradients['夏商周时期']}, radial-gradient(ellipse at 100% 100%, rgba(179, 135, 40, 0.1) 0%, transparent 50%), radial-gradient(ellipse at 50% 50%, rgba(20, 20, 30, 0.8) 0%, #0a0a0c 70%), linear-gradient(180deg, #0d0d10 0%, #0a0a0c 50%, #0d0d10 100%)`
      };
    },
    
    setChartRef(el, name) {
      if (el) {
        this.chartRefs[name] = el;
      }
    },
    
    initCharts() {
      if (!this.period) return;
      
      this.$nextTick(() => {
        // 先销毁已有的图表实例，避免重复创建
        Object.values(this.chartInstances).forEach(chart => {
          if (chart) {
            try {
              chart.dispose();
            } catch (e) {
              // console.log('Chart already disposed:', e);
            }
          }
        });
        
        // 清空图表实例对象
        this.chartInstances = {};
        
        const charts = ['development', 'materials', 'craft', 'colors', 'social', 'influence'];
        charts.forEach(chartName => {
          const chartDom = this.chartRefs[chartName];
          if (chartDom) {
            try {
              const chart = echarts.init(chartDom);
              const option = this.getChartOption(chartName);
              chart.setOption(option);
              this.chartInstances[chartName] = chart;
            } catch (e) {
              // console.error('Error initializing chart:', e);
            }
          }
        });
        
        // 移除旧的 resize 事件监听器（如果存在）
        if (this.resizeHandler) {
          window.removeEventListener('resize', this.resizeHandler);
        }
        
        // 创建新的 resize 事件监听器
        this.resizeHandler = () => {
          Object.values(this.chartInstances).forEach(chart => {
            if (chart) {
              try {
                chart.resize();
              } catch (e) {
                // console.log('Chart resize error:', e);
              }
            }
          });
        };
        
        // 添加 resize 事件监听器
        window.addEventListener('resize', this.resizeHandler);
      });
    },
    
    getChartOption(chartName) {
      const goldColor = '#bf953f';
      const period = this.period?.period || '夏商周时期';
      const periodData = this.getPeriodChartData(period);
      
      switch (chartName) {
        case 'development':
          return {
            backgroundColor: 'transparent',
            tooltip: { trigger: 'axis', backgroundColor: 'rgba(18, 18, 24, 0.95)', borderColor: goldColor, textStyle: { color: '#f5f5f5', fontSize: 11 } },
            grid: { left: '12%', right: '8%', top: '15%', bottom: '15%' },
            xAxis: { type: 'category', data: ['萌芽期', '发展期', '成熟期', '鼎盛期'], axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } }, axisLabel: { color: '#aaa', fontSize: 10 } },
            yAxis: { type: 'value', max: 100, axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } }, axisLabel: { color: '#aaa', fontSize: 10 }, splitLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.1)' } } },
            series: [{ type: 'bar', data: periodData.development, itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#bf953f' }, { offset: 1, color: '#b38728' }]), borderRadius: [4, 4, 0, 0] }, barWidth: '50%' }]
          };
          
        case 'materials':
          return {
            backgroundColor: 'transparent',
            tooltip: { trigger: 'item', backgroundColor: 'rgba(18, 18, 24, 0.95)', borderColor: goldColor, textStyle: { color: '#f5f5f5', fontSize: 11 } },
            series: [{ type: 'pie', radius: ['40%', '70%'], center: ['50%', '50%'], data: periodData.materials, itemStyle: { borderRadius: 4, borderColor: '#121218', borderWidth: 1 }, label: { show: true, color: '#aaa', fontSize: 9, formatter: '{b}\n{c}' }, color: ['#bf953f', '#d4af37', '#daa520', '#b38728'] }]
          };
          
        case 'craft':
          const indicators = periodData.craftDimensions.map(cat => ({ name: cat, max: 100 }));
          return {
            backgroundColor: 'transparent',
            tooltip: { backgroundColor: 'rgba(18, 18, 24, 0.95)', borderColor: goldColor, textStyle: { color: '#f5f5f5', fontSize: 11 } },
            radar: { indicator: indicators, center: ['50%', '50%'], radius: '65%', axisName: { color: '#bf953f', fontSize: 9 }, splitArea: { areaStyle: { color: ['rgba(191, 149, 63, 0.05)', 'rgba(191, 149, 63, 0.1)'] } }, axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } }, splitLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.2)' } } },
            series: [{ type: 'radar', data: [{ value: periodData.craftValues, name: '工艺水平', lineStyle: { color: '#bf953f', width: 2 }, areaStyle: { color: 'rgba(191, 149, 63, 0.2)' }, itemStyle: { color: '#bf953f' } }] }]
          };
          
        case 'colors':
          return {
            backgroundColor: 'transparent',
            tooltip: { trigger: 'axis', backgroundColor: 'rgba(18, 18, 24, 0.95)', borderColor: goldColor, textStyle: { color: '#f5f5f5', fontSize: 11 } },
            grid: { left: '12%', right: '8%', top: '15%', bottom: '15%' },
            xAxis: { type: 'category', data: periodData.colorCategories, axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } }, axisLabel: { color: '#aaa', fontSize: 9, rotate: 15 } },
            yAxis: { type: 'value', max: 100, axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } }, axisLabel: { color: '#aaa', fontSize: 9 }, splitLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.1)' } } },
            series: [{ type: 'line', data: periodData.colorValues, smooth: true, lineStyle: { color: '#bf953f', width: 2 }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(191, 149, 63, 0.3)' }, { offset: 1, color: 'rgba(191, 149, 63, 0.05)' }]) }, itemStyle: { color: '#bf953f' }, symbol: 'circle', symbolSize: 5 }]
          };
          
        case 'social':
          return {
            backgroundColor: 'transparent',
            tooltip: { trigger: 'item', backgroundColor: 'rgba(18, 18, 24, 0.95)', borderColor: goldColor, textStyle: { color: '#f5f5f5', fontSize: 11 } },
            series: [{ type: 'pie', radius: ['35%', '65%'], center: ['50%', '50%'], data: periodData.socialClasses, itemStyle: { borderRadius: 8, borderColor: '#121218', borderWidth: 2 }, label: { show: true, color: '#aaa', fontSize: 10, formatter: '{b}\n{d}%' }, color: ['#bf953f', '#d4af37', '#daa520', '#8b7355', '#b38728'] }]
          };
          
        case 'influence':
          return {
            backgroundColor: 'transparent',
            tooltip: { trigger: 'axis', backgroundColor: 'rgba(18, 18, 24, 0.95)', borderColor: goldColor, textStyle: { color: '#f5f5f5', fontSize: 11 } },
            grid: { left: '12%', right: '8%', top: '15%', bottom: '15%' },
            xAxis: { type: 'category', data: periodData.influenceAreas, axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } }, axisLabel: { color: '#aaa', fontSize: 9, rotate: 20 } },
            yAxis: { type: 'value', max: 100, axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } }, axisLabel: { color: '#aaa', fontSize: 9 }, splitLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.1)' } } },
            series: [{ type: 'bar', data: periodData.influenceValues, itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#bf953f' }, { offset: 1, color: '#b38728' }]), borderRadius: [4, 4, 0, 0] }, barWidth: '40%' }]
          };
          
        default:
          return {};
      }
    },
    
    getPeriodChartData(period) {
      const dataMap = {
        '原始社会时期': {
          development: [20, 35, 50, 60],
          materials: [{ name: '兽皮', value: 40 }, { name: '树叶', value: 35 }, { name: '麻', value: 15 }, { name: '其他', value: 10 }],
          craftDimensions: ['织造', '染色', '装饰', '设计'],
          craftValues: [10, 5, 15, 10],
          colorCategories: ['红', '黄', '蓝', '绿'],
          colorValues: [20, 25, 15, 30],
          socialClasses: [{ name: '贵族', value: 10 }, { name: '平民', value: 90 }],
          influenceAreas: ['本地', '周边', '全国'],
          influenceValues: [80, 10, 5]
        },
        '夏商周时期': {
          development: [45, 60, 75, 85],
          materials: [{ name: '丝绸', value: 25 }, { name: '麻', value: 35 }, { name: '葛', value: 20 }, { name: '皮毛', value: 20 }],
          craftDimensions: ['织造', '染色', '装饰', '设计'],
          craftValues: [40, 45, 55, 50],
          colorCategories: ['玄', '黄', '青', '白'],
          colorValues: [35, 30, 25, 20],
          socialClasses: [{ name: '贵族', value: 25 }, { name: '士', value: 15 }, { name: '平民', value: 60 }],
          influenceAreas: ['本地', '周边', '全国', '东亚'],
          influenceValues: [50, 30, 15, 5]
        },
        '春秋战国时期': {
          development: [55, 70, 80, 90],
          materials: [{ name: '丝绸', value: 35 }, { name: '锦', value: 25 }, { name: '麻', value: 25 }, { name: '皮毛', value: 15 }],
          craftDimensions: ['织造', '染色', '装饰', '设计'],
          craftValues: [55, 60, 70, 65],
          colorCategories: ['五色', '紫', '红', '黑'],
          colorValues: [45, 20, 25, 35],
          socialClasses: [{ name: '贵族', value: 20 }, { name: '士', value: 20 }, { name: '平民', value: 60 }],
          influenceAreas: ['本地', '周边', '全国', '西域'],
          influenceValues: [40, 35, 20, 10]
        },
        '秦汉时期': {
          development: [65, 75, 85, 92],
          materials: [{ name: '丝绸', value: 40 }, { name: '锦缎', value: 20 }, { name: '棉', value: 25 }, { name: '麻', value: 15 }],
          craftDimensions: ['织造', '染色', '装饰', '设计'],
          craftValues: [70, 65, 80, 75],
          colorCategories: ['黑', '红', '黄', '白'],
          colorValues: [40, 30, 25, 20],
          socialClasses: [{ name: '贵族', value: 20 }, { name: '官员', value: 15 }, { name: '平民', value: 65 }],
          influenceAreas: ['本地', '周边', '全国', '西域', '海外'],
          influenceValues: [30, 30, 25, 20, 15]
        },
        '魏晋南北朝时期': {
          development: [70, 80, 85, 88],
          materials: [{ name: '丝绸', value: 45 }, { name: '锦缎', value: 15 }, { name: '毛', value: 20 }, { name: '麻', value: 20 }],
          craftDimensions: ['织造', '染色', '装饰', '设计'],
          craftValues: [75, 70, 85, 90],
          colorCategories: ['白', '青', '紫', '绿'],
          colorValues: [45, 30, 25, 20],
          socialClasses: [{ name: '贵族', value: 25 }, { name: '士族', value: 25 }, { name: '平民', value: 50 }],
          influenceAreas: ['本地', '周边', '全国', '西域', '北方'],
          influenceValues: [35, 25, 25, 15, 15]
        },
        '隋唐时期': {
          development: [75, 85, 95, 100],
          materials: [{ name: '丝绸', value: 50 }, { name: '锦缎', value: 25 }, { name: '纱', value: 15 }, { name: '其他', value: 10 }],
          craftDimensions: ['织造', '染色', '装饰', '设计'],
          craftValues: [95, 90, 100, 95],
          colorCategories: ['红', '黄', '绿', '紫', '蓝'],
          colorValues: [40, 35, 30, 25, 20],
          socialClasses: [{ name: '皇室', value: 10 }, { name: '贵族', value: 20 }, { name: '官员', value: 15 }, { name: '平民', value: 55 }],
          influenceAreas: ['本地', '周边', '全国', '西域', '海外', '东亚'],
          influenceValues: [20, 20, 25, 25, 20, 30]
        },
        '宋元时期': {
          development: [70, 80, 88, 92],
          materials: [{ name: '丝绸', value: 35 }, { name: '棉', value: 35 }, { name: '锦', value: 15 }, { name: '麻', value: 15 }],
          craftDimensions: ['织造', '染色', '装饰', '设计'],
          craftValues: [85, 80, 90, 85],
          colorCategories: ['青', '白', '黑', '绿'],
          colorValues: [35, 30, 25, 25],
          socialClasses: [{ name: '贵族', value: 15 }, { name: '官员', value: 10 }, { name: '士', value: 20 }, { name: '平民', value: 55 }],
          influenceAreas: ['本地', '周边', '全国', '西域', '海外'],
          influenceValues: [30, 25, 25, 15, 15]
        },
        '明清时期': {
          development: [80, 88, 95, 98],
          materials: [{ name: '绸缎', value: 45 }, { name: '锦', value: 25 }, { name: '纱', value: 15 }, { name: '绒', value: 15 }],
          craftDimensions: ['织造', '染色', '装饰', '设计'],
          craftValues: [95, 90, 100, 90],
          colorCategories: ['红', '黄', '蓝', '绿', '紫'],
          colorValues: [35, 25, 25, 20, 20],
          socialClasses: [{ name: '皇室', value: 5 }, { name: '贵族', value: 15 }, { name: '官员', value: 20 }, { name: '平民', value: 60 }],
          influenceAreas: ['本地', '周边', '全国', '东亚', '海外', '欧洲'],
          influenceValues: [25, 20, 25, 20, 20, 15]
        },
        '民国时期': {
          development: [60, 70, 80, 85],
          materials: [{ name: '绸缎', value: 30 }, { name: '呢绒', value: 35 }, { name: '棉', value: 25 }, { name: '其他', value: 10 }],
          craftDimensions: ['织造', '染色', '装饰', '设计'],
          craftValues: [70, 75, 60, 85],
          colorCategories: ['黑', '白', '蓝', '灰'],
          colorValues: [30, 25, 25, 20],
          socialClasses: [{ name: '上层', value: 20 }, { name: '中层', value: 30 }, { name: '平民', value: 50 }],
          influenceAreas: ['本地', '全国', '海外华人', '东南亚'],
          influenceValues: [35, 40, 20, 15]
        },
        '现代时期': {
          development: [75, 85, 90, 95],
          materials: [{ name: '丝绸', value: 20 }, { name: '棉麻', value: 35 }, { name: '化纤', value: 30 }, { name: '混纺', value: 15 }],
          craftDimensions: ['织造', '染色', '装饰', '设计'],
          craftValues: [90, 95, 85, 100],
          colorCategories: ['传统色', '现代色', '民族色', '国际色'],
          colorValues: [30, 35, 25, 30],
          socialClasses: [{ name: '高端', value: 25 }, { name: '中端', value: 45 }, { name: '大众', value: 30 }],
          influenceAreas: ['本地', '全国', '海外华人', '国际', '东亚'],
          influenceValues: [15, 25, 20, 25, 25]
        }
      };
      return dataMap[period] || dataMap['夏商周时期'];
    },
    
    getPeriodMetrics(period) {
      const metricsMap = {
        '原始社会时期': [
          { icon: '📈', value: '0.6', label: '发展指数', trend: 'up', change: '12%' },
          { icon: '🎨', value: '4', label: '主要色彩', trend: 'up', change: '8%' },
          { icon: '👔', value: '3', label: '款式类型', trend: 'up', change: '15%' },
          { icon: '🌍', value: '3', label: '影响地区', trend: 'neutral', change: '0%' }
        ],
        '夏商周时期': [
          { icon: '📈', value: '0.85', label: '发展指数', trend: 'up', change: '18%' },
          { icon: '🎨', value: '5', label: '正色体系', trend: 'up', change: '12%' },
          { icon: '👔', value: '8', label: '款式类型', trend: 'up', change: '25%' },
          { icon: '🌍', value: '4', label: '影响地区', trend: 'up', change: '20%' }
        ],
        '春秋战国时期': [
          { icon: '📈', value: '0.9', label: '发展指数', trend: 'up', change: '15%' },
          { icon: '🎨', value: '12', label: '色彩种类', trend: 'up', change: '22%' },
          { icon: '👔', value: '15', label: '款式类型', trend: 'up', change: '35%' },
          { icon: '🌍', value: '4', label: '影响地区', trend: 'up', change: '18%' }
        ],
        '秦汉时期': [
          { icon: '📈', value: '0.92', label: '发展指数', trend: 'up', change: '12%' },
          { icon: '🎨', value: '8', label: '主要色彩', trend: 'up', change: '10%' },
          { icon: '👔', value: '20', label: '款式类型', trend: 'up', change: '30%' },
          { icon: '🌍', value: '5', label: '影响地区', trend: 'up', change: '25%' }
        ],
        '魏晋南北朝时期': [
          { icon: '📈', value: '0.88', label: '发展指数', trend: 'down', change: '3%' },
          { icon: '🎨', value: '15', label: '色彩种类', trend: 'up', change: '18%' },
          { icon: '👔', value: '25', label: '款式类型', trend: 'up', change: '28%' },
          { icon: '🌍', value: '5', label: '影响地区', trend: 'up', change: '15%' }
        ],
        '隋唐时期': [
          { icon: '📈', value: '1.0', label: '发展指数', trend: 'up', change: '20%' },
          { icon: '🎨', value: '25', label: '色彩种类', trend: 'up', change: '35%' },
          { icon: '👔', value: '35', label: '款式类型', trend: 'up', change: '40%' },
          { icon: '🌍', value: '6', label: '影响地区', trend: 'up', change: '30%' }
        ],
        '宋元时期': [
          { icon: '📈', value: '0.92', label: '发展指数', trend: 'up', change: '8%' },
          { icon: '🎨', value: '18', label: '色彩种类', trend: 'up', change: '12%' },
          { icon: '👔', value: '30', label: '款式类型', trend: 'up', change: '15%' },
          { icon: '🌍', value: '5', label: '影响地区', trend: 'up', change: '12%' }
        ],
        '明清时期': [
          { icon: '📈', value: '0.98', label: '发展指数', trend: 'up', change: '15%' },
          { icon: '🎨', value: '30', label: '色彩种类', trend: 'up', change: '28%' },
          { icon: '👔', value: '40', label: '款式类型', trend: 'up', change: '35%' },
          { icon: '🌍', value: '6', label: '影响地区', trend: 'up', change: '25%' }
        ],
        '民国时期': [
          { icon: '📈', value: '0.85', label: '发展指数', trend: 'down', change: '5%' },
          { icon: '🎨', value: '20', label: '色彩种类', trend: 'up', change: '10%' },
          { icon: '👔', value: '25', label: '款式类型', trend: 'down', change: '8%' },
          { icon: '🌍', value: '4', label: '影响地区', trend: 'up', change: '15%' }
        ],
        '现代时期': [
          { icon: '📈', value: '0.95', label: '发展指数', trend: 'up', change: '18%' },
          { icon: '🎨', value: '50+', label: '色彩种类', trend: 'up', change: '40%' },
          { icon: '👔', value: '100+', label: '款式类型', trend: 'up', change: '50%' },
          { icon: '🌍', value: '6', label: '影响地区', trend: 'up', change: '35%' }
        ]
      };
      return metricsMap[period] || metricsMap['夏商周时期'];
    },
    async fetchPeriodImage() {
      if (!this.period) return;
      
      try {
        // console.log('=== 开始获取时期图片 ===');
        const timestamp = new Date().getTime();
        
        // 根据时期获取对应的朝代
        const dynasty = this.getDynastyFromPeriod(this.period.period);
        // console.log('当前时期:', this.period.period);
        // console.log('对应的朝代:', dynasty);
        
        // 构建API请求URL
        const requestUrl = `/api/images/dynasty/${dynasty}?timestamp=${timestamp}`;
        // console.log('请求URL:', requestUrl);
        
        // 发送请求
        const response = await fetch(requestUrl, {
          headers: {
            'Cache-Control': 'no-cache, no-store, must-revalidate',
            'Pragma': 'no-cache',
            'Expires': '0'
          },
          cache: 'no-store'
        });
        
        // console.log('API响应状态:', response.status);
        
        if (response.ok) {
          const images = await response.json();
          // console.log('获取到的图片数量:', images.length);
          
          if (images.length > 0) {
            // 选择第一张图片作为典型服饰图片
            const firstImage = images[0];
            if (firstImage.path) {
              this.currentImageSrc = '/' + firstImage.path + '?t=' + timestamp;
              // console.log('设置典型服饰图片:', this.currentImageSrc);
            }
          } else {
            // console.warn('没有获取到图片');
          }
        } else {
          // console.error('获取图片失败:', response.statusText);
        }
      } catch (error) {
        // console.error('获取时期图片时发生错误:', error);
      }
      // console.log('=== 获取时期图片结束 ===');
    }
  }
};
</script>

<style scoped>
.period-detail {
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
.detail-header {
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

.detail-title {
  font-size: clamp(2.5rem, 6vw, 4rem);
  font-weight: 900;
  letter-spacing: 0.15em;
  margin: 0 0 0.5rem;
  filter: drop-shadow(0 0 30px rgba(191, 149, 63, 0.4));
}

.period-epoch {
  color: #888;
  font-size: 1rem;
  letter-spacing: 0.1em;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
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

.favorite-button-container {
  position: relative;
  z-index: 10;
}

.header-placeholder {
  width: 120px;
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

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 内容区域 */
.detail-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
}

.content-section {
  margin-bottom: 4rem;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 2rem;
}

.section-icon {
  font-size: 1.5rem;
}

.section-title {
  font-size: 1.5rem;
  color: #f5f5f5;
  letter-spacing: 0.1em;
  margin: 0;
}

.section-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, rgba(191, 149, 63, 0.3), transparent);
}

/* 简介卡片 */
.intro-card {
  position: relative;
  background: linear-gradient(145deg, rgba(20, 20, 24, 0.9), rgba(15, 15, 18, 0.95));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1.5rem;
  padding: 2.5rem;
  overflow: hidden;
}

.card-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 30% 20%, rgba(191, 149, 63, 0.1) 0%, transparent 50%);
  pointer-events: none;
}

.intro-text {
  color: #aaa;
  font-size: 1.1rem;
  line-height: 2;
  margin-bottom: 2rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.intro-quote {
  text-align: center;
  padding: 1.5rem;
  background: rgba(191, 149, 63, 0.05);
  border-radius: 1rem;
  border-left: 3px solid #bf953f;
}

.quote-mark {
  color: #bf953f;
  font-size: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.quote-text {
  color: #bf953f;
  font-size: 1.2rem;
  font-style: italic;
  margin: 0 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

/* 特点网格 */
.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.5rem;
}

.feature-card {
  background: linear-gradient(145deg, rgba(20, 20, 24, 0.9), rgba(15, 15, 18, 0.95));
  border: 1px solid rgba(191, 149, 63, 0.15);
  border-radius: 1.5rem;
  padding: 2rem;
  text-align: center;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
}

.feature-card:hover {
  transform: translateY(-10px);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3), 0 0 30px rgba(191, 149, 63, 0.1);
  cursor: pointer;
}

.card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: transparent;
  border-radius: 1.5rem;
  transition: all 0.3s ease;
}

.feature-card:hover .card-overlay {
  background: rgba(191, 149, 63, 0.05);
}

.feature-icon-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 1rem;
}

.feature-icon {
  font-size: 2.5rem;
  position: relative;
  z-index: 1;
}

.icon-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.3) 0%, transparent 70%);
  border-radius: 50%;
  filter: blur(10px);
}

.feature-name {
  font-size: 1.2rem;
  color: #f5f5f5;
  margin-bottom: 0.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.feature-desc {
  color: #666;
  font-size: 0.9rem;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.feature-highlight {
  display: inline-block;
  padding: 0.4rem 1rem;
  background: rgba(191, 149, 63, 0.15);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  color: #bf953f;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

/* 展示卡片 */
.showcase-card {
  background: linear-gradient(145deg, rgba(20, 20, 24, 0.9), rgba(15, 15, 18, 0.95));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1.5rem;
  padding: 2rem;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
  align-items: center;
}

.showcase-image-wrapper {
  position: relative;
}

.image-frame {
  position: relative;
  border-radius: 1rem;
  overflow: hidden;
}

.image-frame img {
  width: 100%;
  height: auto;
  display: block;
  transition: transform 0.5s ease;
}

.image-frame:hover img {
  transform: scale(1.05);
}

/* 详情页图片错误提示 */
.detail-image-error {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.8);
  padding: 2rem;
  border-radius: 1rem;
  border: 1px solid rgba(239, 68, 68, 0.5);
  z-index: 20;
}

.detail-image-error .error-icon {
  font-size: 3rem;
  margin-bottom: 0.5rem;
}

.detail-image-error .error-text {
  color: #ef4444;
  font-size: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  margin-bottom: 1rem;
}

.retry-btn {
  padding: 0.5rem 1.5rem;
  background: rgba(191, 149, 63, 0.2);
  border: 1px solid rgba(191, 149, 63, 0.5);
  border-radius: 30px;
  color: #bf953f;
  cursor: pointer;
  font-family: 'ZCOOL XiaoWei', serif;
  transition: all 0.3s ease;
}

.retry-btn:hover {
  background: rgba(191, 149, 63, 0.4);
  transform: translateY(-2px);
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(180deg, transparent 60%, rgba(10, 10, 12, 0.8) 100%);
  pointer-events: none;
}

.image-corner {
  position: absolute;
  width: 20px;
  height: 20px;
  border: 2px solid #bf953f;
}

.image-corner.tl { top: 10px; left: 10px; border-right: none; border-bottom: none; }
.image-corner.tr { top: 10px; right: 10px; border-left: none; border-bottom: none; }
.image-corner.bl { bottom: 10px; left: 10px; border-right: none; border-top: none; }
.image-corner.br { bottom: 10px; right: 10px; border-left: none; border-top: none; }

.showcase-info {
  padding: 1rem;
}

.showcase-title {
  font-size: 1.8rem;
  color: #bf953f;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.info-divider {
  width: 60px;
  height: 2px;
  background: linear-gradient(90deg, #bf953f, transparent);
  margin-bottom: 1.5rem;
}

.info-tags {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
}

.info-tag {
  padding: 0.6rem 1rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 8px;
  color: #aaa;
  font-size: 0.95rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.info-tag.highlight {
  background: rgba(191, 149, 63, 0.2);
  border-color: rgba(191, 149, 63, 0.4);
  color: #bf953f;
}

/* 文化影响 */
.culture-content {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 2rem;
}

.culture-text {
  background: linear-gradient(145deg, rgba(20, 20, 24, 0.9), rgba(15, 15, 18, 0.95));
  border: 1px solid rgba(191, 149, 63, 0.15);
  border-radius: 1.5rem;
  padding: 2rem;
}

.culture-text p {
  color: #aaa;
  font-size: 1rem;
  line-height: 2;
  margin-bottom: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.culture-text p:last-child {
  margin-bottom: 0;
}

.culture-stats {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.stat-item {
  background: linear-gradient(145deg, rgba(20, 20, 24, 0.9), rgba(15, 15, 18, 0.95));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1rem;
  padding: 1.5rem;
  text-align: center;
  transition: all 0.3s ease;
}

.stat-item:hover {
  transform: translateY(-5px);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 0 10px 30px rgba(191, 149, 63, 0.1);
}

.stat-value {
  font-size: 2rem;
  font-weight: 900;
  color: #bf953f;
  font-family: 'ZCOOL XiaoWei', serif;
  margin-bottom: 0.3rem;
}

.stat-label {
  color: #888;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

/* 数据可视化区域样式 */
.data-visualization-section {
  margin-bottom: 4rem;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.chart-card {
  background: linear-gradient(145deg, rgba(20, 20, 24, 0.9), rgba(15, 15, 18, 0.95));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1rem;
  padding: 1rem;
  transition: all 0.3s ease;
}

.chart-card:hover {
  transform: translateY(-5px);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.3), 0 0 20px rgba(191, 149, 63, 0.1);
}

.chart-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.8rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid rgba(191, 149, 63, 0.1);
}

.chart-icon {
  font-size: 1.2rem;
}

.chart-title {
  font-size: 0.95rem;
  color: #bf953f;
  font-family: 'ZCOOL XiaoWei', serif;
  margin: 0;
  letter-spacing: 0.05em;
}

.chart-container {
  width: 100%;
  height: 200px;
}

/* 指标卡片网格 */
.metrics-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
}

.metric-card {
  background: linear-gradient(145deg, rgba(20, 20, 24, 0.9), rgba(15, 15, 18, 0.95));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1rem;
  padding: 1.2rem;
  text-align: center;
  transition: all 0.3s ease;
}

.metric-card:hover {
  transform: translateY(-5px);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 0 10px 30px rgba(191, 149, 63, 0.1);
}

.metric-icon {
  font-size: 1.5rem;
  margin-bottom: 0.5rem;
}

.metric-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: #bf953f;
  font-family: 'ZCOOL XiaoWei', serif;
  margin-bottom: 0.3rem;
}

.metric-label {
  font-size: 0.8rem;
  color: #888;
  font-family: 'ZCOOL XiaoWei', serif;
  margin-bottom: 0.5rem;
}

.metric-trend {
  font-size: 0.75rem;
  padding: 0.2rem 0.5rem;
  border-radius: 1rem;
  display: inline-block;
}

.metric-trend.up {
  background: rgba(34, 197, 94, 0.2);
  color: #22c55e;
}

.metric-trend.down {
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
}

.metric-trend.neutral {
  background: rgba(156, 163, 175, 0.2);
  color: #9ca3af;
}

/* 底部 */
.detail-footer {
  position: relative;
  z-index: 1;
  padding: 3rem 0 2rem;
}

.footer-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2rem;
  max-width: 600px;
  margin: 0 auto;
}

.footer-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(191, 149, 63, 0.3), transparent);
}

.footer-text {
  color: #666;
  font-size: 0.9rem;
  letter-spacing: 0.2em;
  font-family: 'ZCOOL XiaoWei', serif;
  white-space: nowrap;
}

/* 动画 */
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

/* 响应式设计 */
@media (max-width: 768px) {
  .period-detail {
    padding: 1rem;
  }

  .detail-header {
    flex-direction: column;
    gap: 1.5rem;
    padding: 1rem 0 2rem;
  }

  .header-placeholder {
    display: none;
  }

  .detail-title {
    font-size: 2rem;
  }

  .showcase-card {
    grid-template-columns: 1fr;
  }

  .culture-content {
    grid-template-columns: 1fr;
  }

  .features-grid {
    grid-template-columns: 1fr;
  }

  .intro-quote {
    padding: 1rem;
  }

  .quote-text {
    font-size: 1rem;
  }
}
</style>
