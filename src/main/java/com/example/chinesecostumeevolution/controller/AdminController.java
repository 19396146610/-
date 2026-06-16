package com.example.chinesecostumeevolution.controller;

import com.example.chinesecostumeevolution.entity.Image;
import com.example.chinesecostumeevolution.entity.Product;
import com.example.chinesecostumeevolution.repository.ImageRepository;
import com.example.chinesecostumeevolution.repository.ProductRepository;
import com.example.chinesecostumeevolution.util.ImageImportUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private ImageImportUtil imageImportUtil;


    // 清空并重置所有数据


    // 清理重复商品并重新导入（用于修复数据重复问题）
    @PostMapping("/products/clean-and-reimport")
    public ResponseEntity<Map<String, Object>> cleanAndReimportProducts() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 统计清理前的商品数量
            long beforeCount = productRepository.count();
            result.put("beforeCleanCount", beforeCount);
            
            // 删除所有现代汉服分类的商品（这些是重复累积的）
            List<Product> oldProducts = productRepository.findAll().stream()
                    .filter(p -> "现代汉服".equals(p.getCategory()))
                    .toList();
            if (!oldProducts.isEmpty()) {
                productRepository.deleteAll(oldProducts);
                result.put("deletedCount", oldProducts.size());
                System.out.println("[ADMIN] 已删除 " + oldProducts.size() + " 个现代汉服商品");
            } else {
                result.put("deletedCount", 0);
            }
            
            // 重新导入购物图片和商品
            int importedCount = imageImportUtil.reimportShoppingImages();
            result.put("importedCount", importedCount);
            
            // 统计清理后的商品数量
            long afterCount = productRepository.count();
            result.put("afterCleanCount", afterCount);
            
            result.put("success", true);
            result.put("message", "清理完成！");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "清理失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    // 清理所有重复商品（保留每个图片路径的第一个商品）
    @PostMapping("/products/remove-duplicates")
    public ResponseEntity<Map<String, Object>> removeDuplicateProducts() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Product> allProducts = productRepository.findAll();
            long beforeCount = allProducts.size();
            result.put("beforeCount", beforeCount);
            
            // 使用Map记录每个imagePath对应的第一个商品
            Map<String, Product> uniqueProducts = new HashMap<>();
            List<Product> duplicatesToDelete = new java.util.ArrayList<>();
            
            for (Product product : allProducts) {
                String imagePath = product.getImagePath();
                if (imagePath != null && !imagePath.isEmpty()) {
                    if (uniqueProducts.containsKey(imagePath)) {
                        // 找到重复，标记删除
                        duplicatesToDelete.add(product);
                    } else {
                        // 保留第一个
                        uniqueProducts.put(imagePath, product);
                    }
                }
            }
            
            // 删除重复商品
            int deletedCount = 0;
            if (!duplicatesToDelete.isEmpty()) {
                productRepository.deleteAll(duplicatesToDelete);
                deletedCount = duplicatesToDelete.size();
                System.out.println("[ADMIN] 已删除 " + deletedCount + " 个重复商品");
            }
            
            result.put("deletedCount", deletedCount);
            result.put("remainingCount", uniqueProducts.size());
            result.put("success", true);
            result.put("message", "成功删除 " + deletedCount + " 个重复商品");
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "清理失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    // 商品管理
    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productRepository.findAll();
        return ResponseEntity.ok(products);
    }

    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    existingProduct.setName(product.getName());
                    existingProduct.setDescription(product.getDescription());
                    existingProduct.setPrice(product.getPrice());
                    existingProduct.setStock(product.getStock());
                    existingProduct.setImagePath(product.getImagePath());
                    existingProduct.setCategory(product.getCategory());
                    existingProduct.setUpdateTime(LocalDateTime.now());
                    Product updatedProduct = productRepository.save(existingProduct);
                    return ResponseEntity.ok(updatedProduct);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 图片管理
    @GetMapping("/images")
    public ResponseEntity<List<Image>> getAllImages() {
        List<Image> images = imageRepository.findAll();
        return ResponseEntity.ok(images);
    }

    @PostMapping("/images")
    public ResponseEntity<Image> createImage(@RequestBody Image image) {
        image.setUploadTime(LocalDateTime.now());
        Image savedImage = imageRepository.save(image);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedImage);
    }

    @DeleteMapping("/images/{id}")
    public ResponseEntity<Void> deleteImage(@PathVariable Long id) {
        Image image = imageRepository.findById(id).orElse(null);
        if (image != null) {
            // 删除使用该图片的商品
            List<Product> products = productRepository.findAll();
            for (Product product : products) {
                if (image.getPath().equals(product.getImagePath())) {
                    productRepository.delete(product);
                }
            }
            // 删除图片
            imageRepository.delete(image);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 获取使用指定图片的商品
    @GetMapping("/images/{id}/products")
    public ResponseEntity<List<Product>> getProductsByImagePath(@PathVariable Long id) {
        Image image = imageRepository.findById(id).orElse(null);
        if (image != null) {
            String imagePath = image.getPath();
            List<Product> products = productRepository.findAll();
            List<Product> productsUsingImage = products.stream()
                    .filter(product -> imagePath.equals(product.getImagePath()))
                    .toList();
            return ResponseEntity.ok(productsUsingImage);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 清理所有重复图片（保留每个路径的第一个图片）
    @PostMapping("/images/remove-duplicates")
    public ResponseEntity<Map<String, Object>> removeDuplicateImages() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Image> allImages = imageRepository.findAll();
            long beforeCount = allImages.size();
            result.put("beforeCount", beforeCount);
            
            // 使用Map记录每个path对应的第一个图片
            Map<String, Image> uniqueImages = new HashMap<>();
            List<Image> duplicatesToDelete = new java.util.ArrayList<>();
            
            for (Image image : allImages) {
                String path = image.getPath();
                if (path != null && !path.isEmpty()) {
                    if (uniqueImages.containsKey(path)) {
                        // 找到重复，标记删除
                        duplicatesToDelete.add(image);
                    } else {
                        // 保留第一个
                        uniqueImages.put(path, image);
                    }
                }
            }
            
            // 删除重复图片
            int deletedCount = 0;
            if (!duplicatesToDelete.isEmpty()) {
                imageRepository.deleteAll(duplicatesToDelete);
                deletedCount = duplicatesToDelete.size();
                System.out.println("[ADMIN] 已删除 " + deletedCount + " 个重复图片");
            }
            
            result.put("deletedCount", deletedCount);
            result.put("remainingCount", uniqueImages.size());
            result.put("success", true);
            result.put("message", "成功删除 " + deletedCount + " 个重复图片");
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "清理失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
}
