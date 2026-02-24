package com.smartteam.repository;

import com.smartteam.entity.Project;
import com.smartteam.entity.Task;
import com.smartteam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProject(Project project);
    List<Task> findByAssignedTo(User user);
    List<Task> findByCreatedBy(User user);
    List<Task> findByStatus(Task.TaskStatus status);
    List<Task> findByProjectAndStatus(Project project, Task.TaskStatus status);
    List<Task> findByAssignedToAndStatus(User user, Task.TaskStatus status);
    List<Task> findByProjectId(Long projectId);
    List<Task> findByAssignedToId(Long userId);
    
    @Query("SELECT t FROM Task t WHERE t.deadline BETWEEN :start AND :end AND t.status != 'DONE'")
    List<Task> findTasksWithUpcomingDeadline(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT t FROM Task t WHERE t.deadline < :now AND t.status != 'DONE'")
    List<Task> findOverdueTasks(@Param("now") LocalDateTime now);
    
    Long countByProjectIdAndStatus(Long projectId, Task.TaskStatus status);
    Long countByProjectId(Long projectId);
    Long countByStatus(Task.TaskStatus status);

    // Search and filter methods
    List<Task> findByTitleContainingIgnoreCase(String title);
    List<Task> findByProjectIdAndStatus(Long projectId, Task.TaskStatus status);
    List<Task> findByProjectIdAndTitleContainingIgnoreCase(Long projectId, String title);
    List<Task> findByProjectIdAndPriority(Long projectId, Task.TaskPriority priority);
    List<Task> findByProjectIdAndStatusAndPriority(Long projectId, Task.TaskStatus status, Task.TaskPriority priority);

    @Query("SELECT t FROM Task t WHERE t.project.id = :projectId AND " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Task> searchTasksInProject(@Param("projectId") Long projectId, @Param("keyword") String keyword);
}