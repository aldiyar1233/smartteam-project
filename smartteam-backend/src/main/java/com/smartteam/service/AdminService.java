package com.smartteam.service;

import com.smartteam.dto.response.AdminStatsResponse;
import com.smartteam.dto.response.ProjectResponse;
import com.smartteam.dto.response.TeamResponse;
import com.smartteam.dto.response.UserResponse;
import com.smartteam.entity.Task;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private MeetingRepository meetingRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private TeamService teamService;

    @Autowired
    private ProjectService projectService;

    /**
     * Получить всех пользователей (только для админов)
     */
    public List<UserResponse> getAllUsers(Long adminId) {
        checkAdminPermission(adminId);
        return userRepository.findAll().stream()
                .map(userService::mapUserToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Удалить пользователя (только для админов)
     */
    @Transactional
    public void deleteUser(Long userId, Long adminId) {
        checkAdminPermission(adminId);
        
        if (userId.equals(adminId)) {
            throw new CustomExceptions.BadRequestException("Cannot delete yourself");
        }

        User user = userService.getUserEntityById(userId);
        
        // Проверка: нельзя удалить последнего админа
        if (user.getRole() == User.Role.ADMIN) {
            long adminCount = userRepository.countByRole(User.Role.ADMIN);
            if (adminCount <= 1) {
                throw new CustomExceptions.BadRequestException("Cannot delete the last admin");
            }
        }

        userRepository.delete(user);
    }

    /**
     * Заблокировать пользователя (только для админов)
     */
    @Transactional
    public UserResponse blockUser(Long userId, Long adminId) {
        checkAdminPermission(adminId);

        if (userId.equals(adminId)) {
            throw new CustomExceptions.BadRequestException("Cannot block yourself");
        }

        User user = userService.getUserEntityById(userId);
        
        // Проверка: нельзя заблокировать другого админа
        if (user.getRole() == User.Role.ADMIN) {
            throw new CustomExceptions.ForbiddenException("Cannot block another admin");
        }
        
        user.setIsActive(false);
        User saved = userRepository.save(user);
        return userService.mapUserToResponse(saved);
    }

    /**
     * Разблокировать пользователя (только для админов)
     */
    @Transactional
    public UserResponse unblockUser(Long userId, Long adminId) {
        checkAdminPermission(adminId);

        User user = userService.getUserEntityById(userId);
        user.setIsActive(true);
        User saved = userRepository.save(user);
        return userService.mapUserToResponse(saved);
    }

    /**
     * ✅ НОВОЕ: Назначить пользователя админом (только для админов)
     */
    @Transactional
    public UserResponse makeAdmin(Long userId, Long adminId) {
        checkAdminPermission(adminId);

        if (userId.equals(adminId)) {
            throw new CustomExceptions.BadRequestException("You are already an admin");
        }

        User user = userService.getUserEntityById(userId);
        
        if (user.getRole() == User.Role.ADMIN) {
            throw new CustomExceptions.BadRequestException("User is already an admin");
        }

        user.setRole(User.Role.ADMIN);
        User saved = userRepository.save(user);
        return userService.mapUserToResponse(saved);
    }

    /**
     * ✅ НОВОЕ: Снять админа (вернуть к роли MEMBER)
     */
    @Transactional
    public UserResponse removeAdmin(Long userId, Long adminId) {
        checkAdminPermission(adminId);

        if (userId.equals(adminId)) {
            throw new CustomExceptions.BadRequestException("Cannot remove admin role from yourself");
        }

        User user = userService.getUserEntityById(userId);
        
        if (user.getRole() != User.Role.ADMIN) {
            throw new CustomExceptions.BadRequestException("User is not an admin");
        }

        // Проверка: нельзя снять последнего админа
        long adminCount = userRepository.countByRole(User.Role.ADMIN);
        if (adminCount <= 1) {
            throw new CustomExceptions.BadRequestException("Cannot remove the last admin");
        }

        user.setRole(User.Role.MEMBER);
        User saved = userRepository.save(user);
        return userService.mapUserToResponse(saved);
    }

    /**
     * Получить все команды (только для админов)
     */
    public List<TeamResponse> getAllTeams(Long adminId) {
        checkAdminPermission(adminId);
        return teamRepository.findAll().stream()
                .map(team -> teamService.mapTeamToResponse(team))
                .collect(Collectors.toList());
    }

    /**
     * Удалить команду (только для админов)
     */
    @Transactional
    public void deleteTeam(Long teamId, Long adminId) {
        checkAdminPermission(adminId);
        teamRepository.deleteById(teamId);
    }

    /**
     * Получить все проекты (только для админов)
     */
    public List<ProjectResponse> getAllProjects(Long adminId) {
        checkAdminPermission(adminId);
        return projectService.getAllProjects();
    }

    /**
     * Удалить проект (только для админов)
     */
    @Transactional
    public void deleteProject(Long projectId, Long adminId) {
        checkAdminPermission(adminId);
        projectRepository.deleteById(projectId);
    }

    /**
     * Получить статистику системы (только для админов)
     */
    public AdminStatsResponse getSystemStats(Long adminId) {
        checkAdminPermission(adminId);

        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByIsActive(true);
        long adminUsers = userRepository.countByRole(User.Role.ADMIN);
        long memberUsers = userRepository.countByRole(User.Role.MEMBER);
        
        long totalTeams = teamRepository.count();
        long totalProjects = projectRepository.count();
        long activeProjects = projectRepository.countByStatus(com.smartteam.entity.Project.ProjectStatus.ACTIVE);
        long completedProjects = projectRepository.countByStatus(com.smartteam.entity.Project.ProjectStatus.COMPLETED);
        
        long totalTasks = taskRepository.count();
        long todoTasks = taskRepository.countByStatus(Task.TaskStatus.TODO);
        long inProgressTasks = taskRepository.countByStatus(Task.TaskStatus.IN_PROGRESS);
        long doneTasks = taskRepository.countByStatus(Task.TaskStatus.DONE);
        
        long totalMeetings = meetingRepository.count();

        return AdminStatsResponse.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .inactiveUsers(totalUsers - activeUsers)
                .adminUsers(adminUsers)
                .memberUsers(memberUsers)
                .totalTeams(totalTeams)
                .totalProjects(totalProjects)
                .activeProjects(activeProjects)
                .completedProjects(completedProjects)
                .totalTasks(totalTasks)
                .todoTasks(todoTasks)
                .inProgressTasks(inProgressTasks)
                .doneTasks(doneTasks)
                .totalMeetings(totalMeetings)
                .build();
    }

    /**
     * ✅ НОВОЕ: Получить всех админов системы
     */
    public List<UserResponse> getAllAdmins(Long adminId) {
        checkAdminPermission(adminId);
        return userRepository.findByRole(User.Role.ADMIN).stream()
                .map(userService::mapUserToResponse)
                .collect(Collectors.toList());
    }

    /**
     * ✅ НОВОЕ: Получить всех обычных пользователей (не админов)
     */
    public List<UserResponse> getAllMembers(Long adminId) {
        checkAdminPermission(adminId);
        return userRepository.findByRole(User.Role.MEMBER).stream()
                .map(userService::mapUserToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Проверка прав администратора
     */
    private void checkAdminPermission(Long userId) {
        User user = userService.getUserEntityById(userId);
        if (user.getRole() != User.Role.ADMIN) {
            throw new CustomExceptions.ForbiddenException("Admin access required");
        }
    }
}