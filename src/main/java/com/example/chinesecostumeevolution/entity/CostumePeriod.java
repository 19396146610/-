package com.example.chinesecostumeevolution.entity;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import java.util.List;

/**
 * 中国服饰时期实体类，用于存储不同时期的中国服饰信息，包括id、时期名称和描述
 */

@Entity
public class CostumePeriod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String period;
    private String description;
    @ElementCollection
    @CollectionTable(name = "costume_period_images")
    @Column(name = "image_url")
    private List<String> images; // 存储从Pexels API获取的图片URL

    public CostumePeriod() {
    }

    public CostumePeriod(Long id, String period, String description) {
        this.id = id;
        this.period = period;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }
}
