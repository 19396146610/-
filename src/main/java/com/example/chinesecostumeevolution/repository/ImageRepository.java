package com.example.chinesecostumeevolution.repository;

import com.example.chinesecostumeevolution.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ImageRepository extends JpaRepository<Image, Long> {
    List<Image> findByDynasty(String dynasty);
    List<Image> findByType(String type);
    List<Image> findByDynastyAndType(String dynasty, String type);
}