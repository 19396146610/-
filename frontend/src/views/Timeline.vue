<template>
  <div class="timeline">
    <div class="timeline-container">
      <div class="timeline-header">
        <h1 class="font-art gold-gradient-text">华裳千年</h1>
        <p class="subtitle">中国传统服饰演变时间轴</p>
      </div>

      <div class="timeline-wrapper">
        <div 
          v-for="(item, index) in timelineItems" 
          :key="item.id"
          class="timeline-item"
          :class="{ 'even': index % 2 === 0, 'odd': index % 2 !== 0 }"
        >
          <div class="timeline-dot"></div>
          
          <!-- 左侧内容：偶数索引显示卡片，奇数索引显示图表 -->
          <div class="timeline-left" v-if="index % 2 === 0">
            <div class="timeline-content card">
              <div class="timeline-period">{{ item.period }}</div>
              <h3 class="timeline-title font-display">{{ item.title }}</h3>
              <p class="timeline-desc">{{ item.description }}</p>
              <div class="timeline-features">
                <span v-for="(feature, i) in item.features" :key="i" class="feature-tag">
                  {{ feature }}
                </span>
              </div>
              <div class="timeline-footer">
                <span class="timeline-year">{{ item.years }}</span>
                <router-link v-if="item.link" :to="item.link" class="btn-outline explore-btn">
                  探索更多
                </router-link>
              </div>
            </div>
          </div>
          <div class="timeline-left chart-container" v-else>
            <div class="chart-wrapper">
              <div class="chart-title">{{ item.period }} - 服饰数据</div>
              <div :ref="el => setChartRef(el, item.id)" class="chart-box"></div>
            </div>
          </div>
          
          <!-- 右侧内容：偶数索引显示图表，奇数索引显示卡片 -->
          <div class="timeline-right chart-container" v-if="index % 2 === 0">
            <div class="chart-wrapper">
              <div class="chart-title">{{ item.period }} - 服饰数据</div>
              <div :ref="el => setChartRef(el, item.id)" class="chart-box"></div>
            </div>
          </div>
          <div class="timeline-right" v-else>
            <div class="timeline-content card">
              <div class="timeline-period">{{ item.period }}</div>
              <h3 class="timeline-title font-display">{{ item.title }}</h3>
              <p class="timeline-desc">{{ item.description }}</p>
              <div class="timeline-features">
                <span v-for="(feature, i) in item.features" :key="i" class="feature-tag">
                  {{ feature }}
                </span>
              </div>
              <div class="timeline-footer">
                <span class="timeline-year">{{ item.years }}</span>
                <router-link v-if="item.link" :to="item.link" class="btn-outline explore-btn">
                  探索更多
                </router-link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'Timeline',
  data() {
    return {
      chartInstances: {},
      chartRefs: {},
      timelineItems: [
        {
          id: 1,
          period: '原始社会',
          title: '服饰的起源',
          description: '从树叶、兽皮到简单的纺织物，中国服饰开始萌芽。人们用服饰遮体御寒，同时也开始注重装饰功能。',
          features: ['兽皮', '树叶', '骨针', '简单纺织'],
          years: '约前21世纪以前',
          link: '/period/1',
          chartData: {
            categories: ['款式数量', '材质种类', '装饰元素', '工艺水平'],
            values: [15, 8, 5, 10]
          }
        },
        {
          id: 2,
          period: '夏商周',
          title: '冕服制度确立',
          description: '西周时期确立了完整的冕服制度，服饰成为等级制度的重要体现。上衣下裳的基本形制形成。',
          features: ['冕服', '上衣下裳', '章纹', '等级制度'],
          years: '约前21世纪-前221年',
          link: '/period/2',
          chartData: {
            categories: ['款式数量', '材质种类', '装饰元素', '工艺水平'],
            values: [35, 20, 25, 40]
          }
        },
        {
          id: 3,
          period: '春秋战国',
          title: '深衣的流行',
          description: '深衣成为这一时期的代表性服饰，上衣下裳相连，体现了"天人合一"的哲学思想。胡服骑射推动了服饰变革。',
          features: ['深衣', '胡服', '丝织', '佩玉'],
          years: '前770年-前221年',
          link: '/period/3',
          chartData: {
            categories: ['款式数量', '材质种类', '装饰元素', '工艺水平'],
            values: [55, 35, 45, 60]
          }
        },
        {
          id: 4,
          period: '秦汉',
          title: '汉服大一统',
          description: '秦汉时期服饰风格趋于统一，袍服成为主要服饰。丝绸之路的开通促进了东西方服饰文化交流。',
          features: ['袍服', '丝绸之路', '丝绸', '冠冕'],
          years: '前221年-220年',
          link: '/period/4',
          chartData: {
            categories: ['款式数量', '材质种类', '装饰元素', '工艺水平'],
            values: [75, 50, 60, 80]
          }
        },
        {
          id: 5,
          period: '魏晋南北朝',
          title: '宽衣博带',
          description: '魏晋名士崇尚玄学，服饰追求宽松飘逸。民族大融合使得服饰风格多样，胡汉服饰相互影响。',
          features: ['宽衫', '大袖', '漆纱笼冠', '民族融合'],
          years: '220年-589年',
          link: '/period/5',
          chartData: {
            categories: ['款式数量', '材质种类', '装饰元素', '工艺水平'],
            values: [85, 55, 70, 75]
          }
        },
        {
          id: 6,
          period: '隋唐',
          title: '华丽开放',
          description: '唐朝是中国服饰的黄金时代，服饰华丽开放，色彩鲜艳。女性服饰领口低，裙腰高，展现盛唐气象。',
          features: ['襦裙', '半臂', '披帛', '胡服'],
          years: '581年-907年',
          link: '/period/6',
          chartData: {
            categories: ['款式数量', '材质种类', '装饰元素', '工艺水平'],
            values: [100, 80, 95, 95]
          }
        },
        {
          id: 7,
          period: '宋元',
          title: '简约儒雅',
          description: '宋代服饰趋于简约素雅，程朱理学影响下服饰变得拘谨。元代服饰融合了蒙古族特色。',
          features: ['背子', '襕衫', '质孙服', '青花瓷'],
          years: '960年-1368年',
          link: '/period/7',
          chartData: {
            categories: ['款式数量', '材质种类', '装饰元素', '工艺水平'],
            values: [80, 70, 75, 90]
          }
        },
        {
          id: 8,
          period: '明清',
          title: '服饰巅峰',
          description: '明代恢复汉服传统，服饰工艺精湛。清代满族服饰成为主流，旗袍、马褂等成为标志性服饰。',
          features: ['补服', '旗装', '马褂', '蟒袍'],
          years: '1368年-1912年',
          link: '/period/8',
          chartData: {
            categories: ['款式数量', '材质种类', '装饰元素', '工艺水平'],
            values: [95, 85, 90, 100]
          }
        },
        {
          id: 9,
          period: '民国',
          title: '中西合璧',
          description: '民国时期服饰发生重大变革，中山装、改良旗袍成为时代象征。中西服饰文化开始融合。',
          features: ['中山装', '改良旗袍', '西装', '新文化运动'],
          years: '1912年-1949年',
          link: '/period/9',
          chartData: {
            categories: ['传统服饰', '西式服饰', '改良服饰', '工艺水平'],
            values: [40, 60, 80, 70]
          }
        },
        {
          id: 10,
          period: '现代',
          title: '多元发展',
          description: '现代中国服饰多元化发展，传统服饰复兴，汉服运动兴起，同时也吸收国际时尚元素。',
          features: ['汉服复兴', '时尚多元', '国潮', '非遗传承'],
          years: '1949年至今',
          link: '/period/10',
          chartData: {
            categories: ['传统复兴', '现代时尚', '国际影响', '创新设计'],
            values: [85, 95, 90, 88]
          }
        }
      ]
    };
  },
  mounted() {
    this.$nextTick(() => {
      this.initCharts();
    });
    window.addEventListener('resize', this.handleResize);
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize);
    // 销毁所有图表实例
    Object.values(this.chartInstances).forEach(chart => {
      if (chart) chart.dispose();
    });
  },
  methods: {
    setChartRef(el, id) {
      if (el) {
        this.chartRefs[id] = el;
      }
    },
    initCharts() {
      this.timelineItems.forEach(item => {
        const chartDom = this.chartRefs[item.id];
        if (chartDom) {
          const chart = echarts.init(chartDom);
          const option = this.getChartOption(item);
          chart.setOption(option);
          this.chartInstances[item.id] = chart;
        }
      });
    },
    getChartOption(item) {
      const goldColor = '#bf953f';
      const data = item.chartData;
      
      // 根据时期ID选择不同的图表类型
      const chartTypes = ['bar', 'line', 'pie', 'radar'];
      const chartType = chartTypes[(item.id - 1) % 4];
      
      switch (chartType) {
        case 'bar':
          return {
            backgroundColor: 'transparent',
            tooltip: {
              trigger: 'axis',
              backgroundColor: 'rgba(18, 18, 24, 0.95)',
              borderColor: goldColor,
              textStyle: { color: '#f5f5f5', fontSize: 11 }
            },
            grid: { left: '12%', right: '8%', top: '12%', bottom: '18%', containLabel: true },
            xAxis: {
              type: 'category',
              data: data.categories,
              axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } },
              axisLabel: { 
                color: '#aaa', 
                fontSize: 9,
                rotate: 15,
                interval: 0
              }
            },
            yAxis: {
              type: 'value',
              max: 100,
              axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } },
              axisLabel: { color: '#aaa', fontSize: 9 },
              splitLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.1)' } }
            },
            series: [{
              type: 'bar',
              data: data.values,
              itemStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: '#bf953f' },
                  { offset: 1, color: '#b38728' }
                ]),
                borderRadius: [3, 3, 0, 0]
              },
              barWidth: '45%'
            }]
          };
          
        case 'line':
          return {
            backgroundColor: 'transparent',
            tooltip: {
              trigger: 'axis',
              backgroundColor: 'rgba(18, 18, 24, 0.95)',
              borderColor: goldColor,
              textStyle: { color: '#f5f5f5', fontSize: 11 }
            },
            grid: { left: '12%', right: '8%', top: '12%', bottom: '18%', containLabel: true },
            xAxis: {
              type: 'category',
              data: data.categories,
              axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } },
              axisLabel: { 
                color: '#aaa', 
                fontSize: 9,
                rotate: 15,
                interval: 0
              }
            },
            yAxis: {
              type: 'value',
              max: 100,
              axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } },
              axisLabel: { color: '#aaa', fontSize: 9 },
              splitLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.1)' } }
            },
            series: [{
              type: 'line',
              data: data.values,
              smooth: true,
              lineStyle: { color: '#bf953f', width: 2 },
              areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: 'rgba(191, 149, 63, 0.3)' },
                  { offset: 1, color: 'rgba(191, 149, 63, 0.05)' }
                ])
              },
              itemStyle: { color: '#bf953f' },
              symbol: 'circle',
              symbolSize: 5
            }]
          };
          
        case 'pie':
          const pieData = data.categories.map((cat, i) => ({
            name: cat,
            value: data.values[i]
          }));
          return {
            backgroundColor: 'transparent',
            tooltip: {
              trigger: 'item',
              backgroundColor: 'rgba(18, 18, 24, 0.95)',
              borderColor: goldColor,
              textStyle: { color: '#f5f5f5', fontSize: 12 },
              formatter: '{b}: {c}'
            },
            series: [{
              type: 'pie',
              radius: ['40%', '70%'],
              center: ['50%', '55%'],
              data: pieData,
              itemStyle: {
                borderRadius: 4,
                borderColor: '#121218',
                borderWidth: 1
              },
              label: {
                show: true,
                color: '#aaa',
                fontSize: 9,
                formatter: '{b}\n{c}'
              },
              color: ['#bf953f', '#d4af37', '#daa520', '#b38728']
            }]
          };
          
        case 'radar':
          const indicators = data.categories.map(cat => ({ name: cat, max: 100 }));
          return {
            backgroundColor: 'transparent',
            tooltip: {
              backgroundColor: 'rgba(18, 18, 24, 0.95)',
              borderColor: goldColor,
              textStyle: { color: '#f5f5f5', fontSize: 12 }
            },
            radar: {
              indicator: indicators,
              center: ['50%', '55%'],
              radius: '60%',
              axisName: {
                color: '#bf953f',
                fontSize: 9
              },
              splitArea: {
                areaStyle: {
                  color: ['rgba(191, 149, 63, 0.05)', 'rgba(191, 149, 63, 0.1)']
                }
              },
              axisLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.3)' } },
              splitLine: { lineStyle: { color: 'rgba(191, 149, 63, 0.2)' } }
            },
            series: [{
              type: 'radar',
              data: [{
                value: data.values,
                name: item.period,
                lineStyle: { color: '#bf953f', width: 2 },
                areaStyle: { color: 'rgba(191, 149, 63, 0.2)' },
                itemStyle: { color: '#bf953f' }
              }]
            }]
          };
          
        default:
          return {};
      }
    },
    handleResize() {
      Object.values(this.chartInstances).forEach(chart => {
        if (chart) chart.resize();
      });
    }
  }
};
</script>

<style scoped>
.timeline {
  min-height: 100vh;
  padding: 4rem 2rem;
  position: relative;
}

.timeline-container {
  max-width: 1200px;
  margin: 0 auto;
}

.timeline-header {
  text-align: center;
  margin-bottom: 4rem;
}

.timeline-header h1 {
  font-size: 3rem;
  margin-bottom: 1rem;
  letter-spacing: 0.2em;
}

.subtitle {
  color: var(--muted);
  font-size: 1.2rem;
  letter-spacing: 0.1em;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* Timeline Wrapper */
.timeline-wrapper {
  position: relative;
  padding: 2rem 0;
}

.timeline-wrapper::before {
  content: '';
  position: absolute;
  left: 50%;
  top: 0;
  bottom: 0;
  width: 3px;
  background: linear-gradient(180deg, 
    transparent 0%, 
    #bf953f 10%, 
    #bf953f 90%, 
    transparent 100%
  );
  transform: translateX(-50%);
}

/* Timeline Item - 统一尺寸设计 */
.timeline-item {
  display: flex;
  justify-content: space-between;
  align-items: stretch;
  position: relative;
  margin-bottom: 3rem;
  min-height: 320px;
}

.timeline-left,
.timeline-right {
  width: calc(50% - 30px);
  display: flex;
  align-items: stretch;
}

.timeline-left {
  justify-content: flex-end;
  padding-right: 30px;
}

.timeline-right {
  justify-content: flex-start;
  padding-left: 30px;
}

.timeline-dot {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 24px;
  height: 24px;
  background: linear-gradient(135deg, #bf953f, #fcf6ba);
  border-radius: 50%;
  transform: translate(-50%, -50%);
  z-index: 10;
  box-shadow: 0 0 25px rgba(191, 149, 63, 0.6);
  animation: pulse 2s ease-in-out infinite;
  border: 3px solid #121218;
}

/* 统一卡片和图表容器的样式 */
.timeline-content,
.chart-wrapper {
  width: 100%;
  max-width: 480px;
  min-height: 280px;
  background: linear-gradient(145deg, rgba(18, 18, 24, 0.95), rgba(12, 12, 16, 0.98));
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1rem;
  padding: 1.5rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  display: flex;
  flex-direction: column;
}

.timeline-content:hover,
.chart-wrapper:hover {
  transform: translateY(-5px);
  box-shadow: 
    0 20px 40px rgba(0, 0, 0, 0.4),
    0 0 30px rgba(191, 149, 63, 0.15);
  border-color: rgba(191, 149, 63, 0.4);
}

/* 图表标题 */
.chart-title {
  font-size: 1rem;
  color: #bf953f;
  font-family: 'ZCOOL XiaoWei', serif;
  text-align: center;
  margin-bottom: 0.8rem;
  letter-spacing: 0.05em;
  flex-shrink: 0;
}

/* 图表盒子 */
.chart-box {
  flex: 1;
  width: 100%;
  min-height: 200px;
}

.timeline-content:hover {
  transform: translateY(-10px);
  box-shadow: 
    0 30px 60px rgba(0, 0, 0, 0.4),
    0 0 40px rgba(191, 149, 63, 0.15);
}

.timeline-period {
  display: inline-block;
  font-size: 0.85rem;
  color: #bf953f;
  padding: 0.3rem 1rem;
  background: rgba(191, 149, 63, 0.1);
  border-radius: 1rem;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.timeline-title {
  font-size: 1.5rem;
  color: var(--fg);
  margin-bottom: 1rem;
}

.timeline-desc {
  color: var(--muted);
  line-height: 1.8;
  margin-bottom: 1.5rem;
  font-size: 0.95rem;
}

.timeline-features {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.feature-tag {
  font-size: 0.8rem;
  color: #888;
  padding: 0.25rem 0.75rem;
  background: rgba(30, 30, 40, 0.6);
  border: 1px solid var(--border);
  border-radius: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.timeline-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 1rem;
  border-top: 1px solid var(--border);
}

.timeline-year {
  font-size: 0.9rem;
  color: var(--muted);
  font-family: 'ZCOOL XiaoWei', serif;
}

.explore-btn {
  padding: 0.5rem 1.25rem;
  font-size: 0.9rem;
}

/* Responsive Design */
@media (max-width: 968px) {
  .timeline-wrapper::before {
    left: 30px;
  }

  .timeline-item {
    flex-direction: column;
    align-items: flex-start;
    padding-left: 80px;
    padding-right: 0;
    min-height: auto;
    margin-bottom: 2rem;
  }

  .timeline-left,
  .timeline-right {
    width: 100%;
    padding: 0;
    margin-bottom: 1rem;
    justify-content: flex-start;
  }

  .timeline-left {
    order: 1;
  }

  .timeline-right {
    order: 2;
  }

  .timeline-dot {
    left: 30px;
    top: 50%;
  }

  .timeline-content,
  .chart-wrapper {
    width: 100%;
    max-width: none;
    min-height: auto;
  }

  .chart-box {
    min-height: 180px;
  }
}

@media (max-width: 768px) {
  .timeline {
    padding: 2rem 1rem;
  }

  .timeline-header h1 {
    font-size: 2rem;
  }

  .timeline-content {
    padding: 1.5rem;
  }

  .timeline-footer {
    flex-direction: column;
    gap: 1rem;
    align-items: flex-start;
  }

  .explore-btn {
    width: 100%;
    text-align: center;
  }
}
</style>
