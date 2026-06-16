<template>
  <div class="share-button-container">
    <button class="share-button" @click="toggleSharePanel">
      <span class="share-icon">分享</span>
    </button>
    
    <div v-if="sharePanelVisible" class="share-panel">
      <div class="share-panel-header">
        <h4>分享到</h4>
        <button class="close-button" @click="sharePanelVisible = false">×</button>
      </div>
      <div class="share-options">
        <button class="share-option" @click="shareToWeChat">
          <div class="share-icon wechat">微信</div>
          <span>微信</span>
        </button>
        <button class="share-option" @click="shareToWeibo">
          <div class="share-icon weibo">微博</div>
          <span>微博</span>
        </button>
        <button class="share-option" @click="copyLink">
          <div class="share-icon copy">复制链接</div>
          <span>复制链接</span>
        </button>
        <button class="share-option" @click="shareToQQ">
          <div class="share-icon qq">QQ</div>
          <span>QQ</span>
        </button>
      </div>
      <div v-if="copySuccess" class="copy-success">
        <span>链接已复制到剪贴板</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';

const props = defineProps({
  item: {
    type: Object,
    required: true
  }
});

const sharePanelVisible = ref(false);
const copySuccess = ref(false);

const toggleSharePanel = () => {
  sharePanelVisible.value = !sharePanelVisible.value;
  if (sharePanelVisible.value) {
    copySuccess.value = false;
  }
};

const shareToWeChat = () => {
  // 模拟微信分享
  alert('请使用微信扫描二维码分享');
  sharePanelVisible.value = false;
};

const shareToWeibo = () => {
  const url = window.location.href;
  const text = `【华裳千年】${props.item.title}`;
  const weiboUrl = `http://service.weibo.com/share/share.php?url=${encodeURIComponent(url)}&title=${encodeURIComponent(text)}`;
  window.open(weiboUrl, '_blank', 'width=600,height=400');
  sharePanelVisible.value = false;
};

const copyLink = async () => {
  try {
    const url = window.location.href;
    await navigator.clipboard.writeText(url);
    copySuccess.value = true;
    setTimeout(() => {
      copySuccess.value = false;
    }, 2000);
  } catch (err) {
    console.error('复制链接失败:', err);
  }
};

const shareToQQ = () => {
  const url = window.location.href;
  const title = `【华裳千年】${props.item.title}`;
  const qqUrl = `https://connect.qq.com/widget/shareqq/index.html?url=${encodeURIComponent(url)}&title=${encodeURIComponent(title)}`;
  window.open(qqUrl, '_blank', 'width=600,height=400');
  sharePanelVisible.value = false;
};
</script>

<style scoped>
.share-button-container {
  position: relative;
  display: inline-block;
}

.share-button {
  padding: 0.6rem 1.5rem;
  border: 1px solid rgba(191, 149, 63, 0.3);
  background: rgba(30, 30, 40, 0.7);
  color: #f5f5f5;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 1rem;
  display: flex;
  align-items: center;
  gap: 5px;
}

.share-button:hover {
  border-color: rgba(191, 149, 63, 0.6);
  background: rgba(191, 149, 63, 0.1);
}

.share-panel {
  position: absolute;
  bottom: 100%;
  right: 0;
  margin-bottom: 10px;
  background: rgba(30, 30, 40, 0.95);
  border-radius: 15px;
  padding: 1.5rem;
  min-width: 200px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(191, 149, 63, 0.2);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.5);
  z-index: 100;
}

.share-panel::after {
  content: '';
  position: absolute;
  bottom: -10px;
  right: 20px;
  width: 0;
  height: 0;
  border-left: 10px solid transparent;
  border-right: 10px solid transparent;
  border-top: 10px solid rgba(30, 30, 40, 0.95);
}

.share-panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.share-panel-header h4 {
  margin: 0;
  color: #fcf6ba;
  font-size: 1.1rem;
}

.close-button {
  background: none;
  border: none;
  color: #888;
  font-size: 1.5rem;
  cursor: pointer;
  transition: color 0.3s ease;
}

.close-button:hover {
  color: #f5f5f5;
}

.share-options {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.share-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 1rem;
  background: rgba(20, 20, 30, 0.8);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #f5f5f5;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 0.9rem;
}

.share-option:hover {
  border-color: rgba(191, 149, 63, 0.6);
  background: rgba(191, 149, 63, 0.1);
  transform: translateY(-5px);
}

.share-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 1.2rem;
}

.share-icon.wechat {
  background: #07C160;
  color: #fff;
}

.share-icon.weibo {
  background: #E6162D;
  color: #fff;
}

.share-icon.copy {
  background: #1DA1F2;
  color: #fff;
}

.share-icon.qq {
  background: #12B7F5;
  color: #fff;
}

.copy-success {
  margin-top: 1rem;
  padding: 0.5rem;
  background: rgba(7, 193, 96, 0.2);
  border: 1px solid rgba(7, 193, 96, 0.4);
  border-radius: 5px;
  text-align: center;
  color: #07C160;
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .share-panel {
    position: fixed;
    bottom: 0;
    right: 0;
    left: 0;
    margin: 0;
    border-radius: 15px 15px 0 0;
    padding: 2rem;
  }
  
  .share-panel::after {
    display: none;
  }
  
  .share-options {
    grid-template-columns: repeat(4, 1fr);
  }
}
</style>