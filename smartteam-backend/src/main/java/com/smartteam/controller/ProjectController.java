package com.smartteam.controller;

import com.smartteam.dto.request.CreateProjectRequest;
import com.smartteam.dto.response.ProjectResponse;
import com.smartteam.entity.Project;
import com.smartteam.security.JwtUtil;
import com.smartteam.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        ProjectResponse project = projectService.createProject(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(project);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        ProjectResponse project = projectService.getProjectById(id, userId);
        return ResponseEntity.ok(project);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody CreateProjectRequest request,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        ProjectResponse updated = projectService.updateProject(id, request, userId);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProjectResponse> updateProjectStatus(
            @PathVariable Long id,
            @RequestParam Project.ProjectStatus status,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        ProjectResponse updated = projectService.updateProjectStatus(id, status, userId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProject(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        projectService.deleteProject(id, userId);
        return ResponseEntity.ok("Project deleted");
    }

    @GetMapping("/my")
    public ResponseEntity<List<ProjectResponse>> getMyProjects(
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        List<ProjectResponse> projects = projectService.getUserProjects(userId);
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<ProjectResponse>> getTeamProjects(
            @PathVariable Long teamId,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        List<ProjectResponse> projects = projectService.getTeamProjects(teamId, userId);
        return ResponseEntity.ok(projects);
    }

    private Long extractUserId(String token) {
        String jwt = token.substring(7);
        return jwtUtil.extractUserId(jwt);
    }
}