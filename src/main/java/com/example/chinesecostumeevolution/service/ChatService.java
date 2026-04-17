package com.example.chinesecostumeevolution.service;

import com.example.chinesecostumeevolution.entity.ChatRecord;
import com.example.chinesecostumeevolution.entity.AITask;
import com.example.chinesecostumeevolution.entity.ChatSession;
import com.example.chinesecostumeevolution.entity.Message;
import com.example.chinesecostumeevolution.entity.User;
import com.example.chinesecostumeevolution.dao.ChatRecordDao;
import com.example.chinesecostumeevolution.repository.AITaskRepository;
import com.example.chinesecostumeevolution.repository.ChatSessionRepository;
import com.example.chinesecostumeevolution.repository.MessageRepository;
import com.example.chinesecostumeevolution.repository.UserRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ChatService {

    private final ChatRecordDao chatRecordDao;
    private final AITaskRepository aiTaskRepository;
    private final ChatSessionRepository chatSessionRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public ChatService(ChatRecordDao chatRecordDao, AITaskRepository aiTaskRepository, 
                      ChatSessionRepository chatSessionRepository, MessageRepository messageRepository, 
                      UserRepository userRepository) {
        this.chatRecordDao = chatRecordDao;
        this.aiTaskRepository = aiTaskRepository;
        this.chatSessionRepository = chatSessionRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    @Async
    public void saveChatRecord(String userId, String prompt, String response, String status) {
        ChatRecord chatRecord = new ChatRecord();
        chatRecord.setUserId(userId);
        chatRecord.setPrompt(prompt);
        chatRecord.setResponse(response);
        chatRecord.setCreateTime(new Date());
        chatRecord.setStatus(status);
        
        // 保存聊天记录到数据库
        chatRecordDao.save(chatRecord);
    }

    @Async
    public void saveAITask(String taskId, String userId, String prompt, String model) {
        AITask aiTask = new AITask();
        aiTask.setTaskId(taskId);
        aiTask.setUserId(userId);
        aiTask.setPrompt(prompt);
        aiTask.setModel(model);
        aiTask.setStatus("pending");
        aiTask.setCreateTime(LocalDateTime.now());
        aiTask.setUpdateTime(LocalDateTime.now());
        
        // 保存AI任务到数据库
        aiTaskRepository.save(aiTask);
    }

    @Async
    public void updateAITask(String taskId, String response, String status, String error) {
        // 查找任务
        AITask aiTask = aiTaskRepository.findAll().stream()
                .filter(task -> taskId.equals(task.getTaskId()))
                .findFirst()
                .orElse(null);
        
        if (aiTask != null) {
            aiTask.setResponse(response);
            aiTask.setStatus(status);
            aiTask.setError(error);
            aiTask.setUpdateTime(LocalDateTime.now());
            
            // 更新任务状态
            aiTaskRepository.save(aiTask);
        }
    }

    @Async
    public void createChatSession(String userId, String title, java.util.function.Consumer<String> sessionIdCallback) {
        // 查找或创建用户
        User user = userRepository.findByUsername(userId);
        if (user == null) {
            user = new User();
            user.setUsername(userId);
            user.setPassword("default"); // 默认密码，实际项目中应该加密
            user = userRepository.save(user);
        }
        
        // 创建新的聊天会话
        ChatSession session = new ChatSession();
        String sessionId = UUID.randomUUID().toString();
        session.setSessionId(sessionId);
        session.setUser(user);
        session.setTitle(title);
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
        
        // 保存会话
        session = chatSessionRepository.save(session);
        // System.out.println("[DEBUG] 创建聊天会话: " + sessionId + "，标题: " + title);
        
        // 通过回调返回会话ID
        if (sessionIdCallback != null) {
            sessionIdCallback.accept(sessionId);
        }
    }

    // 同步版本，用于需要立即获取会话ID的场景
    public String createChatSessionSync(String userId, String title) {
        // 查找或创建用户
        User user = userRepository.findByUsername(userId);
        if (user == null) {
            user = new User();
            user.setUsername(userId);
            user.setPassword("default"); // 默认密码，实际项目中应该加密
            user = userRepository.save(user);
        }
        
        // 创建新的聊天会话
        ChatSession session = new ChatSession();
        String sessionId = UUID.randomUUID().toString();
        session.setSessionId(sessionId);
        session.setUser(user);
        session.setTitle(title);
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
            
        // 保存会话
        session = chatSessionRepository.save(session);
        // System.out.println("[DEBUG] 创建聊天会话: " + sessionId + "，标题: " + title);
        return sessionId;
    }

    @Async
    public void saveMessage(String sessionId, String role, String content) {
        // 查找会话
        ChatSession session = chatSessionRepository.findAll().stream()
                .filter(s -> sessionId.equals(s.getSessionId()))
                .findFirst()
                .orElse(null);
        
        if (session != null) {
            // 创建消息
            Message message = new Message();
            message.setSession(session);
            message.setRole(role);
            message.setContent(content);
            message.setCreateTime(LocalDateTime.now());
            
            // 保存消息
            messageRepository.save(message);
            // System.out.println("[DEBUG] 保存消息到会话: " + sessionId + "，角色: " + role);
            
            // 更新会话时间
            session.setUpdateTime(LocalDateTime.now());
            chatSessionRepository.save(session);
        }
    }

    @Async
    public void saveChatInteraction(String userId, String sessionId, String prompt, String response) {
        try {
            // 保存聊天记录
            saveChatRecord(userId, prompt, response, "success");
            
            // 保存用户消息
            saveMessage(sessionId, "user", prompt);
            
            // 保存AI消息
            saveMessage(sessionId, "assistant", response);
            
            // System.out.println("[DEBUG] 异步保存聊天交互完成");
        } catch (Exception e) {
            e.printStackTrace();
            // System.out.println("[ERROR] 异步保存聊天交互失败: " + e.getMessage());
        }
    }

    // ==================== 图片相关 ====================
    @Async
    public void saveImage(String name, String path, String dynasty, String type, String description) {
        com.example.chinesecostumeevolution.entity.Image image = new com.example.chinesecostumeevolution.entity.Image();
        image.setName(name);
        image.setPath(path);
        image.setDynasty(dynasty);
        image.setType(type);
        image.setDescription(description);
        image.setUploadTime(java.time.LocalDateTime.now());
        
        // 保存图片信息
        com.example.chinesecostumeevolution.repository.ImageRepository imageRepository;
        try {
            org.springframework.context.ApplicationContext ctx = com.example.chinesecostumeevolution.config.ApplicationContextHolder.getApplicationContext();
            imageRepository = ctx.getBean(com.example.chinesecostumeevolution.repository.ImageRepository.class);
            imageRepository.save(image);
            // System.out.println("[DEBUG] 保存图片信息: " + name);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== 商品相关 ====================
    @Async
    public void saveProduct(String name, String description, double price, int stock, String imagePath, String category) {
        com.example.chinesecostumeevolution.entity.Product product = new com.example.chinesecostumeevolution.entity.Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new java.math.BigDecimal(price));
        product.setStock(stock);
        product.setImagePath(imagePath);
        product.setCategory(category);
        product.setCreateTime(java.time.LocalDateTime.now());
        product.setUpdateTime(java.time.LocalDateTime.now());
        
        // 保存商品信息
        try {
            org.springframework.context.ApplicationContext ctx = com.example.chinesecostumeevolution.config.ApplicationContextHolder.getApplicationContext();
            com.example.chinesecostumeevolution.repository.ProductRepository productRepository = ctx.getBean(com.example.chinesecostumeevolution.repository.ProductRepository.class);
            productRepository.save(product);
            // System.out.println("[DEBUG] 保存商品信息: " + name);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== 订单相关 ====================
    @Async
    public void createOrder(String userId, String recipientName, String recipientPhone, String recipientAddress, double totalAmount, String paymentMethod) {
        // 查找用户
        User user = userRepository.findByUsername(userId);
        if (user == null) {
            user = new User();
            user.setUsername(userId);
            user.setPassword("default");
            user = userRepository.save(user);
        }
        
        // 创建订单
        com.example.chinesecostumeevolution.entity.Order order = new com.example.chinesecostumeevolution.entity.Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setUser(user);
        order.setRecipientName(recipientName);
        order.setRecipientPhone(recipientPhone);
        order.setRecipientAddress(recipientAddress);
        order.setTotalAmount(new java.math.BigDecimal(totalAmount));
        order.setStatus("pending");
        order.setPaymentMethod(paymentMethod);
        order.setCreateTime(java.time.LocalDateTime.now());
        order.setUpdateTime(java.time.LocalDateTime.now());
        
        // 保存订单
        try {
            org.springframework.context.ApplicationContext ctx = com.example.chinesecostumeevolution.config.ApplicationContextHolder.getApplicationContext();
            com.example.chinesecostumeevolution.repository.OrderRepository orderRepository = ctx.getBean(com.example.chinesecostumeevolution.repository.OrderRepository.class);
            order = orderRepository.save(order);
            // System.out.println("[DEBUG] 创建订单: " + order.getOrderNumber());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== 评论相关 ====================
    @Async
    public void saveReview(String userId, Long productId, int rating, String content) {
        // 查找用户
        User user = userRepository.findByUsername(userId);
        if (user == null) {
            user = new User();
            user.setUsername(userId);
            user.setPassword("default");
            user = userRepository.save(user);
        }
        
        // 创建评论
        com.example.chinesecostumeevolution.entity.Review review = new com.example.chinesecostumeevolution.entity.Review();
        review.setUser(user);
        review.setRating(rating);
        review.setContent(content);
        review.setCreateTime(java.time.LocalDateTime.now());
        
        // 保存评论
        try {
            org.springframework.context.ApplicationContext ctx = com.example.chinesecostumeevolution.config.ApplicationContextHolder.getApplicationContext();
            com.example.chinesecostumeevolution.repository.ReviewRepository reviewRepository = ctx.getBean(com.example.chinesecostumeevolution.repository.ReviewRepository.class);
            reviewRepository.save(review);
            // System.out.println("[DEBUG] 保存评论，评分: " + rating);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== 收藏相关 ====================
    @Async
    public void saveFavorite(String userId, String itemId, String title, String description, String type, String link) {
        com.example.chinesecostumeevolution.entity.Favorite favorite = new com.example.chinesecostumeevolution.entity.Favorite();
        favorite.setItemId(itemId);
        favorite.setTitle(title);
        favorite.setDescription(description);
        favorite.setType(type);
        favorite.setLink(link);
        favorite.setUsername(userId);
        favorite.setSavedAt(java.time.LocalDateTime.now());
        
        // 保存收藏
        try {
            org.springframework.context.ApplicationContext ctx = com.example.chinesecostumeevolution.config.ApplicationContextHolder.getApplicationContext();
            com.example.chinesecostumeevolution.repository.FavoriteRepository favoriteRepository = ctx.getBean(com.example.chinesecostumeevolution.repository.FavoriteRepository.class);
            favoriteRepository.save(favorite);
            // System.out.println("[DEBUG] 保存收藏: " + title);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== 服饰时期图片相关 ====================
    @Async
    public void saveCostumePeriodImage(Long costumePeriodId, String imageUrl) {
        // 保存服饰时期图片关联
        try {
            org.springframework.context.ApplicationContext ctx = com.example.chinesecostumeevolution.config.ApplicationContextHolder.getApplicationContext();
            // 这里需要创建一个实体类来映射 costume_period_images 表
            // 暂时使用原生 SQL 插入
            javax.sql.DataSource dataSource = ctx.getBean(javax.sql.DataSource.class);
            java.sql.Connection conn = dataSource.getConnection();
            java.sql.PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO costume_period_images (costume_period_id, image_url) VALUES (?, ?)"
            );
            ps.setLong(1, costumePeriodId);
            ps.setString(2, imageUrl);
            ps.executeUpdate();
            ps.close();
            conn.close();
            // System.out.println("[DEBUG] 保存服饰时期图片: " + imageUrl);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}