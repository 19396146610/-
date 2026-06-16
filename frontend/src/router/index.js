// 路由配置文件，定义应用的路由规则，包括首页、服饰时期、服饰文化、服饰详情、关于我们和登录页面
import { createRouter, createWebHashHistory } from 'vue-router';
import Home from '../views/Home.vue';
import About from '../views/About.vue';
import Culture from '../views/Culture.vue';
import Login from '../views/Login.vue';
import PeriodList from '../components/PeriodList.vue';
import PeriodDetail from '../components/PeriodDetail.vue';
import ImageGallery from '../components/ImageGallery.vue';
import Timeline from '../views/Timeline.vue';
import AIChat from '../views/AIChat.vue';
import DouyinVideos from '../views/DouyinVideos.vue';
import Favorites from '../views/Favorites.vue';
import Shopping from '../views/Shopping.vue';
import ProductDetail from '../views/ProductDetail.vue';
import Profile from '../views/Profile.vue';
import Admin from '../views/Admin.vue';
import AdminProducts from '../views/AdminProducts.vue';
import AdminImages from '../views/AdminImages.vue';

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/about',
    name: 'About',
    component: About
  },
  {
    path: '/culture',
    name: 'Culture',
    component: Culture
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/periods',
    name: 'PeriodList',
    component: PeriodList
  },
  {
    path: '/period/:id',
    name: 'PeriodDetail',
    component: PeriodDetail
  },

  {
    path: '/timeline',
    name: 'Timeline',
    component: Timeline
  },
  {
    path: '/ai-chat',
    name: 'AIChat',
    component: AIChat
  },
  {
    path: '/douyin-videos',
    name: 'DouyinVideos',
    component: DouyinVideos
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: Favorites
  },
  {
    path: '/shopping',
    name: 'Shopping',
    component: Shopping
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: ProductDetail
  },
  {
    path: '/profile',
    name: 'Profile',
    component: Profile
  },
  {
    path: '/image-gallery',
    name: 'ImageGallery',
    component: ImageGallery
  },
  {
    path: '/material-craft',
    name: 'MaterialCraft',
    component: () => import('../components/MaterialCraft.vue')
  },
  {
    path: '/color-feature',
    name: 'ColorFeature',
    component: () => import('../components/ColorFeature.vue')
  },
  {
    path: '/admin',
    name: 'Admin',
    component: Admin,
    children: [
      {
        path: 'products',
        name: 'AdminProducts',
        component: AdminProducts
      },
      {
        path: 'images',
        name: 'AdminImages',
        component: AdminImages
      }
    ]
  },
  {
    path: '/admire',
    redirect: '/admin'
  }
];

const router = createRouter({
  history: createWebHashHistory(),
  routes
});

// 路由守卫，确保用户必须登录才能访问受保护的页面
router.beforeEach((to, from, next) => {
  // 检查用户是否已登录
  const isLoggedIn = localStorage.getItem('user') !== null;
  
  // 定义需要登录才能访问的路由
  const protectedRoutes = ['Home', 'About', 'Culture', 'PeriodList', 'PeriodDetail', 'Timeline', 'AIChat', 'DouyinVideos', 'Favorites', 'Shopping', 'ProductDetail', 'ImageGallery', 'MaterialCraft', 'ColorFeature', 'Profile'];
  
  // 如果访问受保护的路由且未登录，重定向到登录页面
  if (protectedRoutes.includes(to.name) && !isLoggedIn) {
    next('/login');
  } else {
    next();
  }
});

export default router;
