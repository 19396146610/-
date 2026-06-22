<template>
  <div class="about">
    <div class="page-background">
      <div class="bg-gradient"></div>
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
      <div class="bg-grid"></div>
      <div class="bg-sky"></div>
      <div class="bg-mountain"></div>
    </div>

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

    <div class="content-wrapper">
      <div class="about-container">
        
        <div class="about-section intro-section">
          <div class="section-header">
            <div class="section-number">01</div>
            <h2 class="section-title font-display">项目简介</h2>
            <div class="section-line"></div>
          </div>
          <div class="intro-card">
            <div class="card-glow"></div>
            <p class="intro-text">
              「华裳千年」中国服饰演变项目旨在展示中国从原始社会到现代的服饰文化与历史演变过程。
              通过现代化的Web技术，我们将博大精深的中华服饰文化以直观、生动的方式呈现给大众，
              让更多人了解中国不同历史时期的服饰特点、文化内涵和审美变迁。
            </p>
            <div class="intro-quote">
              <span class="quote-mark">"</span>
              <span class="quote-text">衣被天下，文明传承</span>
              <span class="quote-mark">"</span>
            </div>
          </div>
        </div>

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

        <div class="about-section tech-section">
          <div class="section-header">
            <div class="section-number">03</div>
            <h2 class="section-title font-display">技术架构</h2>
            <div class="section-line"></div>
          </div>

          <div class="architecture-overview">
            <div class="arch-flow">
              <div class="flow-item">
                <div class="flow-icon">🌐</div>
                <span class="flow-label">前端展示</span>
              </div>
              <div class="flow-arrow">→</div>
              <div class="flow-item">
                <div class="flow-icon">🔌</div>
                <span class="flow-label">RESTful API</span>
              </div>
              <div class="flow-arrow">→</div>
              <div class="flow-item">
                <div class="flow-icon">⚙️</div>
                <span class="flow-label">业务逻辑</span>
              </div>
              <div class="flow-arrow">→</div>
              <div class="flow-item">
                <div class="flow-icon">🔄</div>
                <span class="flow-label">消息队列</span>
              </div>
              <div class="flow-arrow">→</div>
              <div class="flow-item">
                <div class="flow-icon">💾</div>
                <span class="flow-label">数据存储</span>
              </div>
            </div>
          </div>

          <div class="tech-layers">
            <div class="tech-layer front-end-layer">
              <div class="layer-header">
                <span class="layer-icon">🎨</span>
                <h3>前端技术栈</h3>
                <span class="layer-count">{{ frontendTech.length }} 项技术</span>
              </div>
              <div class="tech-items">
                <div class="tech-item" v-for="tech in frontendTech" :key="tech.name">
                  <div class="tech-logo">{{ tech.icon }}</div>
                  <div class="tech-detail">
                    <div class="tech-name">{{ tech.name }}</div>
                    <div class="tech-desc">{{ tech.description }}</div>
                    <div class="tech-features">
                      <span v-for="feature in tech.features" :key="feature" class="feature-tag">{{ feature }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div class="tech-layer backend-layer">
              <div class="layer-header">
                <span class="layer-icon">⚡</span>
                <h3>后端技术栈</h3>
                <span class="layer-count">{{ backendTech.length }} 项技术</span>
              </div>
              <div class="tech-items">
                <div class="tech-item" v-for="tech in backendTech" :key="tech.name">
                  <div class="tech-logo">{{ tech.icon }}</div>
                  <div class="tech-detail">
                    <div class="tech-name">{{ tech.name }}</div>
                    <div class="tech-desc">{{ tech.description }}</div>
                    <div class="tech-features">
                      <span v-for="feature in tech.features" :key="feature" class="feature-tag">{{ feature }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div class="tech-layer database-layer">
              <div class="layer-header">
                <span class="layer-icon">💽</span>
                <h3>数据存储</h3>
                <span class="layer-count">{{ databaseTech.length }} 项技术</span>
              </div>
              <div class="tech-items">
                <div class="tech-item" v-for="tech in databaseTech" :key="tech.name">
                  <div class="tech-logo">{{ tech.icon }}</div>
                  <div class="tech-detail">
                    <div class="tech-name">{{ tech.name }}</div>
                    <div class="tech-desc">{{ tech.description }}</div>
                    <div class="tech-features">
                      <span v-for="feature in tech.features" :key="feature" class="feature-tag">{{ feature }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div class="tech-layer middleware-layer">
              <div class="layer-header">
                <span class="layer-icon">🔄</span>
                <h3>中间件</h3>
                <span class="layer-count">{{ middlewareTech.length }} 项技术</span>
              </div>
              <div class="tech-items">
                <div class="tech-item" v-for="tech in middlewareTech" :key="tech.name">
                  <div class="tech-logo">{{ tech.icon }}</div>
                  <div class="tech-detail">
                    <div class="tech-name">{{ tech.name }}</div>
                    <div class="tech-desc">{{ tech.description }}</div>
                    <div class="tech-features">
                      <span v-for="feature in tech.features" :key="feature" class="feature-tag">{{ feature }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div class="tech-layer security-layer">
              <div class="layer-header">
                <span class="layer-icon">🔒</span>
                <h3>安全认证</h3>
                <span class="layer-count">{{ securityTech.length }} 项技术</span>
              </div>
              <div class="tech-items">
                <div class="tech-item" v-for="tech in securityTech" :key="tech.name">
                  <div class="tech-logo">{{ tech.icon }}</div>
                  <div class="tech-detail">
                    <div class="tech-name">{{ tech.name }}</div>
                    <div class="tech-desc">{{ tech.description }}</div>
                    <div class="tech-features">
                      <span v-for="feature in tech.features" :key="feature" class="feature-tag">{{ feature }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="tech-stack-visualization">
            <h3 class="visualization-title font-display">技术栈占比分布</h3>
            <div ref="techStackChart" class="chart-container"></div>
          </div>
        </div>

        <div class="about-section features-section">
          <div class="section-header">
            <div class="section-number">04</div>
            <h2 class="section-title font-display">核心功能模块</h2>
            <div class="section-line"></div>
          </div>
          <div class="features-grid">
            <div class="feature-card" v-for="(feature, index) in features" :key="index">
              <div class="feature-icon-wrapper">
                <span class="feature-icon">{{ feature.icon }}</span>
              </div>
              <h3 class="feature-title">{{ feature.title }}</h3>
              <p class="feature-desc">{{ feature.description }}</p>
              <div class="feature-technologies">
                <span v-for="tech in feature.technologies" :key="tech" class="tech-tag">{{ tech }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="about-section modules-section">
          <div class="section-header">
            <div class="section-number">05</div>
            <h2 class="section-title font-display">页面模块</h2>
            <div class="section-line"></div>
          </div>
          <div class="modules-grid">
            <div class="module-card" v-for="module in modules" :key="module.name">
              <div class="module-icon">{{ module.icon }}</div>
              <div class="module-info">
                <div class="module-name">{{ module.name }}</div>
                <div class="module-desc">{{ module.description }}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="about-section data-section">
          <div class="section-header">
            <div class="section-number">06</div>
            <h2 class="section-title font-display">数据展示</h2>
            <div class="section-line"></div>
          </div>
          <div class="data-cards">
            <div class="data-card">
              <h3 class="chart-title font-display">服饰时期分布</h3>
              <div ref="periodChart" class="chart-container"></div>
            </div>
            <div class="data-card">
              <h3 class="chart-title font-display">用户活跃度趋势</h3>
              <div ref="activityChart" class="chart-container"></div>
            </div>
          </div>
        </div>

        <div class="about-section team-section">
          <div class="section-header">
            <div class="section-number">07</div>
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
                <span class="member-name">前端开发</span>
              </div>
              <div class="team-member">
                <span class="member-avatar">👩‍💻</span>
                <span class="member-name">后端开发</span>
              </div>
              <div class="team-member">
                <span class="member-avatar">🎨</span>
                <span class="member-name">UI设计</span>
              </div>
              <div class="team-member">
                <span class="member-avatar">📚</span>
                <span class="member-name">历史顾问</span>
              </div>
            </div>
            <p class="team-description">
              本项目由热爱中国传统文化的开发团队创建，旨在通过现代技术手段传承和弘扬中华服饰文化。
              我们致力于将中国传统服饰文化以现代化的方式呈现给更多人，让更多人了解和喜爱中国传统服饰文化。
            </p>
          </div>
        </div>

        <div class="about-section contact-section">
          <div class="section-header">
            <div class="section-number">08</div>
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
                  <span class="contact-value">contact@huashangqiannian.com</span>
                </div>
              </div>
              <div class="contact-item">
                <span class="contact-icon">📱</span>
                <div class="contact-info">
                  <span class="contact-label">电话</span>
                  <span class="contact-value">+86 123 4567 8910</span>
                </div>
              </div>
              <div class="contact-item">
                <span class="contact-icon">🌐</span>
                <div class="contact-info">
                  <span class="contact-label">官网</span>
                  <span class="contact-value">www.huashangqiannian.com</span>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>
    </div>

    <div class="page-footer">
      <div class="footer-content">
        <div class="footer-line"></div>
        <p class="footer-text font-display">华裳千年 · 衣冠上国</p>
        <div class="footer-line"></div>
      </div>
      <p class="footer-copyright">© 2024 华裳千年 - 传承中华服饰文化</p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'About',
  data() {
    return {
      goals: [
        { icon: '📖', title: '展示服饰特点', desc: '展示中国各个历史时期的服饰特点与文化内涵' },
        { icon: '📜', title: '记录演变过程', desc: '记录中国服饰从原始社会到现代的历史演变' },
        { icon: '🎭', title: '传播服饰文化', desc: '传播中华民族博大精深的服饰文化' },
        { icon: '❤️', title: '增强文化认同', desc: '增强人们对中国传统文化的了解和认同感' }
      ],
      frontendTech: [
        {
          name: 'Vue 3',
          icon: '💚',
          description: '渐进式JavaScript框架，构建响应式用户界面',
          features: ['组合式API', '响应式系统', '虚拟DOM', '组件化']
        },
        {
          name: 'Vue Router',
          icon: '🚦',
          description: 'Vue官方路由管理器，实现单页应用路由导航',
          features: ['嵌套路由', '路由守卫', '动态路由', '路由懒加载']
        },
        {
          name: 'Pinia',
          icon: '📦',
          description: 'Vue官方状态管理库，管理应用全局状态',
          features: ['模块化', '响应式', 'DevTools支持', '热更新']
        },
        {
          name: 'Axios',
          icon: '📡',
          description: '基于Promise的HTTP客户端，处理前后端数据交互',
          features: ['拦截器', '请求取消', '自动转换', '错误处理']
        },
        {
          name: 'ECharts',
          icon: '📊',
          description: '百度开源的数据可视化图表库',
          features: ['多种图表', '交互性强', '响应式', '动画效果']
        },
        {
          name: 'Vite',
          icon: '⚡',
          description: '下一代前端构建工具，提升开发效率',
          features: ['极速启动', '热模块替换', '按需加载', 'Rollup']
        },
        {
          name: 'CSS3',
          icon: '🎨',
          description: '层叠样式表第三代标准，实现精美视觉效果',
          features: ['动画', '渐变', '弹性布局', '响应式设计']
        },
        {
          name: 'WebSocket',
          icon: '🔌',
          description: '实时双向通信协议，实现AI助手实时消息推送',
          features: ['实时通信', '低延迟', '全双工', '心跳检测']
        }
      ],
      backendTech: [
        {
          name: 'Spring Boot 4.0.5',
          icon: '🍃',
          description: 'Java平台的微服务框架，简化Spring应用开发',
          features: ['自动配置', '内嵌服务器', '健康检查', 'RESTful']
        },
        {
          name: 'Spring MVC',
          icon: '🌐',
          description: 'Spring Web MVC框架，处理HTTP请求和响应',
          features: ['DispatcherServlet', '控制器映射', '视图解析', '拦截器']
        },
        {
          name: 'Spring Data JPA',
          icon: '🗄️',
          description: 'Spring Data JPA，简化数据库操作',
          features: ['ORM映射', '查询语言', '事务管理', '缓存']
        },
        {
          name: 'Spring WebSocket',
          icon: '🔌',
          description: 'Spring WebSocket支持，实现实时通信',
          features: ['STOMP协议', '消息广播', '消息订阅', '端点配置']
        },
        {
          name: 'Spring AMQP',
          icon: '🐰',
          description: 'Spring RabbitMQ集成，处理异步消息',
          features: ['消息队列', '发布订阅', '消息持久化', '高可用']
        },
        {
          name: 'Spring Data Redis',
          icon: '⚡',
          description: 'Spring Redis集成，缓存服务',
          features: ['内存存储', '数据持久化', '分布式锁', '发布订阅']
        },
        {
          name: 'Jackson',
          icon: '📄',
          description: 'JSON序列化/反序列化库',
          features: ['对象映射', 'JSON解析', '自定义序列化', '性能优化']
        }
      ],
      databaseTech: [
        {
          name: 'MySQL 8.0',
          icon: '🐬',
          description: '开源关系型数据库管理系统',
          features: ['高性能', '事务支持', '索引优化', '主从复制']
        },
        {
          name: 'Redis',
          icon: '⚡',
          description: '高性能键值存储系统，用作缓存和数据存储',
          features: ['内存存储', '数据持久化', '分布式锁', '发布订阅']
        }
      ],
      middlewareTech: [
        {
          name: 'RabbitMQ',
          icon: '🐰',
          description: '开源消息队列系统，实现异步任务处理',
          features: ['消息队列', '发布订阅', '消息持久化', '高可用']
        }
      ],
      securityTech: [
        {
          name: 'Spring Security',
          icon: '🔒',
          description: 'Spring安全框架，提供认证和授权功能',
          features: ['JWT支持', 'OAuth2', '角色权限', 'CSRF防护']
        },
        {
          name: 'JWT (JJWT)',
          icon: '🔑',
          description: 'JSON Web Token，实现无状态认证',
          features: ['无状态', '跨域支持', '数据加密', '过期控制']
        }
      ],
      features: [
        {
          icon: '🎨',
          title: '服饰展示',
          description: '展示中国各历史时期的服饰图片和详细介绍，支持按朝代浏览',
          technologies: ['Vue 3', 'ECharts', 'Axios']
        },
        {
          icon: '🤖',
          title: 'AI助手',
          description: '智能问答系统，用户可以询问关于中国服饰的各种问题',
          technologies: ['WebSocket', 'RabbitMQ', 'DeepSeek']
        },
        {
          icon: '❤️',
          title: '收藏功能',
          description: '用户可以收藏喜欢的服饰和时期，方便以后查看',
          technologies: ['Pinia', 'Redis', 'MySQL']
        },
        {
          icon: '🛒',
          title: '现代商城',
          description: '展示现代汉服商品，支持浏览和购买',
          technologies: ['Vue Router', 'Axios', 'Spring Boot']
        },
        {
          icon: '📷',
          title: '华裳影像',
          description: '抖音风格的沉浸式图片和视频浏览体验',
          technologies: ['CSS3', 'Vue 3', 'Axios']
        },
        {
          icon: '🔧',
          title: '后台管理',
          description: '管理员可以管理商品、图片和用户信息',
          technologies: ['Spring Security', 'JWT', 'Vue 3']
        },
        {
          icon: '📊',
          title: '数据可视化',
          description: '展示服饰数据统计和用户活跃度图表',
          technologies: ['ECharts', 'Vue 3', 'Axios']
        },
        {
          icon: '📜',
          title: '历史时间轴',
          description: '展示中国服饰发展的历史时间轴',
          technologies: ['Vue 3', 'ECharts', 'CSS3']
        }
      ],
      modules: [
        { icon: '🏠', name: '首页', description: '展示项目概览和快速入口' },
        { icon: '📅', name: '时间轴', description: '中国服饰历史发展时间轴' },
        { icon: '🏛️', name: '服饰时期', description: '各朝代服饰详细展示' },
        { icon: '📚', name: '服饰文化', description: '服饰文化知识介绍' },
        { icon: '🤖', name: 'AI助手', description: '智能问答系统' },
        { icon: '📷', name: '华裳影像', description: '抖音风格图片视频展示' },
        { icon: '🛍️', name: '现代服饰', description: '汉服商城' },
        { icon: '❤️', name: '我的收藏', description: '收藏管理' },
        { icon: '👤', name: '个人中心', description: '用户信息管理' },
        { icon: '🔧', name: '管理后台', description: '管理员管理界面' }
      ]
    };
  },
  mounted() {
    this.initCharts();
  },
  methods: {
    initCharts() {
      import('echarts').then(echartsModule => {
        const echarts = echartsModule.default || echartsModule;
        this.initPeriodChart(echarts);
        this.initActivityChart(echarts);
        this.initTechStackChart(echarts);
      });
    },
    initPeriodChart(echarts) {
      const chartDom = this.$refs.periodChart;
      if (!chartDom) return;
      
      const myChart = echarts.init(chartDom);
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          textStyle: { color: '#fff' }
        },
        legend: {
          data: ['服饰数量'],
          textStyle: { color: '#f5f5f5' }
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
            rotate: 45,
            fontSize: 11
          }
        },
        yAxis: {
          type: 'value',
          axisLabel: { color: '#aaa' }
        },
        series: [{
          name: '服饰数量',
          type: 'bar',
          data: [12, 20, 35, 45, 30, 55, 40, 60, 35, 45],
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#bf953f' },
              { offset: 1, color: '#8b5cf6' }
            ]),
            borderRadius: [4, 4, 0, 0]
          }
        }]
      };
      
      myChart.setOption(option);
      window.addEventListener('resize', () => myChart.resize());
    },
    initActivityChart(echarts) {
      const chartDom = this.$refs.activityChart;
      if (!chartDom) return;
      
      const myChart = echarts.init(chartDom);
      
      const option = {
        tooltip: {
          trigger: 'axis',
          textStyle: { color: '#fff' }
        },
        legend: {
          data: ['访问量', '活跃用户'],
          textStyle: { color: '#f5f5f5' }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
          axisLabel: { color: '#aaa' }
        },
        yAxis: {
          type: 'value',
          axisLabel: { color: '#aaa' }
        },
        series: [
          {
            name: '访问量',
            type: 'line',
            smooth: true,
            data: [1200, 1320, 1010, 1340, 1900, 2300, 2100],
            lineStyle: { color: '#bf953f', width: 3 },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(191, 149, 63, 0.4)' },
                { offset: 1, color: 'rgba(191, 149, 63, 0.05)' }
              ])
            }
          },
          {
            name: '活跃用户',
            type: 'line',
            smooth: true,
            data: [800, 900, 750, 850, 1200, 1500, 1300],
            lineStyle: { color: '#8b5cf6', width: 3 },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(139, 92, 246, 0.4)' },
                { offset: 1, color: 'rgba(139, 92, 246, 0.05)' }
              ])
            }
          }
        ]
      };
      
      myChart.setOption(option);
      window.addEventListener('resize', () => myChart.resize());
    },
    initTechStackChart(echarts) {
      const chartDom = this.$refs.techStackChart;
      if (!chartDom) return;
      
      const myChart = echarts.init(chartDom);
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c}% ({d}%)',
          textStyle: { color: '#fff' }
        },
        legend: {
          top: '5%',
          left: 'center',
          textStyle: { color: '#f5f5f5' }
        },
        series: [{
          name: '技术栈占比',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#080810',
            borderWidth: 2
          },
          label: { show: false, position: 'center' },
          emphasis: {
            label: {
              show: true,
              fontSize: 18,
              fontWeight: 'bold',
              color: '#f5f5f5'
            }
          },
          labelLine: { show: false },
          data: [
            { value: 38, name: '前端技术', itemStyle: { color: '#42b883' } },
            { value: 28, name: '后端技术', itemStyle: { color: '#8b5cf6' } },
            { value: 15, name: '数据库', itemStyle: { color: '#f97316' } },
            { value: 10, name: '安全认证', itemStyle: { color: '#ec4899' } },
            { value: 9, name: '消息队列', itemStyle: { color: '#eab308' } }
          ]
        }]
      };
      
      myChart.setOption(option);
      window.addEventListener('resize', () => myChart.resize());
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
    linear-gradient(135deg, #1a0a2e 0%, #2d1b4e 15%, #4a2c6a 30%, #6b3a7d 45%, #8b5a9b 55%, #c9a227 70%, #bf953f 85%, #b38728 100%);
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
  background: linear-gradient(180deg, transparent 0%, rgba(10, 10, 15, 0.8) 40%, rgba(5, 5, 8, 0.95) 100%);
}

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-40px) scale(1.08); }
}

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
  0%, 100% { filter: drop-shadow(0 0 30px rgba(191, 149, 63, 0.4)); }
  50% { filter: drop-shadow(0 0 60px rgba(191, 149, 63, 0.7)); }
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

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(40px); }
  to { opacity: 1; transform: translateY(0); }
}

.content-wrapper {
  position: relative;
  z-index: 1;
}

.about-container {
  max-width: 1200px;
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
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.5), 0 0 40px rgba(191, 149, 63, 0.2);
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

.architecture-overview {
  margin-bottom: 3rem;
}

.arch-flow {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 1rem;
  padding: 2rem;
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.25);
  border-radius: 1.5rem;
}

.flow-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.flow-icon {
  font-size: 2.5rem;
}

.flow-label {
  color: #bf953f;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.flow-arrow {
  color: #bf953f;
  font-size: 1.5rem;
  animation: pulse 2s ease-in-out infinite;
}

.tech-layers {
  display: grid;
  gap: 2rem;
}

.tech-layer {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.25);
  border-radius: 1.5rem;
  padding: 2rem;
}

.layer-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid rgba(191, 149, 63, 0.2);
}

.layer-icon {
  font-size: 1.5rem;
}

.layer-header h3 {
  color: #bf953f;
  font-size: 1.2rem;
  margin: 0;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.layer-count {
  margin-left: auto;
  padding: 0.3rem 0.8rem;
  background: rgba(191, 149, 63, 0.15);
  border-radius: 15px;
  color: #bf953f;
  font-size: 0.85rem;
}

.tech-items {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.tech-item {
  display: flex;
  gap: 1rem;
  padding: 1.5rem;
  background: rgba(191, 149, 63, 0.08);
  border-radius: 1rem;
  transition: all 0.3s ease;
}

.tech-item:hover {
  background: rgba(191, 149, 63, 0.12);
  transform: translateX(5px);
}

.tech-logo {
  font-size: 2.5rem;
  flex-shrink: 0;
}

.tech-detail {
  flex: 1;
}

.tech-detail .tech-name {
  color: #f5f5f5;
  font-size: 1.1rem;
  margin-bottom: 0.3rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.tech-detail .tech-desc {
  color: #777;
  font-size: 0.9rem;
  margin-bottom: 0.8rem;
  line-height: 1.5;
}

.tech-features {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.feature-tag {
  padding: 0.3rem 0.6rem;
  background: rgba(191, 149, 63, 0.15);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 15px;
  color: #bf953f;
  font-size: 0.75rem;
}

.tech-stack-visualization {
  margin-top: 3rem;
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.25);
  border-radius: 1.5rem;
  padding: 2rem;
}

.visualization-title {
  font-size: 1.3rem;
  color: #bf953f;
  text-align: center;
  margin-bottom: 1.5rem;
  letter-spacing: 0.1em;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.feature-card {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1.5rem;
  padding: 2rem;
  transition: all 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-8px);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 0 15px 40px rgba(191, 149, 63, 0.1);
}

.feature-icon-wrapper {
  margin-bottom: 1rem;
}

.feature-icon {
  font-size: 3rem;
}

.feature-title {
  color: #f5f5f5;
  font-size: 1.2rem;
  margin-bottom: 0.8rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.feature-desc {
  color: #777;
  font-size: 0.95rem;
  line-height: 1.6;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.feature-technologies {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.tech-tag {
  padding: 0.3rem 0.8rem;
  background: rgba(139, 92, 246, 0.15);
  border: 1px solid rgba(139, 92, 246, 0.3);
  border-radius: 15px;
  color: #a78bfa;
  font-size: 0.8rem;
}

.modules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
}

.module-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.2rem;
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1rem;
  transition: all 0.3s ease;
}

.module-card:hover {
  background: rgba(191, 149, 63, 0.08);
  border-color: rgba(191, 149, 63, 0.3);
  transform: translateY(-3px);
}

.module-icon {
  font-size: 1.8rem;
}

.module-info {
  flex: 1;
}

.module-name {
  color: #f5f5f5;
  font-size: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.module-desc {
  color: #666;
  font-size: 0.85rem;
}

.data-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 2rem;
}

.data-card {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.25);
  border-radius: 1.5rem;
  padding: 2rem;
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
  height: 350px;
  border-radius: 1rem;
  overflow: hidden;
}

.team-card {
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.25);
  border-radius: 1.5rem;
  padding: 2rem;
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
  flex-wrap: wrap;
  gap: 1.5rem;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 1.2rem;
  padding: 1.2rem 1.5rem;
  background: rgba(191, 149, 63, 0.08);
  border-radius: 1rem;
  transition: all 0.3s ease;
  min-width: 280px;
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

.page-footer {
  position: relative;
  z-index: 1;
  padding: 4rem 2rem 3rem;
  text-align: center;
}

.footer-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2rem;
  max-width: 600px;
  margin: 0 auto 1.5rem;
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

.footer-copyright {
  color: #555;
  font-size: 0.85rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

@media (max-width: 768px) {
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

  .tech-items {
    grid-template-columns: 1fr;
  }

  .features-grid {
    grid-template-columns: 1fr;
  }

  .modules-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .data-cards {
    grid-template-columns: 1fr;
  }

  .arch-flow {
    flex-direction: column;
  }

  .flow-arrow {
    transform: rotate(90deg);
    margin: 0.5rem 0;
  }

  .contact-items {
    flex-direction: column;
  }

  .contact-item {
    min-width: auto;
  }
}
</style>
