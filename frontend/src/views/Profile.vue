<!-- 用户个人中心页面 -->
<template>
  <div class="profile">
    <!-- 背景效果 -->
    <div class="profile-bg">
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-grid"></div>
    </div>

    <div class="profile-container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1 class="page-title font-art">个人中心</h1>
        <p class="page-subtitle">管理您的个人信息</p>
      </div>

      <!-- 消息提示 -->
      <div v-if="message" :class="['message', messageType]">
        <span class="message-icon">{{ messageType === 'success' ? '✓' : '✗' }}</span>
        {{ message }}
      </div>

      <!-- 个人信息卡片 -->
      <div class="profile-card">
        <!-- 头像区域 -->
        <div class="avatar-section">
          <div class="avatar-wrapper">
            <div class="avatar-preview" @click="triggerFileInput">
              <img v-if="userInfo.avatar" :src="userInfo.avatar" alt="用户头像" class="avatar-img" />
              <div v-else class="avatar-placeholder">
                <span class="placeholder-icon">👤</span>
              </div>
              <div class="avatar-overlay">
                <span class="overlay-icon">📷</span>
                <span class="overlay-text">更换头像</span>
              </div>
            </div>
            <input 
              ref="fileInput" 
              type="file" 
              accept="image/*" 
              @change="handleAvatarChange" 
              style="display: none"
            />
          </div>
          <h2 class="username">{{ userInfo.username }}</h2>
          <p class="user-id">ID: {{ userInfo.userId }}</p>
        </div>

        <!-- 信息表单 -->
        <div class="info-section">
          <div class="info-item">
            <label class="info-label">用户名</label>
            <div class="info-value-wrapper">
              <span class="info-value">{{ userInfo.username }}</span>
              <button class="edit-btn" @click="showChangeUsername = true" title="修改用户名">
                ✏️
              </button>
            </div>
          </div>

          <div class="info-actions">
            <button class="action-btn primary" @click="showChangePassword = true">
              <span class="btn-icon">🔒</span>
              修改密码
            </button>
            <button class="action-btn secondary" @click="handleLogout">
              <span class="btn-icon">🚪</span>
              退出登录
            </button>
          </div>
        </div>
      </div>

      <!-- 修改密码对话框 -->
      <div v-if="showChangePassword" class="modal-overlay" @click.self="showChangePassword = false">
        <div class="modal">
          <div class="modal-header">
            <h3 class="modal-title">修改密码</h3>
            <button class="modal-close" @click="showChangePassword = false">×</button>
          </div>
          <div class="modal-body">
            <div class="form-group">
              <label>当前密码</label>
              <input 
                type="password" 
                v-model="passwordForm.oldPassword" 
                placeholder="请输入当前密码"
              />
            </div>
            <div class="form-group">
              <label>新密码</label>
              <input 
                type="password" 
                v-model="passwordForm.newPassword" 
                placeholder="请输入新密码"
              />
            </div>
            <div class="form-group">
              <label>确认新密码</label>
              <input 
                type="password" 
                v-model="passwordForm.confirmPassword" 
                placeholder="请确认新密码"
              />
            </div>
          </div>
          <div class="modal-footer">
            <button class="modal-btn cancel" @click="showChangePassword = false">取消</button>
            <button class="modal-btn confirm" @click="handleChangePassword" :disabled="loading">
              <span v-if="loading" class="loading-spinner"></span>
              <span v-else>确认修改</span>
            </button>
          </div>
        </div>
      </div>

      <!-- 修改用户名对话框 -->
      <div v-if="showChangeUsername" class="modal-overlay" @click.self="showChangeUsername = false">
        <div class="modal">
          <div class="modal-header">
            <h3 class="modal-title">修改用户名</h3>
            <button class="modal-close" @click="showChangeUsername = false">×</button>
          </div>
          <div class="modal-body">
            <div class="form-group">
              <label>当前用户名</label>
              <input 
                type="text" 
                :value="userInfo.username" 
                disabled
                class="disabled-input"
              />
            </div>
            <div class="form-group">
              <label>新用户名</label>
              <input 
                type="text" 
                v-model="usernameForm.newUsername" 
                placeholder="请输入新用户名"
                @keyup.enter="handleUpdateUsername"
              />
              <p class="form-hint">用户名不能为空，且不能被其他用户使用</p>
            </div>
          </div>
          <div class="modal-footer">
            <button class="modal-btn cancel" @click="showChangeUsername = false">取消</button>
            <button class="modal-btn confirm" @click="handleUpdateUsername" :disabled="loading">
              <span v-if="loading" class="loading-spinner"></span>
              <span v-else>确认修改</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 退出登录确认对话框 -->
    <transition name="modal">
      <div v-if="showLogoutConfirm" class="logout-confirm-overlay" @click.self="cancelLogout">
        <div class="logout-confirm-modal">
          <div class="modal-icon">
            <span class="icon-wrapper">🚪</span>
          </div>
          <h3 class="modal-title">确认退出</h3>
          <p class="modal-message">您确定要退出登录吗？</p>
          <p class="modal-hint">退出后需要重新登录才能访问受保护的内容</p>
          <div class="modal-actions">
            <button class="btn-cancel" @click="cancelLogout">
              <span class="btn-icon">✕</span>
              <span>取消</span>
            </button>
            <button class="btn-confirm" @click="confirmLogout">
              <span class="btn-icon">✓</span>
              <span>确认退出</span>
            </button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script>
export default {
  name: 'Profile',
  data() {
    return {
      userInfo: {
        username: '',
        avatar: '',
        userId: null
      },
      showChangePassword: false,
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      showChangeUsername: false,
      usernameForm: {
        newUsername: ''
      },
      loading: false,
      message: '',
      messageType: '',
      showLogoutConfirm: false
    };
  },
  mounted() {
    this.loadUserInfo();
  },
  methods: {
    loadUserInfo() {
      const user = localStorage.getItem('user');
      if (user) {
        const userData = JSON.parse(user);
        this.userInfo = {
          username: userData.username,
          avatar: userData.avatar || '',
          userId: userData.userId || null
        };
      } else {
        this.$router.push('/login');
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
        this.showMessage('请选择图片文件', 'error');
        return;
      }

      // 验证文件大小（限制为5MB）
      if (file.size > 5 * 1024 * 1024) {
        this.showMessage('图片大小不能超过5MB', 'error');
        return;
      }

      // 读取图片并转换为Base64
      const reader = new FileReader();
      reader.onload = async (e) => {
        const avatarData = e.target.result;
        
        // 更新本地显示
        this.userInfo.avatar = avatarData;
        
        // 保存到服务器
        await this.updateAvatar(avatarData);
      };
      reader.onerror = () => {
        this.showMessage('图片读取失败', 'error');
      };
      reader.readAsDataURL(file);
    },
    async updateAvatar(avatar) {
      this.loading = true;
      try {
        const response = await fetch(`/api/users/${this.userInfo.userId}/avatar`, {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({ avatar })
        });

        const data = await response.json();
        
        if (response.ok) {
          this.showMessage('头像更新成功', 'success');
          // 更新localStorage中的用户信息
          const user = JSON.parse(localStorage.getItem('user'));
          user.avatar = avatar;
          localStorage.setItem('user', JSON.stringify(user));
        } else {
          this.showMessage(data.error || '头像更新失败', 'error');
        }
      } catch (error) {
        this.showMessage('头像更新失败，请稍后重试', 'error');
      } finally {
        this.loading = false;
      }
    },
    async handleChangePassword() {
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        this.showMessage('两次输入的新密码不一致', 'error');
        return;
      }

      if (this.passwordForm.newPassword.length < 6) {
        this.showMessage('新密码长度不能少于6位', 'error');
        return;
      }

      if (!this.passwordForm.oldPassword) {
        this.showMessage('请输入当前密码', 'error');
        return;
      }

      this.loading = true;
      try {
        // console.log('开始修改密码...');
        // console.log('用户ID:', this.userInfo.userId);
        // console.log('请求数据: {\n  oldPassword: "***",\n  newPassword: "***"\n});
        
        const response = await fetch(`/api/users/${this.userInfo.userId}/password`, {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            oldPassword: this.passwordForm.oldPassword,
            newPassword: this.passwordForm.newPassword
          })
        });

        // // console.log('响应状态:', response.status);
        const data = await response.json();
        // // console.log('响应数据:', data);
        
        if (response.ok) {
          this.showMessage('密码修改成功', 'success');
          this.showChangePassword = false;
          this.passwordForm = {
            oldPassword: '',
            newPassword: '',
            confirmPassword: ''
          };
        } else {
          // 显示后端返回的具体错误信息
          const errorMsg = data.error || '密码修改失败';
          // // console.error('密码修改失败:', errorMsg);
          this.showMessage(errorMsg, 'error');
        }
      } catch (error) {
        // // console.error('密码修改异常:', error);
        this.showMessage('密码修改失败，请稍后重试', 'error');
      } finally {
        this.loading = false;
      }
    },
    async handleUpdateUsername() {
      if (!this.usernameForm.newUsername || this.usernameForm.newUsername.trim() === '') {
        this.showMessage('用户名不能为空', 'error');
        return;
      }

      if (this.usernameForm.newUsername === this.userInfo.username) {
        this.showMessage('新用户名与当前用户名相同', 'error');
        return;
      }

      this.loading = true;
      try {
        const response = await fetch(`/api/users/${this.userInfo.userId}/username`, {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            username: this.usernameForm.newUsername.trim()
          })
        });

        const data = await response.json();
        
        if (response.ok) {
          this.showMessage('用户名修改成功', 'success');
          
          // 更新本地显示
          this.userInfo.username = this.usernameForm.newUsername.trim();
          
          // 更新 localStorage 中的用户信息
          const user = JSON.parse(localStorage.getItem('user'));
          user.username = this.usernameForm.newUsername.trim();
          localStorage.setItem('user', JSON.stringify(user));
          
          // 触发全局事件，通知导航栏更新
          window.dispatchEvent(new CustomEvent('user-updated', { 
            detail: {
              username: this.usernameForm.newUsername.trim()
            }
          }));
          
          this.showChangeUsername = false;
          this.usernameForm.newUsername = '';
        } else {
          this.showMessage(data.error || '用户名修改失败', 'error');
        }
      } catch (error) {
        this.showMessage('用户名修改失败，请稍后重试', 'error');
      } finally {
        this.loading = false;
      }
    },
    handleLogout() {
      this.showLogoutConfirm = true;
    },
    confirmLogout() {
      localStorage.removeItem('user');
      this.showLogoutConfirm = false;
      
      // 触发全局事件，通知其他组件用户已退出
      window.dispatchEvent(new CustomEvent('user-logout'));
      
      this.$router.push('/login');
    },
    cancelLogout() {
      this.showLogoutConfirm = false;
    },
    showMessage(text, type) {
      this.message = text;
      this.messageType = type;
      setTimeout(() => {
        this.message = '';
      }, 3000);
    }
  }
};
</script>

<style scoped>
.profile {
  min-height: 100vh;
  padding: 2rem;
  position: relative;
}

/* 背景效果 */
.profile-bg {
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
}

.orb-2 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.3) 0%, transparent 70%);
  bottom: -150px;
  left: -100px;
  animation-delay: -5s;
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

.profile-container {
  max-width: 800px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
}

/* 页面标题 */
.page-header {
  text-align: center;
  margin-bottom: 3rem;
}

.page-title {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
  letter-spacing: 0.2em;
}

.page-subtitle {
  color: #888;
  font-size: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* 消息提示 */
.message {
  padding: 1rem;
  border-radius: 0.8rem;
  margin-bottom: 2rem;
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

.message.success {
  background: rgba(46, 125, 50, 0.15);
  color: #4caf50;
  border: 1px solid rgba(76, 175, 80, 0.3);
}

.message.error {
  background: rgba(198, 40, 40, 0.15);
  color: #f44336;
  border: 1px solid rgba(244, 67, 54, 0.3);
}

/* 个人信息卡片 */
.profile-card {
  background: var(--card-bg);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 2rem;
  padding: 3rem;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.5);
}

/* 头像区域 */
.avatar-section {
  text-align: center;
  margin-bottom: 3rem;
  padding-bottom: 3rem;
  border-bottom: 1px solid rgba(191, 149, 63, 0.2);
}

.avatar-wrapper {
  display: inline-block;
  margin-bottom: 1.5rem;
}

.avatar-preview {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  border: 4px solid rgba(191, 149, 63, 0.4);
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  background: rgba(10, 10, 12, 0.5);
}

.avatar-preview:hover {
  border-color: #bf953f;
  box-shadow: 0 0 40px rgba(191, 149, 63, 0.4);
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
  align-items: center;
  justify-content: center;
}

.placeholder-icon {
  font-size: 4rem;
  opacity: 0.5;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.avatar-preview:hover .avatar-overlay {
  opacity: 1;
}

.overlay-icon {
  font-size: 2.5rem;
}

.overlay-text {
  font-size: 0.9rem;
  color: #fff;
  font-family: 'ZCOOL XiaoWei', serif;
}

.username {
  font-size: 1.8rem;
  color: #bf953f;
  margin-bottom: 0.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.user-id {
  color: #666;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* 信息区域 */
.info-section {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background: rgba(10, 10, 12, 0.3);
  border-radius: 0.8rem;
  border: 1px solid rgba(191, 149, 63, 0.1);
}

.info-label {
  color: #888;
  font-size: 0.95rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.info-value {
  color: #f5f5f5;
  font-size: 1rem;
  font-weight: bold;
  font-family: 'ZCOOL XiaoWei', serif;
}

.info-value-wrapper {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.edit-btn {
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 0.4rem;
  padding: 0.3rem 0.6rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.9rem;
}

.edit-btn:hover {
  background: rgba(191, 149, 63, 0.2);
  border-color: rgba(191, 149, 63, 0.5);
  transform: scale(1.1);
}

.disabled-input {
  background: rgba(255, 255, 255, 0.05);
  color: #888;
  cursor: not-allowed;
  opacity: 0.7;
}

.form-hint {
  font-size: 0.8rem;
  color: #888;
  margin-top: 0.3rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.info-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin-top: 1rem;
}

.action-btn {
  padding: 0.8rem 2rem;
  border-radius: 0.8rem;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  border: none;
}

.action-btn.primary {
  background: linear-gradient(135deg, #bf953f, #b38728);
  color: #000;
}

.action-btn.primary:hover {
  background: linear-gradient(135deg, #fcf6ba, #bf953f);
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(191, 149, 63, 0.4);
}

.action-btn.secondary {
  background: rgba(244, 67, 54, 0.1);
  color: #f44336;
  border: 1px solid rgba(244, 67, 54, 0.3);
}

.action-btn.secondary:hover {
  background: rgba(244, 67, 54, 0.2);
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(244, 67, 54, 0.2);
}

.btn-icon {
  font-size: 1.2rem;
}

/* 模态框 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.3s ease;
}

.modal {
  background: var(--card-bg);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 1.5rem;
  padding: 2rem;
  max-width: 500px;
  width: 90%;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.5);
  animation: slideUp 0.3s ease;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid rgba(191, 149, 63, 0.2);
}

.modal-title {
  font-size: 1.5rem;
  color: #bf953f;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.modal-close {
  background: none;
  border: none;
  color: #888;
  font-size: 2rem;
  cursor: pointer;
  transition: all 0.3s ease;
  line-height: 1;
}

.modal-close:hover {
  color: #f44336;
  transform: rotate(90deg);
}

.modal-body {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-group label {
  color: #aaa;
  font-size: 0.9rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.form-group input {
  padding: 0.8rem 1rem;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 0.6rem;
  background: rgba(10, 10, 12, 0.5);
  color: #f5f5f5;
  font-size: 1rem;
  outline: none;
  transition: all 0.3s ease;
}

.form-group input:focus {
  border-color: rgba(191, 149, 63, 0.5);
  box-shadow: 0 0 20px rgba(191, 149, 63, 0.1);
}

.modal-footer {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

.modal-btn {
  padding: 0.8rem 2rem;
  border-radius: 0.6rem;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  border: none;
}

.modal-btn.cancel {
  background: rgba(255, 255, 255, 0.1);
  color: #888;
}

.modal-btn.cancel:hover {
  background: rgba(255, 255, 255, 0.2);
}

.modal-btn.confirm {
  background: linear-gradient(135deg, #bf953f, #b38728);
  color: #000;
}

.modal-btn.confirm:hover {
  background: linear-gradient(135deg, #fcf6ba, #bf953f);
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(191, 149, 63, 0.3);
}

.modal-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.loading-spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(0, 0, 0, 0.3);
  border-top-color: #000;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  display: inline-block;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

/* 退出登录确认对话框 */
.logout-confirm-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.85);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  animation: fadeIn 0.3s ease;
}

.logout-confirm-modal {
  background: linear-gradient(135deg, rgba(20, 20, 22, 0.98) 0%, rgba(10, 10, 12, 0.98) 100%);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 1.5rem;
  padding: 2.5rem;
  max-width: 450px;
  width: 90%;
  box-shadow: 
    0 30px 60px rgba(0, 0, 0, 0.6),
    0 0 60px rgba(191, 149, 63, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.05);
  animation: slideUp 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  position: relative;
  overflow: hidden;
}

.logout-confirm-modal::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, #bf953f, transparent);
}

.modal-icon {
  text-align: center;
  margin-bottom: 1.5rem;
}

.icon-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, rgba(191, 149, 63, 0.15) 0%, rgba(191, 149, 63, 0.05) 100%);
  border: 2px solid rgba(191, 149, 63, 0.3);
  border-radius: 50%;
  font-size: 2.5rem;
  animation: pulse 2s ease-in-out infinite;
  box-shadow: 0 0 30px rgba(191, 149, 63, 0.2);
}

.modal-title {
  font-size: 1.6rem;
  color: #bf953f;
  text-align: center;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.15em;
  font-weight: bold;
}

.modal-message {
  color: #f5f5f5;
  text-align: center;
  font-size: 1.05rem;
  margin-bottom: 0.8rem;
  font-family: 'ZCOOL XiaoWei', serif;
  line-height: 1.6;
}

.modal-hint {
  color: #888;
  text-align: center;
  font-size: 0.85rem;
  margin-bottom: 2rem;
  font-family: 'ZCOOL XiaoWei', serif;
  line-height: 1.5;
}

.modal-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

.btn-cancel,
.btn-confirm {
  flex: 1;
  padding: 0.9rem 1.5rem;
  border-radius: 0.8rem;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  border: none;
  letter-spacing: 0.1em;
}

.btn-cancel {
  background: rgba(255, 255, 255, 0.08);
  color: #aaa;
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.btn-cancel:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #f5f5f5;
  border-color: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.3);
}

.btn-confirm {
  background: linear-gradient(135deg, #f44336, #d32f2f);
  color: #fff;
  box-shadow: 0 5px 20px rgba(244, 67, 54, 0.3);
}

.btn-confirm:hover {
  background: linear-gradient(135deg, #ff5722, #f44336);
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(244, 67, 54, 0.5);
}

.btn-icon {
  font-size: 1.1rem;
  transition: transform 0.3s ease;
}

.btn-cancel:hover .btn-icon {
  transform: rotate(90deg);
}

.btn-confirm:hover .btn-icon {
  transform: scale(1.2);
}

/* 模态框动画 */
.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile {
    padding: 1rem;
  }

  .profile-card {
    padding: 2rem 1.5rem;
  }

  .page-title {
    font-size: 2rem;
  }

  .info-actions {
    flex-direction: column;
  }

  .action-btn {
    width: 100%;
    justify-content: center;
  }
}
</style>
