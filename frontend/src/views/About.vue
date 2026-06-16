<!-- 关于我们页面，展示项目简介、目标和技术栈 -->
<template>
  <div class="about">
    <!-- 背景效果 -->
    <div class="page-background">
      <div class="bg-gradient"></div>
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
      <div class="bg-grid"></div>
      <div class="bg-sky"></div>
      <div class="bg-mountain"></div>
    </div>

    <!-- 头部区域 -->
    <div class="hero-section">
      <div class="hero-content">
        <div class="title-badge">关于我们</div>
        <h1 class="main-title font-art gold-gradient-text">华裳千年</h1>
        <p class="subtitle font-display">衣冠上国 · 礼仪之邦</p>
        <div class="title-decoration">
          <span class="deco-line"></span>
          <span class="deco-icon">◆</span>
          <span class="deco-line"></span>
        </div>
        <p class="hero-desc">以现代技术承载千年文明<br>让华夏衣冠文化永世流传</p>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="content-wrapper">
      <div class="about-container">
        
        <!-- 项目简介 -->
        <div class="about-section intro-section">
          <div class="section-header">
            <div class="section-number">01</div>
            <h2 class="section-title font-display">项目简介</h2>
            <div class="section-line"></div>
          </div>
          <div class="intro-card">
            <div class="card-glow"></div>
            <p class="intro-text">
              中国服饰演变项目旨在展示中国从原始社会到现代的服饰文化与历史演变过程。
              通过这个项目，我们希望让更多人了解中国不同历史时期的服饰特点，
              感受中华民族服饰文化的独特魅力和发展脉络。
            </p>
            <div class="intro-quote">
              <span class="quote-mark">"</span>
              <span class="quote-text">衣被天下，文明传承</span>
              <span class="quote-mark">"</span>
            </div>
          </div>
        </div>

        <!-- 项目目标 -->
        <div class="about-section goals-section">
          <div class="section-header">
            <div class="section-number">02</div>
            <h2 class="section-title font-display">项目目标</h2>
            <div class="section-line"></div>
          </div>
          <div class="goals-grid">
            <div class="goal-card" v-for="(goal, index) in goals" :key="index" :style="{ animationDelay: `${index * 0.15}s` }">
              <div class="goal-icon-wrapper">
                <span class="goal-icon">{{ goal.icon }}</span>
                <div class="icon-glow"></div>
              </div>
              <h3 class="goal-title">{{ goal.title }}</h3>
              <p class="goal-desc">{{ goal.desc }}</p>
              <div class="goal-highlight">永恒传承</div>
            </div>
          </div>
        </div>

        <!-- 技术栈 -->
        <div class="about-section tech-section">
          <div class="section-header">
            <div class="section-number">03</div>
            <h2 class="section-title font-display">技术栈</h2>
            <div class="section-line"></div>
          </div>
          <div class="tech-grid">
            <div class="tech-card" v-for="(tech, index) in techStack" :key="index">
              <div class="tech-icon">{{ tech.icon }}</div>
              <div class="tech-info">
                <h4 class="tech-name">{{ tech.name }}</h4>
                <p class="tech-role">{{ tech.role }}</p>
              </div>
            </div>
          </div>
          
          <!-- 技术架构图 -->
          <div class="tech-architecture">
            <h3 class="architecture-title font-display">技术架构</h3>
            <div class="architecture-diagram">
              <div class="arch-layer front-end">
                <h4>前端层</h4>
                <div class="arch-components">
                  <span>Vue 3</span>
                  <span>Vue Router</span>
                  <span>Pinia</span>
                  <span>ECharts</span>
                  <span>CSS3</span>
                  <span>Vite</span>
                </div>
              </div>
              <div class="arch-arrow">↓</div>
              <div class="arch-layer api">
                <h4>API层</h4>
                <div class="arch-components">
                  <span>RESTful API</span>
                  <span>WebSocket</span>
                </div>
              </div>
              <div class="arch-arrow">↓</div>
              <div class="arch-layer back-end">
                <h4>后端层</h4>
                <div class="arch-components">
                  <span>Spring Boot</span>
                  <span>RabbitMQ</span>
                  <span>Redis</span>
                </div>
              </div>
              <div class="arch-arrow">↓</div>
              <div class="arch-layer database">
                <h4>数据层</h4>
                <div class="arch-components">
                  <span>MySQL</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 数据可视化 -->
        <div class="about-section data-section">
          <div class="section-header">
            <div class="section-number">04</div>
            <h2 class="section-title font-display">数据可视化</h2>
            <div class="section-line"></div>
          </div>
          <div class="data-card">
            <div class="data-chart">
              <h3 class="chart-title font-display">服饰时期分布</h3>
              <div ref="periodChart" class="chart-container"></div>
            </div>
            <div class="data-chart">
              <h3 class="chart-title font-display">技术栈使用比例</h3>
              <div ref="techChart" class="chart-container"></div>
            </div>
          </div>
        </div>

        <!-- 开发团队 -->
        <div class="about-section team-section">
          <div class="section-header">
            <div class="section-number">05</div>
            <h2 class="section-title font-display">开发团队</h2>
            <div class="section-line"></div>
          </div>
          <div class="team-card">
            <div class="team-header">
              <div class="team-icon">👥</div>
              <h3 class="team-title font-display">我们的团队</h3>
            </div>
            <div class="team-members">
              <div class="team-member">
                <span class="member-avatar">👨‍💻</span>
                <span class="member-name">团队成员</span>
              </div>
              <div class="team-member">
                <span class="member-avatar">👩‍💻</span>
                <span class="member-name">团队成员</span>
              </div>
            </div>
            <p class="team-description">
              本项目由热爱中国传统文化的开发团队创建，旨在通过现代技术手段传承和弘扬中华服饰文化。
              我们致力于将中国传统服饰文化以现代化的方式呈现给更多人，让更多人了解和喜爱中国传统服饰文化。
            </p>
          </div>
        </div>

        <!-- 联系我们 -->
        <div class="about-section contact-section">
          <div class="section-header">
            <div class="section-number">06</div>
            <h2 class="section-title font-display">联系我们</h2>
            <div class="section-line"></div>
          </div>
          <div class="contact-card">
            <p class="contact-intro">如果您有任何问题或建议，请通过以下方式联系我们：</p>
            <div class="contact-items">
              <div class="contact-item">
                <span class="contact-icon">📧</span>
                <div class="contact-info">
                  <span class="contact-label">邮箱</span>
                  <span class="contact-value">contact@example.com</span>
                </div>
              </div>
              <div class="contact-item">
                <span class="contact-icon">📱</span>
                <div class="contact-info">
                  <span class="contact-label">电话</span>
                  <span class="contact-value">+86 123 4567 8910</span>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>
    </div>

    <!-- 底部 -->
    <div class="page-footer">
      <div class="footer-content">
        <div class="footer-line"></div>
        <p class="footer-text font-display">华裳千年 · 衣冠上国</p>
        <div class="footer-line"></div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'About',
  data() {
    return {
      goals: [
        { icon: '📖', title: '展示服饰特点', desc: '展示中国各个历史时期的服饰特点' },
        { icon: '📜', title: '记录演变过程', desc: '记录中国服饰的历史演变过程' },
        { icon: '🎭', title: '传播服饰文化', desc: '传播中华民族的服饰文化' },
        { icon: '❤️', title: '增强文化认同', desc: '增强人们对中国传统文化的了解和认同' }
      ],
      techStack: [
        { icon: '⚡', name: 'Vue 3', role: '前端框架，用于构建响应式用户界面' },
        { icon: '🚦', name: 'Vue Router', role: '路由管理，实现页面间导航' },
        { icon: '📦', name: 'Pinia', role: '状态管理，管理应用全局状态' },
        { icon: '📊', name: 'ECharts', role: '数据可视化，展示服饰数据和统计信息' },
        { icon: '🎨', name: 'CSS3', role: '样式设计，实现美观的视觉效果' },
        { icon: '🍃', name: 'Spring Boot', role: '后端框架，提供RESTful API' },
        { icon: '🗄️', name: 'MySQL', role: '关系型数据库，存储应用数据' },
        { icon: '🌐', name: 'RESTful API', role: '前后端通信接口' },
        { icon: '🔄', name: 'WebSocket', role: '实时通信，实现AI助手等功能' },
        { icon: '🔧', name: 'Vite', role: '前端构建工具，提升开发效率' },
        { icon: '🐰', name: 'RabbitMQ', role: '消息队列，处理异步任务' },
        { icon: '🗃️', name: 'Redis', role: '缓存服务，提升性能' }
      ]
    };
  },
  mounted() {
    this.initCharts();
  },
  methods: {
    initCharts() {
      // 动态加载ECharts
      import('echarts').then(echartsModule => {
        const echarts = echartsModule.default || echartsModule;
        this.initPeriodChart(echarts);
        this.initTechChart(echarts);
      });
    },
    initPeriodChart(echarts) {
      const chartDom = this.$refs.periodChart;
      if (!chartDom) return;
      
      const myChart = echarts.init(chartDom);
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        legend: {
          data: ['服饰数量'],
          textStyle: {
            color: '#f5f5f5'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: ['原始社会', '夏商周', '春秋战国', '秦汉', '魏晋南北朝', '隋唐', '宋元', '明清', '民国', '现代'],
          axisLabel: {
            color: '#aaa',
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            color: '#aaa'
          }
        },
        series: [
          {
            name: '服饰数量',
            type: 'bar',
            data: [12, 20, 35, 45, 30, 55, 40, 60, 35, 45],
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#bf953f' },
                { offset: 1, color: '#8b5cf6' }
              ])
            }
          }
        ]
      };
      
      myChart.setOption(option);
      
      // 响应式调整
      window.addEventListener('resize', () => {
        myChart.resize();
      });
    },
    initTechChart(echarts) {
      const chartDom = this.$refs.techChart;
      if (!chartDom) return;
      
      const myChart = echarts.init(chartDom);
      
      const option = {
        tooltip: {
          trigger: 'item'
        },
        legend: {
          top: '5%',
          left: 'center',
          textStyle: {
            color: '#f5f5f5'
          }
        },
        series: [
          {
            name: '技术栈使用比例',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#080810',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 18,
                fontWeight: 'bold',
                color: '#f5f5f5'
              }
            },
            labelLine: {
              show: false
            },
            data: [
              { value: 25, name: '前端技术', itemStyle: { color: '#42b883' } },
              { value: 20, name: '后端技术', itemStyle: { color: '#8b5cf6' } },
              { value: 15, name: '数据库', itemStyle: { color: '#f97316' } },
              { value: 15, name: 'API服务', itemStyle: { color: '#3b82f6' } },
              { value: 15, name: '消息队列', itemStyle: { color: '#ec4899' } },
              { value: 10, name: '缓存服务', itemStyle: { color: '#eab308' } }
            ]
          }
        ]
      };
      
      myChart.setOption(option);
      
      // 响应式调整
      window.addEventListener('resize', () => {
        myChart.resize();
      });
    }
  }
};
</script>

<style scoped>
.about {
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
  opacity: 0.35;
  animation: float 12s ease-in-out infinite;
}

.orb-1 {
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.5) 0%, transparent 70%);
  top: -200px;
  right: -200px;
}

.orb-2 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(179, 135, 40, 0.4) 0%, transparent 70%);
  bottom: -150px;
  left: -150px;
  animation-delay: -6s;
}

.orb-3 {
  width: 350px;
  height: 350px;
  background: radial-gradient(circle, rgba(252, 246, 186, 0.25) 0%, transparent 70%);
  top: 40%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -10s;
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
  background-size: 80px 80px;
}

.bg-sky {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 60vh;
  background: radial-gradient(ellipse at 50% 0%, rgba(191, 149, 63, 0.08) 0%, transparent 70%);
}

.bg-mountain {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 40vh;
  background: 
    linear-gradient(180deg, transparent 0%, rgba(10, 10, 15, 0.8) 40%, rgba(5, 5, 8, 0.95) 100%);
}

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-40px) scale(1.08); }
}

/* Hero 区域 */
.hero-section {
  position: relative;
  z-index: 1;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 2rem;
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
  margin-bottom: 2rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.main-title {
  font-size: clamp(4rem, 12vw, 7rem);
  font-weight: 900;
  letter-spacing: 0.3em;
  margin: 0 0 1rem;
  filter: drop-shadow(0 0 40px rgba(191, 149, 63, 0.5));
  animation: titleGlow 3s ease-in-out infinite;
}

@keyframes titleGlow {
  0%, 100% { 
    filter: drop-shadow(0 0 30px rgba(191, 149, 63, 0.4));
  }
  50% { 
    filter: drop-shadow(0 0 60px rgba(191, 149, 63, 0.7));
  }
}

.subtitle {
  color: #888;
  font-size: 1.5rem;
  letter-spacing: 0.3em;
  margin-bottom: 1.5rem;
}

.title-decoration {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.deco-line {
  width: 100px;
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
  font-size: 1.2rem;
  line-height: 2;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.15em;
}

/* 滚动指示器 */
.scroll-indicator {
  position: absolute;
  bottom: 3rem;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  color: #555;
  font-size: 0.85rem;
  letter-spacing: 0.15em;
  animation: fadeIn 1s ease-out 1.5s both;
  font-family: 'ZCOOL XiaoWei', serif;
}

.mouse {
  width: 28px;
  height: 44px;
  border: 2px solid rgba(191, 149, 63, 0.4);
  border-radius: 14px;
  position: relative;
}

.wheel {
  width: 4px;
  height: 10px;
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
  50% { opacity: 0.3; top: 20px; }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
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

.about-container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 4rem 2rem;
}

.about-section {
  margin-bottom: 5rem;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 2.5rem;
}

.section-number {
  font-size: 3rem;
  font-weight: 900;
  color: rgba(191, 149, 63, 0.2);
  font-family: 'ZCOOL XiaoWei', serif;
  line-height: 1;
}

.section-title {
  font-size: 1.8rem;
  color: #f5f5f5;
  letter-spacing: 0.15em;
  margin: 0;
}

.section-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, rgba(191, 149, 63, 0.4), transparent);
}

/* 简介卡片 */
.intro-card {
  position: relative;
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.25);
  border-radius: 1.5rem;
  padding: 3rem;
  overflow: hidden;
}

.card-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 30% 0%, rgba(191, 149, 63, 0.1) 0%, transparent 50%);
  pointer-events: none;
}

.intro-text {
  color: #aaa;
  font-size: 1.15rem;
  line-height: 2.2;
  margin-bottom: 2rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.intro-quote {
  text-align: center;
  padding: 2rem;
  background: rgba(191, 149, 63, 0.08);
  border-radius: 1rem;
  border-left: 4px solid #bf953f;
}

.quote-mark {
  color: #bf953f;
  font-size: 1.8rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.quote-text {
  color: #bf953f;
  font-size: 1.3rem;
  font-style: italic;
  margin: 0 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.15em;
}

/* 目标网格 */
.goals-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 1.5rem;
}

.goal-card {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1.5rem;
  padding: 2rem;
  text-align: center;
  transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  opacity: 0;
  animation: fadeInUp 0.8s ease-out forwards;
}

.goal-card:hover {
  transform: translateY(-15px) scale(1.02);
  border-color: rgba(191, 149, 63, 0.5);
  box-shadow: 
    0 25px 50px rgba(0, 0, 0, 0.5),
    0 0 40px rgba(191, 149, 63, 0.2);
}

.goal-icon-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 1.2rem;
}

.goal-icon {
  font-size: 3rem;
  position: relative;
  z-index: 1;
}

.icon-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 70px;
  height: 70px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.4) 0%, transparent 70%);
  border-radius: 50%;
  filter: blur(12px);
}

.goal-title {
  font-size: 1.2rem;
  color: #f5f5f5;
  margin-bottom: 0.8rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.goal-desc {
  color: #777;
  font-size: 0.95rem;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  line-height: 1.6;
}

.goal-highlight {
  display: inline-block;
  padding: 0.4rem 1.2rem;
  background: rgba(191, 149, 63, 0.15);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  color: #bf953f;
  font-size: 0.85rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.08em;
}

/* 技术展示 */
.tech-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
  margin-bottom: 3rem;
}

.tech-card {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1rem;
  padding: 1.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  transition: all 0.3s ease;
}

.tech-card:hover {
  transform: translateY(-5px);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 0 10px 30px rgba(191, 149, 63, 0.1);
}

.tech-icon {
  font-size: 2.5rem;
}

.tech-info {
  flex: 1;
}

.tech-name {
  font-size: 1.1rem;
  color: #f5f5f5;
  margin-bottom: 0.3rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.tech-role {
  color: #777;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* 数据可视化 */
.data-card {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.25);
  border-radius: 1.5rem;
  padding: 2rem;
  margin-bottom: 2rem;
}

.data-chart {
  margin-bottom: 2rem;
}

.data-chart:last-child {
  margin-bottom: 0;
}

.chart-title {
  font-size: 1.2rem;
  color: #bf953f;
  text-align: center;
  margin-bottom: 1.5rem;
  letter-spacing: 0.1em;
}

.chart-container {
  width: 100%;
  height: 400px;
  border-radius: 1rem;
  overflow: hidden;
}

/* 开发团队 */
.team-card {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.25);
  border-radius: 1.5rem;
  padding: 2rem;
  width: 100%;
}

.team-header {
  text-align: center;
  margin-bottom: 1.5rem;
}

.team-icon {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
}

.team-title {
  font-size: 1.3rem;
  color: #bf953f;
  letter-spacing: 0.1em;
}

.team-members {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  justify-content: center;
  margin-bottom: 1.5rem;
}

.team-member {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem 1.5rem;
  background: rgba(191, 149, 63, 0.08);
  border-radius: 1rem;
  transition: all 0.3s ease;
}

.team-member:hover {
  background: rgba(191, 149, 63, 0.15);
  transform: scale(1.02);
}

.member-avatar {
  font-size: 2rem;
}

.member-name {
  color: #f5f5f5;
  font-size: 1.1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.team-description {
  color: #aaa;
  font-size: 1.05rem;
  line-height: 1.8;
  text-align: center;
  margin-top: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

/* 技术架构 */
.tech-architecture {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.25);
  border-radius: 1.5rem;
  padding: 2rem;
  margin-top: 2rem;
}

.architecture-title {
  font-size: 1.3rem;
  color: #bf953f;
  text-align: center;
  margin-bottom: 2rem;
  letter-spacing: 0.1em;
}

.architecture-diagram {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
}

.arch-layer {
  background: rgba(191, 149, 63, 0.08);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1rem;
  padding: 1.5rem 2rem;
  text-align: center;
  width: 80%;
  transition: all 0.3s ease;
}

.arch-layer:hover {
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 0 10px 30px rgba(191, 149, 63, 0.1);
  transform: scale(1.02);
}

.arch-layer h4 {
  color: #f5f5f5;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.arch-components {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 0.8rem;
}

.arch-components span {
  background: rgba(191, 149, 63, 0.15);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  padding: 0.4rem 0.8rem;
  color: #bf953f;
  font-size: 0.85rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.arch-arrow {
  color: #bf953f;
  font-size: 1.5rem;
  margin: 0.5rem 0;
  animation: pulse 2s ease-in-out infinite;
}

.front-end {
  border-top: 4px solid #42b883;
}

.api {
  border-top: 4px solid #3b82f6;
}

.back-end {
  border-top: 4px solid #8b5cf6;
}

.database {
  border-top: 4px solid #f97316;
}

/* 联系卡片 */
.contact-card {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.25);
  border-radius: 1.5rem;
  padding: 2.5rem;
}

.contact-intro {
  color: #888;
  font-size: 1.05rem;
  margin-bottom: 2rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.contact-items {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 1.2rem;
  padding: 1.2rem;
  background: rgba(191, 149, 63, 0.08);
  border-radius: 1rem;
  transition: all 0.3s ease;
}

.contact-item:hover {
  background: rgba(191, 149, 63, 0.15);
  transform: translateX(10px);
  box-shadow: 0 5px 20px rgba(191, 149, 63, 0.1);
}

.contact-icon {
  font-size: 2rem;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.contact-label {
  color: #777;
  font-size: 0.85rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.contact-value {
  color: #bf953f;
  font-size: 1.05rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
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

/* 响应式设计 */
@media (max-width: 768px) {
  .about {
    padding: 0;
  }

  .hero-section {
    min-height: 90vh;
    padding: 1.5rem;
  }

  .main-title {
    font-size: 2.5rem;
  }

  .subtitle {
    font-size: 1.1rem;
  }

  .about-container {
    padding: 3rem 1.5rem;
  }

  .section-header {
    flex-wrap: wrap;
  }

  .section-number {
    font-size: 2rem;
  }

  .section-title {
    font-size: 1.4rem;
  }

  .goals-grid {
    grid-template-columns: 1fr;
  }

  .tech-showcase {
    grid-template-columns: 1fr;
  }

  .intro-card {
    padding: 1.5rem;
  }

  .intro-text {
    font-size: 1rem;
  }

  .quote-text {
    font-size: 1rem;
  }

  .contact-card {
    padding: 1.5rem;
  }
}
</style>
