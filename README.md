# 华裳千年 - 中国传统服饰发展沉浸展

## 项目简介

"华裳千年"是一个展示中国传统服饰发展历程的沉浸式Web应用。该项目通过现代化的前端技术和后端服务，为用户提供了从原始社会到现代时期的中国服饰演变历程的全面展示。用户可以通过时间轴、服饰时期、服饰文化等多个维度深入了解中国传统服饰的魅力。

## 技术栈

### 后端技术
- **Java 17**: 主要编程语言
- **Spring Boot 4.0.5**: Web应用框架
- **Spring Data JPA**: 数据持久化
- **MySQL 8.0.33**: 关系型数据库
- **RabbitMQ**: 消息队列
- **Redis**: 缓存服务
- **WebSocket**: 实时通信
- **Maven**: 项目构建工具

### 前端技术
- **Vue.js 3.5.30**: 前端框架
- **Vue Router 4.6.4**: 路由管理
- **Pinia 3.0.4**: 状态管理
- **Vite 8.0.1**: 构建工具
- **ECharts 6.0.0**: 数据可视化

## 项目结构

```
ChineseCostumeEvolution/
├── src/main/java/com/example/chinesecostumeevolution/
│   ├── config/                 # 配置类
│   ├── controller/             # 控制器层
│   ├── dao/                    # 数据访问对象
│   ├── entity/                 # 实体类
│   ├── handler/                # 处理器
│   ├── listener/               # 监听器
│   ├── repository/             # 数据仓库
│   ├── service/                # 业务逻辑层
│   └── util/                   # 工具类
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── components/         # Vue组件
│   │   ├── views/              # 页面视图
│   │   ├── router/             # 路由配置
│   │   ├── store/              # 状态管理
│   │   └── services/           # API服务
│   └── public/                 # 静态资源
└── resources/                  # 资源文件
    ├── static/                 # 静态资源
    └── templates/              # 模板文件
```

## 核心功能模块

### 1. 首页 (Home)
- 动态轮播图展示各朝代服饰
- 特色功能介绍
- 历史时期预览卡片

### 2. 时间轴 (Timeline)
- 按时间顺序展示中国服饰演变历程
- 交互式时间轴导航

### 3. 服饰时期 (Periods)
- 详细展示各个历史时期的服饰特点
- 包括：原始社会、夏商周、春秋战国、秦汉、魏晋南北朝、隋唐、宋元、明清、民国、现代等时期

### 4. 服饰文化 (Culture)
- 深入探讨中国传统服饰的文化内涵
- 材质工艺、色彩特征等专题内容

### 5. AI助手 (AIChat)
- 提供基于AI的服饰知识问答服务
- 智能对话交互

### 6. 华裳影像 (DouyinVideos)
- 展示与服饰相关的视频内容

### 7. 现代服饰 (Shopping)
- 展示现代中式服饰商品
- 商品详情、购物车、订单管理等功能

### 8. 我的收藏 (Favorites)
- 用户收藏的服饰内容管理

### 9. 用户系统
- 用户注册/登录
- 个人信息管理
- 权限控制

## 数据库设计

### 主要实体类
- `User`: 用户信息
- `CostumePeriod`: 服饰时期信息
- `Image`: 图片资源
- `Favorite`: 收藏记录
- `Product`: 商品信息
- `Order`: 订单信息
- `OrderItem`: 订单项
- `Review`: 评价信息
- `ChatSession`: 聊天会话
- `ChatRecord`: 聊天记录
- `AITask`: AI任务

## API接口

### 主要控制器
- `UserController`: 用户相关接口
- `CostumePeriodController`: 服饰时期接口
- `ImageController`: 图片资源接口
- `FavoriteController`: 收藏功能接口
- `ProductController`: 商品接口
- `OrderController`: 订单接口
- `ReviewController`: 评价接口
- `AIController`: AI服务接口
- `DouyinController`: 视频内容接口

## 部署说明

### 环境要求
- Java 17+
- Node.js 16+
- MySQL 8.0+
- Redis
- RabbitMQ

### 后端启动
1. 配置数据库连接信息 (`application.properties`)
2. 确保MySQL、Redis、RabbitMQ服务运行
3. 使用Maven构建: `mvn clean package`
4. 运行: `java -jar target/ChineseCostumeEvolution-0.0.1-SNAPSHOT.jar`

### 前端启动
1. 进入frontend目录: `cd frontend`
2. 安装依赖: `npm install`
3. 开发模式运行: `npm run dev`
4. 生产构建: `npm run build`

## 特色设计

### 视觉设计
- 采用深色主题配合金色点缀，营造古典奢华感
- 响应式设计，适配各种屏幕尺寸
- 丰富的动画效果和过渡效果
- 沉浸式用户体验设计

### 交互体验
- 平滑的页面切换和滚动效果
- 直观的导航系统
- 智能的图片加载和错误处理
- 实时数据更新机制

## 开发团队

本项目由热爱中国传统文化的开发团队创建，旨在通过现代技术手段传承和弘扬中华服饰文化。
