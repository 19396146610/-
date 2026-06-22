package com.example.chinesecostumeevolution.controller;

import com.example.chinesecostumeevolution.entity.User;
import com.example.chinesecostumeevolution.repository.UserRepository;
import com.example.chinesecostumeevolution.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            // 验证输入
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "用户名不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            if (user.getPassword() == null || user.getPassword().length() < 6) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "密码长度不能少于6位");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            // 检查用户名是否已存在
            if (userRepository.findByUsername(user.getUsername()) != null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "用户名已存在");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // 设置默认角色
            if (user.getRole() == null || user.getRole().isEmpty()) {
                user.setRole("USER");
            }

            // 加密密码
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            
            // 保存新用户
            User savedUser = userRepository.save(user);
            Map<String, Object> success = new HashMap<>();
            success.put("message", "注册成功");
            success.put("userId", savedUser.getId());
            success.put("username", savedUser.getUsername());
            success.put("role", savedUser.getRole());
            return ResponseEntity.status(HttpStatus.CREATED).body(success);
        } catch (Exception e) {
            // 记录错误日志
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "注册失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        // 查找用户
        User existingUser = userRepository.findByUsername(user.getUsername());
        if (existingUser == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "用户名或密码错误");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        
        // 验证密码（兼容明文密码和加密密码）
        boolean passwordMatch = false;
        String storedPassword = existingUser.getPassword();
        
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$")) {
            // 加密密码
            passwordMatch = passwordEncoder.matches(user.getPassword(), storedPassword);
        } else {
            // 明文密码（兼容旧数据）
            passwordMatch = user.getPassword().equals(storedPassword);
            // 如果是明文密码，自动更新为加密密码
            if (passwordMatch) {
                existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
                userRepository.save(existingUser);
            }
        }
        
        if (!passwordMatch) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "用户名或密码错误");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        // 生成JWT token
        String token = jwtUtil.generateToken(existingUser.getUsername());

        // 登录成功
        Map<String, Object> success = new HashMap<>();
        success.put("message", "登录成功");
        success.put("username", existingUser.getUsername());
        success.put("avatar", existingUser.getAvatar() != null ? existingUser.getAvatar() : "");
        success.put("userId", existingUser.getId());
        success.put("token", token);
        success.put("role", existingUser.getRole() != null ? existingUser.getRole() : "USER");
        return ResponseEntity.ok(success);
    }

    @PutMapping("/{id}/avatar")
    public ResponseEntity<?> updateAvatar(@PathVariable Long id, @RequestBody Map<String, String> request) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "用户不存在");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        String avatar = request.get("avatar");
        user.setAvatar(avatar);
        userRepository.save(user);

        Map<String, Object> success = new HashMap<>();
        success.put("message", "头像更新成功");
        success.put("avatar", avatar);
        return ResponseEntity.ok(success);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserInfo(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "用户不存在");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("avatar", user.getAvatar() != null ? user.getAvatar() : "");
        return ResponseEntity.ok(userInfo);
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<?> updatePassword(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            // System.out.println("收到修改密码请求，用户ID: " + id);
            // System.out.println("请求参数: " + request);
            
            User user = userRepository.findById(id).orElse(null);
            if (user == null) {
                // System.out.println("用户不存在: " + id);
                Map<String, String> error = new HashMap<>();
                error.put("error", "用户不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");
            
            // System.out.println("旧密码: " + (oldPassword != null ? "***" : "null"));
            // System.out.println("新密码: " + (newPassword != null ? "***" : "null"));
            // System.out.println("数据库中的密码: " + user.getPassword());

            // 验证旧密码
            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                // System.out.println("旧密码不匹配");
                Map<String, String> error = new HashMap<>();
                error.put("error", "原密码错误");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // 验证新密码长度
            if (newPassword == null || newPassword.length() < 6) {
                // System.out.println("新密码长度不足: " + (newPassword != null ? newPassword.length() : 0));
                Map<String, String> error = new HashMap<>();
                error.put("error", "新密码长度不能少于6位");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // 更新密码（加密）
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            
            // System.out.println("密码修改成功");

            Map<String, Object> success = new HashMap<>();
            success.put("message", "密码修改成功");
            return ResponseEntity.ok(success);
        } catch (Exception e) {
            // System.err.println("密码修改异常: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "密码修改失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PutMapping("/{id}/username")
    public ResponseEntity<?> updateUsername(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String newUsername = request.get("username");
            
            // 验证新用户名
            if (newUsername == null || newUsername.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "用户名不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // 检查新用户名是否已被其他用户使用
            User existingUser = userRepository.findByUsername(newUsername);
            if (existingUser != null && !existingUser.getId().equals(id)) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "该用户名已被使用");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            User user = userRepository.findById(id).orElse(null);
            if (user == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "用户不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            // 更新用户名
            user.setUsername(newUsername);
            userRepository.save(user);

            Map<String, Object> success = new HashMap<>();
            success.put("message", "用户名修改成功");
            success.put("username", newUsername);
            return ResponseEntity.ok(success);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "用户名修改失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
