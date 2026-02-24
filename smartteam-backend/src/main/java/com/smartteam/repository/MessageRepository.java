package com.smartteam.repository;

import com.smartteam.entity.Message;
import com.smartteam.entity.Team;
import com.smartteam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByTeam(Team team);
    List<Message> findBySender(User sender);
    List<Message> findByTeamOrderBySentAtAsc(Team team);
    List<Message> findByTeamIdOrderBySentAtAsc(Long teamId);
    
    @Query("SELECT m FROM Message m WHERE m.team.id = :teamId ORDER BY m.sentAt DESC")
    List<Message> findLatestMessagesByTeam(@Param("teamId") Long teamId);
    
    @Query("SELECT m FROM Message m WHERE m.team.id = :teamId AND m.sentAt > :after ORDER BY m.sentAt ASC")
    List<Message> findMessagesByTeamAfter(@Param("teamId") Long teamId, @Param("after") LocalDateTime after);
    
    Long countByTeamIdAndSentAtAfter(Long teamId, LocalDateTime after);
}