<!-- 材质工艺详情页面，展示特定时期的面料与制作技艺 -->
<template>
  <div class="material-craft">
    <!-- 背景效果 -->
    <div class="page-background">
      <div class="bg-gradient" :style="getPeriodGradient()"></div>
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
      <div class="bg-grid"></div>
    </div>

    <!-- 头部区域 -->
    <div class="craft-header">
      <button class="back-btn" @click="goBack">
        <span class="btn-icon">←</span>
        <span class="btn-text">返回详情</span>
      </button>
      
      <div class="header-content">
        <div class="period-badge">材质工艺</div>
        <h1 class="craft-title font-art gold-gradient-text">{{ period }} - 材质工艺</h1>
        <div class="title-decoration">
          <span class="deco-line"></span>
          <span class="deco-icon">◆</span>
          <span class="deco-line"></span>
        </div>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="craft-content">
      <!-- 面料介绍 -->
      <div class="content-section">
        <div class="section-header">
          <div class="section-icon">🧵</div>
          <h2 class="section-title font-display">面料介绍</h2>
          <div class="section-line"></div>
        </div>
        <div class="craft-card">
          <div class="card-glow"></div>
          <h3 class="card-title">{{ getMaterialTitle() }}</h3>
          <p class="card-text">{{ getMaterialContent() }}</p>
        </div>
      </div>

      <!-- 制作技艺 -->
      <div class="content-section">
        <div class="section-header">
          <div class="section-icon">✂️</div>
          <h2 class="section-title font-display">制作技艺</h2>
          <div class="section-line"></div>
        </div>
        <div class="craft-card">
          <div class="card-glow"></div>
          <h3 class="card-title">{{ getCraftTitle() }}</h3>
          <p class="card-text">{{ getCraftContent() }}</p>
        </div>
      </div>

      <!-- 技术特点 -->
      <div class="content-section">
        <div class="section-header">
          <div class="section-icon">⚙️</div>
          <h2 class="section-title font-display">技术特点</h2>
          <div class="section-line"></div>
        </div>
        <div class="craft-card">
          <div class="card-glow"></div>
          <h3 class="card-title">{{ getTechniqueTitle() }}</h3>
          <p class="card-text">{{ getTechniqueContent() }}</p>
        </div>
      </div>
    </div>

    <!-- 底部导航 -->
    <div class="craft-footer">
      <div class="footer-content">
        <div class="footer-line"></div>
        <p class="footer-text">{{ period }} · 材质工艺 · 华夏衣冠</p>
        <div class="footer-line"></div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MaterialCraft',
  data() {
    return {
      period: ''
    };
  },
  mounted() {
    // 获取路由参数
    this.period = this.$route.query.period || '';
  },
  methods: {
    goBack() {
      this.$router.back();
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
        '民国时期': 'radial-gradient(ellipse at 0% 0%, rgba(100, 149, 63, 0.15) 0%, transparent 50%)',
        '现代时期': 'radial-gradient(ellipse at 0% 0%, rgba(50, 205, 50, 0.15) 0%, transparent 50%)'
      };
      return {
        background: `${gradients[this.period] || gradients['夏商周时期']}, radial-gradient(ellipse at 100% 100%, rgba(179, 135, 40, 0.1) 0%, transparent 50%), radial-gradient(ellipse at 50% 50%, rgba(20, 20, 30, 0.8) 0%, #0a0a0c 70%), linear-gradient(180deg, #0d0d10 0%, #0a0a0c 50%, #0d0d10 100%)`
      };
    },
    getMaterialTitle() {
      const titles = {
        '原始社会时期': '自然材质的利用',
        '夏商周时期': '丝绸的起源与发展',
        '春秋战国时期': '丝麻锦绣的繁荣',
        '秦汉时期': '丝棉麻布的普及',
        '魏晋南北朝时期': '丝毛麻棉的融合',
        '隋唐时期': '丝绸锦缎的鼎盛',
        '宋元时期': '棉麻丝绸的革新',
        '明清时期': '绸缎锦罗的精致',
        '民国时期': '呢绒绸缎的中西合璧',
        '现代时期': '各种面料的创新应用'
      };
      return titles[this.period] || '面料介绍';
    },
    getMaterialContent() {
      const content = {
        '原始社会时期': '原始社会时期，先民们主要利用自然材质制作服饰。他们使用兽皮、树叶、树皮等天然材料，通过简单的拼接和缝制技术，制作出最原始的服装。这些材质虽然简单，但却为人类服饰的发展奠定了基础。',
        '夏商周时期': '夏商周时期，丝绸开始出现并得到发展。养蚕缫丝技术的发明，使得丝绸成为贵族阶层的专属面料。同时，麻和葛等植物纤维也被广泛使用，成为普通民众的主要服装材料。',
        '春秋战国时期': '春秋战国时期，丝织技术得到了显著提高，锦绣成为重要的服装面料。这一时期的丝绸品种丰富，色彩绚丽，反映了当时纺织技术的高超水平。',
        '秦汉时期': '秦汉时期，丝棉麻布成为主要的服装材料。丝绸之路的开通，使得中国的丝绸远销海外，同时也引进了一些外来的纺织技术和面料。',
        '魏晋南北朝时期': '魏晋南北朝时期，由于民族融合，丝毛麻棉等多种材质得到了广泛应用。这一时期的服饰材质更加多样化，反映了不同民族文化的交流与融合。',
        '隋唐时期': '隋唐时期是丝绸锦缎的鼎盛时期。这一时期的丝绸品种繁多，质地精美，色彩艳丽，体现了盛唐的繁荣与开放。',
        '宋元时期': '宋元时期，棉花的种植和棉纺织技术得到了推广，棉麻丝绸成为主要的服装材料。这一时期的纺织技术更加成熟，面料质量得到了显著提高。',
        '明清时期': '明清时期，绸缎锦罗等高级面料得到了进一步发展。这一时期的面料制作工艺更加精致，图案更加复杂，体现了中国传统纺织技术的巅峰水平。',
        '民国时期': '民国时期，随着西方文化的传入，呢绒、绸缎等面料得到了广泛应用。中西合璧的面料风格成为这一时期的特色。',
        '现代时期': '现代时期，各种新型面料不断涌现，传统面料与现代面料并存。科技的发展使得面料的性能更加多样化，满足了不同场合的需求。'
      };
      return content[this.period] || '本时期的面料介绍内容。';
    },
    getCraftTitle() {
      const titles = {
        '原始社会时期': '简单的缝制技术',
        '夏商周时期': '冕服制作工艺',
        '春秋战国时期': '深衣制作技艺',
        '秦汉时期': '袍服制作技术',
        '魏晋南北朝时期': '宽袖服饰制作',
        '隋唐时期': '襦裙制作工艺',
        '宋元时期': '背子袄裙制作',
        '明清时期': '旗袍马褂制作',
        '民国时期': '中西合璧制作',
        '现代时期': '现代汉服制作'
      };
      return titles[this.period] || '制作技艺';
    },
    getCraftContent() {
      const content = {
        '原始社会时期': '原始社会时期的制作技艺非常简单，主要是通过简单的缝制和拼接技术，将兽皮、树叶等材料制作成服装。这一时期的制作工具也非常简陋，主要是骨针、石针等。',
        '夏商周时期': '夏商周时期，冕服制作工艺已经相当复杂。冕服的制作需要经过多道工序，包括裁剪、缝制、刺绣等。这一时期的制作工艺体现了严格的等级制度。',
        '春秋战国时期': '春秋战国时期，深衣制作技艺得到了发展。深衣的制作需要精确的裁剪和缝制技术，体现了当时服饰制作的高超水平。',
        '秦汉时期': '秦汉时期，袍服成为主流服装，制作技术也更加成熟。袍服的制作需要考虑到穿着的舒适性和美观性，体现了当时服饰制作的进步。',
        '魏晋南北朝时期': '魏晋南北朝时期，宽袖服饰成为时尚，制作工艺也更加注重细节。这一时期的服饰制作体现了飘逸洒脱的风格特点。',
        '隋唐时期': '隋唐时期，襦裙制作工艺达到了很高的水平。襦裙的制作需要考虑到面料的选择、裁剪的精度和缝制的质量，体现了当时服饰制作的繁荣。',
        '宋元时期': '宋元时期，背子袄裙成为主要服装，制作工艺更加注重实用性。这一时期的服饰制作体现了简约素雅的风格特点。',
        '明清时期': '明清时期，旗袍马褂成为代表服装，制作工艺更加精致。这一时期的服饰制作体现了等级制度的严格和工艺的精湛。',
        '民国时期': '民国时期，中西合璧的制作工艺成为特色。这一时期的服饰制作既保留了传统工艺，又吸收了西方的制作技术。',
        '现代时期': '现代时期，现代汉服制作工艺得到了复兴和发展。这一时期的服饰制作既保留了传统工艺，又融入了现代技术，体现了传统与现代的结合。'
      };
      return content[this.period] || '本时期的制作技艺内容。';
    },
    getTechniqueTitle() {
      const titles = {
        '原始社会时期': '自然材质加工技术',
        '夏商周时期': '养蚕缫丝技术',
        '春秋战国时期': '丝织印染技术',
        '秦汉时期': '纺织技术的发展',
        '魏晋南北朝时期': '民族工艺的融合',
        '隋唐时期': '丝绸加工技术',
        '宋元时期': '棉纺织技术',
        '明清时期': '刺绣编织技术',
        '民国时期': '现代制作技术',
        '现代时期': '科技与传统结合'
      };
      return titles[this.period] || '技术特点';
    },
    getTechniqueContent() {
      const content = {
        '原始社会时期': '原始社会时期，技术特点主要体现在对自然材质的简单加工和利用上。先民们通过简单的工具和技术，将兽皮、树叶等材料制作成服装，满足基本的保暖和保护需求。',
        '夏商周时期': '夏商周时期，技术特点主要体现在养蚕缫丝技术的发明和应用上。这一技术的发明，使得丝绸成为重要的服装材料，推动了中国纺织业的发展。',
        '春秋战国时期': '春秋战国时期，技术特点主要体现在丝织印染技术的进步上。这一时期的丝织品色彩绚丽，图案精美，反映了当时纺织技术的高超水平。',
        '秦汉时期': '秦汉时期，技术特点主要体现在纺织技术的发展上。丝绸之路的开通，促进了中外纺织技术的交流，推动了中国纺织业的进一步发展。',
        '魏晋南北朝时期': '魏晋南北朝时期，技术特点主要体现在民族工艺的融合上。不同民族的纺织技术相互交流和融合，使得这一时期的纺织技术更加多样化。',
        '隋唐时期': '隋唐时期，技术特点主要体现在丝绸加工技术的精湛上。这一时期的丝绸品种繁多，质地精美，反映了当时丝绸加工技术的高超水平。',
        '宋元时期': '宋元时期，技术特点主要体现在棉纺织技术的推广上。棉花的种植和棉纺织技术的推广，使得棉布成为普通民众的主要服装材料。',
        '明清时期': '明清时期，技术特点主要体现在刺绣编织技术的精湛上。这一时期的刺绣图案精美，编织工艺复杂，体现了中国传统纺织技术的巅峰水平。',
        '民国时期': '民国时期，技术特点主要体现在现代制作技术的引进和应用上。西方的制作技术和设备的引进，推动了中国服装制作技术的现代化。',
        '现代时期': '现代时期，技术特点主要体现在科技与传统的结合上。现代科技的应用，使得传统纺织技术得到了新的发展，同时也创造了许多新型面料。'
      };
      return content[this.period] || '本时期的技术特点内容。';
    }
  }
};
</script>

<style scoped>
.material-craft {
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
.craft-header {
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

.craft-title {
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

/* 内容区域 */
.craft-content {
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

/* 工艺卡片 */
.craft-card {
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

.card-title {
  font-size: 1.3rem;
  color: #bf953f;
  margin-bottom: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.card-text {
  color: #aaa;
  font-size: 1.1rem;
  line-height: 2;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

/* 底部导航 */
.craft-footer {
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
  .material-craft {
    padding: 1rem;
  }
  
  .craft-header {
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
  
  .craft-card {
    padding: 1.5rem;
  }
  
  .card-text {
    font-size: 1rem;
  }
}
</style>