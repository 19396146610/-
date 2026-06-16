# 华裳千年 - 中国传统服饰发展沉浸展

## 项目简介

"华裳千年"是一个展示中国传统服饰发展历程的沉浸式Web应用。该项目通过现代化的前端技术和后端服务，为用户提供了从原始社会到现代时期的中国服饰演变历程的全面展示。用户可以通过时间轴、服饰时期、服饰文化等多个维度深入了解中国传统服饰的魅力。

## 技术栈

### 后端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 24 | 主要编程语言 |
| Spring Boot | 4.0.5 | Web应用框架 |
| Spring Data JPA | 4.0.4 | 数据持久化 |
| Spring Security | 6.2.5 | 安全框架 |
| Spring WebSocket | 6.2.5 | 实时通信 |
| MySQL | 8.0.39 | 关系型数据库 |
| Redis | 5.0.14 | 缓存服务 |
| RabbitMQ | 3.13 | 消息队列 |
| Maven | 3.9+ | 项目构建工具 |

### 前端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue.js | 3.5.30 | 前端框架 |
| Vue Router | 4.6.4 | 路由管理 |
| Pinia | 3.0.4 | 状态管理 |
| Vite | 8.0.1 | 构建工具 |
| ECharts | 6.0.0 | 数据可视化 |
| Tailwind CSS | 3.4.14 | CSS框架 |

## 项目结构

```
ChineseCostumeEvolution/
├── src/main/java/com/example/chinesecostumeevolution/
│   ├── config/              # 配置类
│   │   ├── CorsConfig.java           # CORS配置
│   │   ├── JwtAuthenticationFilter.java  # JWT过滤器
│   │   ├── RabbitMQConfig.java       # RabbitMQ配置
│   │   ├── SecurityConfig.java       # 安全配置
│   │   ├── ThreadPoolConfig.java     # 线程池配置
│   │   ├── WebConfig.java            # Web配置
│   │   └── WebSocketConfig.java      # WebSocket配置
│   ├── controller/          # 控制器层
│   │   ├── AIController.java         # AI服务接口
│   │   ├── AdminController.java      # 管理员接口
│   │   ├── CostumePeriodController.java  # 服饰时期接口
│   │   ├── DouyinController.java     # 抖音视频接口
│   │   ├── FavoriteController.java   # 收藏功能接口
│   │   ├── ImageController.java      # 图片资源接口
│   │   ├── OrderController.java      # 订单接口
│   │   ├── ProductController.java    # 商品接口
│   │   ├── ReviewController.java     # 评价接口
│   │   └── UserController.java       # 用户接口
│   ├── dao/                 # 数据访问对象
│   │   ├── ChatRecordDao.java        # 聊天记录DAO
│   │   └── impl/
│   │       └── ChatRecordDaoImpl.java
│   ├── entity/              # 实体类
│   │   ├── AITask.java               # AI任务实体
│   │   ├── ChatRecord.java           # 聊天记录实体
│   │   ├── ChatSession.java          # 聊天会话实体
│   │   ├── CostumePeriod.java        # 服饰时期实体
│   │   ├── Favorite.java             # 收藏实体
│   │   ├── Image.java                # 图片实体
│   │   ├── Message.java              # 消息实体
│   │   ├── Order.java                # 订单实体
│   │   ├── OrderItem.java            # 订单项实体
│   │   ├── Product.java              # 商品实体
│   │   ├── Review.java               # 评价实体
│   │   └── User.java                 # 用户实体
│   ├── handler/             # 处理器
│   │   └── WebSocketHandler.java     # WebSocket处理器
│   ├── listener/            # 监听器
│   │   └── AIQueueListener.java      # AI队列监听器
│   ├── repository/          # 数据仓库
│   │   ├── AITaskRepository.java
│   │   ├── ChatRecordRepository.java
│   │   ├── ChatSessionRepository.java
│   │   ├── CostumePeriodRepository.java
│   │   ├── FavoriteRepository.java
│   │   ├── ImageRepository.java
│   │   ├── MessageRepository.java
│   │   ├── OrderRepository.java
│   │   ├── ProductRepository.java
│   │   ├── ReviewRepository.java
│   │   └── UserRepository.java
│   ├── service/             # 业务逻辑层
│   │   ├── ChatService.java           # 聊天服务
│   │   └── UserDetailsServiceImpl.java # 用户详情服务
│   ├── util/                # 工具类
│   │   ├── ImageImportUtil.java       # 图片导入工具
│   │   └── JwtUtil.java               # JWT工具
│   └── ChineseCostumeEvolutionApplication.java  # 启动类
├── src/main/resources/
│   └── application.properties        # 应用配置
├── frontend/               # 前端项目
│   ├── src/
│   │   ├── components/      # Vue组件
│   │   ├── views/           # 页面视图
│   │   ├── router/          # 路由配置
│   │   ├── stores/          # 状态管理
│   │   └── services/        # API服务
│   ├── public/              # 静态资源
│   ├── index.html           # HTML入口
│   ├── package.json         # 前端依赖配置
│   └── vite.config.js       # Vite配置
└── pom.xml                 # Maven配置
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
- 提供基于DeepSeek API的服饰知识问答服务
- 智能对话交互
- 支持快捷问题按钮

### 6. 华裳影像 (DouyinVideos)
- 展示与服饰相关的视频内容
- 视频播放和管理

### 7. 现代服饰 (Shopping)
- 展示现代中式服饰商品
- 商品详情、购物车、订单管理等功能

### 8. 我的收藏 (Favorites)
- 用户收藏的服饰内容管理

### 9. 用户系统
- 用户注册/登录（支持用户名或手机号）
- 个人信息管理
- JWT权限控制

## 数据库设计

### 主要实体关系

```mermaid
erDiagram
    USER ||--o{ FAVORITE : has
    USER ||--o{ ORDER : places
    USER ||--o{ CHAT_SESSION : creates
    USER ||--o{ REVIEW : writes
    
    ORDER ||--|{ ORDER_ITEM : contains
    PRODUCT ||--o{ ORDER_ITEM : includes
    PRODUCT ||--o{ REVIEW : has
    
    CHAT_SESSION ||--|{ CHAT_RECORD : contains
    CHAT_SESSION ||--o{ AI_TASK : generates
    
    COSTUME_PERIOD ||--|{ IMAGE : has
```

### 实体字段说明

#### User（用户）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| username | String | 用户名 |
| password | String | 密码（加密） |
| email | String | 邮箱 |
| phone | String | 手机号 |
| role | String | 角色（USER/ADMIN） |
| createTime | LocalDateTime | 创建时间 |

#### Product（商品）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| name | String | 商品名称 |
| description | String | 商品描述 |
| price | BigDecimal | 价格 |
| stock | Integer | 库存 |
| sales | Integer | 销量 |
| views | Integer | 浏览量 |
| imagePath | String | 图片路径 |
| category | String | 分类 |

#### CostumePeriod（服饰时期）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| name | String | 时期名称 |
| startYear | Integer | 开始年份 |
| endYear | Integer | 结束年份 |
| description | String | 时期描述 |
| features | String | 服饰特点 |

## API接口文档

### 基础路径

所有API接口基础路径：`http://localhost:8081/api/`

### 用户接口

| 方法 | 路径 | 说明 | 需要认证 |
|------|------|------|----------|
| POST | /users/register | 用户注册 | 否 |
| POST | /users/login | 用户登录 | 否 |
| GET | /users/profile | 获取用户信息 | 是 |
| PUT | /users/profile | 更新用户信息 | 是 |

### AI服务接口

| 方法 | 路径 | 说明 | 需要认证 |
|------|------|------|----------|
| POST | /ai/generate | 生成AI回答 | 否 |
| GET | /ai/status/{taskId} | 查询任务状态 | 否 |
| GET | /ai/sse/{taskId} | SSE实时推送 | 否 |

### 商品接口

| 方法 | 路径 | 说明 | 需要认证 |
|------|------|------|----------|
| GET | /products | 获取商品列表 | 否 |
| GET | /products/{id} | 获取商品详情 | 否 |
| POST | /products | 创建商品 | 管理员 |
| PUT | /products/{id} | 更新商品 | 管理员 |
| DELETE | /products/{id} | 删除商品 | 管理员 |

### 订单接口

| 方法 | 路径 | 说明 | 需要认证 |
|------|------|------|----------|
| POST | /orders | 创建订单 | 是 |
| GET | /orders | 获取用户订单 | 是 |
| GET | /orders/{id} | 获取订单详情 | 是 |
| PUT | /orders/{id}/status | 更新订单状态 | 管理员 |

### 收藏接口

| 方法 | 路径 | 说明 | 需要认证 |
|------|------|----------|------|
| POST | /favorites | 添加收藏 | 是 |
| GET | /favorites | 获取收藏列表 | 是 |
| DELETE | /favorites/{id} | 删除收藏 | 是 |

## 部署说明

### 环境要求

| 软件 | 版本 | 说明 |
|------|------|------|
| Java | 24+ | 后端运行环境 |
| Node.js | 18+ | 前端构建环境 |
| MySQL | 8.0+ | 数据库 |
| Redis | 5.0+ | 缓存服务 |
| RabbitMQ | 3.13+ | 消息队列 |

### 数据库配置

创建数据库和用户：

```sql
CREATE DATABASE user_database CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'admin'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON user_database.* TO 'admin'@'localhost';
FLUSH PRIVILEGES;
```

### 后端启动步骤

1. **配置数据库连接**
   - 编辑 `src/main/resources/application.properties`
   - 设置数据库用户名、密码等信息

2. **启动依赖服务**
   ```bash
   # 启动Redis
   redis-server

   # 启动RabbitMQ
   rabbitmq-server
   ```

3. **构建与运行**
   ```bash
   # 使用Maven构建
   mvn clean package

   # 运行应用
   java -jar target/ChineseCostumeEvolution-0.0.1-SNAPSHOT.jar
   ```

### 前端启动步骤

1. **进入前端目录**
   ```bash
   cd frontend
   ```

2. **安装依赖**
   ```bash
   npm install
   ```

3. **开发模式运行**
   ```bash
   npm run dev
   ```

4. **生产构建**
   ```bash
   npm run build
   ```

### 配置文件说明

**application.properties 关键配置：**

```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/user_database?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8&allowPublicKeyRetrieval=true
spring.datasource.username=admin
spring.datasource.password=password

# Redis配置
spring.data.redis.host=localhost
spring.data.redis.port=6379

# RabbitMQ配置
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# JWT配置
jwt.secret=your-secret-key-here
jwt.expiration=86400000
```

## 用户操作指南

### 注册与登录

1. 访问首页，点击右上角"登录"按钮
2. 选择"注册"标签页，填写用户名、密码、邮箱、手机号
3. 点击"注册"完成用户创建
4. 使用注册的账号密码登录系统

### 浏览服饰内容

1. **首页**：查看轮播图和时期预览
2. **时间轴**：点击顶部导航"时间轴"，按时间顺序浏览
3. **服饰时期**：点击顶部导航"服饰时期"，选择具体时期查看详情
4. **服饰文化**：点击顶部导航"服饰文化"，了解服饰文化知识

### 使用AI助手

1. 点击顶部导航"AI助手"进入聊天页面
2. 在输入框中输入问题，或点击快捷问题按钮
3. 等待AI生成回答（约5-10秒）
4. 查看AI助手的回答内容

### 购物功能

1. 点击顶部导航"现代服饰"进入商品列表
2. 浏览商品，点击商品查看详情
3. 将喜欢的商品加入购物车
4. 查看购物车，进行结算
5. 填写收货信息，提交订单

### 收藏功能

1. 在商品详情页或图片详情页点击收藏按钮
2. 点击顶部导航"我的收藏"查看收藏列表
3. 可取消收藏或查看收藏内容详情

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

### AI集成
- 基于DeepSeek API实现智能问答
- 支持缓存机制，提升响应速度
- WebSocket实时推送回答结果

## 代码规范

### Java代码规范

1. **命名规范**
   - 类名：大驼峰命名法（PascalCase）
   - 方法名：小驼峰命名法（camelCase）
   - 变量名：小驼峰命名法（camelCase）
   - 常量名：全大写，下划线分隔（UPPER_CASE）

2. **格式规范**
   - 使用4个空格缩进
   - 每行不超过120字符
   - 方法之间空一行
   - 类成员变量之间空一行

3. **注释规范**
   - 类注释：说明类的功能和职责
   - 方法注释：说明方法的功能、参数、返回值
   - 复杂逻辑添加注释说明

### Vue代码规范

1. **组件命名**
   - 组件名使用 PascalCase
   - 文件名使用 kebab-case

2. **模板规范**
   - 标签闭合一致
   - 属性顺序：is, v-for, v-if/v-show, id, class
   - 事件处理器使用 kebab-case

3. **脚本规范**
   - 使用 Composition API
   - 响应式数据使用 ref/reactive
   - 计算属性使用 computed

## 开发流程

### Git工作流

1. **分支管理**
   - `main`：主分支，稳定版本
   - `develop`：开发分支
   - `feature/*`：功能分支
   - `bugfix/*`：bug修复分支

2. **提交规范**
   - `feat`: 新功能
   - `fix`: 修复bug
   - `docs`: 文档更新
   - `style`: 代码格式
   - `refactor`: 代码重构
   - `test`: 测试用例
   - `chore`: 构建/工具更新

### 代码审查

1. 所有PR必须经过代码审查
2. 至少1人审核通过才能合并
3. 检查内容：代码规范、安全性、性能、可维护性

## 常见问题

### Q1: 启动时提示数据库连接失败

**解决方案**：
- 确认MySQL服务已启动
- 检查数据库配置信息是否正确
- 确认数据库用户权限正确

### Q2: AI助手无法响应

**解决方案**：
- 确认Redis服务已启动
- 确认RabbitMQ服务已启动
- 检查网络连接是否正常
- 查看日志确认错误信息

### Q3: 前端页面无法加载

**解决方案**：
- 确认前端依赖已安装
- 检查端口是否被占用
- 确认后端服务已启动
- 检查浏览器控制台错误信息

### Q4: 图片无法显示

**解决方案**：
- 确认图片路径配置正确
- 检查图片文件是否存在
- 确认静态资源配置正确

## 开发团队

本项目由热爱中国传统文化的开发团队创建，旨在通过现代技术手段传承和弘扬中华服饰文化。

## License

MIT License

---

**最后更新**: 2026年6月
