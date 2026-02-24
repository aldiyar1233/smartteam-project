package com.smartteam.repository;

import com.smartteam.entity.Meeting;
import com.smartteam.entity.Team;
import com.smartteam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MeetingRepository extends JpaRepository<Meeting, Long> {
    List<Meeting> findByTeam(Team team);
    List<Meeting> findByCreatedBy(User user);
    List<Meeting> findByStatus(Meeting.MeetingStatus status);
    List<Meeting> findByTeamAndStatus(Team team, Meeting.MeetingStatus status);
    List<Meeting> findByTeamId(Long teamId);
    
    @Query("SELECT m FROM Meeting m WHERE m.team.id = :teamId AND m.startTime > :now ORDER BY m.startTime ASC")
    List<Meeting> findUpcomingMeetingsByTeam(@Param("teamId") Long teamId, @Param("now") LocalDateTime now);
    
    @Query("SELECT m FROM Meeting m WHERE m.team.id = :teamId AND DATE(m.startTime) = DATE(:today)")
    List<Meeting> findTodayMeetingsByTeam(@Param("teamId") Long teamId, @Param("today") LocalDateTime today);
    
    @Query("SELECT m FROM Meeting m WHERE m.roomNumber = :roomNumber AND " +
           "((m.startTime <= :endTime AND m.endTime >= :startTime))")
    List<Meeting> findConflictingMeetings(@Param("roomNumber") String roomNumber, 
                                          @Param("startTime") LocalDateTime startTime, 
                                          @Param("endTime") LocalDateTime endTime);
}