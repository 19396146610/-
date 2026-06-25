import http from './http';

export const fetchCostumePeriods = async () => {
  try {
    return await http.get('/costume-periods');
  } catch (error) {
    console.error('Error fetching costume periods:', error);
    return [];
  }
};

export const fetchCostumePeriodById = async (id) => {
  try {
    return await http.get(`/costume-periods/${id}`);
  } catch (error) {
    console.error(`Error fetching costume period ${id}:`, error);
    return null;
  }
};

export const registerUser = async (user) => {
  try {
    return await http.post('/users/register', user);
  } catch (error) {
    console.error('Error registering user:', error);
    return { error: '注册失败' };
  }
};

export const loginUser = async (user) => {
  try {
    return await http.post('/users/login', user);
  } catch (error) {
    console.error('Error logging in:', error);
    return { error: '登录失败' };
  }
};

export const fetchUserProfile = async () => {
  try {
    return await http.get('/users/profile');
  } catch (error) {
    console.error('Error fetching user profile:', error);
    return null;
  }
};

export const updateUserProfile = async (profile) => {
  try {
    return await http.put('/users/profile', profile);
  } catch (error) {
    console.error('Error updating user profile:', error);
    return { error: '更新失败' };
  }
};

export const fetchAllImages = async () => {
  try {
    return await http.get('/images');
  } catch (error) {
    console.error('Error fetching images:', error);
    return [];
  }
};

export const fetchImagesByDynasty = async (dynasty) => {
  try {
    return await http.get(`/images/dynasty/${dynasty}`);
  } catch (error) {
    console.error(`Error fetching images by dynasty ${dynasty}:`, error);
    return [];
  }
};

export const fetchImagesByType = async (type) => {
  try {
    return await http.get(`/images/type/${type}`);
  } catch (error) {
    console.error(`Error fetching images by type ${type}:`, error);
    return [];
  }
};

export const fetchImagesByDynastyAndType = async (dynasty, type) => {
  try {
    return await http.get(`/images/dynasty/${dynasty}/type/${type}`);
  } catch (error) {
    console.error(`Error fetching images by dynasty ${dynasty} and type ${type}:`, error);
    return [];
  }
};

export const fetchShoppingItems = async () => {
  try {
    const data = await http.get('/products');
    return data.map((item) => {
      const cleanedName = item.name.replace(/旗袍/g, '汉服');
      return {
        id: item.id,
        name: cleanedName,
        price: item.price,
        image: item.imagePath ? '/' + item.imagePath : '',
        description: item.description || '现代汉服，融合传统与现代元素',
        stock: item.stock
      };
    });
  } catch (error) {
    console.error('Error fetching shopping items:', error);
    return [];
  }
};

export const fetchProductById = async (id) => {
  try {
    const item = await http.get(`/products/${id}`);
    const cleanedName = item.name.replace(/旗袍/g, '汉服');
    return {
      id: item.id,
      name: cleanedName,
      price: item.price,
      image: item.imagePath ? '/' + item.imagePath : '',
      description: item.description || '现代汉服，融合传统与现代元素',
      stock: item.stock,
      sales: item.sales,
      views: item.views,
      category: item.category
    };
  } catch (error) {
    console.error(`Error fetching product ${id}:`, error);
    return null;
  }
};

export const reimportShoppingImages = async () => {
  try {
    return await http.post('/images/reimport-shopping');
  } catch (error) {
    console.error('Error reimporting shopping images:', error);
    return { success: false, message: error.message };
  }
};

export const createOrder = async (orderData) => {
  try {
    return await http.post('/orders', orderData);
  } catch (error) {
    console.error('Error creating order:', error);
    return { error: error.message };
  }
};

export const fetchOrders = async () => {
  try {
    return await http.get('/orders');
  } catch (error) {
    console.error('Error fetching orders:', error);
    return [];
  }
};

export const fetchOrderById = async (id) => {
  try {
    return await http.get(`/orders/${id}`);
  } catch (error) {
    console.error(`Error fetching order ${id}:`, error);
    return null;
  }
};

export const addFavorite = async (favoriteData) => {
  try {
    return await http.post('/favorites', favoriteData);
  } catch (error) {
    console.error('Error adding favorite:', error);
    return { error: '添加收藏失败' };
  }
};

export const fetchFavorites = async (username) => {
  try {
    return await http.get(`/favorites/user/${username}`);
  } catch (error) {
    console.error('Error fetching favorites:', error);
    return [];
  }
};

export const removeFavorite = async (username, itemId) => {
  try {
    return await http.delete(`/favorites/user/${username}/item/${itemId}`);
  } catch (error) {
    console.error(`Error removing favorite ${itemId}:`, error);
    return { error: '删除收藏失败' };
  }
};

export const checkFavorite = async (username, itemId) => {
  try {
    return await http.get(`/favorites/user/${username}/item/${itemId}`);
  } catch (error) {
    console.error(`Error checking favorite for item ${itemId}:`, error);
    return false;
  }
};

export const deleteProduct = async (id) => {
  try {
    return await http.delete(`/products/${id}`);
  } catch (error) {
    console.error(`Error deleting product ${id}:`, error);
    return { error: '删除失败' };
  }
};

export const updateProduct = async (id, productData) => {
  try {
    return await http.put(`/products/${id}`, productData);
  } catch (error) {
    console.error(`Error updating product ${id}:`, error);
    return { error: '更新失败' };
  }
};

export const createProduct = async (productData) => {
  try {
    return await http.post('/products', productData);
  } catch (error) {
    console.error('Error creating product:', error);
    return { error: '创建失败' };
  }
};

export const deleteImage = async (id) => {
  try {
    return await http.delete(`/images/${id}`);
  } catch (error) {
    console.error(`Error deleting image ${id}:`, error);
    return { error: '删除失败' };
  }
};

export const generateAIResponse = async (prompt, model = 'deepseek-chat') => {
  try {
    return await http.post('/ai/generate', {
      model,
      prompt,
      temperature: 0.7,
      max_tokens: 1000
    });
  } catch (error) {
    console.error('Error generating AI response:', error);
    return { error: 'AI服务暂时不可用' };
  }
};

export const getAITaskStatus = async (taskId) => {
  try {
    return await http.get(`/ai/status/${taskId}`);
  } catch (error) {
    console.error(`Error getting AI task status ${taskId}:`, error);
    return { status: 'error', error: '查询失败' };
  }
};

export const fetchReviews = async (productId) => {
  try {
    return await http.get(`/reviews/product/${productId}`);
  } catch (error) {
    console.error(`Error fetching reviews for product ${productId}:`, error);
    return [];
  }
};

export const createReview = async (productId, content, rating) => {
  try {
    return await http.post('/reviews', { productId, content, rating });
  } catch (error) {
    console.error('Error creating review:', error);
    return { error: '创建评价失败' };
  }
};
