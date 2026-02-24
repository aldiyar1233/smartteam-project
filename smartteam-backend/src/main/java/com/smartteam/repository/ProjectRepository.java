package com.smartteam.repository;

import com.smartteam.entity.Project;
import com.smartteam.entity.Team;
import com.smartteam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByTeam(Team team);
    List<Project> findByTeamLead(User teamLead);
    List<Project> findByStatus(Project.ProjectStatus status);
    List<Project> findByTeamAndStatus(Team team, Project.ProjectStatus status);
    List<Project> findByTeamId(Long teamId);
    Boolean existsByIdAndTeamLeadId(Long projectId, Long userId);
    Long countByStatus(Project.ProjectStatus status);

    // Search and filter methods
    List<Project> findByNameContainingIgnoreCase(String name);
    List<Project> findByTeamIdAndStatus(Long teamId, Project.ProjectStatus status);
    List<Project> findByTeamIdAndNameContainingIgnoreCase(Long teamId, String name);
}