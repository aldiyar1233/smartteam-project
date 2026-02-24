package com.smartteam.repository;

import com.smartteam.entity.Team;
import com.smartteam.entity.TeamMember;
import com.smartteam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    List<TeamMember> findByTeam(Team team);
    List<TeamMember> findByUser(User user);
    List<TeamMember> findByUserAndStatus(User user, TeamMember.InvitationStatus status);
    List<TeamMember> findByTeamAndStatus(Team team, TeamMember.InvitationStatus status);
    Optional<TeamMember> findByTeamAndUser(Team team, User user);
    Boolean existsByTeamAndUser(Team team, User user);
    List<TeamMember> findByUserIdAndStatus(Long userId, TeamMember.InvitationStatus status);
    Long countByUserIdAndStatus(Long userId, TeamMember.InvitationStatus status);
}