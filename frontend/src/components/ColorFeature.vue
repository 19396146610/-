<!-- 色彩特点详情页面，展示特定时期的用色风格与象征意义 -->
<template>
  <div class="color-feature">
    <!-- 背景效果 -->
    <div class="page-background">
      <div class="bg-gradient" :style="getPeriodGradient()"></div>
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
      <div class="bg-grid"></div>
    </div>

    <!-- 头部区域 -->
    <div class="color-header">
      <button class="back-btn" @click="goBack">
        <span class="btn-icon">←</span>
        <span class="btn-text">返回详情</span>
      </button>
      
      <div class="header-content">
        <div class="period-badge">色彩特点</div>
        <h1 class="color-title font-art gold-gradient-text">{{ period }} - 色彩特点</h1>
        <div class="title-decoration">
          <span class="deco-line"></span>
          <span class="deco-icon">◆</span>
          <span class="deco-line"></span>
        </div>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="color-content">
      <!-- 用色风格 -->
      <div class="content-section">
        <div class="section-header">
          <div class="section-icon">🎨</div>
          <h2 class="section-title font-display">用色风格</h2>
          <div class="section-line"></div>
        </div>
        <div class="color-card">
          <div class="card-glow"></div>
          <h3 class="card-title">{{ getColorStyleTitle() }}</h3>
          <p class="card-text">{{ getColorStyleContent() }}</p>
          <div class="color-palette" v-if="getColorPalette().length > 0">
            <h4 class="palette-title">主要色彩</h4>
            <div class="palette-colors">
              <div 
                v-for="(color, index) in getColorPalette()" 
                :key="index" 
                class="color-item"
                :style="{ backgroundColor: color.color }"
                :title="color.name"
              >
                <span class="color-name">{{ color.name }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 色彩象征 -->
      <div class="content-section">
        <div class="section-header">
          <div class="section-icon">🌟</div>
          <h2 class="section-title font-display">色彩象征</h2>
          <div class="section-line"></div>
        </div>
        <div class="color-card">
          <div class="card-glow"></div>
          <h3 class="card-title">{{ getColorSymbolTitle() }}</h3>
          <p class="card-text">{{ getColorSymbolContent() }}</p>
        </div>
      </div>

      <!-- 色彩应用 -->
      <div class="content-section">
        <div class="section-header">
          <div class="section-icon">👔</div>
          <h2 class="section-title font-display">色彩应用</h2>
          <div class="section-line"></div>
        </div>
        <div class="color-card">
          <div class="card-glow"></div>
          <h3 class="card-title">{{ getColorApplicationTitle() }}</h3>
          <p class="card-text">{{ getColorApplicationContent() }}</p>
        </div>
      </div>
    </div>

    <!-- 底部导航 -->
    <div class="color-footer">
      <div class="footer-content">
        <div class="footer-line"></div>
        <p class="footer-text">{{ period }} · 色彩特点 · 华夏衣冠</p>
        <div class="footer-line"></div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ColorFeature',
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
    getColorStyleTitle() {
      const titles = {
        '原始社会时期': '自然色彩的利用',
        '夏商周时期': '礼制色彩体系',
        '春秋战国时期': '百家色彩争鸣',
        '秦汉时期': '尚黑与五行色彩',
        '魏晋南北朝时期': '淡雅自然色彩',
        '隋唐时期': '富丽堂皇色彩',
        '宋元时期': '简约素雅色彩',
        '明清时期': '等级分明色彩',
        '民国时期': '中西合璧色彩',
        '现代时期': '多元融合色彩'
      };
      return titles[this.period] || '用色风格';
    },
    getColorStyleContent() {
      const content = {
        '原始社会时期': '原始社会时期，先民们主要利用自然材料的原始色彩，如兽皮的棕色、树叶的绿色等。色彩简单朴素，主要用于区分不同部落和身份。',
        '夏商周时期': '夏商周时期，形成了严格的礼制色彩体系。根据《周礼》记载，不同等级的人使用不同的色彩，体现了严格的等级制度。',
        '春秋战国时期': '春秋战国时期，百家争鸣，色彩观念也呈现多元化。不同学派对色彩有不同的理解和应用，色彩的使用更加灵活多样。',
        '秦汉时期': '秦汉时期，尚黑成为主流色彩观念。根据五行学说，黑色代表水德，符合秦汉王朝的统治理念。同时，五行色彩（青、赤、黄、白、黑）得到广泛应用。',
        '魏晋南北朝时期': '魏晋南北朝时期，社会动荡，玄学兴起，色彩风格趋向淡雅自然。人们更加注重色彩的和谐与自然，追求简约而富有韵味的色彩搭配。',
        '隋唐时期': '隋唐时期，国力强盛，文化繁荣，色彩风格富丽堂皇。鲜艳的红色、黄色、绿色等成为主流，体现了盛唐的开放与自信。',
        '宋元时期': '宋元时期，程朱理学兴起，色彩风格趋向简约素雅。淡雅的青色、白色、灰色等成为主流，体现了文人雅士的审美情趣。',
        '明清时期': '明清时期，等级制度更加严格，色彩使用也有明确的规定。不同等级的官员穿着不同颜色的官服，体现了严格的等级差异。',
        '民国时期': '民国时期，西方文化传入，色彩风格呈现中西合璧的特点。传统色彩与西方色彩相互融合，形成了独特的时代风格。',
        '现代时期': '现代时期，色彩风格更加多元融合。传统色彩与现代色彩并存，不同文化的色彩观念相互影响，形成了丰富多样的色彩体系。'
      };
      return content[this.period] || '本时期的用色风格内容。';
    },
    getColorPalette() {
      const palettes = {
        '原始社会时期': [
          { name: '棕色', color: '#8B5A2B' },
          { name: '绿色', color: '#228B22' },
          { name: '黑色', color: '#000000' }
        ],
        '夏商周时期': [
          { name: '红色', color: '#CD5C5C' },
          { name: '黄色', color: '#DAA520' },
          { name: '青色', color: '#008080' }
        ],
        '春秋战国时期': [
          { name: '紫色', color: '#800080' },
          { name: '蓝色', color: '#0000FF' },
          { name: '绿色', color: '#008000' }
        ],
        '秦汉时期': [
          { name: '黑色', color: '#000000' },
          { name: '红色', color: '#DC143C' },
          { name: '黄色', color: '#FFD700' }
        ],
        '魏晋南北朝时期': [
          { name: '白色', color: '#FFFFFF' },
          { name: '青色', color: '#4682B4' },
          { name: '灰色', color: '#808080' }
        ],
        '隋唐时期': [
          { name: '红色', color: '#FF4500' },
          { name: '黄色', color: '#FFD700' },
          { name: '绿色', color: '#32CD32' }
        ],
        '宋元时期': [
          { name: '青色', color: '#4682B4' },
          { name: '白色', color: '#FFFFFF' },
          { name: '灰色', color: '#808080' }
        ],
        '明清时期': [
          { name: '红色', color: '#DC143C' },
          { name: '蓝色', color: '#1E90FF' },
          { name: '黄色', color: '#FFD700' }
        ],
        '民国时期': [
          { name: '蓝色', color: '#1E90FF' },
          { name: '灰色', color: '#808080' },
          { name: '黑色', color: '#000000' }
        ],
        '现代时期': [
          { name: '红色', color: '#DC143C' },
          { name: '蓝色', color: '#1E90FF' },
          { name: '绿色', color: '#32CD32' }
        ]
      };
      return palettes[this.period] || [];
    },
    getColorSymbolTitle() {
      const titles = {
        '原始社会时期': '自然崇拜的色彩象征',
        '夏商周时期': '礼制等级的色彩象征',
        '春秋战国时期': '哲学思想的色彩象征',
        '秦汉时期': '五行学说的色彩象征',
        '魏晋南北朝时期': '玄学思想的色彩象征',
        '隋唐时期': '繁荣开放的色彩象征',
        '宋元时期': '理学思想的色彩象征',
        '明清时期': '等级制度的色彩象征',
        '民国时期': '新旧交替的色彩象征',
        '现代时期': '多元文化的色彩象征'
      };
      return titles[this.period] || '色彩象征';
    },
    getColorSymbolContent() {
      const content = {
        '原始社会时期': '原始社会时期，色彩象征着对自然的崇拜。不同的色彩代表不同的自然现象和神灵，如红色象征太阳和火，绿色象征生命和自然。',
        '夏商周时期': '夏商周时期，色彩象征着严格的等级制度。天子使用黄色，诸侯使用红色，大夫使用青色，士使用黑色，体现了严格的等级差异。',
        '春秋战国时期': '春秋战国时期，色彩象征着不同的哲学思想。儒家崇尚红色，代表仁爱；道家崇尚黑色，代表自然；墨家崇尚青色，代表节俭。',
        '秦汉时期': '秦汉时期，色彩象征着五行学说。根据五行相生相克的理论，不同的色彩代表不同的方位和元素，如东方为青色，南方为红色，中央为黄色，西方为白色，北方为黑色。',
        '魏晋南北朝时期': '魏晋南北朝时期，色彩象征着玄学思想。人们崇尚自然和简约，色彩也趋向淡雅，象征着对自由和自然的追求。',
        '隋唐时期': '隋唐时期，色彩象征着繁荣和开放。鲜艳的色彩代表着盛唐的国力强盛和文化繁荣，体现了开放包容的时代精神。',
        '宋元时期': '宋元时期，色彩象征着理学思想。淡雅的色彩代表着文人雅士的清高和内敛，体现了理学强调的道德修养。',
        '明清时期': '明清时期，色彩象征着严格的等级制度。不同等级的官员穿着不同颜色的官服，如一品官员穿红色，二品官员穿青色，体现了严格的等级差异。',
        '民国时期': '民国时期，色彩象征着新旧交替。传统色彩与西方色彩并存，体现了社会转型期的特点。',
        '现代时期': '现代时期，色彩象征着多元文化。不同文化的色彩观念相互融合，体现了现代社会的多样性和包容性。'
      };
      return content[this.period] || '本时期的色彩象征内容。';
    },
    getColorApplicationTitle() {
      const titles = {
        '原始社会时期': '实用为主的色彩应用',
        '夏商周时期': '礼制规范的色彩应用',
        '春秋战国时期': '多元文化的色彩应用',
        '秦汉时期': '五行思想的色彩应用',
        '魏晋南北朝时期': '文人雅士的色彩应用',
        '隋唐时期': '宫廷贵族的色彩应用',
        '宋元时期': '文人画的色彩应用',
        '明清时期': '官服制度的色彩应用',
        '民国时期': '中西合璧的色彩应用',
        '现代时期': '时尚潮流的色彩应用'
      };
      return titles[this.period] || '色彩应用';
    },
    getColorApplicationContent() {
      const content = {
        '原始社会时期': '原始社会时期，色彩应用主要以实用为主。人们使用自然材料的原始色彩，如兽皮的棕色、树叶的绿色等，主要用于保暖和保护。',
        '夏商周时期': '夏商周时期，色彩应用受到礼制的严格规范。不同等级的人使用不同的色彩，如天子使用黄色，诸侯使用红色，体现了严格的等级制度。',
        '春秋战国时期': '春秋战国时期，色彩应用呈现多元化。不同学派和地区有不同的色彩偏好，色彩的使用更加灵活多样。',
        '秦汉时期': '秦汉时期，色彩应用受到五行思想的影响。根据五行学说，不同的色彩代表不同的方位和元素，色彩的使用更加系统化。',
        '魏晋南北朝时期': '魏晋南北朝时期，色彩应用受到文人雅士的影响。人们更加注重色彩的和谐与自然，追求简约而富有韵味的色彩搭配。',
        '隋唐时期': '隋唐时期，色彩应用主要体现在宫廷贵族的服饰上。鲜艳的红色、黄色、绿色等成为主流，体现了盛唐的繁荣与开放。',
        '宋元时期': '宋元时期，色彩应用主要体现在文人画中。淡雅的青色、白色、灰色等成为主流，体现了文人雅士的审美情趣。',
        '明清时期': '明清时期，色彩应用受到官服制度的严格规范。不同等级的官员穿着不同颜色的官服，如一品官员穿红色，二品官员穿青色，体现了严格的等级差异。',
        '民国时期': '民国时期，色彩应用呈现中西合璧的特点。传统色彩与西方色彩相互融合，形成了独特的时代风格。',
        '现代时期': '现代时期，色彩应用受到时尚潮流的影响。不同的时尚风格有不同的色彩偏好，色彩的使用更加多样化。'
      };
      return content[this.period] || '本时期的色彩应用内容。';
    }
  }
};
</script>

<style scoped>
.color-feature {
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
.color-header {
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

.color-title {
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
.color-content {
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

/* 色彩卡片 */
.color-card {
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
  margin-bottom: 2rem;
}

/* 色彩调色板 */
.color-palette {
  margin-top: 2rem;
}

.palette-title {
  font-size: 1.1rem;
  color: #f5f5f5;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.palette-colors {
  display: flex;
  gap: 1.5rem;
  flex-wrap: wrap;
}

.color-item {
  width: 100px;
  height: 100px;
  border-radius: 12px;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding: 0.5rem;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
  transition: transform 0.3s ease;
  cursor: pointer;
}

.color-item:hover {
  transform: translateY(-5px) scale(1.05);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.4);
}

.color-name {
  color: #fff;
  font-size: 0.9rem;
  font-weight: bold;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

/* 底部导航 */
.color-footer {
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
  .color-feature {
    padding: 1rem;
  }
  
  .color-header {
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
  
  .color-card {
    padding: 1.5rem;
  }
  
  .card-text {
    font-size: 1rem;
  }
  
  .palette-colors {
    justify-content: center;
  }
  
  .color-item {
    width: 80px;
    height: 80px;
  }
}
</style>