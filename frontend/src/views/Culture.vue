<!-- 服饰文化页面，展示中国服饰的文化内涵和相关知识 -->
<template>
  <div class="culture">
    <!-- 背景效果 -->
    <div class="page-background">
      <div class="bg-gradient"></div>
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
      <div class="bg-grid"></div>
      <div class="bg-pattern"></div>
    </div>

    <!-- 头部区域 -->
    <div class="hero-section">
      <div class="hero-content">
        <div class="title-badge">服饰文化</div>
        <h1 class="main-title font-art gold-gradient-text">衣冠文明</h1>
        <p class="subtitle font-display">传承千年 · 衣冠载道</p>
        <div class="title-decoration">
          <span class="deco-line"></span>
          <span class="deco-icon">◆</span>
          <span class="deco-line"></span>
        </div>
        <p class="hero-desc">探索中华服饰文化的深厚内涵<br>感受衣冠载道的文明力量</p>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="content-wrapper">
      <div class="culture-container">
        
        <!-- 服饰的文化内涵 -->
        <div class="culture-section">
          <div class="section-header">
            <div class="section-number">01</div>
            <h2 class="section-title font-display">服饰的文化内涵</h2>
            <div class="section-line"></div>
          </div>
          <div class="section-card">
            <div class="card-glow"></div>
            <div class="culture-content">
              <p class="culture-text">中国服饰文化是中华民族传统文化的重要组成部分，它不仅反映了不同时期的社会制度、经济状况和审美观念，还体现了中华民族的智慧和创造力。</p>
              <p class="culture-text">从原始社会的兽皮树叶，到夏商周时期的等级制度服饰，再到现代的时尚服饰，中国服饰的演变历程是中华民族历史发展的缩影。</p>
            </div>
            <div class="culture-quote">
              <span class="quote-mark">"</span>
              <span class="quote-text">衣冠上国，礼仪之邦</span>
              <span class="quote-mark">"</span>
            </div>
          </div>
        </div>

        <!-- 服饰的功能与意义 -->
        <div class="culture-section">
          <div class="section-header">
            <div class="section-number">02</div>
            <h2 class="section-title font-display">服饰的功能与意义</h2>
            <div class="section-line"></div>
          </div>
          <div class="culture-grid">
            <div class="culture-item" v-for="(item, index) in functions" :key="index" :style="{ animationDelay: `${index * 0.1}s` }">
              <div class="item-glow"></div>
              <div class="culture-icon-wrapper">
                <span class="culture-icon">{{ item.icon }}</span>
                <div class="icon-glow"></div>
              </div>
              <h4 class="item-title">{{ item.title }}</h4>
              <p class="item-desc">{{ item.desc }}</p>
              <div class="item-highlight">{{ item.highlight }}</div>
            </div>
          </div>
        </div>

        <!-- 传统服饰工艺 -->
        <div class="culture-section">
          <div class="section-header">
            <div class="section-number">03</div>
            <h2 class="section-title font-display">传统服饰工艺</h2>
            <div class="section-line"></div>
          </div>
          <div class="craft-grid">
            <div class="craft-item" v-for="(craft, index) in crafts" :key="index" :style="{ animationDelay: `${index * 0.1}s` }">
              <div class="craft-number">{{ String(index + 1).padStart(2, '0') }}</div>
              <h4 class="craft-title">{{ craft.title }}</h4>
              <div class="craft-divider"></div>
              <p class="craft-desc">{{ craft.desc }}</p>
              <div class="craft-tags">
                <span class="craft-tag" v-for="(tag, tagIndex) in craft.tags" :key="tagIndex">{{ tag }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 服饰与礼仪 -->
        <div class="culture-section">
          <div class="section-header">
            <div class="section-number">04</div>
            <h2 class="section-title font-display">服饰与礼仪</h2>
            <div class="section-line"></div>
          </div>
          <div class="section-card">
            <div class="card-glow"></div>
            <div class="etiquette-content">
              <div class="etiquette-text">
                <p>在中国传统文化中，服饰与礼仪密切相关。不同场合、不同身份的人应该穿着相应的服饰，以体现礼仪规范。</p>
                <p>例如，古代的冕服是帝王在重要场合穿着的礼服，朝服是官员上朝时的着装，常服是日常穿着的服装。这些服饰不仅是身份的象征，也是礼仪的体现。</p>
              </div>
              <div class="etiquette-visual">
                <div class="etiquette-levels">
                  <div class="level-item" v-for="(level, index) in etiquetteLevels" :key="index">
                    <div class="level-bar" :style="{ width: level.width }"></div>
                    <span class="level-name">{{ level.name }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 现代服饰文化 -->
        <div class="culture-section">
          <div class="section-header">
            <div class="section-number">05</div>
            <h2 class="section-title font-display">现代服饰文化</h2>
            <div class="section-line"></div>
          </div>
          <div class="section-card">
            <div class="card-glow"></div>
            <div class="modern-intro">
              <p>现代中国服饰文化呈现出多元化、国际化的特点，传统与时尚、东方与西方相互融合。</p>
              <p>改革开放以来，中国服饰经历了从单调统一到丰富多彩的转变。从80年代的喇叭裤、蛤蟆镜，到90年代的西装热，再到21世纪的个性化、品牌化，中国服饰文化不断发展。</p>
            </div>
          </div>
          <div class="modern-grid">
            <div class="modern-item" v-for="(item, index) in modernItems" :key="index" :style="{ animationDelay: `${index * 0.1}s` }">
              <div class="modern-icon-wrapper">
                <span class="modern-icon">{{ item.icon }}</span>
                <div class="icon-ring"></div>
              </div>
              <h4 class="modern-title">{{ item.title }}</h4>
              <p class="modern-desc">{{ item.desc }}</p>
            </div>
          </div>
        </div>

        <!-- 服饰文化数据可视化 -->
        <div class="culture-section charts-section">
          <div class="section-header">
            <div class="section-number">06</div>
            <h2 class="section-title font-display">服饰文化数据洞察</h2>
            <div class="section-line"></div>
          </div>
          
          <!-- 图表类型切换 -->
          <div class="chart-tabs">
            <button 
              class="chart-tab" 
              :class="{ active: activeChart === 'bar' }" 
              @click="switchChart('bar')">
              📊 历代服饰数量统计
            </button>
            <button 
              class="chart-tab" 
              :class="{ active: activeChart === 'line' }" 
              @click="switchChart('line')">
              📈 工艺发展趋势
            </button>
            <button 
              class="chart-tab" 
              :class="{ active: activeChart === 'pie' }" 
              @click="switchChart('pie')">
              🥧 材质使用占比
            </button>
            <button 
              class="chart-tab" 
              :class="{ active: activeChart === 'radar' }" 
              @click="switchChart('radar')">
              🕸️ 文化特征分析
            </button>
          </div>

          <!-- ECharts 图表容器 -->
          <div class="echarts-container">
            <div ref="chartContainer" class="chart-box"></div>
          </div>
          
          <!-- 图表说明 -->
          <div class="chart-description">
            <div class="desc-icon">💡</div>
            <p class="desc-text">{{ currentChartDesc }}</p>
          </div>
        </div>

      </div>
    </div>

    <!-- 底部 -->
    <div class="page-footer">
      <div class="footer-content">
        <div class="footer-line"></div>
        <p class="footer-text font-display">衣冠载道 · 文明传承</p>
        <div class="footer-line"></div>
      </div>
    </div>

    <!-- 回到顶部按钮 -->
    <button class="scroll-top-btn" :class="{ 'visible': showScrollTop }" @click="scrollToTop">
      <span class="btn-icon">↑</span>
    </button>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'Culture',
  data() {
    return {
      showScrollTop: false,
      selectedScheme: 'imperial',
      selectedPattern: null,
      selectedStyle: 'hanfu',
      activeChart: 'bar',
      chartInstance: null,
      functions: [
        { icon: '👔', title: '实用功能', desc: '遮体保暖、适应环境、方便活动', highlight: '基础需求' },
        { icon: '👑', title: '等级象征', desc: '体现社会地位、身份差异、礼仪规范', highlight: '身份标识' },
        { icon: '🎨', title: '审美表达', desc: '展示个人品味、艺术追求、时代特色', highlight: '艺术追求' },
        { icon: '📜', title: '文化传承', desc: '传递民族精神、历史记忆、传统工艺', highlight: '文明载体' }
      ],
      crafts: [
        { 
          title: '丝绸织造', 
          desc: '中国是世界上最早发明养蚕缫丝的国家，丝绸工艺历史悠久，技艺精湛。',
          tags: ['养蚕', '缫丝', '织造']
        },
        { 
          title: '刺绣工艺', 
          desc: '刺绣是中国传统手工艺的瑰宝，不同地区有不同的刺绣流派。',
          tags: ['苏绣', '湘绣', '粤绣', '蜀绣']
        },
        { 
          title: '染色技术', 
          desc: '传统染色技术包括植物染色、矿物染色等，色彩丰富，环保天然。',
          tags: ['植物染', '矿物染', '天然色']
        },
        { 
          title: '裁缝技艺', 
          desc: '传统裁缝技艺注重合身舒适，讲究手工精细，体现独特魅力。',
          tags: ['量体', '剪裁', '缝制']
        }
      ],
      etiquetteLevels: [
        { name: '冕服', width: '100%' },
        { name: '朝服', width: '75%' },
        { name: '常服', width: '50%' },
        { name: '便服', width: '25%' }
      ],
      modernItems: [
        { icon: '👗', title: '时尚潮流', desc: '国际品牌与本土设计师相互竞争，推动中国时尚产业发展' },
        { icon: '🌏', title: '文化自信', desc: '国潮兴起，传统元素与现代设计相结合，展现中国文化魅力' },
        { icon: '💻', title: '数字时代', desc: '电商平台、直播带货改变服饰消费模式，个性化定制成为趋势' },
        { icon: '🌱', title: '可持续发展', desc: '环保材料、二手服饰、慢时尚理念逐渐被接受' }
      ],
      colorSchemes: [
        {
          id: 'imperial',
          name: '皇家御黄',
          primary: '#D4AF37',
          secondary: '#8B0000',
          accent: '#FFD700',
          description: '黄色在中国古代是帝王专属色彩，象征皇权与尊贵。',
          cultureTip: '黄色在五行中属土，位居中央，象征帝王统治四方。明清时期，明黄色更是皇帝专用色。'
        },
        {
          id: 'vermilion',
          name: '朱红喜庆',
          primary: '#C93628',
          secondary: '#1a1a2e',
          accent: '#FFD700',
          description: '朱红色是中国传统喜庆色彩，象征吉祥、热情与生命力。',
          cultureTip: '朱红取自朱砂，是中国画传统颜料之一。在婚礼、春节等喜庆场合广泛使用。'
        },
        {
          id: 'azure',
          name: '天青雅致',
          primary: '#4A7C8C',
          secondary: '#F5F5DC',
          accent: '#87CEEB',
          description: '天青色源于宋代汝窑，象征清雅、高洁与文人气质。',
          cultureTip: '"雨过天青云破处，这般颜色做将来。"天青色是宋代文人的审美追求。'
        },
        {
          id: 'jade',
          name: '翠绿如玉',
          primary: '#2E8B57',
          secondary: '#F0FFF0',
          accent: '#98FB98',
          description: '翠绿色象征生机、希望与君子之德，如玉般温润。',
          cultureTip: '玉在中国文化中象征君子品德，翠绿如玉的配色体现了东方美学中的自然观。'
        },
        {
          id: 'ink',
          name: '水墨淡雅',
          primary: '#2F4F4F',
          secondary: '#F5F5F5',
          accent: '#696969',
          description: '水墨色调源于中国山水画，体现淡雅、含蓄的东方美学。',
          cultureTip: '水墨画以黑白灰为主色调，追求"墨分五色"的层次变化，体现道家无为而治的思想。'
        },
        {
          id: 'purple',
          name: '紫气东来',
          primary: '#663399',
          secondary: '#FFD700',
          accent: '#DDA0DD',
          description: '紫色在古代是高贵色彩，象征祥瑞与神秘。',
          cultureTip: '"紫气东来"传说老子过函谷关时，有紫气从东而来，象征祥瑞降临。'
        }
      ],
      patterns: [
        { id: 'none', name: '无纹样', icon: '' },
        { id: 'dragon', name: '龙纹', icon: '🐉' },
        { id: 'phoenix', name: '凤纹', icon: '🦚' },
        { id: 'cloud', name: '云纹', icon: '☁️' },
        { id: 'flower', name: '花卉', icon: '🌸' },
        { id: 'wave', name: '水波', icon: '🌊' }
      ],
      robeStyles: [
        { id: 'hanfu', name: '汉服' },
        { id: 'qipao', name: '旗袍' },
        { id: 'tang', name: '唐装' }
      ],
      // 服饰文化发展时间轴数据
      costumeTimeline: [
        {
          id: 'primitive',
          name: '原始社会',
          era: '约前170万年 - 前21世纪',
          shortDesc: '兽皮树叶，遮体御寒',
          fullDesc: '原始社会时期是中华服饰文明的萌芽阶段。先民们以兽皮、树叶为衣，开启了人类着装的先河。这一时期的服饰主要功能是御寒和保护身体。',
          features: ['兽皮', '树叶', '骨针'],
          icon: '🏺',
          color: '#8B4513',
          stats: [
            { value: '170万年', label: '历史跨度' },
            { value: '自然', label: '材质来源' },
            { value: '实用', label: '主要功能' }
          ]
        },
        {
          id: 'xiaShangZhou',
          name: '夏商周',
          era: '约前2070年 - 前256年',
          shortDesc: '冕服制度，礼仪之始',
          fullDesc: '夏商周时期确立了中华服饰的礼制基础。冕服制度的建立，使服饰成为等级秩序的重要标志。上衣下裳的形制奠定了后世服饰制度的基本框架。',
          features: ['冕服', '玄端', '深衣'],
          icon: '👑',
          color: '#D4AF37',
          stats: [
            { value: '1800年', label: '历史跨度' },
            { value: '礼制', label: '服饰制度' },
            { value: '五色', label: '正色体系' }
          ]
        },
        {
          id: 'springAutumn',
          name: '春秋战国',
          era: '前770年 - 前221年',
          shortDesc: '深衣流行，胡服骑射',
          fullDesc: '春秋战国时期是服饰变革的重要阶段。深衣的流行、胡服的引入，体现了文化的交流与融合。百家争鸣的思想繁荣也反映在服饰上。',
          features: ['深衣', '胡服', '绣花'],
          icon: '⚔️',
          color: '#CD853F',
          stats: [
            { value: '549年', label: '历史跨度' },
            { value: '变革', label: '时代特征' },
            { value: '融合', label: '文化特点' }
          ]
        },
        {
          id: 'qinHan',
          name: '秦汉',
          era: '前221年 - 220年',
          shortDesc: '袍服制度，丝绸之路',
          fullDesc: '秦汉时期服饰制度趋于完善。袍服成为主流，曲裾、直裾等形制丰富多样。丝绸之路的开通促进了中外服饰文化的交流。',
          features: ['袍服', '曲裾', '丝绸'],
          icon: '🏛️',
          color: '#8B0000',
          stats: [
            { value: '441年', label: '历史跨度' },
            { value: '统一', label: '时代特征' },
            { value: '丝绸', label: '主要材质' }
          ]
        },
        {
          id: 'weiJin',
          name: '魏晋南北朝',
          era: '220年 - 589年',
          shortDesc: '宽衣博带，飘逸洒脱',
          fullDesc: '魏晋南北朝时期服饰风格飘逸洒脱。受玄学影响，宽衣博带成为时尚。民族大融合带来了服饰的多元化。',
          features: ['大袖衫', '裲裆', '褶裤'],
          icon: '🎋',
          color: '#9370DB',
          stats: [
            { value: '369年', label: '历史跨度' },
            { value: '飘逸', label: '风格特点' },
            { value: '融合', label: '文化特征' }
          ]
        },
        {
          id: 'tang',
          name: '隋唐',
          era: '581年 - 907年',
          shortDesc: '盛世华章，开放包容',
          fullDesc: '隋唐时期是中华服饰的辉煌时代。开放的国策使服饰呈现出前所未有的繁荣景象。女装袒露、胡服流行，体现了盛唐的气度与包容。',
          features: ['襦裙', '圆领袍', '披帛'],
          icon: '🏮',
          color: '#FFD700',
          stats: [
            { value: '326年', label: '历史跨度' },
            { value: '开放', label: '时代特征' },
            { value: '华丽', label: '审美风格' }
          ]
        },
        {
          id: 'songYuan',
          name: '宋元',
          era: '960年 - 1368年',
          shortDesc: '理学影响，素雅为美',
          fullDesc: '宋元时期服饰趋于素雅。理学兴起影响了审美取向，简洁成为时尚。棉花的普及改变了服饰材质结构。',
          features: ['背子', '袄裙', '棉麻'],
          icon: '📜',
          color: '#4682B4',
          stats: [
            { value: '408年', label: '历史跨度' },
            { value: '素雅', label: '审美取向' },
            { value: '理学', label: '思想影响' }
          ]
        },
        {
          id: 'mingQing',
          name: '明清',
          era: '1368年 - 1912年',
          shortDesc: '等级严格，技艺巅峰',
          fullDesc: '明清时期是传统服饰的集大成者。补子制度完善了等级标识，旗袍、马褂成为代表。满汉服饰的融合创造了新的服饰形态。',
          features: ['补服', '旗袍', '马褂'],
          icon: '🐉',
          color: '#DC143C',
          stats: [
            { value: '544年', label: '历史跨度' },
            { value: '等级', label: '制度特点' },
            { value: '满汉', label: '文化融合' }
          ]
        },
        {
          id: 'modern',
          name: '近现代',
          era: '1912年 - 至今',
          shortDesc: '中西合璧，多元发展',
          fullDesc: '现代时期服饰呈现多元化发展。传统与时尚并存，汉服复兴运动兴起。中国服饰正在走向世界，在保持民族特色的同时与国际时尚接轨。',
          features: ['中山装', '旗袍', '汉服复兴'],
          icon: '🌟',
          color: '#32CD32',
          stats: [
            { value: '110+年', label: '历史跨度' },
            { value: '多元', label: '发展态势' },
            { value: '创新', label: '时代精神' }
          ]
        }
      ],
      // 图表数据
      chartData: {
        // 柱状图数据 - 历代服饰数量
        bar: {
          periods: ['原始社会', '夏商周', '春秋战国', '秦汉', '魏晋南北朝', '隋唐', '宋元', '明清', '近现代'],
          costumeCount: [5, 15, 25, 35, 30, 50, 40, 55, 45],
          fabricTypes: [3, 8, 12, 18, 15, 25, 20, 28, 35]
        },
        // 折线图数据 - 工艺发展
        line: {
          years: ['原始', '夏商周', '春秋战国', '秦汉', '魏晋', '隋唐', '宋元', '明清', '现代'],
          weaving: [10, 30, 50, 70, 75, 95, 90, 100, 85],
          embroidery: [5, 20, 40, 60, 70, 90, 95, 100, 80],
          dyeing: [15, 35, 45, 65, 60, 85, 80, 90, 75]
        },
        // 饼图数据 - 材质占比
        pie: [
          { value: 35, name: '丝绸' },
          { value: 25, name: '棉麻' },
          { value: 20, name: '毛皮' },
          { value: 12, name: '锦缎' },
          { value: 8, name: '其他' }
        ],
        // 雷达图数据 - 文化特征
        radar: {
          indicators: [
            { name: '工艺复杂度', max: 100 },
            { name: '色彩丰富度', max: 100 },
            { name: '款式多样性', max: 100 },
            { name: '文化象征性', max: 100 },
            { name: '国际影响力', max: 100 }
          ],
          periods: [
            { name: '隋唐', value: [90, 95, 90, 95, 85] },
            { name: '明清', value: [95, 85, 85, 90, 50] },
            { name: '现代', value: [80, 90, 95, 75, 95] }
          ]
        }
      },
      chartDescriptions: {
        bar: '展示各历史时期服饰款式数量变化，反映服饰文化的繁荣程度。隋唐和明清时期服饰款式最为丰富。',
        line: '展示织造、刺绣、染色三大工艺的历史发展趋势，体现中国传统工艺的精湛技艺。',
        pie: '展示传统服饰中各种材质的使用占比，丝绸作为中华服饰的代表占据主导地位。',
        radar: '对比分析不同时期服饰在工艺、色彩、款式、文化、影响力五个维度的特征表现。'
      }
    };
  },
  computed: {
    currentScheme() {
      return this.colorSchemes.find(s => s.id === this.selectedScheme) || this.colorSchemes[0];
    },
    robeStyle() {
      const scheme = this.currentScheme;
      return {
        '--robe-primary': scheme.primary,
        '--robe-secondary': scheme.secondary,
        '--robe-accent': scheme.accent,
        '--robe-style': this.selectedStyle
      };
    },
    currentChartDesc() {
      return this.chartDescriptions[this.activeChart];
    }
  },
  mounted() {
    window.addEventListener('scroll', this.handleScroll);
    this.$nextTick(() => {
      this.initChart();
    });
  },
  beforeUnmount() {
    window.removeEventListener('scroll', this.handleScroll);
    if (this.chartInstance) {
      this.chartInstance.dispose();
    }
  },
  methods: {
    selectScheme(schemeId) {
      this.selectedScheme = schemeId;
    },
    selectPattern(pattern) {
      this.selectedPattern = this.selectedPattern?.id === pattern.id ? null : pattern;
    },
    selectStyle(styleId) {
      this.selectedStyle = styleId;
    },
    handleScroll() {
      this.showScrollTop = window.scrollY > 300;
    },
    scrollToTop() {
      window.scrollTo({ top: 0, behavior: 'smooth' });
    },
    switchChart(type) {
      this.activeChart = type;
      this.$nextTick(() => {
        this.initChart();
      });
    },
    initChart() {
      if (this.chartInstance) {
        this.chartInstance.dispose();
      }
      
      const chartDom = this.$refs.chartContainer;
      if (!chartDom) return;
      
      this.chartInstance = echarts.init(chartDom);
      
      const option = this.getChartOption();
      this.chartInstance.setOption(option);
      
      // 响应式
      window.addEventListener('resize', () => {
        this.chartInstance && this.chartInstance.resize();
      });
    },
    getChartOption() {
      const goldColor = '#bf953f';
      const goldGradient = ['#bf953f', '#b38728', '#d4af37', '#daa520', '#ffd700'];
      
      switch (this.activeChart) {
        case 'bar':
          return {
            backgroundColor: 'transparent',
            tooltip: {
              trigger: 'axis',
              axisPointer: { type: 'shadow' },
              backgroundColor: 'rgba(18, 18, 24, 0.95)',
              borderColor: goldColor,
              textStyle: { color: '#f5f5f5' }
            },
            legend: {
              data: ['服饰款式数量', '面料种类'],
              textStyle: { color: '#aaa', fontFamily: 'ZCOOL XiaoWei' },
              top: 10
            },
            grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
            xAxis: {
              type: 'category',
              data: this.chartData.bar.periods,
              axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } },
              axisLabel: { color: '#aaa', fontFamily: 'ZCOOL XiaoWei', rotate: 30 }
            },
            yAxis: {
              type: 'value',
              axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } },
              axisLabel: { color: '#aaa' },
              splitLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.1)' } }
            },
            series: [
              {
                name: '服饰款式数量',
                type: 'bar',
                data: this.chartData.bar.costumeCount,
                itemStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                    { offset: 0, color: '#bf953f' },
                    { offset: 1, color: '#b38728' }
                  ])
                },
                emphasis: { itemStyle: { color: '#ffd700' } }
              },
              {
                name: '面料种类',
                type: 'bar',
                data: this.chartData.bar.fabricTypes,
                itemStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                    { offset: 0, color: '#d4af37' },
                    { offset: 1, color: '#8b7355' }
                  ])
                }
              }
            ]
          };
          
        case 'line':
          return {
            backgroundColor: 'transparent',
            tooltip: {
              trigger: 'axis',
              backgroundColor: 'rgba(18, 18, 24, 0.95)',
              borderColor: goldColor,
              textStyle: { color: '#f5f5f5' }
            },
            legend: {
              data: ['织造工艺', '刺绣工艺', '染色工艺'],
              textStyle: { color: '#aaa', fontFamily: 'ZCOOL XiaoWei' },
              top: 10
            },
            grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
            xAxis: {
              type: 'category',
              boundaryGap: false,
              data: this.chartData.line.years,
              axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } },
              axisLabel: { color: '#aaa', fontFamily: 'ZCOOL XiaoWei' }
            },
            yAxis: {
              type: 'value',
              max: 100,
              axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } },
              axisLabel: { color: '#aaa' },
              splitLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.1)' } }
            },
            series: [
              {
                name: '织造工艺',
                type: 'line',
                smooth: true,
                data: this.chartData.line.weaving,
                lineStyle: { color: '#bf953f', width: 3 },
                areaStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                    { offset: 0, color: 'rgba(191, 149, 63, 0.3)' },
                    { offset: 1, color: 'rgba(191, 149, 63, 0.05)' }
                  ])
                },
                itemStyle: { color: '#bf953f' }
              },
              {
                name: '刺绣工艺',
                type: 'line',
                smooth: true,
                data: this.chartData.line.embroidery,
                lineStyle: { color: '#d4af37', width: 3 },
                areaStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                    { offset: 0, color: 'rgba(212, 175, 55, 0.3)' },
                    { offset: 1, color: 'rgba(212, 175, 55, 0.05)' }
                  ])
                },
                itemStyle: { color: '#d4af37' }
              },
              {
                name: '染色工艺',
                type: 'line',
                smooth: true,
                data: this.chartData.line.dyeing,
                lineStyle: { color: '#daa520', width: 3 },
                areaStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                    { offset: 0, color: 'rgba(218, 165, 32, 0.3)' },
                    { offset: 1, color: 'rgba(218, 165, 32, 0.05)' }
                  ])
                },
                itemStyle: { color: '#daa520' }
              }
            ]
          };
          
        case 'pie':
          return {
            backgroundColor: 'transparent',
            tooltip: {
              trigger: 'item',
              backgroundColor: 'rgba(18, 18, 24, 0.95)',
              borderColor: goldColor,
              textStyle: { color: '#f5f5f5' },
              formatter: '{b}: {c}%'
            },
            legend: {
              orient: 'vertical',
              right: '10%',
              top: 'center',
              textStyle: { color: '#aaa', fontFamily: 'ZCOOL XiaoWei' }
            },
            series: [
              {
                name: '材质占比',
                type: 'pie',
                radius: ['40%', '70%'],
                center: ['40%', '50%'],
                avoidLabelOverlap: false,
                itemStyle: {
                  borderRadius: 10,
                  borderColor: '#121218',
                  borderWidth: 2
                },
                label: {
                  show: true,
                  color: '#f5f5f5',
                  fontFamily: 'ZCOOL XiaoWei',
                  formatter: '{b}\n{c}%'
                },
                emphasis: {
                  label: { show: true, fontSize: 16, fontWeight: 'bold' }
                },
                data: this.chartData.pie.map((item, index) => ({
                  ...item,
                  itemStyle: { color: goldGradient[index % goldGradient.length] }
                }))
              }
            ]
          };
          
        case 'radar':
          return {
            backgroundColor: 'transparent',
            tooltip: {
              backgroundColor: 'rgba(18, 18, 24, 0.95)',
              borderColor: goldColor,
              textStyle: { color: '#f5f5f5' }
            },
            legend: {
              data: ['隋唐', '明清', '现代'],
              textStyle: { color: '#aaa', fontFamily: 'ZCOOL XiaoWei' },
              bottom: 10
            },
            radar: {
              indicator: this.chartData.radar.indicators,
              center: ['50%', '50%'],
              radius: '60%',
              axisName: {
                color: '#bf953f',
                fontFamily: 'ZCOOL XiaoWei'
              },
              splitArea: {
                areaStyle: {
                  color: ['rgba(191, 149, 63, 0.05)', 'rgba(191, 149, 63, 0.1)']
                }
              },
              axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } },
              splitLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.2)' } }
            },
            series: [
              {
                name: '服饰特征',
                type: 'radar',
                data: this.chartData.radar.periods.map((period, index) => ({
                  value: period.value,
                  name: period.name,
                  lineStyle: { color: goldGradient[index] },
                  areaStyle: { color: goldGradient[index], opacity: 0.2 },
                  itemStyle: { color: goldGradient[index] }
                }))
              }
            ]
          };
          
        default:
          return {};
      }
    }
  }
};
</script>

<style scoped>
.culture {
  min-height: 100vh;
  position: relative;
  overflow-x: hidden;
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
  top: 40%;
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
  background-size: 60px 60px;
}

.bg-pattern {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    radial-gradient(circle at 25% 25%, rgba(191, 149, 63, 0.03) 2px, transparent 2px),
    radial-gradient(circle at 75% 75%, rgba(191, 149, 63, 0.03) 2px, transparent 2px);
  background-size: 100px 100px;
}

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-30px) scale(1.05); }
}

/* Hero 区域 */
.hero-section {
  position: relative;
  z-index: 1;
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 4rem 2rem;
}

.hero-content {
  text-align: center;
  animation: fadeInUp 1s ease-out;
}

.title-badge {
  display: inline-block;
  padding: 0.5rem 1.5rem;
  background: linear-gradient(135deg, rgba(191, 149, 63, 0.2), rgba(179, 135, 40, 0.1));
  border: 1px solid rgba(191, 149, 63, 0.4);
  border-radius: 30px;
  color: #bf953f;
  font-size: 0.9rem;
  letter-spacing: 0.2em;
  margin-bottom: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.main-title {
  font-size: clamp(3rem, 8vw, 5rem);
  font-weight: 900;
  letter-spacing: 0.25em;
  margin: 0 0 1rem;
  filter: drop-shadow(0 0 40px rgba(191, 149, 63, 0.5));
}

.subtitle {
  color: #888;
  font-size: 1.3rem;
  letter-spacing: 0.25em;
  margin-bottom: 1.5rem;
}

.title-decoration {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1.5rem;
  margin-bottom: 1.5rem;
}

.deco-line {
  width: 80px;
  height: 2px;
  background: linear-gradient(90deg, transparent, #bf953f, transparent);
}

.deco-icon {
  color: #bf953f;
  font-size: 1rem;
  animation: pulse 2s ease-in-out infinite;
}

.hero-desc {
  color: #666;
  font-size: 1.1rem;
  line-height: 2;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.15em;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(40px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 内容区域 */
.content-wrapper {
  position: relative;
  z-index: 1;
}

.culture-container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 2rem 4rem;
}

.culture-section {
  margin-bottom: 5rem;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 2rem;
}

.section-number {
  font-size: 2.5rem;
  font-weight: 900;
  color: rgba(191, 149, 63, 0.2);
  font-family: 'ZCOOL XiaoWei', serif;
  line-height: 1;
}

.section-title {
  font-size: 1.6rem;
  color: #f5f5f5;
  letter-spacing: 0.12em;
  margin: 0;
}

.section-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, rgba(191, 149, 63, 0.4), transparent);
}

/* 卡片样式 */
.section-card {
  position: relative;
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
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
  background: radial-gradient(circle at 30% 0%, rgba(191, 149, 63, 0.08) 0%, transparent 50%);
  pointer-events: none;
}

.culture-content {
  position: relative;
  z-index: 1;
}

.culture-text {
  color: #aaa;
  font-size: 1.05rem;
  line-height: 2;
  margin-bottom: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.culture-quote {
  text-align: center;
  padding: 1.5rem;
  background: rgba(191, 149, 63, 0.08);
  border-radius: 1rem;
  border-left: 3px solid #bf953f;
  position: relative;
  z-index: 1;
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
  margin: 0 0.8rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.12em;
}

/* 功能网格 */
.culture-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.5rem;
}

.culture-item {
  position: relative;
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.15);
  border-radius: 1.5rem;
  padding: 2rem;
  text-align: center;
  transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
  overflow: hidden;
}

.item-glow {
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

.culture-item:hover {
  transform: translateY(-12px) scale(1.02);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.4), 0 0 40px rgba(191, 149, 63, 0.15);
}

.culture-item:hover .item-glow {
  opacity: 1;
}

.culture-icon-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 1rem;
}

.culture-icon {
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
  background: radial-gradient(circle, rgba(191, 149, 63, 0.35) 0%, transparent 70%);
  border-radius: 50%;
  filter: blur(10px);
}

.item-title {
  font-size: 1.1rem;
  color: #f5f5f5;
  margin-bottom: 0.6rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.item-desc {
  color: #777;
  font-size: 0.9rem;
  margin-bottom: 1rem;
  line-height: 1.5;
  font-family: 'ZCOOL XiaoWei', serif;
}

.item-highlight {
  display: inline-block;
  padding: 0.3rem 1rem;
  background: rgba(191, 149, 63, 0.15);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  color: #bf953f;
  font-size: 0.8rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.08em;
}

/* 工艺网格 */
.craft-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
}

.craft-item {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.15);
  border-radius: 1.5rem;
  padding: 2rem;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
}

.craft-item:hover {
  transform: translateY(-10px);
  border-color: rgba(191, 149, 63, 0.35);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.35), 0 0 30px rgba(191, 149, 63, 0.1);
}

.craft-number {
  font-size: 2rem;
  font-weight: 900;
  color: rgba(191, 149, 63, 0.2);
  font-family: 'ZCOOL XiaoWei', serif;
  margin-bottom: 0.5rem;
}

.craft-title {
  font-size: 1.2rem;
  color: #f5f5f5;
  margin-bottom: 0.8rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.craft-divider {
  width: 40px;
  height: 2px;
  background: linear-gradient(90deg, #bf953f, transparent);
  margin-bottom: 1rem;
}

.craft-desc {
  color: #888;
  font-size: 0.95rem;
  line-height: 1.7;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.craft-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.craft-tag {
  padding: 0.25rem 0.7rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 15px;
  color: #bf953f;
  font-size: 0.75rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* 礼仪内容 */
.etiquette-content {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 2rem;
  align-items: center;
}

.etiquette-text p {
  color: #aaa;
  font-size: 1rem;
  line-height: 2;
  margin-bottom: 1.2rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.etiquette-levels {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.level-item {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.level-bar {
  height: 8px;
  background: linear-gradient(90deg, #bf953f, rgba(191, 149, 63, 0.3));
  border-radius: 4px;
  transition: width 1s ease;
}

.level-name {
  color: #888;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
  min-width: 60px;
}

/* 现代内容 */
.modern-intro p {
  color: #aaa;
  font-size: 1rem;
  line-height: 2;
  margin-bottom: 1.2rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.modern-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.5rem;
  margin-top: 2rem;
}

.modern-item {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.15);
  border-radius: 1.5rem;
  padding: 2rem;
  text-align: center;
  transition: all 0.4s ease;
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
}

.modern-item:hover {
  transform: translateY(-10px);
  border-color: rgba(191, 149, 63, 0.35);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.35);
}

.modern-icon-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 1rem;
}

.modern-icon {
  font-size: 2.5rem;
  position: relative;
  z-index: 1;
}

.icon-ring {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 70px;
  height: 70px;
  border: 2px solid rgba(191, 149, 63, 0.2);
  border-radius: 50%;
  animation: ringPulse 2s ease-in-out infinite;
}

@keyframes ringPulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.5; }
  50% { transform: translate(-50%, -50%) scale(1.1); opacity: 1; }
}

.modern-title {
  font-size: 1.1rem;
  color: #f5f5f5;
  margin-bottom: 0.6rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.modern-desc {
  color: #777;
  font-size: 0.9rem;
  line-height: 1.6;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* ECharts 图表样式 */
.charts-section {
  position: relative;
}

.chart-tabs {
  display: flex;
  justify-content: center;
  gap: 0.8rem;
  margin-bottom: 2rem;
  flex-wrap: wrap;
}

.chart-tab {
  padding: 0.8rem 1.5rem;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 2rem;
  color: #888;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
  cursor: pointer;
  transition: all 0.3s ease;
}

.chart-tab:hover {
  border-color: rgba(191, 149, 63, 0.4);
  color: #bf953f;
}

.chart-tab.active {
  background: linear-gradient(135deg, #bf953f, #b38728);
  border-color: #bf953f;
  color: #000;
}

/* ECharts 容器 */
.echarts-container {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1.5rem;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
}

.chart-box {
  width: 100%;
  height: 450px;
}

/* 图表说明 */
.chart-description {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  padding: 1.2rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 1rem;
}

.desc-icon {
  font-size: 1.5rem;
  flex-shrink: 0;
}

.desc-text {
  color: #aaa;
  font-size: 0.9rem;
  line-height: 1.7;
  font-family: 'ZCOOL XiaoWei', serif;
  margin: 0;
}

/* 底部 */
.page-footer {
  position: relative;
  z-index: 1;
  padding: 4rem 2rem 3rem;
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
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(191, 149, 63, 0.4), transparent);
}

.footer-text {
  color: #666;
  font-size: 1rem;
  letter-spacing: 0.25em;
  white-space: nowrap;
}

/* 回到顶部按钮 */
.scroll-top-btn {
  position: fixed;
  bottom: 30px;
  right: 30px;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #bf953f, #b38728);
  border: none;
  color: #000;
  font-size: 1.2rem;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(191, 149, 63, 0.3);
  transition: all 0.3s ease;
  opacity: 0;
  visibility: hidden;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
}

.scroll-top-btn.visible {
  opacity: 1;
  visibility: visible;
}

.scroll-top-btn:hover {
  background: linear-gradient(135deg, #fcf6ba, #bf953f);
  transform: translateY(-5px);
  box-shadow: 0 6px 20px rgba(191, 149, 63, 0.4);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-section {
    min-height: 50vh;
    padding: 3rem 1.5rem;
  }

  .main-title {
    font-size: 2.5rem;
  }

  .culture-container {
    padding: 0 1.5rem 3rem;
  }

  .section-number {
    font-size: 2rem;
  }

  .section-title {
    font-size: 1.3rem;
  }

  .section-card {
    padding: 1.5rem;
  }

  .culture-grid,
  .craft-grid,
  .modern-grid {
    grid-template-columns: 1fr;
  }

  .etiquette-content {
    grid-template-columns: 1fr;
  }

  .color-experience-content {
    grid-template-columns: 1fr;
  }

  .scheme-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .pattern-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .quote-text {
    font-size: 1rem;
  }
}
</style>