package com.example.chinesecostumeevolution.repository;

import com.example.chinesecostumeevolution.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
}
