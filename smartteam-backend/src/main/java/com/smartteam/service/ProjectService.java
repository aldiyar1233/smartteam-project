package com.smartteam.service;

import com.smartteam.dto.request.CreateProjectRequest;
import com.smartteam.dto.response.ProjectResponse;
import com.smartteam.dto.response.UserResponse;
import com.smartteam.entity.Project;
import com.smartteam.entity.Team;
import com.smartteam.entity.Task;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.ProjectRepository;
import com.smartteam.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private TeamService teamService;

    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, Long currentUserId) {
        Team team = teamService.getTeamEntityById(request.getTeamId());
        User currentUser = userService.getUserEntityById(currentUserId);

        if (!teamService.isUserInTeam(team.getId(), currentUserId)) {
            throw new CustomExceptions.ForbiddenException("You must be a team member");
        }

        Project project = new Project();
        project.setTeam(team);
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setTeamLead(currentUser);
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setStatus(Project.ProjectStatus.ACTIVE);

        Project saved = projectRepository.save(project);
        return mapToResponse(saved);
    }

    public ProjectResponse getProjectById(Long projectId, Long currentUserId) {
        Project project = getProjectEntityById(projectId);

        if (!hasAccessToProject(project, currentUserId)) {
            throw new CustomExceptions.ForbiddenException("No access");
        }

        return mapToResponse(project);
    }

    @Transactional
    public ProjectResponse updateProject(Long projectId, CreateProjectRequest request, Long currentUserId) {
        Project project = getProjectEntityById(projectId);
        checkTeamLeadPermission(project, currentUserId);

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());

        Project updated = projectRepository.save(project);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteProject(Long projectId, Long currentUserId) {
        Project project = getProjectEntityById(projectId);
        checkTeamLeadPermission(project, currentUserId);
        projectRepository.delete(project);
    }

    public List<ProjectResponse> getUserProjects(Long userId) {
        return projectRepository.findByTeamLead(userService.getUserEntityById(userId))
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<ProjectResponse> getTeamProjects(Long teamId, Long currentUserId) {
        Team team = teamService.getTeamEntityById(teamId);

        if (!teamService.isUserInTeam(teamId, currentUserId)) {
            throw new CustomExceptions.ForbiddenException("No access");
        }

        return projectRepository.findByTeam(team)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional
    public ProjectResponse updateProjectStatus(Long projectId, Project.ProjectStatus status, Long currentUserId) {
        Project project = getProjectEntityById(projectId);
        checkTeamLeadPermission(project, currentUserId);
        project.setStatus(status);
        return mapToResponse(projectRepository.save(project));
    }

    public Project getProjectEntityById(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Project not found"));
    }

    private void checkTeamLeadPermission(Project project, Long userId) {
        if (!project.getTeamLead().getId().equals(userId)) {
            throw new CustomExceptions.ForbiddenException("Only Team Lead");
        }
    }

    private boolean hasAccessToProject(Project project, Long userId) {
        return teamService.isUserInTeam(project.getTeam().getId(), userId);
    }

    private ProjectResponse mapToResponse(Project project) {
        Long totalTasks = taskRepository.countByProjectId(project.getId());
        Long completedTasks = taskRepository.countByProjectIdAndStatus(project.getId(), Task.TaskStatus.DONE);

        return ProjectResponse.builder()
                .id(project.getId())
                .teamId(project.getTeam().getId())
                .teamName(project.getTeam().getName())
                .name(project.getName())
                .description(project.getDescription())
                .teamLead(mapUserToResponse(project.getTeamLead()))
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .status(project.getStatus().name())
                .createdAt(project.getCreatedAt())
                .totalTasks(totalTasks.intValue())
                .completedTasks(completedTasks.intValue())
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