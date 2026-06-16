<!-- 购物车图标组件，显示在页面右下角 -->
<template>
  <div class="cart-icon-container" @click="toggleCart">
    <div class="cart-icon">
      <span class="icon">🛒</span>
      <span v-if="cartItems.length > 0" class="badge">{{ cartItems.length }}</span>
    </div>
    
    <!-- 购物车侧边栏 -->
    <div class="side-cart" :class="{ 'open': showCart }">
      <div class="side-cart-header">
        <h3>购物车 ({{ cartItems.length }})</h3>
        <button class="close-cart-btn" @click.stop="showCart = false">×</button>
      </div>
      <div class="side-cart-items">
        <div v-if="cartItems.length === 0" class="empty-cart">
          <p>购物车为空</p>
          <button class="continue-shopping-btn" @click="showCart = false">继续购物</button>
        </div>
        <div v-else>
          <div v-for="(item, index) in cartItems" :key="index" class="cart-item">
            <div class="cart-item-image">
              <img :src="getImageUrl(item.image)" :alt="item.name" />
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
      <div class="side-cart-footer" v-if="cartItems.length > 0">
        <div class="cart-total">
          <span>总计:</span>
          <span class="total-price">¥{{ totalPrice }}</span>
        </div>
        <button class="checkout-btn" @click="goToCheckout">结算</button>
      </div>
    </div>
    
    <!-- 遮罩层 -->
    <div class="cart-overlay" v-if="showCart" @click="showCart = false"></div>
  </div>
</template>

<script>
import { useCartStore } from '../store/cart';

export default {
  name: 'CartIcon',
  data() {
    return {
      cartStore: useCartStore(),
      showCart: false
    };
  },
  computed: {
    cartItems() {
      return this.cartStore.items;
    },
    totalPrice() {
      return this.cartStore.totalPrice;
    }
  },
  methods: {
    toggleCart() {
      this.showCart = !this.showCart;
    },
    removeFromCart(index) {
      this.cartStore.removeItem(index);
    },
    updateQuantity(index, quantity) {
      this.cartStore.updateQuantity(index, quantity);
    },
    goToCheckout() {
      this.showCart = false;
      this.$router.push('/shopping?checkout=true');
    },
    getImageUrl(imagePath) {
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
    }
  }
};
</script>

<style scoped>
.cart-icon-container {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 1000;
  cursor: pointer;
}

.cart-icon {
  position: relative;
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #bf953f, #b38728);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 25px rgba(191, 149, 63, 0.4);
  transition: all 0.3s ease;
}

.cart-icon:hover {
  transform: scale(1.1);
  box-shadow: 0 15px 35px rgba(191, 149, 63, 0.6);
}

.icon {
  font-size: 24px;
}

.badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background: #ef4444;
  color: white;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
}

/* 购物车侧边栏 */
.side-cart {
  position: fixed;
  top: 0;
  right: -400px;
  width: 350px;
  height: 100vh;
  background: #1a1a1a;
  border-left: 1px solid #333;
  box-shadow: -10px 0 30px rgba(0, 0, 0, 0.3);
  transition: right 0.3s ease;
  z-index: 999;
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

.total-price {
  color: #bf953f;
  font-weight: bold;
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
  margin-top: 1.5rem;
}

.checkout-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(16, 185, 129, 0.4);
}

/* 购物车商品项 */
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

/* 遮罩层 */
.cart-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 998;
  transition: opacity 0.3s ease;
}
</style>