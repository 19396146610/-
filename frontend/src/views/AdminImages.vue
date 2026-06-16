<template>
  <div class="admin-images">
    <h2>图片管理</h2>
    <div class="action-bar">
      <button @click="showAddForm = true" class="add-btn">添加图片</button>
    </div>
    
    <div class="images-grid">
      <div v-for="image in images" :key="image.id" class="image-card">
        <img :src="getImageUrl(image.path)" alt="图片" class="image-preview">
        <div class="image-info">
          <h3>{{ image.name }}</h3>
          <p>{{ image.dynasty }} - {{ image.type }}</p>
          <p class="description">{{ image.description }}</p>
          <div class="image-actions">
            <button @click="viewProducts(image.id)" class="view-btn">查看使用此图片的商品</button>
            <button @click="deleteImage(image.id)" class="delete-btn">删除</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 添加图片表单 -->
    <div v-if="showAddForm" class="form-overlay">
      <div class="form-container">
        <h3>添加图片</h3>
        <form @submit.prevent="saveImage">
          <div class="form-group">
            <label for="name">图片名称</label>
            <input type="text" id="name" v-model="formData.name" required>
          </div>
          <div class="form-group">
            <label for="path">图片路径</label>
            <input type="text" id="path" v-model="formData.path" required>
          </div>
          <div class="form-group">
            <label for="dynasty">朝代</label>
            <input type="text" id="dynasty" v-model="formData.dynasty">
          </div>
          <div class="form-group">
            <label for="type">类型</label>
            <input type="text" id="type" v-model="formData.type">
          </div>
          <div class="form-group">
            <label for="description">描述</label>
            <textarea id="description" v-model="formData.description"></textarea>
          </div>
          <div class="form-actions">
            <button type="submit" class="save-btn">保存</button>
            <button type="button" @click="cancelForm" class="cancel-btn">取消</button>
          </div>
        </form>
      </div>
    </div>

    <!-- 使用此图片的商品弹窗 -->
    <div v-if="showProductsModal" class="modal-overlay">
      <div class="modal-container">
        <h3>使用此图片的商品</h3>
        <div v-if="productsUsingImage.length > 0">
          <ul class="products-list">
            <li v-for="product in productsUsingImage" :key="product.id">
              {{ product.name }} (ID: {{ product.id }})
            </li>
          </ul>
        </div>
        <div v-else>
          <p>没有商品使用此图片</p>
        </div>
        <button @click="showProductsModal = false" class="close-btn">关闭</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';

const images = ref([]);
const showAddForm = ref(false);
const showProductsModal = ref(false);
const productsUsingImage = ref([]);
const formData = ref({
  name: '',
  path: '',
  dynasty: '',
  type: '',
  description: ''
});

// 获取所有图片
const fetchImages = async () => {
  try {
    const userStr = localStorage.getItem('user');
    if (!userStr) {
      alert('请先登录');
      window.location.href = '/#/login';
      return;
    }
    
    const user = JSON.parse(userStr);
    const token = user.token;
    
    if (!token) {
      alert('登录信息无效，请重新登录');
      window.location.href = '/#/login';
      return;
    }
    
    const response = await fetch('/api/admin/images', {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });
    
    if (response.ok) {
      images.value = await response.json();
    } else if (response.status === 403 || response.status === 401) {
      alert('权限不足，请使用管理员账号登录');
      window.location.href = '/#/login';
    } else {
      alert('获取图片失败: ' + response.status);
      console.error('获取图片失败');
    }
  } catch (error) {
    console.error('获取图片失败:', error);
    alert('获取图片失败: ' + error.message);
  }
};

// 添加图片
const saveImage = async () => {
  try {
    const token = JSON.parse(localStorage.getItem('user')).token;
    const response = await fetch('/api/admin/images', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(formData.value)
    });
    
    if (response.ok) {
      fetchImages();
      cancelForm();
    } else {
      console.error('保存图片失败');
    }
  } catch (error) {
    console.error('保存图片失败:', error);
  }
};

// 查看使用此图片的商品
const viewProducts = async (imageId) => {
  try {
    const token = JSON.parse(localStorage.getItem('user')).token;
    const response = await fetch(`/api/admin/images/${imageId}/products`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });
    
    if (response.ok) {
      productsUsingImage.value = await response.json();
      showProductsModal.value = true;
    } else {
      console.error('获取商品失败');
    }
  } catch (error) {
    console.error('获取商品失败:', error);
  }
};

// 删除图片
const deleteImage = async (imageId) => {
  if (confirm('确定要删除这个图片吗？删除图片会同时删除使用此图片的商品！')) {
    try {
      const token = JSON.parse(localStorage.getItem('user')).token;
      const response = await fetch(`/api/admin/images/${imageId}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      
      if (response.ok) {
        fetchImages();
      } else {
        console.error('删除图片失败');
      }
    } catch (error) {
      console.error('删除图片失败:', error);
    }
  }
};

// 获取图片URL，添加时间戳避免缓存并处理特殊字符
const getImageUrl = (path) => {
  if (!path) return '';
  
  // 修正路径，将'images'替换为'image'
  let correctedPath = path.replace('images/', 'image/');
  
  // 对路径中的特殊字符进行URL编码
  const pathParts = correctedPath.split('/');
  const encodedParts = pathParts.map(part => encodeURIComponent(part));
  correctedPath = encodedParts.join('/');
  
  // 确保路径以/开头
  const imagePath = correctedPath.startsWith('/') ? correctedPath : '/' + correctedPath;
  
  // 添加时间戳，确保每次请求都不同，避免浏览器缓存
  const timestamp = new Date().getTime();
  
  // 检查路径是否已经包含查询参数
  if (imagePath.includes('?')) {
    return `${imagePath}&t=${timestamp}`;
  } else {
    return `${imagePath}?t=${timestamp}`;
  }
};

// 取消表单
const cancelForm = () => {
  showAddForm.value = false;
  formData.value = {
    name: '',
    path: '',
    dynasty: '',
    type: '',
    description: ''
  };
};

onMounted(() => {
  fetchImages();
});
</script>

<style scoped>
.admin-images {
  padding: 20px;
}

h2 {
  color: #333;
  margin-bottom: 20px;
}

.action-bar {
  margin-bottom: 20px;
}

.add-btn {
  padding: 10px 20px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
}

.add-btn:hover {
  background-color: #45a049;
}

.images-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.image-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.image-card:hover {
  transform: translateY(-5px);
}

.image-preview {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.image-info {
  padding: 15px;
}

.image-info h3 {
  margin: 0 0 10px 0;
  color: #333;
}

.image-info p {
  margin: 5px 0;
  color: #666;
}

.description {
  font-size: 14px;
  line-height: 1.4;
  margin-bottom: 15px;
}

.image-actions {
  display: flex;
  gap: 10px;
}

.view-btn,
.delete-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
  flex: 1;
}

.view-btn {
  background-color: #2196F3;
  color: white;
}

.delete-btn {
  background-color: #f44336;
  color: white;
}

.form-overlay,
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.form-container,
.modal-container {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  width: 400px;
  max-width: 90%;
}

.form-container h3,
.modal-container h3 {
  margin-top: 0;
  color: #333;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
  color: #555;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
}

.form-group textarea {
  height: 100px;
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.save-btn,
.cancel-btn,
.close-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
}

.save-btn {
  background-color: #4CAF50;
  color: white;
}

.cancel-btn,
.close-btn {
  background-color: #f0f0f0;
  color: #333;
}

.products-list {
  list-style: none;
  padding: 0;
  margin: 15px 0;
}

.products-list li {
  padding: 8px;
  border-bottom: 1px solid #ddd;
}

.products-list li:last-child {
  border-bottom: none;
}
</style>
