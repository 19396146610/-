package com.example.chinesecostumeevolution.controller;

import com.example.chinesecostumeevolution.entity.Order;
import com.example.chinesecostumeevolution.entity.OrderItem;
import com.example.chinesecostumeevolution.entity.Product;
import com.example.chinesecostumeevolution.entity.User;
import com.example.chinesecostumeevolution.repository.OrderRepository;
import com.example.chinesecostumeevolution.repository.ProductRepository;
import com.example.chinesecostumeevolution.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    // 获取用户的所有订单
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUser(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        List<Order> orders = orderRepository.findByUser(user);
        return ResponseEntity.ok(orders);
    }

    // 获取订单详情
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 创建订单
    @PostMapping
    @Transactional
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest orderRequest) {
        // 验证用户是否存在
        User user = userRepository.findById(orderRequest.getUserId()).orElse(null);
        if (user == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "用户不存在");
            return ResponseEntity.badRequest().body(error);
        }

        // 创建订单
        Order order = new Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setUser(user);
        order.setRecipientName(orderRequest.getRecipientName());
        order.setRecipientPhone(orderRequest.getRecipientPhone());
        order.setRecipientAddress(orderRequest.getRecipientAddress());
        order.setPaymentMethod(orderRequest.getPaymentMethod());
        order.setStatus("待付款");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        // 计算总金额并创建订单项，同时扣减库存
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : orderRequest.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId()).orElse(null);
            if (product == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "商品不存在: " + itemRequest.getProductId());
                return ResponseEntity.badRequest().body(error);
            }

            // 检查库存是否充足
            if (product.getStock() == null || product.getStock() < itemRequest.getQuantity()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "商品库存不足: " + product.getName());
                return ResponseEntity.badRequest().body(error);
            }

            // 扣减库存
            product.setStock(product.getStock() - itemRequest.getQuantity());
            // 增加销量
            if (product.getSales() == null) {
                product.setSales(0);
            }
            product.setSales(product.getSales() + itemRequest.getQuantity());
            product.setUpdateTime(LocalDateTime.now());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItem.setOrder(order);

            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
    }

    // 更新订单状态
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest statusUpdate) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(statusUpdate.getStatus());
                    order.setUpdateTime(LocalDateTime.now());
                    Order updatedOrder = orderRepository.save(order);
                    return ResponseEntity.ok(updatedOrder);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 删除订单
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 订单请求DTO
    public static class OrderRequest {
        private Long userId;
        private String recipientName;
        private String recipientPhone;
        private String recipientAddress;
        private String paymentMethod;
        private List<OrderItemRequest> items;

        // Getters and Setters
        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getRecipientName() {
            return recipientName;
        }

        public void setRecipientName(String recipientName) {
            this.recipientName = recipientName;
        }

        public String getRecipientPhone() {
            return recipientPhone;
        }

        public void setRecipientPhone(String recipientPhone) {
            this.recipientPhone = recipientPhone;
        }

        public String getRecipientAddress() {
            return recipientAddress;
        }

        public void setRecipientAddress(String recipientAddress) {
            this.recipientAddress = recipientAddress;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }

        public List<OrderItemRequest> getItems() {
            return items;
        }

        public void setItems(List<OrderItemRequest> items) {
            this.items = items;
        }
    }

    // 订单项请求DTO
    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;

        // Getters and Setters
        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }

    // 状态更新请求DTO
    public static class StatusUpdateRequest {
        private String status;

        // Getters and Setters
        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}