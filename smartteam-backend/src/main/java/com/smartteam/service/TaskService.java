package com.smartteam.service;

import com.smartteam.dto.request.CreateTaskRequest;
import com.smartteam.dto.request.UpdateTaskRequest;
import com.smartteam.dto.response.TaskResponse;
import com.smartteam.dto.response.UserResponse;
import com.smartteam.entity.Project;
import com.smartteam.entity.Task;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserService userService;

    @Autowired
    private TeamService teamService;

    @Transactional
    public TaskResponse createTask(CreateTaskRequest request, Long currentUserId) {
        Project project = projectService.getProjectEntityById(request.getProjectId());

        if (!project.getTeamLead().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("Only Team Lead can create tasks");
        }

        User assignee = null;
        if (request.getAssignedToId() != null) {
            assignee = userService.getUserEntityById(request.getAssignedToId());
            if (!teamService.isUserInTeam(project.getTeam().getId(), assignee.getId())) {
                throw new CustomExceptions.BadRequestException("Assignee must be team member");
            }
        }

        Task task = new Task();
        task.setProject(project);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setAssignedTo(assignee);
        task.setCreatedBy(userService.getUserEntityById(currentUserId));
        task.setStatus(Task.TaskStatus.TODO);
        task.setPriority(request.getPriority());
        task.setDeadline(request.getDeadline());

        Task saved = taskRepository.save(task);
        return mapToResponse(saved);
    }

    public TaskResponse getTaskById(Long taskId, Long currentUserId) {
        Task task = getTaskEntityById(taskId);
        
        if (!teamService.isUserInTeam(task.getProject().getTeam().getId(), currentUserId)) {
            throw new CustomExceptions.ForbiddenException("No access");
        }

        return mapToResponse(task);
    }

    @Transactional
    public TaskResponse updateTask(Long taskId, UpdateTaskRequest request, Long currentUserId) {
        Task task = getTaskEntityById(taskId);

        if (!task.getProject().getTeamLead().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("Only Team Lead");
        }

        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getDeadline() != null) task.setDeadline(request.getDeadline());
        
        if (request.getAssignedToId() != null) {
            User assignee = userService.getUserEntityById(request.getAssignedToId());
            if (!teamService.isUserInTeam(task.getProject().getTeam().getId(), assignee.getId())) {
                throw new CustomExceptions.BadRequestException("Assignee must be team member");
            }
            task.setAssignedTo(assignee);
        }

        task.setUpdatedAt(LocalDateTime.now());
        Task updated = taskRepository.save(task);
        return mapToResponse(updated);
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, Task.TaskStatus status, Long currentUserId) {
        Task task = getTaskEntityById(taskId);

        if (!teamService.isUserInTeam(task.getProject().getTeam().getId(), currentUserId)) {
            throw new CustomExceptions.ForbiddenException("No access");
        }

        task.setStatus(status);
        task.setUpdatedAt(LocalDateTime.now());

        if (status == Task.TaskStatus.DONE) {
            task.setCompletedAt(LocalDateTime.now());
        }

        Task updated = taskRepository.save(task);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteTask(Long taskId, Long currentUserId) {
        Task task = getTaskEntityById(taskId);

        if (!task.getProject().getTeamLead().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("Only Team Lead");
        }

        taskRepository.delete(task);
    }

    public List<TaskResponse> getProjectTasks(Long projectId) {
        return taskRepository.findByProjectId(projectId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<TaskResponse> getUserTasks(Long userId) {
        return taskRepository.findByAssignedToId(userId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<TaskResponse> getOverdueTasks(Long userId) {
        return taskRepository.findOverdueTasks(LocalDateTime.now())
                .stream()
                .filter(t -> t.getAssignedTo() != null && t.getAssignedTo().getId().equals(userId))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Task getTaskEntityById(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Task not found"));
    }

    private TaskResponse mapToResponse(Task task) {
        boolean isOverdue = task.getDeadline() != null && 
                           task.getDeadline().isBefore(LocalDateTime.now()) && 
                           task.getStatus() != Task.TaskStatus.DONE;

        return TaskResponse.builder()
                .id(task.getId())
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .title(task.getTitle())
                .description(task.getDescription())
                .assignedTo(task.getAssignedTo() != null ? mapUserToResponse(task.getAssignedTo()) : null)
                .createdBy(mapUserToResponse(task.getCreatedBy()))
                .status(task.getStatus().name())
                .priority(task.getPriority().name())
                .deadline(task.getDeadline())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .completedAt(task.getCompletedAt())
                .isOverdue(isOverdue)
                .build();
    }

    private UserResponse mapUserToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}