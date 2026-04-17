package com.example.chinesecostumeevolution.repository;

import com.example.chinesecostumeevolution.entity.AITask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AITaskRepository extends JpaRepository<AITask, Long> {
}
