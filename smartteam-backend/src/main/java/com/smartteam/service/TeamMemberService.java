package com.smartteam.service;

import com.smartteam.dto.response.NotificationResponse;
import com.smartteam.entity.TeamMember;
import com.smartteam.repository.TeamMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeamMemberService {

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    public List<NotificationResponse> getPendingInvitations(Long userId) {
        List<TeamMember> pendingInvitations = teamMemberRepository
                .findByUserIdAndStatus(userId, TeamMember.InvitationStatus.PENDING);

        return pendingInvitations.stream()
                .map(this::mapToNotificationResponse)
                .collect(Collectors.toList());
    }

    public Long getPendingInvitationsCount(Long userId) {
        return teamMemberRepository.countByUserIdAndStatus(userId, TeamMember.InvitationStatus.PENDING);
    }

    private NotificationResponse mapToNotificationResponse(TeamMember invitation) {
        String inviterName = invitation.getTeam().getCreatedBy().getName();
        
        return NotificationResponse.builder()
                .id(invitation.getId())
                .teamId(invitation.getTeam().getId())
                .teamName(invitation.getTeam().getName())
                .invitedBy(inviterName)
                .status(invitation.getStatus().name())
                .invitedAt(invitation.getInvitedAt())
                .message(inviterName + " invited you to join " + invitation.getTeam().getName())
                .build();
    }
}