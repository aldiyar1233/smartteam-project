package com.smartteam.service;

import com.smartteam.dto.request.CreateProjectRequest;
import com.smartteam.dto.response.ProjectResponse;
import com.smartteam.entity.Project;
import com.smartteam.entity.Task;
import com.smartteam.entity.Team;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.ProjectRepository;
import com.smartteam.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**

* Unit-тесты для ProjectService
* Проверяют функциональность управления проектами
  */
  @ExtendWith(MockitoExtension.class)
  @DisplayName("Тесты сервиса проектов")
  class ProjectServiceTest {

  @Mock
  private ProjectRepository projectRepository;

  @Mock
  private TaskRepository taskRepository;

  @Mock
  private UserService userService;

  @Mock
  private TeamService teamService;

  @InjectMocks
  private ProjectService projectService;

  private User testUser;
  private Team testTeam;
  private Project testProject;
  private CreateProjectRequest createRequest;

  @BeforeEach
  void setUp() {
  testUser = new User();
  testUser.setId(1L);
  testUser.setName("Test User");
  testUser.setUsername("testuser");
  testUser.setEmail("test@example.com");
  // role может быть обязателен в mapUserToResponse; если у тебя enum Role, можно выставить:
  // testUser.setRole(User.Role.USER);

   
   testTeam = new Team();
   testTeam.setId(1L);
   testTeam.setName("Test Team");

   testProject = new Project();
   testProject.setId(1L);
   testProject.setName("Test Project");
   testProject.setDescription("Test Description");
   testProject.setTeam(testTeam);
   testProject.setTeamLead(testUser);
   testProject.setStatus(Project.ProjectStatus.ACTIVE);
   testProject.setStartDate(LocalDate.now());
   testProject.setEndDate(LocalDate.now().plusDays(30));

   createRequest = new CreateProjectRequest();
   createRequest.setTeamId(1L);
   createRequest.setName("Test Project");
   createRequest.setDescription("Test Description");
   createRequest.setStartDate(LocalDate.now());
   createRequest.setEndDate(LocalDate.now().plusDays(30));
   

  }

  @Test
  @DisplayName("Успешное создание проекта")
  void testCreateProjectSuccess() {
  // Arrange
  when(teamService.getTeamEntityById(1L)).thenReturn(testTeam);
  when(userService.getUserEntityById(1L)).thenReturn(testUser);
  when(teamService.isUserInTeam(1L, 1L)).thenReturn(true);

   
   when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
       Project p = inv.getArgument(0);
       p.setId(1L); // чтобы mapToResponse мог посчитать задачи по id
       return p;
   });

   when(taskRepository.countByProjectId(1L)).thenReturn(0L);
   when(taskRepository.countByProjectIdAndStatus(eq(1L), eq(Task.TaskStatus.DONE))).thenReturn(0L);

   // Act
   ProjectResponse response = projectService.createProject(createRequest, 1L);

   // Assert
   assertNotNull(response, "Response не должен быть null");
   assertEquals("Test Project", response.getName());
   assertEquals("Test Description", response.getDescription());
   assertEquals("ACTIVE", response.getStatus());
   assertEquals(1L, response.getTeamId());

   verify(projectRepository, times(1)).save(any(Project.class));
   

  }

  @Test
  @DisplayName("Создание проекта с несуществующей командой - ошибка")
  void testCreateProjectTeamNotFound() {
  // Arrange
  when(teamService.getTeamEntityById(anyLong()))
  .thenThrow(new CustomExceptions.ResourceNotFoundException("Team not found"));

   
   // Act & Assert
   assertThrows(
           CustomExceptions.ResourceNotFoundException.class,
           () -> projectService.createProject(createRequest, 1L)
   );

   verify(projectRepository, never()).save(any(Project.class));
   

  }

  @Test
  @DisplayName("Создание проекта: пользователь не в команде - Forbidden")
  void testCreateProjectForbiddenWhenUserNotInTeam() {
  // Arrange
  when(teamService.getTeamEntityById(1L)).thenReturn(testTeam);
  when(userService.getUserEntityById(1L)).thenReturn(testUser);
  when(teamService.isUserInTeam(1L, 1L)).thenReturn(false);

   
   // Act & Assert
   assertThrows(
           CustomExceptions.ForbiddenException.class,
           () -> projectService.createProject(createRequest, 1L)
   );

   verify(projectRepository, never()).save(any(Project.class));
   

  }

  @Test
  @DisplayName("Обновление проекта")
  void testUpdateProject() {
  // Arrange
  CreateProjectRequest updateRequest = new CreateProjectRequest();
  updateRequest.setTeamId(1L); // сервис не использует teamId в update, но DTO требует @NotNull при валидации
  updateRequest.setName("Updated Project");
  updateRequest.setDescription("Updated Description");
  updateRequest.setStartDate(LocalDate.now());
  updateRequest.setEndDate(LocalDate.now().plusDays(10));

   
   // teamLead должен совпасть с currentUserId, иначе Forbidden
   testProject.setTeamLead(testUser);

   when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
   when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

   when(taskRepository.countByProjectId(1L)).thenReturn(0L);
   when(taskRepository.countByProjectIdAndStatus(eq(1L), eq(Task.TaskStatus.DONE))).thenReturn(0L);

   // Act
   ProjectResponse response = projectService.updateProject(1L, updateRequest, 1L);

   // Assert
   assertNotNull(response);
   assertEquals("Updated Project", response.getName());
   assertEquals("Updated Description", response.getDescription());

   verify(projectRepository, times(1)).save(any(Project.class));
   

  }

  @Test
  @DisplayName("Удаление проекта")
  void testDeleteProject() {
  // Arrange
  testProject.setTeamLead(testUser);
  when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));

   
   // Act
   assertDoesNotThrow(() -> projectService.deleteProject(1L, 1L));

   // Assert
   verify(projectRepository, times(1)).delete(testProject);
   

  }

  @Test
  @DisplayName("Получение проекта по ID")
  void testGetProjectById() {
  // Arrange
  when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
  when(teamService.isUserInTeam(testTeam.getId(), 1L)).thenReturn(true);

   
   when(taskRepository.countByProjectId(1L)).thenReturn(0L);
   when(taskRepository.countByProjectIdAndStatus(eq(1L), eq(Task.TaskStatus.DONE))).thenReturn(0L);

   // Act
   ProjectResponse response = projectService.getProjectById(1L, 1L);

   // Assert
   assertNotNull(response);
   assertEquals("Test Project", response.getName());
   assertEquals(1L, response.getId());
   

  }

  @Test
  @DisplayName("Получение проекта без доступа - Forbidden")
  void testGetProjectForbidden() {
  // Arrange
  when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
  when(teamService.isUserInTeam(testTeam.getId(), 1L)).thenReturn(false);

   
   // Act & Assert
   assertThrows(
           CustomExceptions.ForbiddenException.class,
           () -> projectService.getProjectById(1L, 1L)
   );
   

  }

  @Test
  @DisplayName("Получение несуществующего проекта - ошибка")
  void testGetProjectNotFound() {
  // Arrange
  when(projectRepository.findById(anyLong())).thenReturn(Optional.empty());

   
   // Act & Assert
   assertThrows(
           CustomExceptions.ResourceNotFoundException.class,
           () -> projectService.getProjectById(999L, 1L)
   );
   

  }
  }
