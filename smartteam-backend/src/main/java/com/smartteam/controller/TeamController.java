package com.smartteam.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartteam.dto.request.CreateTeamRequest;
import com.smartteam.dto.request.InviteUserRequest;
import com.smartteam.dto.response.TeamResponse;
import com.smartteam.security.JwtUtil;
import com.smartteam.service.TeamService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/teams")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public ResponseEntity<TeamResponse> createTeam(
            @Valid @RequestBody CreateTeamRequest request,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        TeamResponse team = teamService.createTeam(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(team);
    }

    @PostMapping("/invite")
    public ResponseEntity<String> inviteUser(
            @Valid @RequestBody InviteUserRequest request,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        teamService.inviteUser(request, userId);
        return ResponseEntity.ok("User invited successfully");
    }

    @PostMapping("/invitations/{invitationId}/accept")
    public ResponseEntity<String> acceptInvitation(
            @PathVariable Long invitationId,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        teamService.acceptInvitation(invitationId, userId);
        return ResponseEntity.ok("Invitation accepted");
    }

    @PostMapping("/invitations/{invitationId}/reject")
    public ResponseEntity<String> rejectInvitation(
            @PathVariable Long invitationId,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        teamService.rejectInvitation(invitationId, userId);
        return ResponseEntity.ok("Invitation rejected");
    }

    @GetMapping("/{teamId}")
    public ResponseEntity<TeamResponse> getTeamById(
            @PathVariable Long teamId,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        TeamResponse team = teamService.getTeamById(teamId, userId);
        return ResponseEntity.ok(team);
    }

    @GetMapping("/my")
    public ResponseEntity<List<TeamResponse>> getMyTeams(
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        List<TeamResponse> teams = teamService.getUserTeams(userId);
        return ResponseEntity.ok(teams);
    }

    @GetMapping
    public ResponseEntity<List<TeamResponse>> getAllTeams() {
        List<TeamResponse> teams = teamService.getAllTeams();
        return ResponseEntity.ok(teams);
    }

    @DeleteMapping("/{teamId}")
    public ResponseEntity<String> deleteTeam(
            @PathVariable Long teamId,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        teamService.deleteTeam(teamId, userId);
        return ResponseEntity.ok("Team deleted successfully");
    }

    @GetMapping("/search")
    public ResponseEntity<List<TeamResponse>> searchTeams(
            @RequestParam(required = false) String keyword) {
        log.debug("Searching teams with keyword: {}", keyword);
        List<TeamResponse> teams = teamService.searchTeams(keyword != null ? keyword : "");
        return ResponseEntity.ok(teams);
    }

    private Long extractUserId(String token) {
        String jwt = token.substring(7);
        return jwtUtil.extractUserId(jwt);
    }
}