package com.smartteam.service;

import com.smartteam.dto.request.CreateTeamRequest;
import com.smartteam.dto.request.InviteUserRequest;
import com.smartteam.dto.response.TeamMemberResponse;
import com.smartteam.dto.response.TeamResponse;
import com.smartteam.dto.response.UserResponse;
import com.smartteam.entity.Team;
import com.smartteam.entity.TeamMember;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.TeamMemberRepository;
import com.smartteam.repository.TeamRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public TeamResponse createTeam(CreateTeamRequest request, Long currentUserId) {
        User creator = userService.getUserEntityById(currentUserId);

        Team team = new Team();
        team.setName(request.getName());
        team.setDescription(request.getDescription());
        team.setCreatedBy(creator);

        Team savedTeam = teamRepository.save(team);

        // Автоматически добавляем создателя в команду как accepted
        TeamMember creatorMember = new TeamMember();
        creatorMember.setTeam(savedTeam);
        creatorMember.setUser(creator);
        creatorMember.setStatus(TeamMember.InvitationStatus.ACCEPTED);
        creatorMember.setAcceptedAt(LocalDateTime.now());
        teamMemberRepository.save(creatorMember);

        return mapToResponse(savedTeam);
    }

    @Transactional
    public void inviteUser(InviteUserRequest request, Long currentUserId) {
        Team team = getTeamEntityById(request.getTeamId());
        User invitedUser = userService.getUserEntityByUsername(request.getUsername());

        // Проверка что текущий пользователь - создатель команды или участник
        if (!team.getCreatedBy().getId().equals(currentUserId) &&
            !isUserInTeam(team.getId(), currentUserId)) {
            throw new CustomExceptions.ForbiddenException("You don't have permission to invite users to this team");
        }

        // Проверка что пользователь еще не в команде
        if (teamMemberRepository.existsByTeamAndUser(team, invitedUser)) {
            throw new CustomExceptions.BadRequestException("User is already invited or in the team");
        }

        TeamMember invitation = new TeamMember();
        invitation.setTeam(team);
        invitation.setUser(invitedUser);
        invitation.setStatus(TeamMember.InvitationStatus.PENDING);

        teamMemberRepository.save(invitation);
    }

    @Transactional
    public void acceptInvitation(Long invitationId, Long currentUserId) {
        TeamMember invitation = teamMemberRepository.findById(invitationId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Invitation not found"));

        if (!invitation.getUser().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("This invitation is not for you");
        }

        if (invitation.getStatus() != TeamMember.InvitationStatus.PENDING) {
            throw new CustomExceptions.BadRequestException("This invitation has already been processed");
        }

        invitation.setStatus(TeamMember.InvitationStatus.ACCEPTED);
        invitation.setAcceptedAt(LocalDateTime.now());
        teamMemberRepository.save(invitation);
    }

    @Transactional
    public void rejectInvitation(Long invitationId, Long currentUserId) {
        TeamMember invitation = teamMemberRepository.findById(invitationId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Invitation not found"));

        if (!invitation.getUser().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("This invitation is not for you");
        }

        invitation.setStatus(TeamMember.InvitationStatus.REJECTED);
        teamMemberRepository.save(invitation);
    }

    public TeamResponse getTeamById(Long teamId, Long currentUserId) {
        Team team = getTeamEntityById(teamId);
        
        // Проверка доступа
        if (!hasAccessToTeam(team, currentUserId)) {
            throw new CustomExceptions.ForbiddenException("You don't have access to this team");
        }

        return mapToResponse(team);
    }

    public List<TeamResponse> getUserTeams(Long userId) {
        return teamRepository.findAllUserTeams(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TeamResponse> getAllTeams() {
        return teamRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TeamResponse> searchTeams(String keyword) {
        log.debug("Searching teams with keyword: {}", keyword);
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTeams();
        }
        return teamRepository.searchTeams(keyword).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteTeam(Long teamId, Long currentUserId) {
        Team team = getTeamEntityById(teamId);

        if (!team.getCreatedBy().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("Only team creator can delete the team");
        }

        teamRepository.delete(team);
    }

    public Team getTeamEntityById(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Team not found with id: " + teamId));
    }

    private boolean hasAccessToTeam(Team team, Long userId) {
        return team.getCreatedBy().getId().equals(userId) || isUserInTeam(team.getId(), userId);
    }

    // ✅ ИСПРАВЛЕНО: Изменено с private на public
    public boolean isUserInTeam(Long teamId, Long userId) {
        Team team = getTeamEntityById(teamId);
        User user = userService.getUserEntityById(userId);
        TeamMember membership = teamMemberRepository.findByTeamAndUser(team, user).orElse(null);
        return membership != null && membership.getStatus() == TeamMember.InvitationStatus.ACCEPTED;
    }

    // ✅ ДОБАВЛЕНО: Публичный метод для AdminService
    public TeamResponse mapTeamToResponse(Team team) {
        return mapToResponse(team);
    }

    private TeamResponse mapToResponse(Team team) {
        List<TeamMemberResponse> members = teamMemberRepository.findByTeam(team).stream()
                .map(this::mapMemberToResponse)
                .collect(Collectors.toList());

        return TeamResponse.builder()
                .id(team.getId())
                .name(team.getName())
                .description(team.getDescription())
                .createdBy(mapUserToResponse(team.getCreatedBy()))
                .createdAt(team.getCreatedAt())
                .memberCount(members.size())
                .members(members)
                .build();
    }

    private TeamMemberResponse mapMemberToResponse(TeamMember member) {
        return TeamMemberResponse.builder()
                .id(member.getId())
                .user(mapUserToResponse(member.getUser()))
                .status(member.getStatus().name())
                .invitedAt(member.getInvitedAt())
                .acceptedAt(member.getAcceptedAt())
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