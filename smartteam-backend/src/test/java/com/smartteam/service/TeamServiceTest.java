package com.smartteam.service;

import com.smartteam.dto.request.CreateTeamRequest;
import com.smartteam.dto.request.InviteUserRequest;
import com.smartteam.dto.response.TeamResponse;
import com.smartteam.entity.Team;
import com.smartteam.entity.TeamMember;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.TeamMemberRepository;
import com.smartteam.repository.TeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit-тесты для TeamService
 * Проверяют функциональность управления командами
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты сервиса команд")
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private TeamMemberRepository teamMemberRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private TeamService teamService;

    private User testUser;
    private Team testTeam;
    private CreateTeamRequest createTeamRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");

        testTeam = new Team();
        testTeam.setId(1L);
        testTeam.setName("Test Team");
        testTeam.setDescription("Test Description");
        testTeam.setCreatedBy(testUser);

        createTeamRequest = new CreateTeamRequest();
        createTeamRequest.setName("Test Team");
        createTeamRequest.setDescription("Test Description");
    }

    @Test
    @DisplayName("Успешное создание команды")
    void testCreateTeamSuccess() {
        // Arrange
        when(userService.getUserEntityById(anyLong())).thenReturn(testUser);
        when(teamRepository.save(any(Team.class))).thenReturn(testTeam);
        when(teamMemberRepository.save(any(TeamMember.class))).thenReturn(new TeamMember());

        // Act
        TeamResponse response = teamService.createTeam(createTeamRequest, 1L);

        // Assert
        assertNotNull(response, "Response не должен быть null");
        assertEquals("Test Team", response.getName());
        assertEquals("Test Description", response.getDescription());
        
        // Проверяем, что создатель автоматически добавлен в команду
        verify(teamRepository, times(1)).save(any(Team.class));
        verify(teamMemberRepository, times(1)).save(any(TeamMember.class));
    }

    @Test
    @DisplayName("Приглашение пользователя в команду")
    void testInviteUserSuccess() {
        // Arrange
        User invitedUser = new User();
        invitedUser.setId(2L);
        invitedUser.setUsername("invited");

        InviteUserRequest inviteRequest = new InviteUserRequest();
        inviteRequest.setTeamId(1L);
        inviteRequest.setUsername("invited");

        when(teamRepository.findById(1L)).thenReturn(Optional.of(testTeam));
        when(userService.getUserEntityByUsername("invited")).thenReturn(invitedUser);
        when(teamMemberRepository.existsByTeamAndUser(testTeam, invitedUser)).thenReturn(false);

        // Act
        assertDoesNotThrow(() -> teamService.inviteUser(inviteRequest, 1L));

        // Assert
        verify(teamMemberRepository, times(1)).save(any(TeamMember.class));
    }

    @Test
    @DisplayName("Приглашение уже добавленного пользователя - ошибка")
    void testInviteAlreadyAddedUser() {
        // Arrange
        User invitedUser = new User();
        invitedUser.setId(2L);
        invitedUser.setUsername("invited");

        InviteUserRequest inviteRequest = new InviteUserRequest();
        inviteRequest.setTeamId(1L);
        inviteRequest.setUsername("invited");

        when(teamRepository.findById(1L)).thenReturn(Optional.of(testTeam));
        when(userService.getUserEntityByUsername("invited")).thenReturn(invitedUser);
        when(teamMemberRepository.existsByTeamAndUser(testTeam, invitedUser)).thenReturn(true);

        // Act & Assert
        CustomExceptions.BadRequestException exception = assertThrows(
            CustomExceptions.BadRequestException.class,
            () -> teamService.inviteUser(inviteRequest, 1L)
        );

        assertEquals("User is already invited or in the team", exception.getMessage());
        verify(teamMemberRepository, never()).save(any(TeamMember.class));
    }

    @Test
    @DisplayName("Принятие приглашения в команду")
    void testAcceptInvitation() {
        // Arrange
        TeamMember invitation = new TeamMember();
        invitation.setId(1L);
        invitation.setTeam(testTeam);
        invitation.setUser(testUser);
        invitation.setStatus(TeamMember.InvitationStatus.PENDING);

        when(teamMemberRepository.findById(1L)).thenReturn(Optional.of(invitation));

        // Act
        assertDoesNotThrow(() -> teamService.acceptInvitation(1L, 1L));

        // Assert
        verify(teamMemberRepository, times(1)).save(argThat(tm -> 
            tm.getStatus() == TeamMember.InvitationStatus.ACCEPTED
        ));
    }

    @Test
    @DisplayName("Принятие чужого приглашения - ошибка")
    void testAcceptSomeoneElseInvitation() {
        // Arrange
        User otherUser = new User();
        otherUser.setId(2L);

        TeamMember invitation = new TeamMember();
        invitation.setId(1L);
        invitation.setTeam(testTeam);
        invitation.setUser(otherUser);
        invitation.setStatus(TeamMember.InvitationStatus.PENDING);

        when(teamMemberRepository.findById(1L)).thenReturn(Optional.of(invitation));

        // Act & Assert
        CustomExceptions.ForbiddenException exception = assertThrows(
            CustomExceptions.ForbiddenException.class,
            () -> teamService.acceptInvitation(1L, 1L)
        );

        assertEquals("This invitation is not for you", exception.getMessage());
    }

    @Test
    @DisplayName("Получение команды по ID")
    void testGetTeamById() {
        // Arrange
        when(teamRepository.findById(1L)).thenReturn(Optional.of(testTeam));
        when(teamMemberRepository.findByTeam(testTeam)).thenReturn(java.util.Collections.emptyList());

        // Act
        TeamResponse response = teamService.getTeamById(1L, 1L);

        // Assert
        assertNotNull(response);
        assertEquals("Test Team", response.getName());
    }

    @Test
    @DisplayName("Удаление команды создателем")
    void testDeleteTeam() {
        // Arrange
        when(teamRepository.findById(1L)).thenReturn(Optional.of(testTeam));

        // Act
        assertDoesNotThrow(() -> teamService.deleteTeam(1L, 1L));

        // Assert
        verify(teamRepository, times(1)).delete(testTeam);
    }

    @Test
    @DisplayName("Удаление команды не создателем - ошибка")
    void testDeleteTeamByNonCreator() {
        // Arrange
        when(teamRepository.findById(1L)).thenReturn(Optional.of(testTeam));

        // Act & Assert
        CustomExceptions.ForbiddenException exception = assertThrows(
            CustomExceptions.ForbiddenException.class,
            () -> teamService.deleteTeam(1L, 999L)
        );

        assertEquals("Only team creator can delete the team", exception.getMessage());
        verify(teamRepository, never()).delete(any());
    }
}