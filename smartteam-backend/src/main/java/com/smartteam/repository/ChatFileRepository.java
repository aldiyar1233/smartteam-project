package com.smartteam.repository;

import com.smartteam.entity.ChatFile;
import com.smartteam.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatFileRepository extends JpaRepository<ChatFile, Long> {
    List<ChatFile> findByMessage(Message message);
    List<ChatFile> findByMessageId(Long messageId);
}