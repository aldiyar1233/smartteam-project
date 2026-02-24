package com.smartteam.controller;

import com.smartteam.dto.response.AdminStatsResponse;
import com.smartteam.dto.response.ProjectResponse;
import com.smartteam.dto.response.TeamResponse;
import com.smartteam.dto.response.UserResponse;
import com.smartteam.security.JwtUtil;
import com.smartteam.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Получить всех пользователей
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        List<UserResponse> users = adminService.getAllUsers(adminId);
        return ResponseEntity.ok(users);
    }

    /**
     * ✅ НОВОЕ: Получить всех админов
     */
    @GetMapping("/users/admins")
    public ResponseEntity<List<UserResponse>> getAllAdmins(
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        List<UserResponse> admins = adminService.getAllAdmins(adminId);
        return ResponseEntity.ok(admins);
    }

    /**
     * ✅ НОВОЕ: Получить всех обычных пользователей
     */
    @GetMapping("/users/members")
    public ResponseEntity<List<UserResponse>> getAllMembers(
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        List<UserResponse> members = adminService.getAllMembers(adminId);
        return ResponseEntity.ok(members);
    }

    /**
     * Удалить пользователя
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        adminService.deleteUser(id, adminId);
        return ResponseEntity.ok("User deleted successfully");
    }

    /**
     * Заблокировать пользователя
     */
    @PatchMapping("/users/{id}/block")
    public ResponseEntity<UserResponse> blockUser(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        UserResponse user = adminService.blockUser(id, adminId);
        return ResponseEntity.ok(user);
    }

    /**
     * Разблокировать пользователя
     */
    @PatchMapping("/users/{id}/unblock")
    public ResponseEntity<UserResponse> unblockUser(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        UserResponse user = adminService.unblockUser(id, adminId);
        return ResponseEntity.ok(user);
    }

    /**
     * ✅ НОВОЕ: Назначить пользователя админом
     */
    @PatchMapping("/users/{id}/make-admin")
    public ResponseEntity<UserResponse> makeAdmin(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        UserResponse user = adminService.makeAdmin(id, adminId);
        return ResponseEntity.ok(user);
    }

    /**
     * ✅ НОВОЕ: Снять админа (вернуть к роли MEMBER)
     */
    @PatchMapping("/users/{id}/remove-admin")
    public ResponseEntity<UserResponse> removeAdmin(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        UserResponse user = adminService.removeAdmin(id, adminId);
        return ResponseEntity.ok(user);
    }

    /**
     * Получить все команды
     */
    @GetMapping("/teams")
    public ResponseEntity<List<TeamResponse>> getAllTeams(
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        List<TeamResponse> teams = adminService.getAllTeams(adminId);
        return ResponseEntity.ok(teams);
    }

    /**
     * Удалить команду
     */
    @DeleteMapping("/teams/{id}")
    public ResponseEntity<String> deleteTeam(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        adminService.deleteTeam(id, adminId);
        return ResponseEntity.ok("Team deleted successfully");
    }

    /**
     * Получить все проекты
     */
    @GetMapping("/projects")
    public ResponseEntity<List<ProjectResponse>> getAllProjects(
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        List<ProjectResponse> projects = adminService.getAllProjects(adminId);
        return ResponseEntity.ok(projects);
    }

    /**
     * Удалить проект
     */
    @DeleteMapping("/projects/{id}")
    public ResponseEntity<String> deleteProject(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        adminService.deleteProject(id, adminId);
        return ResponseEntity.ok("Project deleted successfully");
    }

    /**
     * Получить статистику системы
     */
    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> getSystemStats(
            @RequestHeader("Authorization") String token) {
        Long adminId = extractUserId(token);
        AdminStatsResponse stats = adminService.getSystemStats(adminId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Извлечь userId из токена
     */
    private Long extractUserId(String token) {
        String jwt = token.substring(7);
        return jwtUtil.extractUserId(jwt);
    }
}