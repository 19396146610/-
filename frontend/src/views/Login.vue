<!-- 登录页面 -->
<template>
  <div class="login">
    <!-- 背景效果 -->
    <div class="login-bg">
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
      <div class="bg-grid"></div>
    </div>
    
    <div class="login-wrapper">
      <!-- 左侧装饰 -->
      <div class="login-decoration">
        <div class="deco-content">
          <div class="deco-icon">◆</div>
          <h2 class="deco-title font-art">华裳千年</h2>
          <p class="deco-subtitle">中国传统服饰发展沉浸展</p>
          <div class="deco-line"></div>
          <p class="deco-desc">穿越千年时光<br>领略华夏衣冠之美</p>
        </div>
      </div>
      
      <!-- 右侧登录表单 -->
      <div class="login-container">
        <div class="form-header">
          <div class="form-icon">👤</div>
          <h2 class="login-title">{{ showRegister ? '用户注册' : '用户登录' }}</h2>
          <p class="form-subtitle">{{ showRegister ? '创建您的新账号' : '欢迎回来，请登录您的账号' }}</p>
        </div>
        
        <!-- 消息提示 -->
        <div v-if="message" :class="['message', messageType]">
          <span class="message-icon">{{ messageType === 'success' ? '✓' : '✗' }}</span>
          {{ message }}
        </div>
        
        <!-- 登录表单 -->
        <form v-if="!showRegister" class="login-form" @submit.prevent="handleLogin">
          <div class="form-group">
            <label for="username">
              <span class="label-icon">👤</span>
              用户名
            </label>
            <div class="input-wrapper">
              <input 
                type="text" 
                id="username" 
                v-model="loginForm.username" 
                placeholder="请输入用户名" 
                required
              >
            </div>
          </div>
          <div class="form-group">
            <label for="password">
              <span class="label-icon">🔒</span>
              密码
            </label>
            <div class="input-wrapper">
              <input 
                type="password" 
                id="password" 
                v-model="loginForm.password" 
                placeholder="请输入密码" 
                required 
                autocomplete="current-password"
              >
            </div>
          </div>
          <button type="submit" class="login-btn" :disabled="loading">
            <span v-if="loading" class="loading-spinner"></span>
            <span v-else>
              <span class="btn-icon">→</span>
              登录
            </span>
          </button>
          <div class="form-footer">
            <span>还没有账号？</span>
            <a href="#" @click.prevent="showRegister = true">
              <span>立即注册</span>
              <span class="arrow">→</span>
            </a>
          </div>
        </form>
        
        <!-- 注册表单 -->
        <form v-else class="register-form" @submit.prevent="handleRegister">
          <!-- 头像选择区域 -->
          <div class="avatar-section">
            <label class="avatar-label">选择头像</label>
            <div class="avatar-preview" @click="triggerFileInput">
              <img v-if="registerForm.avatar" :src="registerForm.avatar" alt="头像预览" class="avatar-img" />
              <div v-else class="avatar-placeholder">
                <span class="placeholder-icon">👤</span>
                <span class="placeholder-text">点击选择头像</span>
              </div>
              <div class="avatar-overlay">
                <span class="overlay-icon">📷</span>
              </div>
            </div>
            <input 
              ref="fileInput" 
              type="file" 
              accept="image/*" 
              @change="handleAvatarChange" 
              style="display: none"
            />
            <p class="avatar-hint">支持 JPG、PNG 格式，建议尺寸 200x200</p>
          </div>

          <div class="form-group">
            <label for="reg-username">
              <span class="label-icon">👤</span>
              用户名
            </label>
            <div class="input-wrapper">
              <input 
                type="text" 
                id="reg-username" 
                v-model="registerForm.username" 
                placeholder="请输入用户名" 
                required
              >
            </div>
          </div>
          <div class="form-group">
            <label for="reg-password">
              <span class="label-icon">🔒</span>
              密码
            </label>
            <div class="input-wrapper">
              <input 
                type="password" 
                id="reg-password" 
                v-model="registerForm.password" 
                placeholder="请输入密码" 
                required 
                autocomplete="new-password"
              >
            </div>
          </div>
          <div class="form-group">
            <label for="reg-confirm-password">
              <span class="label-icon">🔐</span>
              确认密码
            </label>
            <div class="input-wrapper">
              <input 
                type="password" 
                id="reg-confirm-password" 
                v-model="registerForm.confirmPassword" 
                placeholder="请确认密码" 
                required 
                autocomplete="new-password"
              >
            </div>
          </div>
          <button type="submit" class="register-btn" :disabled="loading">
            <span v-if="loading" class="loading-spinner"></span>
            <span v-else>
              <span class="btn-icon">+</span>
              注册
            </span>
          </button>
          <div class="form-footer">
            <span>已有账号？</span>
            <a href="#" @click.prevent="showRegister = false">
              <span>返回登录</span>
              <span class="arrow">→</span>
            </a>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { loginUser, registerUser } from '../services/api';

export default {
  name: 'Login',
  data() {
    return {
      showRegister: false,
      loginForm: {
        username: '',
        password: ''
      },
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
        avatar: ''
      },
      loading: false,
      message: '',
      messageType: '',
      fileInput: null
    };
  },
  methods: {
    async handleLogin() {
      this.loading = true;
      this.message = '';
      try {
        const response = await loginUser(this.loginForm);
        if (response.error) {
          this.message = response.error;
          this.messageType = 'error';
        } else {
          this.message = response.message;
          this.messageType = 'success';
          // 登录成功后将用户信息存储到 localStorage
          const userData = {
            username: response.username,
            avatar: response.avatar || '',
            userId: response.userId || null,
            token: response.token || '',
            role: response.role || 'USER'
          };
          localStorage.setItem('user', JSON.stringify(userData));
          
          // 触发全局事件，通知导航栏更新
          window.dispatchEvent(new CustomEvent('user-login', { detail: userData }));
          
          // 跳转到首页
          setTimeout(() => {
            this.$router.push('/');
          }, 1000);
        }
      } catch (error) {
        this.message = '登录失败，请稍后重试';
        this.messageType = 'error';
      } finally {
        this.loading = false;
      }
    },
    async handleRegister() {
      if (this.registerForm.password !== this.registerForm.confirmPassword) {
        this.message = '两次输入的密码不一致';
        this.messageType = 'error';
        return;
      }
      
      this.loading = true;
      this.message = '';
      try {
        const response = await registerUser({
          username: this.registerForm.username,
          password: this.registerForm.password,
          avatar: this.registerForm.avatar
        });
        if (response.error) {
          this.message = response.error;
          this.messageType = 'error';
        } else {
          this.message = response.message;
          this.messageType = 'success';
          // 注册成功后切换到登录表单
          setTimeout(() => {
            this.showRegister = false;
            // 清空注册表单
            this.registerForm = {
              username: '',
              password: '',
              confirmPassword: '',
              avatar: ''
            };
          }, 1000);
        }
      } catch (error) {
        this.message = '注册失败，请稍后重试';
        this.messageType = 'error';
      } finally {
        this.loading = false;
      }
    },
    triggerFileInput() {
      this.$refs.fileInput.click();
    },
    handleAvatarChange(event) {
      const file = event.target.files[0];
      if (!file) return;

      // 验证文件类型
      if (!file.type.startsWith('image/')) {
        this.message = '请选择图片文件';
        this.messageType = 'error';
        return;
      }

      // 验证文件大小（限制为5MB）
      if (file.size > 5 * 1024 * 1024) {
        this.message = '图片大小不能超过5MB';
        this.messageType = 'error';
        return;
      }

      // 读取图片并转换为Base64
      const reader = new FileReader();
      reader.onload = (e) => {
        this.registerForm.avatar = e.target.result;
        this.message = '';
      };
      reader.onerror = () => {
        this.message = '图片读取失败';
        this.messageType = 'error';
      };
      reader.readAsDataURL(file);
    }
  }
};
</script>

<style scoped>
.login {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  position: relative;
  overflow: hidden;
}

/* 背景效果 */
.login-bg {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 0;
}

.bg-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  opacity: 0.3;
  animation: float 10s ease-in-out infinite;
}

.orb-1 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.4) 0%, transparent 70%);
  top: -200px;
  right: -100px;
  animation-delay: 0s;
}

.orb-2 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.3) 0%, transparent 70%);
  bottom: -150px;
  left: -100px;
  animation-delay: -5s;
}

.orb-3 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(252, 246, 186, 0.2) 0%, transparent 70%);
  top: 50%;
  left: 30%;
  animation-delay: -8s;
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

/* 登录包装器 */
.login-wrapper {
  display: flex;
  max-width: 1000px;
  width: 100%;
  background: var(--card-bg);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 2rem;
  overflow: hidden;
  box-shadow: 
    0 30px 60px rgba(0, 0, 0, 0.5),
    0 0 60px rgba(191, 149, 63, 0.1);
  position: relative;
  z-index: 1;
  animation: fadeInUp 0.8s ease-out;
}

/* 左侧装饰 */
.login-decoration {
  flex: 1;
  background: linear-gradient(135deg, rgba(191, 149, 63, 0.1) 0%, rgba(20, 20, 20, 0.8) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 3rem;
  position: relative;
  overflow: hidden;
}

.login-decoration::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 30% 20%, rgba(191, 149, 63, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 70% 80%, rgba(191, 149, 63, 0.05) 0%, transparent 50%);
}

.deco-content {
  text-align: center;
  position: relative;
  z-index: 1;
}

.deco-icon {
  font-size: 4rem;
  color: #bf953f;
  margin-bottom: 1.5rem;
  animation: pulse 3s ease-in-out infinite;
  text-shadow: 0 0 30px rgba(191, 149, 63, 0.5);
}

.deco-title {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
  letter-spacing: 0.2em;
}

.deco-subtitle {
  color: #888;
  font-size: 1rem;
  letter-spacing: 0.15em;
  margin-bottom: 2rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.deco-line {
  width: 60px;
  height: 2px;
  background: linear-gradient(90deg, transparent, #bf953f, transparent);
  margin: 0 auto 2rem;
}

.deco-desc {
  color: #666;
  font-size: 0.95rem;
  line-height: 2;
  letter-spacing: 0.1em;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* 右侧表单 */
.login-container {
  flex: 1;
  padding: 3rem;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.form-header {
  text-align: center;
  margin-bottom: 2rem;
}

.form-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.login-title {
  font-size: 1.8rem;
  font-weight: bold;
  color: #bf953f;
  margin-bottom: 0.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.form-subtitle {
  color: #666;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* 头像选择区域 */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.avatar-label {
  font-size: 0.9rem;
  font-weight: bold;
  color: #aaa;
  font-family: 'ZCOOL XiaoWei', serif;
}

.avatar-preview {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  border: 3px solid rgba(191, 149, 63, 0.3);
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  background: rgba(10, 10, 12, 0.5);
}

.avatar-preview:hover {
  border-color: rgba(191, 149, 63, 0.6);
  box-shadow: 0 0 30px rgba(191, 149, 63, 0.3);
  transform: scale(1.05);
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.placeholder-icon {
  font-size: 2.5rem;
  opacity: 0.5;
}

.placeholder-text {
  font-size: 0.75rem;
  color: #888;
  font-family: 'ZCOOL XiaoWei', serif;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.avatar-preview:hover .avatar-overlay {
  opacity: 1;
}

.overlay-icon {
  font-size: 2rem;
}

.avatar-hint {
  font-size: 0.8rem;
  color: #666;
  font-family: 'ZCOOL XiaoWei', serif;
  text-align: center;
  margin: 0;
}

/* 表单样式 */
.login-form,
.register-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.form-group label {
  font-size: 0.9rem;
  font-weight: bold;
  color: #aaa;
  font-family: 'ZCOOL XiaoWei', serif;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.label-icon {
  font-size: 0.8rem;
  opacity: 0.7;
}

.input-wrapper {
  position: relative;
}

.input-wrapper::before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background: linear-gradient(90deg, #bf953f, #fcf6ba);
  transition: width 0.3s ease;
  z-index: 1;
}

.input-wrapper:focus-within::before {
  width: 100%;
}

.form-group input {
  width: 100%;
  padding: 1rem 1.2rem;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 0.8rem;
  font-size: 1rem;
  background: rgba(10, 10, 12, 0.5);
  color: #f5f5f5;
  outline: none;
  transition: all 0.3s ease;
  font-family: 'Noto Serif SC', serif;
}

.form-group input:focus {
  border-color: rgba(191, 149, 63, 0.3);
  background: rgba(10, 10, 12, 0.8);
  box-shadow: 0 0 20px rgba(191, 149, 63, 0.1);
}

/* 按钮样式 */
.login-btn,
.register-btn {
  background: linear-gradient(135deg, #bf953f, #b38728);
  color: #000;
  border: none;
  padding: 1rem;
  border-radius: 0.8rem;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.4s ease;
  margin-top: 0.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  position: relative;
  overflow: hidden;
}

.login-btn::before,
.register-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transition: left 0.5s ease;
}

.login-btn:hover::before,
.register-btn:hover::before {
  left: 100%;
}

.login-btn:hover,
.register-btn:hover {
  background: linear-gradient(135deg, #fcf6ba, #bf953f);
  transform: translateY(-3px);
  box-shadow: 0 10px 30px rgba(191, 149, 63, 0.4);
}

.btn-icon {
  font-size: 1.2rem;
  transition: transform 0.3s ease;
}

.login-btn:hover .btn-icon,
.register-btn:hover .btn-icon {
  transform: translateX(5px);
}

/* 加载动画 */
.loading-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(0, 0, 0, 0.3);
  border-top-color: #000;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 表单底部 */
.form-footer {
  text-align: center;
  margin-top: 1.5rem;
  font-size: 0.95rem;
  color: #888;
  font-family: 'ZCOOL XiaoWei', serif;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.form-footer a {
  color: #bf953f;
  text-decoration: none;
  font-weight: bold;
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  transition: all 0.3s ease;
}

.form-footer a:hover {
  color: #fcf6ba;
}

.form-footer a .arrow {
  transition: transform 0.3s ease;
}

.form-footer a:hover .arrow {
  transform: translateX(5px);
}

/* 消息提示 */
.message {
  padding: 1rem;
  border-radius: 0.8rem;
  margin-bottom: 1.5rem;
  text-align: center;
  font-size: 0.9rem;
  font-weight: bold;
  font-family: 'ZCOOL XiaoWei', serif;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  animation: fadeIn 0.3s ease;
}

.message-icon {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.8rem;
}

.message.success {
  background: rgba(46, 125, 50, 0.15);
  color: #4caf50;
  border: 1px solid rgba(76, 175, 80, 0.3);
}

.message.success .message-icon {
  background: rgba(76, 175, 80, 0.2);
}

.message.error {
  background: rgba(198, 40, 40, 0.15);
  color: #f44336;
  border: 1px solid rgba(244, 67, 54, 0.3);
}

.message.error .message-icon {
  background: rgba(244, 67, 54, 0.2);
}

button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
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

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
    text-shadow: 0 0 20px rgba(191, 149, 63, 0.5);
  }
  50% {
    opacity: 0.8;
    transform: scale(1.05);
    text-shadow: 0 0 40px rgba(191, 149, 63, 0.8);
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login {
    padding: 1rem;
  }

  .login-wrapper {
    flex-direction: column;
  }

  .login-decoration {
    padding: 2rem;
    min-height: 200px;
  }

  .deco-title {
    font-size: 1.8rem;
  }

  .login-container {
    padding: 2rem;
  }
}
</style>
