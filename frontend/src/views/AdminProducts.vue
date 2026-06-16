<template>
  <div class="admin-products">
    <h2>商品管理</h2>
    <div class="action-bar">
      <button @click="showAddForm = true" class="add-btn">添加商品</button>
    </div>
    
    <table class="products-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>名称</th>
          <th>价格</th>
          <th>库存</th>
          <th>分类</th>
          <th>图片</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="product in products" :key="product.id">
          <td>{{ product.id }}</td>
          <td>{{ product.name }}</td>
          <td>{{ product.price }}</td>
          <td>{{ product.stock }}</td>
          <td>{{ product.category }}</td>
          <td>
            <img v-if="product.imagePath" :src="getImageUrl(product.imagePath)" alt="商品图片" class="product-image">
            <span v-else>无图片</span>
          </td>
          <td>
            <button @click="editProduct(product)" class="edit-btn">编辑</button>
            <button @click="deleteProduct(product.id)" class="delete-btn">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 添加/编辑商品表单 -->
    <div v-if="showAddForm || showEditForm" class="form-overlay">
      <div class="form-container">
        <h3>{{ showEditForm ? '编辑商品' : '添加商品' }}</h3>
        <form @submit.prevent="saveProduct">
          <div class="form-group">
            <label for="name">商品名称</label>
            <input type="text" id="name" v-model="formData.name" required>
          </div>
          <div class="form-group">
            <label for="description">商品描述</label>
            <textarea id="description" v-model="formData.description"></textarea>
          </div>
          <div class="form-group">
            <label for="price">价格</label>
            <input type="number" id="price" v-model.number="formData.price" step="0.01" required>
          </div>
          <div class="form-group">
            <label for="stock">库存</label>
            <input type="number" id="stock" v-model.number="formData.stock" required>
          </div>
          <div class="form-group">
            <label for="imagePath">图片路径</label>
            <input type="text" id="imagePath" v-model="formData.imagePath">
          </div>
          <div class="form-group">
            <label for="category">分类</label>
            <input type="text" id="category" v-model="formData.category" required>
          </div>
          <div class="form-actions">
            <button type="submit" class="save-btn">保存</button>
            <button type="button" @click="cancelForm" class="cancel-btn">取消</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';

const products = ref([]);
const showAddForm = ref(false);
const showEditForm = ref(false);
const formData = ref({
  id: null,
  name: '',
  description: '',
  price: 0,
  stock: 0,
  imagePath: '',
  category: ''
});

// 获取所有商品
const fetchProducts = async () => {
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
    
    const response = await fetch('/api/admin/products', {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });
    
    if (response.ok) {
      products.value = await response.json();
    } else if (response.status === 403 || response.status === 401) {
      alert('权限不足，请使用管理员账号登录');
      window.location.href = '/#/login';
    } else {
      alert('获取商品失败: ' + response.status);
      console.error('获取商品失败');
    }
  } catch (error) {
    console.error('获取商品失败:', error);
    alert('获取商品失败: ' + error.message);
  }
};

// 添加商品
const saveProduct = async () => {
  try {
    const token = JSON.parse(localStorage.getItem('user')).token;
    const url = formData.value.id 
      ? `/api/admin/products/${formData.value.id}`
      : '/api/admin/products';
    const method = formData.value.id ? 'PUT' : 'POST';
    
    const response = await fetch(url, {
      method,
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(formData.value)
    });
    
    if (response.ok) {
      fetchProducts();
      cancelForm();
    } else {
      console.error('保存商品失败');
    }
  } catch (error) {
    console.error('保存商品失败:', error);
  }
};

// 编辑商品
const editProduct = (product) => {
  formData.value = { ...product };
  showEditForm.value = true;
};

// 删除商品
const deleteProduct = async (id) => {
  if (confirm('确定要删除这个商品吗？')) {
    try {
      const token = JSON.parse(localStorage.getItem('user')).token;
      const response = await fetch(`/api/admin/products/${id}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      
      if (response.ok) {
        fetchProducts();
      } else {
        console.error('删除商品失败');
      }
    } catch (error) {
      console.error('删除商品失败:', error);
    }
  }
};

// 获取图片URL，添加时间戳避免缓存并处理特殊字符
const getImageUrl = (path) => {
  if (!path) return '';
  
  // 确保路径以/开头
  let imagePath = path.startsWith('/') ? path : '/' + path;
  
  // 对路径中的特殊字符进行URL编码
  const pathParts = imagePath.split('/');
  const encodedParts = pathParts.map(part => encodeURIComponent(part));
  imagePath = encodedParts.join('/');
  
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
  showEditForm.value = false;
  formData.value = {
    id: null,
    name: '',
    description: '',
    price: 0,
    stock: 0,
    imagePath: '',
    category: ''
  };
};

onMounted(() => {
  fetchProducts();
});
</script>

<style scoped>
.admin-products {
  padding: 20px;
  min-height: 100vh;
}

h2 {
  color: #fff;
  margin-bottom: 20px;
  font-size: 1.8rem;
  text-shadow: 0 2px 10px rgba(255, 182, 193, 0.3);
}

.action-bar {
  margin-bottom: 20px;
}

.add-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, #ff6b9d 0%, #c44569 100%);
  color: white;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  font-weight: bold;
  font-size: 1rem;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(255, 107, 157, 0.4);
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 157, 0.6);
}

.products-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  overflow: hidden;
}

.products-table th,
.products-table td {
  padding: 14px 16px;
  text-align: left;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  color: #e0e0e0;
}

.products-table th {
  background: linear-gradient(135deg, rgba(255, 182, 193, 0.2) 0%, rgba(147, 112, 219, 0.2) 100%);
  font-weight: bold;
  color: #fff;
  text-transform: uppercase;
  font-size: 0.85rem;
  letter-spacing: 0.1em;
}

.product-image {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
}

.edit-btn,
.delete-btn {
  padding: 5px 10px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-right: 5px;
}

.edit-btn {
  background-color: #2196F3;
  color: white;
}

.delete-btn {
  background-color: #f44336;
  color: white;
}

.form-overlay {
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

.form-container {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  width: 400px;
  max-width: 90%;
}

.form-container h3 {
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
.cancel-btn {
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

.cancel-btn {
  background-color: #f0f0f0;
  color: #333;
}
</style>
