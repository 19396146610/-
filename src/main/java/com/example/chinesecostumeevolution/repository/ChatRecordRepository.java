package com.example.chinesecostumeevolution.repository;

import com.example.chinesecostumeevolution.entity.ChatRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatRecordRepository extends JpaRepository<ChatRecord, Long> {
}
