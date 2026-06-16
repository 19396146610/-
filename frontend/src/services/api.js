// API 服务文件，封装与后端 API 的交互，提供获取中国服饰时期列表和详情的方法
export const API_BASE_URL = '/api';

export const fetchCostumePeriods = async () => {
  try {
    const response = await fetch(`${API_BASE_URL}/costume-periods`);
    if (!response.ok) {
      throw new Error('Failed to fetch costume periods');
    }
    return await response.json();
  } catch (error) {
    // console.error('Error fetching costume periods:', error);
    return [];
  }
};

export const fetchCostumePeriodById = async (id) => {
  try {
    const response = await fetch(`${API_BASE_URL}/costume-periods/${id}`);
    if (!response.ok) {
      throw new Error('Failed to fetch costume period');
    }
    return await response.json();
  } catch (error) {
    // console.error(`Error fetching costume period ${id}:`, error);
    return null;
  }
};

export const registerUser = async (user) => {
  try {
    const response = await fetch(`${API_BASE_URL}/users/register`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(user)
    });
    return await response.json();
  } catch (error) {
    // console.error('Error registering user:', error);
    return { error: '注册失败' };
  }
};

export const loginUser = async (user) => {
  try {
    const response = await fetch(`${API_BASE_URL}/users/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(user)
    });
    return await response.json();
  } catch (error) {
    // console.error('Error logging in:', error);
    return { error: '登录失败' };
  }
};

// 获取所有图片
export const fetchAllImages = async () => {
  try {
    const response = await fetch(`${API_BASE_URL}/images`);
    if (!response.ok) {
      throw new Error('Failed to fetch images');
    }
    return await response.json();
  } catch (error) {
    // console.error('Error fetching images:', error);
    return [];
  }
};

// 根据朝代获取图片
export const fetchImagesByDynasty = async (dynasty) => {
  try {
    const response = await fetch(`${API_BASE_URL}/images/dynasty/${dynasty}`);
    if (!response.ok) {
      throw new Error('Failed to fetch images by dynasty');
    }
    return await response.json();
  } catch (error) {
    // console.error(`Error fetching images by dynasty ${dynasty}:`, error);
    return [];
  }
};

// 根据类型获取图片
export const fetchImagesByType = async (type) => {
  try {
    const response = await fetch(`${API_BASE_URL}/images/type/${type}`);
    if (!response.ok) {
      throw new Error('Failed to fetch images by type');
    }
    return await response.json();
  } catch (error) {
    // console.error(`Error fetching images by type ${type}:`, error);
    return [];
  }
};

// 根据朝代和类型获取图片
export const fetchImagesByDynastyAndType = async (dynasty, type) => {
  try {
    const response = await fetch(`${API_BASE_URL}/images/dynasty/${dynasty}/type/${type}`);
    if (!response.ok) {
      throw new Error('Failed to fetch images by dynasty and type');
    }
    return await response.json();
  } catch (error) {
    // console.error(`Error fetching images by dynasty ${dynasty} and type ${type}:`, error);
    return [];
  }
};



// 获取购物商品列表
export const fetchShoppingItems = async () => {
  try {
    const response = await fetch('/api/products');

    if (!response.ok) {
      throw new Error('Failed to fetch shopping items');
    }

    const data = await response.json();

    // 处理商品数据，确保不包含"旗袍"名称
    const processedData = data.map((item) => {
      // 替换商品名称中的"旗袍"为"汉服"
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

    return processedData;
  } catch (error) {
    // 当API不可用时，返回空数组
    return [];
  }
};



// 调用后端API重新导入购物图片到数据库
export const reimportShoppingImages = async () => {
  try {
    const response = await fetch('/api/images/reimport-shopping', {
      method: 'POST'
    });
    if (!response.ok) {
      throw new Error('Failed to reimport shopping images');
    }
    return await response.json();
  } catch (error) {
    // console.error('Error reimporting shopping images:', error);
    return { success: false, message: error.message };
  }
};

// 创建订单
export const createOrder = async (orderData) => {
  try {
    const response = await fetch('/api/orders', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(orderData)
    });
    
    if (!response.ok) {
      let errorMessage = '创建订单失败';
      try {
        const errorData = await response.json();
        errorMessage = errorData.error || JSON.stringify(errorData);
      } catch (e) {
        // 如果响应不是JSON格式，尝试获取文本
        try {
          errorMessage = await response.text();
        } catch (e2) {
          errorMessage = `HTTP错误: ${response.status}`;
        }
      }
      throw new Error(errorMessage);
    }
    
    return await response.json();
  } catch (error) {
    // console.error('Error creating order:', error);
    return { error: error.message };
  }
};