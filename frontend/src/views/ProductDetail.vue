<!-- 商品详情页面，展示商品的详细信息、图片、评论等 -->
<template>
  <div class="product-detail">
    <!-- 头部导航 -->
    <div class="detail-header">
      <button class="back-btn" @click="goBack">
        <span class="btn-icon">←</span>
        <span class="btn-text">返回</span>
      </button>
      <h1 class="product-title font-art gold-gradient-text">{{ product.name }}</h1>
      <div class="header-actions">
        <button class="action-btn" @click="toggleFavorite">
          <span class="icon">{{ isFavorite ? '❤️' : '🤍' }}</span>
        </button>
        <button class="action-btn" @click="shareProduct">
          <span class="icon">📤</span>
        </button>
      </div>
    </div>
    
    <!-- 商品图片区域 -->
    <div class="image-section">
      <div class="main-image">
        <img :src="selectedImage" :alt="product.name" @click="openImageModal" />
        <div class="image-zoom" @mousemove="handleZoom" @mouseleave="resetZoom"></div>
      </div>
      <div class="thumbnail-images">
        <div 
          v-for="(image, index) in productImages" 
          :key="index"
          class="thumbnail-item" 
          :class="{ 'active': selectedImageIndex === index }"
          @click="selectImage(index)"
        >
          <img :src="image" :alt="`${product.name} ${index + 1}`" />
        </div>
      </div>
    </div>
    
    <!-- 商品信息区域 -->
    <div class="info-section">
      <div class="price-section">
        <span class="price-label">价格:</span>
        <span class="price-value">¥{{ product.price }}</span>
      </div>
      
      <div class="seller-section">
        <div class="seller-info">
          <div class="seller-avatar">
            <img :src="seller.avatar" :alt="seller.name" />
          </div>
          <div class="seller-details">
            <h3 class="seller-name">{{ seller.name }}</h3>
            <p class="seller-rating">
              <span class="stars">{{ '⭐'.repeat(Math.floor(seller.rating)) }}{{ seller.rating % 1 >= 0.5 ? '⭐' : '' }}</span>
              <span class="rating-text">{{ seller.rating }}分</span>
            </p>
          </div>
          <button class="follow-btn" @click="toggleFollow">{{ isFollowing ? '已关注' : '关注' }}</button>
        </div>
        <div class="seller-tags">
          <span class="tag official">官方认证</span>
          <span class="tag premium">优质商家</span>
        </div>
      </div>
      
      <div class="product-stats">
        <div class="stat-item">
          <span class="stat-value">{{ stats.sales }}</span>
          <span class="stat-label">已售</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ stats.stock }}</span>
          <span class="stat-label">库存</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ stats.views }}</span>
          <span class="stat-label">浏览</span>
        </div>
      </div>
      
      <div class="product-description">
        <h3>商品描述</h3>
        <p>{{ product.description }}</p>
      </div>
      
      <div class="product-specs">
        <h3>商品规格</h3>
        <div class="specs-grid">
          <div class="spec-item">
            <span class="spec-label">品牌</span>
            <span class="spec-value">{{ specs.brand }}</span>
          </div>
          <div class="spec-item">
            <span class="spec-label">材质</span>
            <span class="spec-value">{{ specs.material }}</span>
          </div>
          <div class="spec-item">
            <span class="spec-label">尺码</span>
            <div class="spec-options">
              <button 
                v-for="size in specs.sizes" 
                :key="size"
                class="spec-option"
                :class="{ 'active': selectedSize === size }"
                @click="selectedSize = size"
              >
                {{ size }}
              </button>
            </div>
          </div>
          <div class="spec-item">
            <span class="spec-label">身高</span>
            <div class="spec-options">
              <button 
                v-for="height in specs.heights" 
                :key="height"
                class="spec-option"
                :class="{ 'active': selectedHeight === height }"
                @click="selectedHeight = height"
              >
                {{ height }}
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <div class="action-buttons">
        <button class="cart-btn" @click="addToCart">
          <span class="icon">🛒</span>
          <span>加入购物车</span>
        </button>
        <button class="buy-btn" @click="buyNow">
          <span>立即购买</span>
        </button>
      </div>
    </div>
    
    <!-- 用户评论区域 -->
    <div class="reviews-section">
      <div class="section-header">
        <h2 class="font-display">商品评价 ({{ totalReviews }})</h2>
        <div class="section-line"></div>
      </div>
      
      <!-- 评论表单 -->
      <div class="review-form">
        <h3>发表评论</h3>
        <div class="form-group">
          <label>评分</label>
          <div class="rating-stars">
            <span 
              v-for="star in 5" 
              :key="star"
              class="star" 
              :class="{ 'active': userRating >= star }"
              @click="userRating = star"
            >
              ⭐
            </span>
          </div>
        </div>
        <div class="form-group">
          <label>评论内容</label>
          <textarea v-model="userReviewContent" placeholder="请输入您的评论..."></textarea>
        </div>
        <button class="submit-review-btn" @click="submitReview">提交评论</button>
      </div>
      
      <div class="reviews-list">
        <div v-for="(review, index) in displayedReviews" :key="index" class="review-item">
          <div class="review-header">
            <div class="reviewer-info">
              <div class="reviewer-avatar">
                <img :src="review.avatar" :alt="review.username" />
              </div>
              <div class="reviewer-details">
                <h4 class="reviewer-name">{{ review.username }}</h4>
                <div class="review-rating">
                  <span class="stars">{{ '⭐'.repeat(review.rating) }}</span>
                  <span class="review-date">{{ review.date }}</span>
                </div>
              </div>
            </div>
            <div class="review-actions">
              <button class="like-btn" @click="toggleLike(review)">
                <span class="icon">{{ review.liked ? '👍' : '👍🏻' }}</span>
                <span>{{ review.likes }}</span>
              </button>
            </div>
          </div>
          <div class="review-content">
            <p>{{ review.content }}</p>
            <div class="review-images" v-if="review.images.length > 0">
              <img 
                v-for="(image, imgIndex) in review.images" 
                :key="imgIndex" 
                :src="image" 
                :alt="`Review image ${imgIndex + 1}`"
                @click="openImageModalWithImage(image)"
              />
            </div>
          </div>
        </div>
        
        <!-- 省略号 -->
        <div v-if="!showAllReviews && reviews.length > 3" class="review-ellipsis">
          <div class="ellipsis-dots">...</div>
          <button class="view-more-btn" @click="showAllReviews = true">查看全部评论</button>
        </div>
      </div>
      
      <!-- 评论分页 -->
      <div v-if="showAllReviews" class="review-pagination">
        <button class="page-btn" :disabled="currentPage === 1" @click="prevPage">上一页</button>
        <span class="page-info">第 {{ currentPage }} 页，共 {{ totalPages }} 页</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="nextPage">下一页</button>
      </div>
    </div>
    

    
    <!-- 相关商品推荐 -->
    <div class="related-section">
      <div class="section-header">
        <h2 class="font-display">相关商品</h2>
        <div class="section-line"></div>
      </div>
      
      <div class="related-carousel" @mouseenter="handleCarouselHover(true)" @mouseleave="handleCarouselHover(false)">
        <div class="carousel-container">
          <div class="carousel-track" :style="{ transform: `translateX(${carouselPosition}px)` }">
            <div 
              v-for="(item, index) in relatedProducts" 
              :key="item.id || index"
              class="related-item"
              @click="navigateToProduct(item)">
              <div class="related-image">
                <img :src="getImageUrl(item.image)" :alt="item.name" />
              </div>
              <div class="related-info">
                <h4 class="related-name">{{ item.name }}</h4>
                <p class="related-price">¥{{ formatPrice(item.price) }}</p>
                <button class="jump-btn" @click.stop="navigateToProduct(item)">查看详情</button>
              </div>
            </div>
          </div>
        </div>
        <button class="carousel-btn left" @click="scrollCarousel(-1)">‹</button>
        <button class="carousel-btn right" @click="scrollCarousel(1)">›</button>
      </div>
    </div>
    
    <!-- 图片放大模态框 -->
    <div class="modal-overlay" v-if="showImageModal" @click="closeImageModal">
      <div class="image-modal" @click.stop>
        <button class="close-modal-btn" @click="closeImageModal">×</button>
        <img :src="modalImage" :alt="product.name" />
      </div>
    </div>
    
    <!-- 结算模态框 -->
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
            <div class="summary-item">
              <span>{{ product.name }}</span>
              <span>¥{{ product.price }}</span>
            </div>
            <div class="summary-item">
              <span>尺码: {{ selectedSize }}</span>
            </div>
            <div class="summary-item">
              <span>身高: {{ selectedHeight }}</span>
            </div>
            <div class="summary-total">
              <span>总计:</span>
              <span>¥{{ product.price }}</span>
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
    
    <!-- 购物车图标 -->
    <CartIcon />
  </div>
</template>

<script>
import { fetchShoppingItems, createOrder } from '../services/api.js';
import { useCartStore } from '../store/cart';
import CartIcon from '../components/CartIcon.vue';

export default {
  name: 'ProductDetail',
  components: {
    CartIcon
  },
  data() {
    return {
      product: {
        id: 0,
        name: '',
        price: 0,
        image: '',
        description: ''
      },
      productImages: [],
      selectedImageIndex: 0,
      selectedImage: '',
      showImageModal: false,
      modalImage: '',
      isFavorite: false,
      isFollowing: false,
      seller: {
        name: '汉服官方旗舰店',
        avatar: 'image/购物/0312435b95e7155f9529c77a403a162.jpg',
        rating: 4.9
      },
      stats: {
        sales: 1234,
        stock: 567,
        views: 8901
      },
      specs: {
        brand: '华夏衣冠',
        material: '棉麻混纺',
        sizes: ['S', 'M', 'L', 'XL'],
        heights: ['150-160cm', '160-170cm', '170-180cm', '180-190cm']
      },
      selectedSize: 'M',
      selectedHeight: '160-170cm',
      showCheckoutModal: false,
      showAddressModal: false,
      addresses: [
        {
          name: '张三',
          phone: '13800138000',
          detail: '北京市朝阳区建国路88号'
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
      paymentMethods: [
        { name: '支付宝' },
        { name: '微信支付' },
        { name: '银行卡' }
      ],
      selectedPayment: 0,
      reviews: [],
      currentPage: 1,
      totalPages: 0,
      relatedProducts: [],
      carouselPosition: 0,
      totalReviews: 0,
      showAllReviews: false,
      carouselInterval: null,
      isCarouselHovered: false,
      // 用户评论相关
      userRating: 5,
      userReviewContent: '',
      // 用户登录状态
      isLoggedIn: false,
      username: '',
      userAvatar: ''
    };
  },
  created() {
    this.cartStore = useCartStore();
    // 检查用户登录状态
    this.checkLoginStatus();
  },
  computed: {
    displayedReviews() {
      if (this.showAllReviews) {
        // 考虑分页
        const start = (this.currentPage - 1) * 5;
        const end = start + 5;
        return this.reviews.slice(start, end);
      }
      return this.reviews.slice(0, 3); // 默认显示前3条评论
    }
  },
  watch: {
    '$route.params.id': {
      immediate: false,
      async handler(newId) {
        console.log('路由参数变化，重新加载商品:', newId);
        
        // 滚动到页面顶部
        window.scrollTo({
          top: 0,
          behavior: 'smooth'
        });
        
        const productId = parseInt(newId);
        // 重置页面状态
        this.selectedSize = 'M';
        this.selectedHeight = '160-170cm';
        this.currentPage = 1;
        this.showAllReviews = false;
        
        await this.fetchProductDetails(productId);
        await this.fetchReviews();
        await this.fetchRelatedProducts();
      }
    }
  },
  async mounted() {
    const productId = parseInt(this.$route.params.id);
    await this.fetchProductDetails(productId);
    await this.fetchReviews();
    await this.fetchRelatedProducts();
    
    // 启动自动轮播
    this.startCarousel();
  },

  beforeUnmount() {
    // 清除轮播定时器
    if (this.carouselInterval) {
      clearInterval(this.carouselInterval);
    }
  },
  methods: {
    checkLoginStatus() {
      const user = localStorage.getItem('user');
      if (user) {
        const userData = JSON.parse(user);
        this.isLoggedIn = true;
        this.username = userData.username;
        this.userAvatar = userData.avatar || this.product.image; // 如果用户没有头像，使用商品图片作为默认头像
      }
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
      
      if (imagePath.startsWith('/')) {
        const fileName = imagePath.substring(imagePath.lastIndexOf('/') + 1);
        return `/image/购物/${encodeURIComponent(fileName)}`;
      }
      
      if (imagePath.includes('/')) {
        const pathParts = imagePath.split('/');
        const encodedParts = pathParts.map(part => encodeURIComponent(part));
        return `/image/${encodedParts.join('/')}`;
      }
      
      return `/image/购物/${encodeURIComponent(imagePath)}`;
    },

    async fetchProductDetails(id) {
      try {
        const response = await fetch(`/api/products/${id}`);
        if (response.ok) {
          const productData = await response.json();
          const imageUrl = this.getImageUrl(productData.imagePath);
          this.product = {
            id: productData.id,
            name: productData.name,
            price: productData.price,
            image: imageUrl,
            description: productData.description || ''
          };
          
          this.productImages = imageUrl ? [imageUrl] : [];
          this.selectedImage = imageUrl;
          
          this.stats = {
            sales: productData.sales !== undefined && productData.sales !== null ? productData.sales : 0,
            stock: productData.stock || 0,
            views: productData.views !== undefined && productData.views !== null ? productData.views : 0
          };
          
          this.generateRandomSeller();
        } else {
          console.error('获取商品详情失败:', response.status);
          this.fetchFallbackProduct(id);
        }
      } catch (error) {
        console.error('获取商品详情失败:', error);
        this.fetchFallbackProduct(id);
      }
    },
    
    async fetchFallbackProduct(id) {
      const items = await fetchShoppingItems();
      const product = items.find(item => item.id === id);
      if (product) {
        this.product = product;
        this.productImages = [product.image, product.image, product.image, product.image];
        this.selectedImage = product.image;
        this.generateRandomSeller();
      }
    },
    generateRandomSeller() {
      // 商家名称列表
      const sellerNames = [
        '汉服官方旗舰店',
        '古风服饰专营店',
        '华夏衣冠阁',
        '汉风堂',
        '古韵轩',
        '汉服传承店',
        '古风雅韵',
        '汉服世家',
        '汉文化生活馆',
        '古风市集'
      ];
      
      // 根据商品ID生成固定的商家索引，确保同一商品始终对应同一个商家
      const sellerIndex = this.product.id % sellerNames.length;
      const sellerName = sellerNames[sellerIndex];
      
      // 生成固定的评分（3.0-5.0之间）
      const fixedRating = ((this.product.id % 20) / 10 + 3).toFixed(1);
      
      // 从商品图片中选择一个作为商家头像
      const avatarIndex = this.product.id % this.productImages.length;
      const sellerAvatar = this.productImages[avatarIndex];
      
      // 更新商家信息
      this.seller = {
        name: sellerName,
        avatar: sellerAvatar,
        rating: parseFloat(fixedRating)
      };
      
      // 检查是否已经关注过该商家
      const favoriteSellers = JSON.parse(localStorage.getItem('favoriteSellers') || '[]');
      this.isFollowing = favoriteSellers.some(seller => seller.name === sellerName);
    },
    async fetchReviews() {
      // 从API获取购物商品数据，用于获取真实的图片地址
      const shoppingItems = await fetchShoppingItems();
      
      // 提取购物商品的图片地址作为评论图片
      const reviewImages = shoppingItems.map(item => item.image).filter(Boolean);
      
      // console.log('从后端获取的评论图片地址:', reviewImages);
      
      const usernames = ['汉服爱好者', '传统文化迷', '时尚达人', '古风控', '文艺青年', '汉服新手', '文化传承者', '古典美学爱好者', '汉服收藏家', '时尚博主'];
      const contents = [
        '衣服质量非常好，面料舒适，款式美观，非常喜欢！',
        '款式很符合传统风格，做工精细，就是价格稍微有点贵。',
        '搭配起来非常时尚，回头率很高，朋友们都问我在哪里买的。',
        '面料很舒服，穿着很合身，颜色也很正，非常满意。',
        '做工精细，细节处理得很好，对得起这个价格。',
        '第一次尝试汉服，感觉很不错，客服态度也很好。',
        '物流很快，包装很精美，衣服质量超出预期。',
        '款式新颖，融合了传统与现代元素，很适合日常穿着。',
        '颜色比图片上还要好看，布料手感很好，值得购买。',
        '尺码很标准，穿着很舒适，已经推荐给朋友了。',
        '衣服的刺绣非常精美，细节处理得很到位，很喜欢。',
        '穿上后感觉整个人都气质提升了，非常满意这次购买。',
        '面料柔软透气，夏天穿也不会觉得热，很舒服。',
        '版型设计很合理，显瘦效果好，适合各种体型。',
        '颜色饱和度高，很正，和图片上的一样，没有色差。',
        '洗了几次，没有褪色，质量真的很好。',
        '性价比很高，比实体店便宜很多，质量却一样好。',
        '客服很耐心，有问题都及时解答，服务态度很好。',
        '包装很用心，送了小礼物，很贴心。',
        '衣服的设计很独特，在街上很少撞款，很有个性。'
      ];
      
      // 生成50-100条评论
      this.totalReviews = Math.floor(Math.random() * 51) + 50; // 50-100条评论
      
      // 为每个商品生成不同的评价
      const reviews = [];
      const reviewCount = Math.floor(Math.random() * 10) + 10; // 10-20个评价
      
      for (let i = 0; i < reviewCount; i++) {
        const randomUsername = usernames[Math.floor(Math.random() * usernames.length)];
        const randomContent = contents[Math.floor(Math.random() * contents.length)];
        const randomRating = Math.floor(Math.random() * 2) + 4; // 4-5星
        const randomLikes = Math.floor(Math.random() * 50) + 5; // 5-55个赞
        const randomImages = [];
        
        // 随机添加图片
        if (Math.random() > 0.5 && reviewImages.length > 0) {
          const imageCount = Math.floor(Math.random() * 3) + 1; // 1-3张图片
          for (let j = 0; j < imageCount && j < reviewImages.length; j++) {
            const randomImage = reviewImages[Math.floor(Math.random() * reviewImages.length)];
            if (!randomImages.includes(randomImage)) {
              randomImages.push(randomImage);
            }
          }
        }
        
        // 生成随机日期
        const date = new Date();
        date.setDate(date.getDate() - Math.floor(Math.random() * 90)); // 过去90天内
        const formattedDate = date.toISOString().split('T')[0];
        
        reviews.push({
          id: i + 1,
          username: randomUsername,
          avatar: reviewImages[Math.floor(Math.random() * reviewImages.length)],
          rating: randomRating,
          date: formattedDate,
          content: randomContent,
          images: randomImages,
          likes: randomLikes,
          liked: false
        });
      }
      
      this.reviews = reviews;
      // 计算总页数，每页5条评论
      this.totalPages = Math.ceil(reviews.length / 5);
    },
    async fetchRelatedProducts() {
      // 获取所有相关商品
      const items = await fetchShoppingItems();
      this.relatedProducts = items;
      console.log('加载相关商品:', items.length, '个');
    },

    selectImage(index) {
      this.selectedImageIndex = index;
      this.selectedImage = this.productImages[index];
    },
    openImageModal() {
      this.modalImage = this.selectedImage;
      this.showImageModal = true;
    },
    openImageModalWithImage(image) {
      this.modalImage = image;
      this.showImageModal = true;
    },
    closeImageModal() {
      this.showImageModal = false;
    },
    handleZoom(event) {
      const image = event.target;
      const zoom = document.querySelector('.image-zoom');
      const rect = image.getBoundingClientRect();
      const x = (event.clientX - rect.left) / rect.width;
      const y = (event.clientY - rect.top) / rect.height;
      zoom.style.backgroundPosition = `${x * 100}% ${y * 100}%`;
    },
    resetZoom() {
      const zoom = document.querySelector('.image-zoom');
      zoom.style.backgroundPosition = '50% 50%';
    },
    toggleFavorite() {
      this.isFavorite = !this.isFavorite;
      // 这里可以调用API保存收藏状态
      if (this.isFavorite) {
        this.showToast('已收藏该商品');
      } else {
        this.showToast('已取消收藏');
      }
    },
    shareProduct() {
      // 实现分享功能
      this.showToast('分享功能已触发');
    },
    toggleFollow() {
      this.isFollowing = !this.isFollowing;
      // 这里可以调用API保存关注状态
      if (this.isFollowing) {
        // 保存商家到收藏
        const favoriteSellers = JSON.parse(localStorage.getItem('favoriteSellers') || '[]');
        const sellerExists = favoriteSellers.some(seller => seller.name === this.seller.name);
        if (!sellerExists) {
          favoriteSellers.push(this.seller);
          localStorage.setItem('favoriteSellers', JSON.stringify(favoriteSellers));
        }
        this.showToast('已关注该商家');
      } else {
        // 从收藏中移除商家
        const favoriteSellers = JSON.parse(localStorage.getItem('favoriteSellers') || '[]');
        const updatedSellers = favoriteSellers.filter(seller => seller.name !== this.seller.name);
        localStorage.setItem('favoriteSellers', JSON.stringify(updatedSellers));
        this.showToast('已取消关注');
      }
    },
    addToCart() {
      // 实现加入购物车功能
      // 直接添加到购物车，不跳转页面
      this.cartStore.addItem({
        id: this.product.id,
        name: this.product.name,
        price: this.product.price,
        image: this.product.image,
        size: this.selectedSize,
        height: this.selectedHeight,
        fromDetail: true
      });
      
      // 显示添加成功提示
      this.showToast('商品已成功加入购物车');
    },
    buyNow() {
      // 实现立即购买功能
      // 直接在当前页面显示结算模态框
      this.showCheckoutModal = true;
    },
    async processCheckout() {
      // 处理结算逻辑
      const address = this.addresses[this.selectedAddress];
      const payment = this.paymentMethods[this.selectedPayment];
      
      if (!address || !payment) {
        this.showToast('请选择收货地址和支付方式');
        return;
      }
      
      // 构建订单数据
      const orderData = {
        userId: 1,
        recipientName: address.name,
        recipientPhone: address.phone,
        recipientAddress: address.detail,
        paymentMethod: payment.name,
        items: [{
          productId: this.product.id,
          quantity: 1
        }]
      };
      
      // 调用后端API创建订单
      const result = await createOrder(orderData);
      
      if (result.error) {
        // 订单创建失败
        this.showToast('购买失败: ' + result.error);
        return;
      }
      
      // 订单创建成功，显示支付成功提示
      this.showToast('支付成功！');
      
      // 关闭模态框
      this.showCheckoutModal = false;
      
      // 清空购物车
      this.cartStore.clearCart();
      
      // 刷新商品数据，更新库存显示
      await this.fetchProductDetails(this.product.id);
    },
    addAddress() {
      // 添加新地址
      if (this.newAddress.name && this.newAddress.phone && this.newAddress.detail) {
        this.addresses.push({ ...this.newAddress });
        this.selectedAddress = this.addresses.length - 1;
        this.showAddressModal = false;
        this.newAddress = { name: '', phone: '', detail: '' };
        this.showToast('地址添加成功！');
      } else {
        this.showToast('请填写完整的地址信息');
      }
    },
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
    toggleLike(review) {
      review.liked = !review.liked;
      review.likes += review.liked ? 1 : -1;
    },
    navigateToProduct(product) {
      console.log('点击相关商品:', product);
      if (product && product.id) {
        const targetPath = `/product/${product.id}`;
        console.log('跳转到:', targetPath);
        
        if (this.$router) {
          this.$router.push(targetPath).then(() => {
            console.log('路由跳转成功');
          }).catch(err => {
            console.error('路由跳转失败:', err);
          });
        } else {
          console.error('路由实例不存在');
        }
      } else {
        console.error('商品数据无效:', product);
      }
    },
    formatPrice(price) {
      if (typeof price === 'number') {
        return price.toFixed(2);
      }
      return String(price);
    },
    goBack() {
      this.$router.back();
    },
    scrollCarousel(direction) {
      const itemWidth = 220; // 每个商品的宽度
      const maxScroll = (this.relatedProducts.length - 3) * itemWidth; // 最多滚动到第3个商品
      
      if (direction === 1) {
        // 向右滚动
        if (this.carouselPosition > -maxScroll) {
          this.carouselPosition -= itemWidth;
        } else {
          // 滚动到末尾后重置到开始
          this.carouselPosition = 0;
        }
      } else {
        // 向左滚动
        if (this.carouselPosition < 0) {
          this.carouselPosition += itemWidth;
        } else {
          // 滚动到开始后重置到末尾
          this.carouselPosition = -maxScroll;
        }
      }
    },
    startCarousel() {
      // 自动轮播，每3秒滚动一次
      this.carouselInterval = setInterval(() => {
        if (!this.isCarouselHovered) {
          this.scrollCarousel(1);
        }
      }, 3000);
    },
    handleCarouselHover(hovered) {
      this.isCarouselHovered = hovered;
    },
    // 分页相关方法
    prevPage() {
      if (this.currentPage > 1) {
        this.currentPage--;
      }
    },
    nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage++;
      }
    },
    // 提交评论
    submitReview() {
      if (!this.userReviewContent.trim()) {
        this.showToast('请输入评论内容');
        return;
      }
      
      // 创建新评论
      const newReview = {
        id: this.reviews.length + 1,
        username: this.username || '游客',
        avatar: this.userAvatar || this.product.image,
        rating: this.userRating,
        date: new Date().toISOString().split('T')[0],
        content: this.userReviewContent,
        images: [],
        likes: 0,
        liked: false
      };
      
      // 添加到评论列表
      this.reviews.unshift(newReview);
      this.totalReviews++;
      
      // 重置表单
      this.userRating = 5;
      this.userReviewContent = '';
      
      // 显示成功提示
      this.showToast('评论提交成功！');
      
      // 重新计算总页数
      this.totalPages = Math.ceil(this.reviews.length / 5);
    }
  }
};
</script>

<style scoped>
.product-detail {
  min-height: 100vh;
  background: var(--bg-color);
  padding: 2rem;
}

/* 头部导航 */
.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 2rem 0;
  border-bottom: 1px solid var(--border);
  margin-bottom: 2rem;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.8rem 1.5rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 30px;
  color: #bf953f;
  font-size: 0.95rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
}

.back-btn:hover {
  background: rgba(191, 149, 63, 0.2);
  transform: translateX(-5px);
}

.product-title {
  font-size: 2rem;
  margin: 0;
  flex: 1;
  text-align: center;
}

.header-actions {
  display: flex;
  gap: 1rem;
}

.action-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background: rgba(191, 149, 63, 0.2);
  transform: scale(1.1);
}

/* 商品图片区域 */
.image-section {
  display: flex;
  gap: 2rem;
  margin-bottom: 3rem;
  justify-content: center;
}

.main-image {
  flex: 0 0 60%;
  position: relative;
  border-radius: 1rem;
  overflow: hidden;
  background: var(--card-bg);
  border: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: center;
}

.main-image img {
  width: 100%;
  height: 500px;
  object-fit: cover;
  cursor: zoom-in;
}

.image-zoom {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.1);
  opacity: 0;
  transition: opacity 0.3s ease;
  background-size: 200% 200%;
  background-position: 50% 50%;
}

.main-image:hover .image-zoom {
  opacity: 1;
}

.thumbnail-images {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.thumbnail-item {
  width: 100px;
  height: 100px;
  border-radius: 0.5rem;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

.thumbnail-item.active {
  border-color: #bf953f;
  transform: scale(1.05);
}

.thumbnail-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 商品信息区域 */
.info-section {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: 1.5rem;
  padding: 2rem;
  margin-bottom: 3rem;
}

.price-section {
  display: flex;
  align-items: center;
  margin-bottom: 2rem;
}

.price-label {
  font-size: 1.2rem;
  color: #888;
  margin-right: 1rem;
}

.price-value {
  font-size: 2.5rem;
  font-weight: bold;
  color: #ef4444;
}

.seller-section {
  margin-bottom: 2rem;
  padding-bottom: 2rem;
  border-bottom: 1px solid rgba(191, 149, 63, 0.1);
}

.seller-info {
  display: flex;
  align-items: center;
  margin-bottom: 1rem;
}

.seller-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  overflow: hidden;
  margin-right: 1rem;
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
  font-size: 1.2rem;
  color: #f5f5f5;
  margin-bottom: 0.5rem;
}

.seller-rating {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #888;
}

.follow-btn {
  padding: 0.5rem 1.5rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  color: #bf953f;
  cursor: pointer;
  transition: all 0.3s ease;
}

.follow-btn:hover {
  background: rgba(191, 149, 63, 0.2);
}

.seller-tags {
  display: flex;
  gap: 1rem;
}

.tag {
  padding: 0.3rem 1rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: bold;
}

.tag.official {
  background: rgba(59, 130, 246, 0.2);
  color: #3b82f6;
  border: 1px solid rgba(59, 130, 246, 0.3);
}

.tag.premium {
  background: rgba(16, 185, 129, 0.2);
  color: #10b981;
  border: 1px solid rgba(16, 185, 129, 0.3);
}

.product-stats {
  display: flex;
  gap: 3rem;
  margin-bottom: 2rem;
  padding-bottom: 2rem;
  border-bottom: 1px solid rgba(191, 149, 63, 0.1);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: bold;
  color: #f5f5f5;
  margin-bottom: 0.5rem;
}

.stat-label {
  font-size: 0.9rem;
  color: #888;
}

.product-description {
  margin-bottom: 2rem;
  padding-bottom: 2rem;
  border-bottom: 1px solid rgba(191, 149, 63, 0.1);
}

.product-description h3 {
  color: #f5f5f5;
  margin-bottom: 1rem;
}

.product-description p {
  color: #888;
  line-height: 1.6;
}

.product-specs {
  margin-bottom: 2rem;
}

.product-specs h3 {
  color: #f5f5f5;
  margin-bottom: 1rem;
}

.specs-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.spec-item {
  display: flex;
  justify-content: space-between;
  padding: 1rem;
  background: rgba(20, 20, 24, 0.5);
  border-radius: 0.5rem;
}

.spec-label {
  color: #888;
}

.spec-value {
  color: #f5f5f5;
  font-weight: bold;
}

.spec-options {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.spec-option {
  padding: 0.5rem 1rem;
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  background: rgba(20, 20, 24, 0.5);
  color: #f5f5f5;
  cursor: pointer;
  transition: all 0.3s ease;
}

.spec-option:hover {
  border-color: #bf953f;
  background: rgba(191, 149, 63, 0.1);
}

.spec-option.active {
  border-color: #bf953f;
  background: rgba(191, 149, 63, 0.2);
  color: #bf953f;
}

/* 结算模态框 */
.checkout-modal,
.address-modal {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: 1.5rem;
  width: 90%;
  max-width: 600px;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 2rem;
  border-bottom: 1px solid var(--border);
}

.modal-header h3 {
  color: #f5f5f5;
  margin: 0;
}

.modal-body {
  padding: 2rem;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  padding: 1.5rem 2rem;
  border-top: 1px solid var(--border);
}

.cancel-btn {
  padding: 0.8rem 2rem;
  background: rgba(20, 20, 24, 0.5);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 50px;
  color: #f5f5f5;
  cursor: pointer;
  transition: all 0.3s ease;
}

.cancel-btn:hover {
  background: rgba(191, 149, 63, 0.1);
}

.confirm-btn {
  padding: 0.8rem 2rem;
  background: linear-gradient(135deg, #ef4444, #dc2626);
  border: none;
  border-radius: 50px;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s ease;
}

.confirm-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(239, 68, 68, 0.4);
}

/* 地址部分 */
.address-section {
  margin-bottom: 2rem;
}

.address-section h4,
.order-summary h4,
.payment-section h4 {
  color: #f5f5f5;
  margin-bottom: 1rem;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.address-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 0.5rem;
  background: rgba(20, 20, 24, 0.5);
  cursor: pointer;
  transition: all 0.3s ease;
}

.address-item:hover {
  border-color: #bf953f;
}

.address-item.active {
  border-color: #bf953f;
  background: rgba(191, 149, 63, 0.1);
}

.address-info {
  flex: 1;
}

.address-name {
  color: #f5f5f5;
  font-weight: bold;
  margin-bottom: 0.3rem;
}

.address-phone {
  color: #888;
  margin-bottom: 0.3rem;
}

.address-detail {
  color: #888;
  font-size: 0.9rem;
}

.address-select {
  width: 20px;
  height: 20px;
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.address-item.active .address-select {
  background: #bf953f;
  border-color: #bf953f;
}

.select-mark {
  color: #fff;
  font-size: 12px;
  font-weight: bold;
}

.add-address-btn {
  padding: 1rem;
  border: 1px dashed rgba(191, 149, 63, 0.3);
  border-radius: 0.5rem;
  background: rgba(20, 20, 24, 0.3);
  color: #bf953f;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.add-address-btn:hover {
  border-color: #bf953f;
  background: rgba(191, 149, 63, 0.1);
}

/* 订单摘要 */
.order-summary {
  margin-bottom: 2rem;
  padding: 1rem;
  background: rgba(20, 20, 24, 0.5);
  border-radius: 0.5rem;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.5rem;
  color: #888;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(191, 149, 63, 0.1);
  font-weight: bold;
  color: #f5f5f5;
}

/* 支付方式 */
.payment-section {
  margin-bottom: 1rem;
}

.payment-options {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.payment-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 0.5rem;
  background: rgba(20, 20, 24, 0.5);
  cursor: pointer;
  transition: all 0.3s ease;
}

.payment-option:hover {
  border-color: #bf953f;
}

.payment-option.active {
  border-color: #bf953f;
  background: rgba(191, 149, 63, 0.1);
}

/* 表单样式 */
.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #888;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 0.8rem;
  background: rgba(20, 20, 24, 0.5);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 0.5rem;
  color: #f5f5f5;
  font-size: 1rem;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #bf953f;
  background: rgba(20, 20, 24, 0.7);
}

.form-group textarea {
  resize: vertical;
  min-height: 100px;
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

/* 响应式设计 */
@media (max-width: 768px) {
  .checkout-modal,
  .address-modal {
    width: 95%;
    margin: 1rem;
  }
  
  .modal-header,
  .modal-body,
  .modal-footer {
    padding: 1rem;
  }
  
  .spec-options {
    flex-direction: column;
  }
  
  .spec-option {
    width: 100%;
    text-align: center;
  }
}

.action-buttons {
  display: flex;
  gap: 1rem;
}

.cart-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 1.2rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 50px;
  color: #bf953f;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
}

.cart-btn:hover {
  background: rgba(191, 149, 63, 0.2);
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(191, 149, 63, 0.2);
}

.buy-btn {
  flex: 1;
  padding: 1.2rem;
  background: linear-gradient(135deg, #ef4444, #dc2626);
  border: none;
  border-radius: 50px;
  color: #fff;
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
}

.buy-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(239, 68, 68, 0.4);
}

/* 评论区域 */
.reviews-section {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: 1.5rem;
  padding: 2rem;
  margin-bottom: 3rem;
}

/* 评论表单 */
.review-form {
  background: rgba(20, 20, 24, 0.5);
  border: 1px solid rgba(191, 149, 63, 0.1);
  border-radius: 1rem;
  padding: 2rem;
  margin-bottom: 2rem;
}

.review-form h3 {
  color: #f5f5f5;
  margin-bottom: 1.5rem;
}

.rating-stars {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.star {
  font-size: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.star:hover {
  transform: scale(1.2);
}

.star.active {
  color: #bf953f;
}

.submit-review-btn {
  padding: 0.8rem 2rem;
  background: linear-gradient(135deg, #bf953f, #b38728);
  border: none;
  border-radius: 50px;
  color: #000;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.submit-review-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(191, 149, 63, 0.4);
}

.section-header {
  text-align: center;
  margin-bottom: 2rem;
}

.section-header h2 {
  font-size: 1.8rem;
  color: #f5f5f5;
  margin-bottom: 1rem;
}

.section-line {
  width: 80px;
  height: 3px;
  background: linear-gradient(90deg, transparent, #bf953f, transparent);
  margin: 0 auto;
  border-radius: 2px;
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 2rem;
  margin-bottom: 2rem;
}

.review-item {
  padding: 1.5rem;
  background: rgba(20, 20, 24, 0.5);
  border-radius: 1rem;
  border: 1px solid rgba(191, 149, 63, 0.1);
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.reviewer-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.reviewer-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  overflow: hidden;
}

.reviewer-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.reviewer-details h4 {
  color: #f5f5f5;
  margin-bottom: 0.5rem;
}

.review-rating {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #888;
  font-size: 0.9rem;
}

.review-actions {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.like-btn {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  background: transparent;
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  padding: 0.3rem 1rem;
  color: #bf953f;
  cursor: pointer;
  transition: all 0.3s ease;
}

.like-btn:hover {
  background: rgba(191, 149, 63, 0.1);
}

.review-content p {
  color: #888;
  line-height: 1.6;
  margin-bottom: 1rem;
}

.review-images {
  display: flex;
  gap: 1rem;
}

.review-images img {
  width: 100px;
  height: 100px;
  border-radius: 0.5rem;
  object-fit: cover;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.review-images img:hover {
  transform: scale(1.1);
}

.review-pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2rem;
  margin-top: 2rem;
}

.page-btn {
  padding: 0.5rem 1rem;
  background: rgba(191, 149, 63, 0.1);
  border: 1px solid rgba(191, 149, 63, 0.3);
  border-radius: 20px;
  color: #bf953f;
  cursor: pointer;
  transition: all 0.3s ease;
}

.page-btn:hover:not(:disabled) {
  background: rgba(191, 149, 63, 0.2);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #888;
}

.review-ellipsis {
  text-align: center;
  padding: 2rem;
  border-top: 1px solid rgba(191, 149, 63, 0.1);
  margin-top: 1rem;
}

.ellipsis-dots {
  font-size: 1.5rem;
  color: #888;
  margin-bottom: 1rem;
}

.view-more-btn {
  padding: 0.8rem 2rem;
  background: linear-gradient(135deg, #bf953f, #b38728);
  border: none;
  border-radius: 50px;
  color: #000;
  font-size: 1rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
  letter-spacing: 0.05em;
}

.view-more-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(191, 149, 63, 0.4);
}



/* 相关商品区域 */
.related-section {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: 1.5rem;
  padding: 2rem;
  margin-bottom: 3rem;
  position: relative;
  z-index: 1;
}

.related-carousel {
  position: relative;
  overflow: hidden;
}

.carousel-container {
  overflow: hidden;
  margin: 0 50px; /* 为左右按钮留出空间 */
}

.carousel-track {
  display: flex;
  transition: transform 0.5s ease;
  gap: 1.5rem;
}

.related-item {
  background: rgba(20, 20, 24, 0.5);
  border: 1px solid rgba(191, 149, 63, 0.1);
  border-radius: 1rem;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  min-width: 220px;
  width: 220px;
  position: relative;
  pointer-events: auto;
  display: flex;
  flex-direction: column;
}

.related-item:hover {
  transform: translateY(-5px);
  border-color: #bf953f;
  box-shadow: 0 15px 30px rgba(191, 149, 63, 0.3);
}

.related-item:active {
  transform: translateY(-3px);
}

.related-image {
  height: 150px;
  overflow: hidden;
}

.related-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.related-item:hover .related-image img {
  transform: scale(1.1);
}

.related-info {
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.jump-btn {
  margin-top: auto;
  padding: 0.5rem 1rem;
  background: linear-gradient(135deg, #bf953f, #b38728);
  border: none;
  border-radius: 20px;
  color: #000;
  font-size: 0.85rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'ZCOOL XiaoWei', serif;
}

.jump-btn:hover {
  background: linear-gradient(135deg, #fcf6ba, #bf953f);
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(191, 149, 63, 0.4);
}

.related-name {
  color: #f5f5f5;
  font-size: 0.9rem;
  margin-bottom: 0.5rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-price {
  color: #ef4444;
  font-weight: bold;
  font-size: 1.1rem;
}

.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(191, 149, 63, 0.2);
  border: 1px solid rgba(191, 149, 63, 0.4);
  color: #bf953f;
  font-size: 1.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 10;
}

.carousel-btn:hover {
  background: rgba(191, 149, 63, 0.4);
  transform: translateY(-50%) scale(1.1);
}

.carousel-btn.left {
  left: 0;
}

.carousel-btn.right {
  right: 0;
}

/* 图片放大模态框 */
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
  z-index: 2000;
}

.image-modal {
  position: relative;
  max-width: 90%;
  max-height: 90vh;
}

.image-modal img {
  max-width: 100%;
  max-height: 80vh;
  border-radius: 1rem;
}

.close-modal-btn {
  position: absolute;
  top: -40px;
  right: 0;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: rgba(191, 149, 63, 0.2);
  border: 1px solid rgba(191, 149, 63, 0.4);
  color: #bf953f;
  font-size: 1.2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.close-modal-btn:hover {
  background: rgba(191, 149, 63, 0.4);
  transform: scale(1.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .product-detail {
    padding: 1rem;
  }
  
  .detail-header {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }
  
  .image-section {
    flex-direction: column;
  }
  
  .thumbnail-images {
    flex-direction: row;
    overflow-x: auto;
  }
  
  .specs-grid {
    grid-template-columns: 1fr;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .ai-content {
    flex-direction: column;
  }
  
  .related-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>