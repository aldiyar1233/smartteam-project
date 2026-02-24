package com.smartteam.repository;

import com.smartteam.entity.Team;
import com.smartteam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    List<Team> findByCreatedBy(User user);

    @Query("SELECT t FROM Team t JOIN t.members tm WHERE tm.user.id = :userId AND tm.status = 'ACCEPTED'")
    List<Team> findTeamsByUserId(@Param("userId") Long userId);

    @Query("SELECT t FROM Team t WHERE t.createdBy.id = :userId OR EXISTS " +
           "(SELECT tm FROM TeamMember tm WHERE tm.team = t AND tm.user.id = :userId AND tm.status = 'ACCEPTED')")
    List<Team> findAllUserTeams(@Param("userId") Long userId);

    // Search and filter methods
    List<Team> findByNameContainingIgnoreCase(String name);

    @Query("SELECT t FROM Team t WHERE " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Team> searchTeams(@Param("keyword") String keyword);
}