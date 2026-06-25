<!-- 购物页面组件，展示现代服饰商品并实现购物功能 -->
<template>
  <div class="shopping-page">
    <!-- Hero Section -->
    <div class="shopping-hero">
      <div class="hero-content">
        <h1 class="font-art gold-gradient-text">现代服饰</h1>
        <p class="subtitle">传承经典，融合现代</p>
        <p class="desc">精选融合传统元素的现代服饰，让传统文化在现代生活中焕发新的生命力</p>
      </div>
    </div>
    
    <!-- Shopping Cart Floating Button -->
    <div v-if="$route.path === '/shopping'" class="cart-floating-btn" @click="toggleCart">
      <span class="cart-icon">🛒</span>
      <span class="cart-count" v-if="cart.length > 0">{{ cart.length }}</span>
    </div>
    
    <!-- Products Section -->
    <div class="products-section">
      <div class="section-header">
        <h2 class="font-display">商品列表</h2>
        <div class="section-line"></div>
      </div>
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <div class="loading-spinner"></div>
        <p>加载商品中...</p>
      </div>
      
      <!-- 商家信息 -->
      <div v-if="currentSeller" class="seller-info-section">
        <div class="seller-info-card">
          <div class="seller-avatar">
            <img :src="currentSeller.avatar" :alt="currentSeller.name" />
          </div>
          <div class="seller-details">
            <h2 class="seller-name">{{ currentSeller.name }}</h2>
            <div class="seller-rating">
              <span class="stars">{{ '⭐'.repeat(Math.floor(currentSeller.rating)) }}{{ currentSeller.rating % 1 >= 0.5 ? '⭐' : '' }}</span>
              <span class="rating-text">{{ currentSeller.rating }}分</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 商品列表 -->
      <div v-else class="products-grid">
        <div 
          v-for="(item, index) in filteredItems" 
          :key="item.id"
          class="product-card"
          :style="{ animationDelay: `${index * 0.1}s` }"
          @click="navigateToProduct(item)"
        >
          <div class="product-image">
            <img :src="getProductImageUrl(item.image)" :alt="item.name" />
          </div>
          <div class="product-info">
            <h3 class="product-name">{{ item.name }}</h3>
            <p class="product-price">¥{{ item.price }}</p>
            <button class="add-to-cart-btn" @click.stop="addToCart(item)">
              加入购物车
            </button>
          </div>
        </div>
        
        <!-- 空状态 -->
        <div v-if="filteredItems.length === 0" class="empty-products">
          <p>暂无商品</p>
        </div>
      </div>
    </div>
    
    <!-- Side Cart -->
    <div class="side-cart" :class="{ 'open': showCart }">
      <div class="side-cart-header">
        <h3>购物车 ({{ cart.length }})</h3>
        <button class="close-cart-btn" @click="toggleCart">×</button>
      </div>
      <div class="side-cart-items">
        <div v-if="cart.length === 0" class="empty-cart">
          <p>购物车为空</p>
          <button class="continue-shopping-btn" @click="toggleCart">继续购物</button>
        </div>
        <div v-else>
          <div v-for="(item, index) in cart" :key="index" class="cart-item">
            <div class="cart-item-image">
              <img :src="getProductImageUrl(item.image)" :alt="item.name" />
            </div>
            <div class="cart-item-info">
              <h4>{{ item.name }}</h4>
              <p>¥{{ item.price }}</p>
              <div v-if="item.size" class="cart-item-spec">
                尺码: {{ item.size }}
              </div>
              <div v-if="item.height" class="cart-item-spec">
                身高: {{ item.height }}
              </div>
              <div class="cart-item-quantity">
                <button @click="updateQuantity(index, item.quantity - 1)" class="quantity-btn">-</button>
                <span class="quantity">{{ item.quantity }}</span>
                <button @click="updateQuantity(index, item.quantity + 1)" class="quantity-btn">+</button>
              </div>
            </div>
            <button class="remove-item-btn" @click="removeFromCart(index)">
              <span>×</span>
            </button>
          </div>
        </div>
      </div>
      <div class="side-cart-footer" v-if="cart.length > 0">
        <div class="cart-total">
          <span>总计:</span>
          <span class="total-price">¥{{ calculateTotal() }}</span>
        </div>
        <button class="checkout-btn" @click="showCheckoutModal = true; toggleCart()">结算</button>
      </div>
    </div>
    
    <!-- Cart Overlay -->
    <div class="cart-overlay" v-if="showCart" @click="toggleCart"></div>
    
    <!-- Checkout Modal -->
    <div class="modal-overlay" v-if="showCheckoutModal" @click="showCheckoutModal = false">
      <div class="checkout-modal" @click.stop>
        <div class="modal-header">
          <h3>结算</h3>
          <button class="close-modal-btn" @click="showCheckoutModal = false">×</button>
        </div>
        <div class="modal-body">
          <!-- Address Section -->
          <div class="address-section">
            <h4>收货地址</h4>
            <div class="address-list">
              <div 
                v-for="(address, index) in addresses" 
                :key="index"
                class="address-item" 
                :class="{ 'active': selectedAddress === index }"
                @click="selectedAddress = index"
              >
                <div class="address-info">
                  <div class="address-name">{{ address.name }}</div>
                  <div class="address-phone">{{ address.phone }}</div>
                  <div class="address-detail">{{ address.detail }}</div>
                </div>
                <div class="address-select">
                  <div v-if="selectedAddress === index" class="select-mark">✓</div>
                </div>
              </div>
              <div class="add-address-btn" @click="showAddressModal = true">
                <span>+ 添加新地址</span>
              </div>
            </div>
          </div>
          
          <!-- Order Summary -->
          <div class="order-summary">
            <h4>订单摘要</h4>
            <div class="summary-item" v-for="(item, index) in cart" :key="index">
              <span>{{ item.name }}</span>
              <span>¥{{ item.price }}</span>
            </div>
            <div class="summary-total">
              <span>总计:</span>
              <span>¥{{ calculateTotal() }}</span>
            </div>
          </div>
          
          <!-- Payment Method -->
          <div class="payment-section">
            <h4>支付方式</h4>
            <div class="payment-options">
              <div 
                v-for="(payment, index) in paymentMethods" 
                :key="index"
                class="payment-option" 
                :class="{ 'active': selectedPayment === index }"
                @click="selectedPayment = index"
              >
                <span>{{ payment.name }}</span>
                <div v-if="selectedPayment === index" class="select-mark">✓</div>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showCheckoutModal = false">取消</button>
          <button class="confirm-btn" @click="processCheckout">确认支付</button>
        </div>
      </div>
    </div>
    
    <!-- Add Address Modal -->
    <div class="modal-overlay" v-if="showAddressModal" @click="showAddressModal = false">
      <div class="address-modal" @click.stop>
        <div class="modal-header">
          <h3>添加收货地址</h3>
          <button class="close-modal-btn" @click="showAddressModal = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>收货人</label>
            <input type="text" v-model="newAddress.name" placeholder="请输入收货人姓名">
          </div>
          <div class="form-group">
            <label>手机号码</label>
            <input type="tel" v-model="newAddress.phone" placeholder="请输入手机号码">
          </div>
          <div class="form-group">
            <label>详细地址</label>
            <textarea v-model="newAddress.detail" placeholder="请输入详细地址"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showAddressModal = false">取消</button>
          <button class="confirm-btn" @click="addAddress">保存地址</button>
        </div>
      </div>
    </div>
    
    <!-- Payment Success Modal -->
    <div class="modal-overlay" v-if="showPaymentSuccessModal" @click="showPaymentSuccessModal = false">
      <div class="success-modal" @click.stop>
        <div class="modal-header">
          <h3>支付成功</h3>
          <button class="close-modal-btn" @click="showPaymentSuccessModal = false">×</button>
        </div>
        <div class="modal-body">
          <div class="success-icon">
            <svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
              <polyline points="22 4 12 14.01 9 11.01"></polyline>
            </svg>
          </div>
          <h4 class="success-title">订单提交成功！</h4>
          <p class="success-message">您的订单已提交，我们将尽快为您发货</p>
          <div class="order-info">
            <div class="info-item">
              <span class="info-label">订单号：</span>
              <span class="info-value">{{ generateOrderNumber() }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">支付方式：</span>
              <span class="info-value">{{ paymentMethods[selectedPayment].name }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">商品数量：</span>
              <span class="info-value">{{ cart.length }}件</span>
            </div>
            <div class="info-item">
              <span class="info-label">总计：</span>
              <span class="info-value total-price">¥{{ calculateTotal() }}</span>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="confirm-btn success-btn" @click="showPaymentSuccessModal = false; $router.push('/shopping')">
            继续购物
          </button>
        </div>
      </div>
    </div>
    

  </div>
</template>

<script>
import { fetchShoppingItems, createOrder } from '../services/api.js';
import { useCartStore } from '../store/cart';

export default {
  name: 'Shopping',
  data() {
    return {
      shoppingItems: [],
      filteredItems: [],
      showCart: false,
      loading: true,
      currentSeller: null,
      // 结算相关
      showCheckoutModal: false,
      showAddressModal: false,
      // 收货地址
      addresses: [
        {
          name: '张三',
          phone: '13800138000',
          detail: '北京市朝阳区建国路88号SOHO现代城'
        },
        {
          name: '李四',
          phone: '13900139000',
          detail: '上海市浦东新区陆家嘴金融中心'
        }
      ],
      selectedAddress: 0,
      newAddress: {
        name: '',
        phone: '',
        detail: ''
      },
      // 支付方式
      paymentMethods: [
        { name: '微信支付' },
        { name: '支付宝' },
        { name: '银行卡' }
      ],
      selectedPayment: 0,
      // 支付成功模态框
      showPaymentSuccessModal: false,
      // 用于跟踪已打印的图片地址，避免重复打印
      printedProductUrls: new Set()
    };
  },
  computed: {
    cart() {
      return this.cartStore.items;
    },
    totalPrice() {
      return this.cartStore.totalPrice;
    }
  },
  created() {
    this.cartStore = useCartStore();
    this.cartStore.loadFromLocalStorage();
    document.addEventListener('visibilitychange', this.handleVisibilityChange);
  },
  async mounted() {
      // 先获取商品数据，确保页面内容加载完成
      await this.fetchShoppingItems();
      
      // 处理URL参数，确保商品被添加到购物车
      const { openCart, checkout, productId, productName, productPrice, productImage, size, height } = this.$route.query;
      
      let hasProduct = false;
      // 如果有商品信息，添加到购物车
      if (productId) {
        const product = {
          id: parseInt(productId),
          name: productName,
          price: parseFloat(productPrice),
          image: productImage,
          description: '',
          size: size,
          height: height
        };
        this.cartStore.addItem(product);
        hasProduct = true;
      }
      
      // 清除URL参数，防止刷新页面时再次触发
      if (openCart || checkout || productId) {
        this.$router.replace({ query: {} });
      }
      
      // 打开购物车或结算模态框（在数据加载完成后）
      if (openCart === 'true' && (hasProduct || this.cart.length > 0)) {
        this.showCart = true;
      } else if (checkout === 'true' && (hasProduct || this.cart.length > 0)) {
        this.showCheckoutModal = true;
      }
    },
  // 添加路由守卫，当路由变化时处理参数
  watch: {
    '$route.query': {
      handler: function(query) {
        // 处理URL参数
        const { openCart, checkout, productId, productName, productPrice, productImage, size, height } = query;
        
        let hasProduct = false;
        // 如果有商品信息，添加到购物车
        if (productId) {
          const product = {
            id: parseInt(productId),
            name: productName,
            price: parseFloat(productPrice),
            image: productImage,
            description: '',
            size: size,
            height: height
          };
          this.cartStore.addItem(product);
          hasProduct = true;
        }
        
        // 打开购物车或结算模态框
        if (openCart === 'true' && (hasProduct || this.cart.length > 0)) {
          this.showCart = true;
        } else if (checkout === 'true' && (hasProduct || this.cart.length > 0)) {
          this.showCheckoutModal = true;
        }
      },
      immediate: false
    }
  },
  beforeUnmount() {
    document.removeEventListener('visibilitychange', this.handleVisibilityChange);
  },
  methods: {
    // 处理页面可见性变化
    handleVisibilityChange() {
      if (document.visibilityState === 'visible') {
        // console.log('页面重新可见，刷新商品数据');
        this.fetchShoppingItems();
      }
    },
    // 从 API获取购物商品
    async fetchShoppingItems() {
      // console.log('=== 获取购物商品 ===');
      this.loading = true;
      try {
        const items = await fetchShoppingItems();
        
        // 直接使用后端返回的商品数据，不再生成随机商家信息
        const itemsWithId = items.map((item, index) => {
          return {
            ...item,
            id: item.id || index + 1
          };
        });
        
        // 打印每个商品的图片地址，每个地址只打印一次
        itemsWithId.forEach(item => {
          if (item.image && !this.printedProductUrls.has(item.image)) {
            // console.log('购物商品图片地址:', item.image);
            this.printedProductUrls.add(item.image);
          }
        });
        
        this.shoppingItems = itemsWithId;
        
        // 显示所有商品
        this.filteredItems = itemsWithId;
        this.currentSeller = null;
        
        // console.log('获取到的购物商品数量:', itemsWithId.length);
        // console.log('过滤后的商品数量:', this.filteredItems.length);
      } catch (error) {
        // console.error('获取购物商品失败:', error);
        this.shoppingItems = [];
        this.filteredItems = [];
      } finally {
        this.loading = false;
      }
    },
    // 添加商品到购物车
    addToCart(item) {
      // console.log('添加商品到购物车:', item);
      this.cartStore.addItem(item);
      // console.log('购物车当前状态:', this.cart);
      this.showToast('商品已成功加入购物车');
    },
    // 显示提示
    showToast(message) {
      // 显示自定义提示
      const toast = document.createElement('div');
      toast.className = 'toast';
      toast.textContent = message;
      document.body.appendChild(toast);
      
      setTimeout(() => {
        toast.classList.add('show');
      }, 100);
      
      setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => {
          document.body.removeChild(toast);
        }, 300);
      }, 2000);
    },
    // 从购物车移除商品
    removeFromCart(index) {
      // console.log('从购物车移除商品，索引:', index);
      this.cartStore.removeItem(index);
      // console.log('购物车当前状态:', this.cart);
    },
    // 更新商品数量
    updateQuantity(index, quantity) {
      // console.log('更新商品数量，索引:', index, '数量:', quantity);
      this.cartStore.updateQuantity(index, quantity);
      // console.log('购物车当前状态:', this.cart);
    },
    // 计算购物车总价
    calculateTotal() {
      return this.cartStore.totalPrice;
    },
    // 切换购物车显示/隐藏
    toggleCart() {
      this.showCart = !this.showCart;
    },
    // 添加收货地址
    addAddress() {
      if (!this.newAddress.name || !this.newAddress.phone || !this.newAddress.detail) {
        alert('请填写完整的地址信息');
        return;
      }
      this.addresses.push({ ...this.newAddress });
      this.selectedAddress = this.addresses.length - 1;
      this.newAddress = { name: '', phone: '', detail: '' };
      this.showAddressModal = false;
    },
    // 处理结算
    async processCheckout() {
      if (this.cart.length === 0) return;
      
      const address = this.addresses[this.selectedAddress];
      const payment = this.paymentMethods[this.selectedPayment];
      
      // 构建订单数据
      const orderData = {
        userId: 1,
        recipientName: address.name,
        recipientPhone: address.phone,
        recipientAddress: address.detail,
        paymentMethod: payment.name,
        items: this.cart.map(item => ({
          productId: item.id,
          quantity: item.quantity || 1
        }))
      };
      
      // 调用后端API创建订单
      const result = await createOrder(orderData);
      
      if (result.error) {
        // 订单创建失败
        alert(result.error);
        return;
      }
      
      // 订单创建成功，显示支付成功提示
      this.showPaymentSuccessModal = true;
      
      // 延迟清空购物车，确保支付成功提示已经显示
      setTimeout(() => {
        // 清空购物车
        this.cartStore.clearCart();
        this.showCheckoutModal = false;
        // 刷新商品数据，更新库存显示
        this.fetchShoppingItems();
      }, 1000);
    },

    // 导航到商品详情页
    navigateToProduct(product) {
      this.$router.push(`/product/${product.id}`);
    },
    // 获取商品图片URL
    getProductImageUrl(imagePath) {
      if (!imagePath) return '/image/default.jpg';
      
      if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
        return imagePath;
      }
      
      if (imagePath.startsWith('/image/')) {
        // 如果已经是 /image/ 开头的路径，直接返回
        return imagePath;
      }
      
      if (imagePath.startsWith('images/')) {
        const pathParts = imagePath.substring(7).split('/');
        const encodedParts = pathParts.map(part => encodeURIComponent(part));
        return `/image/${encodedParts.join('/')}`;
      }
      
      if (imagePath.startsWith('image/')) {
        const pathParts = imagePath.substring(6).split('/');
        const encodedParts = pathParts.map(part => encodeURIComponent(part));
        return `/image/${encodedParts.join('/')}`;
      }
      
      if (!imagePath.startsWith('/')) {
        if (imagePath.includes('/')) {
          const pathParts = imagePath.split('/');
          const encodedParts = pathParts.map(part => encodeURIComponent(part));
          return `/image/${encodedParts.join('/')}`;
        } else {
          return `/image/购物/${encodeURIComponent(imagePath)}`;
        }
      }
      
      return imagePath;
    },
    // 生成订单号
    generateOrderNumber() {
      const timestamp = Date.now();
      const random = Math.floor(Math.random() * 10000);
      return `ORD${timestamp}${random}`;
    }
  }
};
</script>

<style scoped>
.shopping-page {
  min-height: 100vh;
  position: relative;
}

/* Shopping Cart Floating Button */
.cart-floating-btn {
  position: fixed;
  bottom: 2rem;
  right: 2rem;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #bf953f, #b38728);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 10px 30px rgba(191, 149, 63, 0.4);
  z-index: 999;
  transition: all 0.3s ease;
}

.cart-floating-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 15px 40px rgba(191, 149, 63, 0.6);
}

.cart-icon {
  font-size: 1.5rem;
}

.cart-count {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #ef4444;
  color: #fff;
  font-size: 0.8rem;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* Side Cart */
.side-cart {
  position: fixed;
  top: 0;
  right: -400px;
  width: 350px;
  height: 100vh;
  background: var(--card-bg);
  border-left: 1px solid var(--border);
  box-shadow: -10px 0 30px rgba(0, 0, 0, 0.3);
  transition: right 0.3s ease;
  z-index: 1000;
  display: flex;
  flex-direction: column;
}

.side-cart.open {
  right: 0;
}

.side-cart-header {
  padding: 2rem;
  border-bottom: 1px solid rgba(191, 149, 63, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.side-cart-header h3 {
  color: #f5f5f5;
  font-family: 'ZCOOL XiaoWei', serif;
  margin: 0;
}

.close-cart-btn {
  background: transparent;
  border: 1px solid #888;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #888;
  font-size: 1.2rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.close-cart-btn:hover {
  background: #ef4444;
  color: #fff;
  border-color: #ef4444;
}

.side-cart-items {
  flex: 1;
  padding: 1rem 2rem;
  overflow-y: auto;
}

.empty-cart {
  text-align: center;
  padding: 4rem 0;
  color: #888;
}

.continue-shopping-btn {
  margin-top: 1rem;
  background: linear-gradient(135deg, #bf953f, #b38728);
  border: none;
  border-radius: 50px;
  padding: 0.5rem 1.5rem;
  color: #000;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.continue-shopping-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(191, 149, 63, 0.4);
}

.side-cart-footer {
  padding: 2rem;
  border-top: 1px solid rgba(191, 149, 63, 0.1);
}

.cart-total {
  display: flex;
  justify-content: space-between;
  margin-bottom: 1.5rem;
  color: #888;
}

.cart-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
  transition: opacity 0.3s ease;
}

/* Loading State */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 6rem 0;
  color: #888;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 3px solid rgba(191, 149, 63, 0.3);
  border-top: 3px solid #bf953f;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.empty-products {
  text-align: center;
  padding: 4rem 0;
  color: #888;
}

/* 商家信息部分 */
.seller-info-section {
  margin-bottom: 2rem;
}

.seller-info-card {
  display: flex;
  align-items: center;
  padding: 1.5rem;
  background: rgba(191, 149, 63, 0.1);
  border-radius: 10px;
  margin-bottom: 2rem;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.seller-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  margin-right: 1.5rem;
}

.seller-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.seller-details {
  flex: 1;
}

.seller-name {
  font-size: 1.5rem;
  margin: 0 0 0.5rem 0;
  color: #fcf6ba;
  font-weight: bold;
}

.seller-rating {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #888;
  font-size: 1rem;
}

.seller-rating .stars {
  color: #bf953f;
}

/* Hero Section */
.shopping-hero {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 2rem;
  position: relative;
  overflow: hidden;
}

.hero-content {
  position: relative;
  z-index: 2;
  max-width: 800px;
}

.hero-content h1 {
  font-size: clamp(3rem, 8vw, 6rem);
  margin-bottom: 1rem;
  filter: drop-shadow(0 0 20px rgba(191, 149, 63, 0.5));
}

.subtitle {
  color: #bf953f;
  font-size: 1.5rem;
  margin-bottom: 1.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.1em;
}

.desc {
  color: #888;
  font-size: 1.1rem;
  line-height: 1.8;
  font-family: 'ZCOOL XiaoWei', serif;
}

/* Products Section */
.products-section {
  padding: 6rem 2rem;
}

.section-header {
  text-align: center;
  margin-bottom: 4rem;
}

.section-header h2 {
  font-size: 2.5rem;
  color: #f5f5f5;
  margin-bottom: 1rem;
  letter-spacing: 0.15em;
}

.section-line {
  width: 80px;
  height: 3px;
  background: linear-gradient(90deg, transparent, #bf953f, transparent);
  margin: 0 auto;
  border-radius: 2px;
}

.products-grid {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2.5rem;
}

.product-card {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: 1.5rem;
  overflow: hidden;
  transition: all 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  opacity: 0;
  animation: fadeInUp 0.8s ease-out forwards;
  position: relative;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-15px) scale(1.02);
  border-color: rgba(191, 149, 63, 0.4);
  box-shadow: 
    0 30px 60px rgba(0, 0, 0, 0.4),
    0 0 50px rgba(191, 149, 63, 0.15);
}

.product-image {
  height: 300px;
  overflow: hidden;
  position: relative;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.product-card:hover .product-image img {
  transform: scale(1.1);
}

.product-info {
  padding: 2rem;
  text-align: center;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.product-name {
  font-size: 1.3rem;
  font-weight: bold;
  color: #f5f5f5;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.product-price {
  font-size: 1.5rem;
  color: #bf953f;
  margin-bottom: 1.5rem;
  font-weight: bold;
}

.add-to-cart-btn {
  background: linear-gradient(135deg, #bf953f, #b38728);
  border: none;
  border-radius: 50px;
  padding: 0.8rem 2rem;
  color: #000;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
  margin-top: auto;
  margin-bottom: 0;
  align-self: center;
}

.add-to-cart-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(191, 149, 63, 0.4);
}



/* Cart Item Styles */
.cart-item {
  display: flex;
  align-items: center;
  padding: 1.5rem 0;
  border-bottom: 1px solid rgba(191, 149, 63, 0.1);
}

.cart-item:last-child {
  border-bottom: none;
}

.cart-item-image {
  width: 80px;
  height: 80px;
  border-radius: 0.5rem;
  overflow: hidden;
  margin-right: 1.5rem;
}

.cart-item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cart-item-info h4 {
  color: #f5f5f5;
  margin-bottom: 0.5rem;
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 0.9rem;
}

.cart-item-info p {
  color: #bf953f;
  font-weight: bold;
  font-size: 0.9rem;
  margin-bottom: 0.5rem;
}

.cart-item-spec {
  font-size: 0.8rem;
  color: #888;
  margin-bottom: 0.3rem;
}

.cart-item-quantity {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-top: 0.5rem;
}

.quantity-btn {
  width: 24px;
  height: 24px;
  border: 1px solid #bf953f;
  border-radius: 50%;
  background: transparent;
  color: #bf953f;
  font-size: 1rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.quantity-btn:hover {
  background: #bf953f;
  color: #000;
}

.quantity {
  min-width: 30px;
  text-align: center;
  color: #f5f5f5;
  font-size: 0.9rem;
}

.remove-item-btn {
  background: transparent;
  border: 1px solid #ef4444;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ef4444;
  font-size: 1.2rem;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-left: auto;
}

.remove-item-btn:hover {
  background: #ef4444;
  color: #fff;
  transform: scale(1.1);
}

.checkout-btn {
  width: 100%;
  background: linear-gradient(135deg, #10b981, #059669);
  border: none;
  border-radius: 50px;
  padding: 1rem;
  color: #fff;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
  margin-top: 1.5rem;
}

.checkout-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(16, 185, 129, 0.4);
}

/* Animations */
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

/* 提示框 */
.toast {
  position: fixed;
  top: 20px;
  right: 20px;
  background: rgba(191, 149, 63, 0.9);
  color: #000;
  padding: 1rem 2rem;
  border-radius: 50px;
  font-weight: bold;
  transform: translateX(400px);
  transition: transform 0.3s ease;
  z-index: 3000;
}

.toast.show {
  transform: translateX(0);
}

/* Responsive Design */
@media (max-width: 768px) {
  .shopping-hero {
    min-height: 50vh;
    padding: 1.5rem;
  }
  
  .hero-content h1 {
    font-size: clamp(2.5rem, 10vw, 4rem);
  }
  
  .products-section,
  .cart-section {
    padding: 4rem 1.5rem;
  }
  
  .products-grid {
    grid-template-columns: 1fr;
    gap: 2rem;
  }
  
  .cart-container {
    grid-template-columns: 1fr;
    gap: 2rem;
  }
  
  .cart-item {
    flex-direction: column;
    text-align: center;
    padding: 1.5rem;
  }
  
  .cart-item-image {
    margin-right: 0;
    margin-bottom: 1rem;
  }
  
  .remove-item-btn {
    margin-left: 0;
    margin-top: 1rem;
  }
}

/* Modal Styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 3000;
  backdrop-filter: blur(5px);
}

.checkout-modal,
.address-modal,
.ai-modal,
.success-modal {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: 1.5rem;
  width: 90%;
  max-width: 600px;
  max-height: 80vh;
  overflow-y: auto;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.5);
}

.ai-modal {
  max-width: 700px;
}

.success-modal {
  max-width: 500px;
  text-align: center;
}

/* 支付成功模态框样式 */
.success-icon {
  margin: 2rem 0;
  color: #10b981;
  display: flex;
  justify-content: center;
}

.success-icon svg {
  animation: successBounce 0.6s ease-out;
}

.success-title {
  font-size: 1.5rem;
  margin: 0 0 1rem 0;
  color: #fcf6ba;
  font-weight: bold;
}

.success-message {
  color: #888;
  margin: 0 0 2rem 0;
  font-size: 1rem;
}

.order-info {
  background: rgba(191, 149, 63, 0.1);
  border-radius: 8px;
  padding: 1.5rem;
  margin-bottom: 2rem;
  text-align: left;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.8rem;
  font-size: 0.9rem;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-label {
  color: #888;
}

.info-value {
  color: #f5f5f5;
  font-weight: 500;
}

.info-value.total-price {
  color: #10b981;
  font-weight: bold;
  font-size: 1rem;
}

.success-btn {
  background: linear-gradient(135deg, #10b981, #059669);
  border: none;
  border-radius: 50px;
  padding: 0.8rem 2rem;
  color: #fff;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 100%;
}

.success-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(16, 185, 129, 0.4);
}

/* 动画 */
@keyframes successBounce {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.modal-header {
  padding: 2rem;
  border-bottom: 1px solid rgba(191, 149, 63, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  color: #f5f5f5;
  font-family: 'ZCOOL XiaoWei', serif;
  margin: 0;
}

.close-modal-btn {
  background: transparent;
  border: 1px solid #888;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #888;
  font-size: 1.2rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.close-modal-btn:hover {
  background: #ef4444;
  color: #fff;
  border-color: #ef4444;
}

.modal-body {
  padding: 2rem;
}

.modal-footer {
  padding: 2rem;
  border-top: 1px solid rgba(191, 149, 63, 0.1);
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
}

.cancel-btn {
  padding: 0.8rem 2rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 50px;
  color: #bf953f;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
}

.confirm-btn {
  padding: 0.8rem 2rem;
  background: linear-gradient(135deg, #10b981, #059669);
  border: none;
  border-radius: 50px;
  color: #fff;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
}

.confirm-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(16, 185, 129, 0.4);
}

/* Address Section */
.address-section {
  margin-bottom: 2rem;
}

.address-section h4,
.order-summary h4,
.payment-section h4 {
  color: #f5f5f5;
  margin-bottom: 1rem;
  font-family: 'ZCOOL XiaoWei', serif;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.address-item {
  background: rgba(20, 20, 24, 0.5);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1rem;
  padding: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.address-item:hover {
  border-color: rgba(191, 149, 63, 0.4);
}

.address-item.active {
  border-color: #bf953f;
  background: rgba(191, 149, 63, 0.1);
}

.address-info {
  flex: 1;
}

.address-name {
  font-weight: bold;
  color: #f5f5f5;
  margin-bottom: 0.5rem;
}

.address-phone {
  color: #bf953f;
  margin-bottom: 0.5rem;
}

.address-detail {
  color: #888;
  font-size: 0.9rem;
  line-height: 1.5;
}

.address-select {
  width: 20px;
  height: 20px;
  border: 1px solid #bf953f;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.select-mark {
  color: #bf953f;
  font-weight: bold;
}

.add-address-btn {
  background: rgba(191, 149, 63, 0.1);
  border: 1px dashed rgba(191, 149, 63, 0.4);
  border-radius: 1rem;
  padding: 1.5rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #bf953f;
}

.add-address-btn:hover {
  background: rgba(191, 149, 63, 0.2);
}

/* Order Summary */
.order-summary {
  margin-bottom: 2rem;
  background: rgba(20, 20, 24, 0.5);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1rem;
  padding: 1.5rem;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 1rem;
  color: #888;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(191, 149, 63, 0.1);
  color: #f5f5f5;
  font-weight: bold;
}

/* Payment Method */
.payment-section {
  margin-bottom: 2rem;
}

.payment-options {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.payment-option {
  background: rgba(20, 20, 24, 0.5);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 1rem;
  padding: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #f5f5f5;
}

.payment-option:hover {
  border-color: rgba(191, 149, 63, 0.4);
}

.payment-option.active {
  border-color: #bf953f;
  background: rgba(191, 149, 63, 0.1);
}

/* Form Styles */
.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #f5f5f5;
  font-family: 'ZCOOL XiaoWei', serif;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 1rem;
  background: rgba(20, 20, 24, 0.5);
  border: 1px solid rgba(191, 149, 63, 0.2);
  border-radius: 0.5rem;
  color: #f5f5f5;
  font-family: 'ZCOOL XiaoWei', serif;
  resize: vertical;
  min-height: 100px;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #bf953f;
  box-shadow: 0 0 0 3px rgba(191, 149, 63, 0.1);
}



/* Responsive Design for Modals */
@media (max-width: 768px) {
  .checkout-modal,
  .address-modal,
  .ai-modal {
    width: 95%;
    margin: 1rem;
  }
  
  .ai-recommendation {
    flex-direction: column;
  }
  
  .ai-product-image {
    width: 100%;
    height: 200px;
  }
  
  .modal-header,
  .modal-body,
  .modal-footer {
    padding: 1.5rem;
  }
  
  .modal-footer {
    flex-direction: column;
  }
  
  .cancel-btn,
  .confirm-btn {
    width: 100%;
  }
}
</style>