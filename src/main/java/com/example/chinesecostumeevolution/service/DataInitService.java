package com.example.chinesecostumeevolution.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class DataInitService implements CommandLineRunner {
    
    @Autowired
    private ChatService chatService;
    
    @Override
    public void run(String... args) throws Exception {
        // System.out.println("=========================================");
        // System.out.println("[INFO] 开始初始化示例数据...");
        
        // 初始化用户数据
        initUsers();
        
        // 初始化图片数据
        initImages();
        
        // 初始化商品数据
        initProducts();
        
        // 初始化订单数据
        initOrders();
        
        // 初始化评论数据
        initReviews();
        
        // 初始化收藏数据
        initFavorites();
        
        // 初始化服饰时期图片关联
        initCostumePeriodImages();
        
        // System.out.println("[INFO] 示例数据初始化完成！");
        // System.out.println("=========================================");
    }
    
    private void initUsers() {
        try {
            // 创建测试用户
            String session1 = chatService.createChatSessionSync("testuser1", "测试会话1");
            String session2 = chatService.createChatSessionSync("testuser2", "测试会话2");
            chatService.saveChatInteraction("testuser1", session1, "你好", "你好！我是中国服饰专家，有什么可以帮助你的吗？");
            chatService.saveChatInteraction("testuser2", session2, "汉服的起源", "汉服起源于黄帝时期，经过数千年的发展演变...");
            // System.out.println("[INFO] 用户数据初始化完成");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initImages() {
        try {
            // 保存示例图片
            chatService.saveImage("唐代襦裙", "/images/tang.jpg", "唐代", "女装", "唐代典型的襦裙款式");
            chatService.saveImage("明代官服", "/images/ming.jpg", "明代", "男装", "明代官员的常服");
            chatService.saveImage("清代旗袍", "/images/qing.jpg", "清代", "女装", "清代满族旗袍");
            // System.out.println("[INFO] 图片数据初始化完成");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initProducts() {
        try {
            // 保存示例商品
            chatService.saveProduct("唐代襦裙套装", "还原唐代经典襦裙款式，采用传统工艺制作", 399.99, 50, "/images/tang-dress.jpg", "汉服");
            chatService.saveProduct("明代圆领袍", "明代男子常服，适合日常穿着", 499.99, 30, "/images/ming-robe.jpg", "汉服");
            chatService.saveProduct("清代汉服", "清代传统汉服，融合传统元素与现代设计", 599.99, 20, "/images/qing-qipao.jpg", "汉服");
            // System.out.println("[INFO] 商品数据初始化完成");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initOrders() {
        try {
            // 创建示例订单
            chatService.createOrder("testuser1", "张三", "13800138000", "北京市朝阳区", 399.99, "支付宝");
            chatService.createOrder("testuser2", "李四", "13900139000", "上海市浦东新区", 499.99, "微信支付");
            // System.out.println("[INFO] 订单数据初始化完成");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initReviews() {
        try {
            // 保存示例评论
            chatService.saveReview("testuser1", 1L, 5, "衣服质量很好，款式也很正宗，非常满意！");
            chatService.saveReview("testuser2", 2L, 4, "做工精细，面料舒适，推荐购买。");
            // System.out.println("[INFO] 评论数据初始化完成");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initFavorites() {
        try {
            // 保存示例收藏
            chatService.saveFavorite("testuser1", "period1", "唐代服饰", "唐代服饰以开放、华丽著称", "period", "/periods/6");
            chatService.saveFavorite("testuser2", "product1", "明代圆领袍", "明代经典男装", "product", "/products/2");
            // System.out.println("[INFO] 收藏数据初始化完成");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initCostumePeriodImages() {
        try {
            // 保存服饰时期图片关联
            chatService.saveCostumePeriodImage(1L, "/images/primitive.jpg");
            chatService.saveCostumePeriodImage(2L, "/images/xia.jpg");
            chatService.saveCostumePeriodImage(3L, "/images/zhou.jpg");
            chatService.saveCostumePeriodImage(4L, "/images/qin.jpg");
            chatService.saveCostumePeriodImage(5L, "/images/wei.jpg");
            chatService.saveCostumePeriodImage(6L, "/images/tang.jpg");
            chatService.saveCostumePeriodImage(7L, "/images/song.jpg");
            chatService.saveCostumePeriodImage(8L, "/images/ming.jpg");
            chatService.saveCostumePeriodImage(9L, "/images/minguo.jpg");
            chatService.saveCostumePeriodImage(10L, "/images/modern.jpg");
            // System.out.println("[INFO] 服饰时期图片数据初始化完成");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}