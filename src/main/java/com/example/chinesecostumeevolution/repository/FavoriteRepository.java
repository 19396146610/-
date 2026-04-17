package com.example.chinesecostumeevolution.repository;

import com.example.chinesecostumeevolution.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUsername(String username);
    Favorite findByUsernameAndItemId(String username, String itemId);
    
    @Transactional
    void deleteByUsernameAndItemId(String username, String itemId);
}