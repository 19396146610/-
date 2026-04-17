package com.example.chinesecostumeevolution.dao.impl;

import com.example.chinesecostumeevolution.dao.ChatRecordDao;
import com.example.chinesecostumeevolution.entity.ChatRecord;
import com.example.chinesecostumeevolution.repository.ChatRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class ChatRecordDaoImpl implements ChatRecordDao {
    
    @Autowired
    private ChatRecordRepository chatRecordRepository;

    @Override
    public void save(ChatRecord chatRecord) {
        // 保存到数据库
        chatRecordRepository.save(chatRecord);
        System.out.println("[DEBUG] 保存聊天记录到数据库: " + chatRecord.getPrompt().substring(0, Math.min(50, chatRecord.getPrompt().length())) + "...");
    }
}