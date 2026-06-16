<template>
  <div class="comment-section">
    <h3 class="comment-title">评论 ({{ comments.length }})</h3>
    
    <div class="comment-input-container">
      <input 
        type="text" 
        v-model="newComment" 
        placeholder="写下你的评论..."
        class="comment-input"
        @keyup.enter="submitComment"
      />
      <button class="comment-submit" @click="submitComment">发送</button>
    </div>
    
    <div class="comments-list">
      <div v-if="comments.length === 0" class="empty-comments">
        <p>暂无评论，快来发表你的看法吧！</p>
      </div>
      <div 
        v-for="(comment, index) in comments" 
        :key="index"
        class="comment-item">
        <div class="comment-avatar">
          <div class="avatar">{{ comment.user.charAt(0).toUpperCase() }}</div>
        </div>
        <div class="comment-content">
          <div class="comment-header">
            <span class="comment-user">{{ comment.user }}</span>
            <span class="comment-time">{{ formatTime(comment.timestamp) }}</span>
          </div>
          <p class="comment-text">{{ comment.content }}</p>
          <div class="comment-actions">
            <button class="comment-action" @click="likeComment(index)">
              <span class="like-icon">♥</span>
              <span class="like-count">{{ comment.likes }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';

const props = defineProps({
  itemId: {
    type: String,
    required: true
  },
  initialComments: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(['add-comment', 'like-comment']);

const newComment = ref('');
const comments = ref([...props.initialComments]);

// 监听initialComments变化，更新本地评论列表
watch(
  () => props.initialComments,
  (newComments) => {
    comments.value = [...newComments];
  },
  { deep: true }
);

const submitComment = () => {
  if (newComment.value.trim()) {
    // 获取当前登录用户
    const user = localStorage.getItem('user');
    let username = '用户' + Math.floor(Math.random() * 1000);
    
    if (user) {
      try {
        const userObj = JSON.parse(user);
        username = userObj.username || username;
      } catch (error) {
        // 如果解析失败，使用默认用户名
      }
    }
    
    const comment = {
      id: Date.now().toString(),
      user: username,
      content: newComment.value.trim(),
      timestamp: Date.now(),
      likes: 0
    };
    
    comments.value.unshift(comment);
    emit('add-comment', comment);
    newComment.value = '';
  }
};

const likeComment = (index) => {
  comments.value[index].likes++;
  emit('like-comment', index);
};

const formatTime = (timestamp) => {
  const now = Date.now();
  const diff = now - timestamp;
  const minutes = Math.floor(diff / 60000);
  const hours = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);
  
  if (minutes < 1) return '刚刚';
  if (minutes < 60) return `${minutes}分钟前`;
  if (hours < 24) return `${hours}小时前`;
  if (days < 7) return `${days}天前`;
  return new Date(timestamp).toLocaleDateString();
};
</script>

<style scoped>
.comment-section {
  margin-top: 2rem;
  padding: 1.5rem;
  background: rgba(30, 30, 40, 0.7);
  border-radius: 15px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(191, 149, 63, 0.2);
}

.comment-title {
  font-size: 1.5rem;
  margin-bottom: 1.5rem;
  color: #fcf6ba;
}

.comment-input-container {
  display: flex;
  gap: 10px;
  margin-bottom: 2rem;
}

.comment-input {
  flex: 1;
  padding: 0.8rem 1rem;
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 25px;
  background: rgba(20, 20, 30, 0.8);
  color: #f5f5f5;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 1rem;
}

.comment-input:focus {
  outline: none;
  border-color: #bf953f;
}

.comment-submit {
  padding: 0.8rem 2rem;
  background: linear-gradient(135deg, #bf953f, #b38728);
  color: #000;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 1rem;
  font-weight: bold;
  transition: all 0.3s ease;
}

.comment-submit:hover {
  background: linear-gradient(135deg, #fcf6ba, #bf953f);
  transform: scale(1.05);
}

.comments-list {
  max-height: 400px;
  overflow-y: auto;
}

.empty-comments {
  text-align: center;
  color: #888;
  padding: 2rem;
}

.comment-item {
  display: flex;
  gap: 15px;
  margin-bottom: 1.5rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid rgba(191, 149, 63, 0.1);
}

.comment-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.comment-avatar {
  flex-shrink: 0;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #bf953f, #b38728);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #000;
  font-weight: bold;
  font-size: 1.2rem;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.5rem;
}

.comment-user {
  font-weight: bold;
  color: #fcf6ba;
}

.comment-time {
  font-size: 0.8rem;
  color: #888;
}

.comment-text {
  margin: 0 0 0.8rem 0;
  color: #f5f5f5;
  line-height: 1.5;
}

.comment-actions {
  display: flex;
  gap: 10px;
}

.comment-action {
  background: none;
  border: none;
  color: #888;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 0.9rem;
  transition: all 0.3s ease;
}

.comment-action:hover {
  color: #bf953f;
}

.like-icon {
  font-size: 1.1rem;
}

.like-count {
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .comment-section {
    padding: 1rem;
  }
  
  .comment-input-container {
    flex-direction: column;
  }
  
  .comment-submit {
    align-self: flex-end;
  }
}
</style>