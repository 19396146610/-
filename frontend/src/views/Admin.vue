<template>
  <div class="admin-container">
    <h1>后端管理系统</h1>
    <div class="admin-menu">
      <router-link to="/admin/products" class="menu-item">商品管理</router-link>
      <router-link to="/admin/images" class="menu-item">图片管理</router-link>
    </div>
    <router-view />
  </div>
</template>

<script setup>
import { onMounted } from 'vue';

onMounted(() => {
  try {
    // 检查用户是否为管理员
    const userStr = localStorage.getItem('user');
    if (!userStr) {
      // 未登录重定向到登录页
      window.location.href = '/#/login';
      return;
    }
    
    const user = JSON.parse(userStr);
    if (!user || user.role !== 'ADMIN') {
      // 非管理员重定向到首页
      window.location.href = '/';
    }
  } catch (error) {
    console.error('解析用户信息失败:', error);
    // 解析失败重定向到登录页
    window.location.href = '/#/login';
  }
});
</script>

<style scoped>
.admin-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

h1 {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
}

.admin-menu {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
  border-bottom: 1px solid #ddd;
  padding-bottom: 10px;
}

.menu-item {
  padding: 10px 20px;
  background-color: #f0f0f0;
  border-radius: 4px;
  text-decoration: none;
  color: #333;
  font-weight: bold;
  transition: background-color 0.3s;
}

.menu-item:hover {
  background-color: #e0e0e0;
}

.menu-item.router-link-active {
  background-color: #4CAF50;
  color: white;
}
</style>
