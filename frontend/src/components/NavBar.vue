<!-- 导航栏组件，实现高端沉浸式的首页导航，包含logo、导航菜单和搜索功能 -->
<template>
  <nav class="navbar" :class="{ 'scrolled': isScrolled }">
    <div class="navbar-bg"></div>
    <div class="navbar-glow"></div>
    <div class="navbar-container">
      <div class="navbar-logo">
        <router-link to="/" class="logo-link">
          <div class="logo-wrapper">
            <span class="logo-icon">◆</span>
            <h1 class="font-art gold-gradient-text">华裳千年</h1>
          </div>
        </router-link>
      </div>
      <div class="navbar-nav">
        <router-link 
          v-for="(item, index) in navItems" 
          :key="index"
          :to="item.path" 
          class="nav-item" 
          :class="{ 'active': $route.path === item.path }"
        >
          <span class="nav-number">0{{ index + 1 }}</span>
          <span class="nav-text">{{ item.name }}</span>
          <span class="nav-line"></span>
        </router-link>
        <template v-if="isLoggedIn">
          <template v-if="isAdmin">
            <router-link to="/admin" class="nav-item admin-item" :class="{ 'active': $route.path.startsWith('/admin') }">
              <span class="nav-text">管理后台</span>
              <span class="nav-line"></span>
            </router-link>
          </template>
          <div class="user-menu">
            <router-link to="/profile" class="user-avatar-link">
              <div class="user-avatar">
                <img v-if="userAvatar" :src="userAvatar" alt="用户头像" class="avatar-img" />
                <span v-else class="avatar-default">👤</span>
              </div>
            </router-link>
            <span class="user-name">{{ username }}</span>
            <button class="logout-btn" @click="handleLogout">
              <span>退出</span>
            </button>
          </div>
        </template>
        <router-link v-else to="/login" class="nav-item login-item" :class="{ 'active': $route.path === '/login' }">
          <span class="nav-text">登录</span>
          <span class="nav-line"></span>
        </router-link>
      </div>
    </div>

  </nav>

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
</template>

<script>
export default {
  name: 'NavBar',
  data() {
    return {
      isLoggedIn: false,
      isAdmin: false,
      username: '',
      userAvatar: '',
      userId: null,
      userRole: '',
      isScrolled: false,
      showLogoutConfirm: false,
      navItems: [
        { name: '首页', path: '/' },
        { name: '时间轴', path: '/timeline' },
        { name: '服饰时期', path: '/periods' },
        { name: '服饰文化', path: '/culture' },
        { name: 'AI助手', path: '/ai-chat' },
        { name: '华裳影像', path: '/douyin-videos' },
        { name: '现代服饰', path: '/shopping' },
        { name: '我的收藏', path: '/favorites' },
        { name: '关于我们', path: '/about' }
      ]
    };
  },
  mounted() {
    // 检查用户是否已登录
    this.checkLoginStatus();
    // 监听滚动事件
    window.addEventListener('scroll', this.handleScroll);
    // 监听用户登录事件
    window.addEventListener('user-login', this.handleUserLogin);
    // 监听用户信息更新事件
    window.addEventListener('user-updated', this.handleUserUpdated);
  },
  beforeUnmount() {
    window.removeEventListener('scroll', this.handleScroll);
    window.removeEventListener('user-login', this.handleUserLogin);
    window.removeEventListener('user-updated', this.handleUserUpdated);
  },

  methods: {
    checkLoginStatus() {
      const user = localStorage.getItem('user');
      if (user) {
        const userData = JSON.parse(user);
        this.isLoggedIn = true;
        this.username = userData.username;
        this.userAvatar = userData.avatar || '';
        this.userId = userData.userId || null;
        this.userRole = userData.role || 'USER';
        this.isAdmin = this.userRole === 'ADMIN';
      }
    },
    handleLogout() {
      // 显示自定义确认对话框
      this.showLogoutConfirm = true;
    },
    confirmLogout() {
      // 清除 localStorage 中的用户信息
      localStorage.removeItem('user');
      this.isLoggedIn = false;
      this.isAdmin = false;
      this.username = '';
      this.userAvatar = '';
      this.userId = null;
      this.userRole = '';
      this.showLogoutConfirm = false;
      
      // 触发全局事件，通知其他组件用户已退出
      window.dispatchEvent(new CustomEvent('user-logout'));
      
      // 重定向到登录页面
      this.$router.push('/login');
    },
    cancelLogout() {
      this.showLogoutConfirm = false;
    },
    handleScroll() {
      this.isScrolled = window.scrollY > 50;
    },
    handleUserLogin(event) {
      // 当用户登录时，更新导航栏状态
      const userData = event.detail;
      if (userData) {
        this.isLoggedIn = true;
        this.username = userData.username;
        this.userAvatar = userData.avatar || '';
        this.userId = userData.userId || null;
        this.userRole = userData.role || 'USER';
        this.isAdmin = this.userRole === 'ADMIN';
      }
    },
    handleUserUpdated(event) {
      // 当用户信息更新时，更新导航栏显示
      const data = event.detail;
      if (data && data.username) {
        this.username = data.username;
        
        // 同时更新 localStorage
        const user = JSON.parse(localStorage.getItem('user'));
        if (user) {
          user.username = data.username;
          localStorage.setItem('user', JSON.stringify(user));
        }
      }
    }
  }
}
</script>

<style scoped>
.navbar {
  position: sticky;
  top: 0;
  z-index: 1000;
  padding: 0 20px;
  transition: all 0.4s ease;
}

.navbar-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, 
    rgba(26, 10, 46, 0.9) 0%, 
    rgba(45, 27, 78, 0.9) 30%, 
    rgba(107, 58, 125, 0.85) 50%, 
    rgba(191, 149, 63, 0.85) 70%, 
    rgba(179, 135, 40, 0.9) 100%
  );
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 182, 193, 0.3);
  transition: all 0.4s ease;
  box-shadow: 0 2px 20px rgba(155, 89, 182, 0.3);
}

.navbar-glow {
  position: absolute;
  bottom: -1px;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, 
    transparent 0%, 
    rgba(191, 149, 63, 0.3) 20%, 
    rgba(191, 149, 63, 0.5) 50%, 
    rgba(191, 149, 63, 0.3) 80%, 
    transparent 100%
  );
  opacity: 0;
  transition: opacity 0.4s ease;
}

.navbar.scrolled .navbar-glow {
  opacity: 1;
}

.navbar.scrolled .navbar-bg {
  background: linear-gradient(135deg, 
    rgba(26, 10, 46, 0.98) 0%, 
    rgba(45, 27, 78, 0.98) 30%, 
    rgba(107, 58, 125, 0.95) 50%, 
    rgba(191, 149, 63, 0.95) 70%, 
    rgba(179, 135, 40, 0.98) 100%
  );
  border-bottom-color: rgba(255, 182, 193, 0.4);
}

.navbar-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  height: 80px;
  position: relative;
  z-index: 1;
}

/* Logo Styles */
.logo-wrapper {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.logo-icon {
  font-size: 1.5rem;
  color: #bf953f;
  animation: pulse 2s ease-in-out infinite;
}

.navbar-logo h1 {
  font-size: 2rem;
  margin: 0;
  letter-spacing: 0.15em;
  white-space: nowrap;
  display: inline-block;
}

/* Navigation Styles */
.navbar-nav {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.nav-item {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 0.5rem;
  padding: 0.6rem 1.2rem;
  text-decoration: none;
  color: #fff;
  font-family: 'ZCOOL XiaoWei', serif;
  position: relative;
  transition: all 0.3s ease;
  cursor: pointer;
  overflow: hidden;
  background: linear-gradient(135deg, rgba(255, 182, 193, 0.3) 0%, rgba(147, 112, 219, 0.3) 100%);
  border: 1px solid rgba(255, 182, 193, 0.4);
  border-radius: 25px;
}

.nav-number {
  font-size: 0.75rem;
  color: rgba(191, 149, 63, 0.5);
  letter-spacing: 0.1em;
  transition: all 0.3s ease;
}

.nav-text {
  font-size: 0.95rem;
  letter-spacing: 0.05em;
  transition: all 0.3s ease;
  position: relative;
  z-index: 2;
  white-space: nowrap;
}

.nav-line {
  display: none;
}

.nav-item:hover {
  color: #ffd700;
  transform: translateY(-2px);
  background: linear-gradient(135deg, rgba(255, 182, 193, 0.5) 0%, rgba(147, 112, 219, 0.5) 100%);
  border-color: rgba(255, 182, 193, 0.6);
  box-shadow: 0 4px 15px rgba(147, 112, 219, 0.35);
}

.nav-item:hover .nav-number {
  color: #ffd700;
  transform: scale(1.1);
}

.nav-item:hover .nav-line {
  width: 60%;
  box-shadow: 0 0 10px rgba(255, 182, 193, 0.6);
}

.nav-item.active {
  color: #fff;
  background: linear-gradient(135deg, rgba(255, 182, 193, 0.6) 0%, rgba(147, 112, 219, 0.6) 100%);
  border-color: rgba(255, 182, 193, 0.8);
  box-shadow: 0 4px 20px rgba(147, 112, 219, 0.5);
}

.nav-item.active .nav-number {
  color: #ffd700;
}

.nav-item.active .nav-line {
  display: none;
}

/* 点击特效 */
.nav-item::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  background: radial-gradient(circle, rgba(191, 149, 63, 0.3) 0%, transparent 70%);
  border-radius: 50%;
  transform: translate(-50%, -50%);
  transition: all 0.6s ease;
  z-index: 1;
}

.nav-item:active::before {
  width: 200px;
  height: 200px;
}

/* 龙纹背景效果 */
.nav-item::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(191, 149, 63, 0.1), transparent);
  transition: all 0.6s ease;
  z-index: 0;
}

.nav-item:hover::after {
  left: 100%;
}

/* Login Item Special Style */
.login-item {
  background: linear-gradient(135deg, rgba(191, 149, 63, 0.2) 0%, rgba(191, 149, 63, 0.1) 100%);
  border: 1px solid rgba(191, 149, 63, 0.4);
  color: #bf953f;
}

.login-item:hover {
  background: linear-gradient(135deg, rgba(191, 149, 63, 0.3) 0%, rgba(191, 149, 63, 0.2) 100%);
  border-color: rgba(191, 149, 63, 0.6);
  color: #fcf6ba;
}

/* Admin Item Special Style */
.admin-item {
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.2) 0%, rgba(244, 67, 54, 0.1) 100%);
  border: 1px solid rgba(244, 67, 54, 0.4);
  color: #f44336;
}

.admin-item:hover {
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.3) 0%, rgba(244, 67, 54, 0.2) 100%);
  border-color: rgba(244, 67, 54, 0.6);
  color: #ff9800;
  box-shadow: 0 4px 15px rgba(244, 67, 54, 0.3);
}

.admin-item.active {
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.3) 0%, rgba(244, 67, 54, 0.2) 100%);
  border-color: rgba(244, 67, 54, 0.6);
  color: #ff9800;
  box-shadow: 0 4px 20px rgba(244, 67, 54, 0.4);
}

/* User Menu */
.user-menu {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  padding: 0.5rem 1rem;
  background: linear-gradient(135deg, rgba(191, 149, 63, 0.15) 0%, rgba(191, 149, 63, 0.08) 100%);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 25px;
  margin-left: 0.5rem;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid rgba(191, 149, 63, 0.5);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(10, 10, 12, 0.5);
}

.user-avatar-link {
  text-decoration: none;
  display: block;
}

.user-avatar-link:hover .user-avatar {
  border-color: #bf953f;
  box-shadow: 0 0 15px rgba(191, 149, 63, 0.4);
  transform: scale(1.1);
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-default {
  font-size: 1.2rem;
  opacity: 0.7;
}

.user-name {
  color: #fff;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 1rem;
  font-weight: bold;
  text-shadow: 0 0 10px rgba(255, 182, 193, 0.5);
  white-space: nowrap;
}

.logout-btn {
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.3) 0%, rgba(211, 47, 47, 0.3) 100%);
  border: 1px solid rgba(244, 67, 54, 0.5);
  color: #ffcdd2;
  font-size: 0.9rem;
  cursor: pointer;
  padding: 0.4rem 0.8rem;
  border-radius: 20px;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  white-space: nowrap;
}

.logout-btn:hover {
  color: #fff;
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.6) 0%, rgba(211, 47, 47, 0.6) 100%);
  border-color: rgba(244, 67, 54, 0.8);
  box-shadow: 0 0 15px rgba(244, 67, 54, 0.4);
}



/* Animations */
@keyframes pulse {
  0%, 100% { 
    opacity: 1;
    text-shadow: 0 0 10px rgba(191, 149, 63, 0.5);
  }
  50% { 
    opacity: 0.7;
    text-shadow: 0 0 20px rgba(191, 149, 63, 0.8);
  }
}

/* Responsive Design */
@media (max-width: 768px) {
  .navbar {
    padding: 0 1rem;
  }

  .navbar-container {
    flex-direction: column;
    height: auto;
    padding: 1rem 0;
    gap: 1rem;
  }

  .navbar-logo h1 {
    font-size: 1.6rem;
  }

  .navbar-nav {
    flex-wrap: wrap;
    justify-content: center;
    gap: 0.3rem;
  }

  .nav-item {
    padding: 0.4rem 0.8rem;
  }

  .nav-number {
    display: none;
  }

  .user-menu {
    margin-left: 0;
    margin-top: 0.5rem;
  }

  .search-wrapper {
    margin: 0 1rem;
  }

  .search-btn {
    padding: 0.9rem 1.2rem;
  }
  
  .search-suggestions {
    border-radius: 0 0 15px 15px;
  }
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

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}
</style>
