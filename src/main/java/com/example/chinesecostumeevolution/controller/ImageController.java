package com.example.chinesecostumeevolution.controller;

import com.example.chinesecostumeevolution.entity.Image;
import com.example.chinesecostumeevolution.repository.ImageRepository;
import com.example.chinesecostumeevolution.util.ImageImportUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.Map;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private ImageImportUtil imageImportUtil;

    private static final String UPLOAD_DIR = "frontend/image";

    // 处理异常并返回统一的错误响应
    private ResponseEntity<?> handleException(Exception e, String errorMessage) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage + ": " + e.getMessage());
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("dynasty") String dynasty,
            @RequestParam("type") String type,
            @RequestParam(value = "description", required = false) String description) {

        try {
            // 创建上传目录（如果不存在）
            File uploadDir = new File(UPLOAD_DIR + File.separator + dynasty);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成唯一文件名
            String originalFileName = file.getOriginalFilename();
            String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            String filePath = uploadDir.getAbsolutePath() + File.separator + uniqueFileName;

            // 保存文件
            Path path = Paths.get(filePath);
            Files.write(path, file.getBytes());

            // 创建Image实体
            Image image = new Image();
            image.setName(originalFileName);
            image.setPath("image/" + dynasty + "/" + uniqueFileName);
            image.setDynasty(dynasty);
            image.setType(type);
            image.setUploadTime(LocalDateTime.now());
            image.setDescription(description);

            // 保存到数据库
            imageRepository.save(image);

            return ResponseEntity.status(HttpStatus.CREATED).body(image);
        } catch (IOException e) {
            return handleException(e, "上传失败");
        }
    }

    // 创建带有缓存控制头部的ResponseEntity
    private <T> ResponseEntity<T> createNoCacheResponse(T body) {
        return ResponseEntity.ok()
                .header("Cache-Control", "no-cache, no-store, must-revalidate")
                .header("Pragma", "no-cache")
                .header("Expires", "0")
                .body(body);
    }

    @GetMapping
    public ResponseEntity<List<Image>> getAllImages() {
        List<Image> images = imageRepository.findAll();
        return createNoCacheResponse(images);
    }

    @GetMapping("/dynasty/{dynasty}")
    public ResponseEntity<List<Image>> getImagesByDynasty(@PathVariable String dynasty) {
        List<Image> images = imageRepository.findByDynasty(dynasty);
        return createNoCacheResponse(images);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Image>> getImagesByType(@PathVariable String type) {
        List<Image> images = imageRepository.findByType(type);
        return createNoCacheResponse(images);
    }

    @GetMapping("/dynasty/{dynasty}/type/{type}")
    public ResponseEntity<List<Image>> getImagesByDynastyAndType(
            @PathVariable String dynasty, @PathVariable String type) {
        List<Image> images = imageRepository.findByDynastyAndType(dynasty, type);
        return createNoCacheResponse(images);
    }

    @PostMapping("/reimport-shopping")
    public ResponseEntity<?> reimportShoppingImages() {
        try {
            int count = imageImportUtil.reimportShoppingImages();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "成功重新导入 " + count + " 张购物图片",
                "count", count
            ));
        } catch (Exception e) {
            return handleException(e, "导入失败");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteImage(@PathVariable Long id) {
        try {
            Image image = imageRepository.findById(id).orElse(null);
            if (image == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("图片不存在");
            }

            // 删除文件
            String filePath = UPLOAD_DIR + File.separator + image.getPath().replace("image/", "");
            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
            }

            // 从数据库删除
            imageRepository.delete(image);

            return ResponseEntity.ok("删除成功");
        } catch (Exception e) {
            return handleException(e, "删除失败");
        }
    }
}