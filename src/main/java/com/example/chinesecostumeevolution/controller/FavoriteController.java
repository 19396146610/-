package com.example.chinesecostumeevolution.controller;

import com.example.chinesecostumeevolution.entity.Favorite;
import com.example.chinesecostumeevolution.repository.FavoriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteRepository favoriteRepository;

    // 获取用户的收藏列表
    @GetMapping("/user/{username}")
    public ResponseEntity<List<Favorite>> getFavoritesByUser(@PathVariable String username) {
        List<Favorite> favorites = favoriteRepository.findByUsername(username);
        return ResponseEntity.ok(favorites);
    }

    // 添加收藏
    @PostMapping
    public ResponseEntity<?> addFavorite(@RequestBody Favorite favorite) {
        try {
            // 检查是否已收藏
            Favorite existing = favoriteRepository.findByUsernameAndItemId(favorite.getUsername(), favorite.getItemId());
            if (existing != null) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("已收藏");
            }

            // 设置收藏时间
            favorite.setSavedAt(LocalDateTime.now());

            // 保存到数据库
            Favorite saved = favoriteRepository.save(favorite);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("添加收藏失败: " + e.getMessage());
        }
    }

    // 删除收藏
    @DeleteMapping("/user/{username}/item/{itemId}")
    @Transactional
    public ResponseEntity<?> removeFavorite(@PathVariable String username, @PathVariable String itemId) {
        try {
            // 检查是否存在
            Favorite existing = favoriteRepository.findByUsernameAndItemId(username, itemId);
            if (existing == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("收藏不存在");
            }

            // 从数据库删除
            favoriteRepository.deleteByUsernameAndItemId(username, itemId);
            return ResponseEntity.ok("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("删除收藏失败: " + e.getMessage());
        }
    }

    // 检查是否已收藏
    @GetMapping("/user/{username}/item/{itemId}")
    public ResponseEntity<?> checkFavorite(@PathVariable String username, @PathVariable String itemId) {
        try {
            Favorite existing = favoriteRepository.findByUsernameAndItemId(username, itemId);
            return ResponseEntity.ok(existing != null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("检查收藏失败: " + e.getMessage());
        }
    }
}