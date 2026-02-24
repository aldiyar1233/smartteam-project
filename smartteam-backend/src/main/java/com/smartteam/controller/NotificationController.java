package com.smartteam.controller;

import com.smartteam.dto.response.NotificationResponse;
import com.smartteam.security.JwtUtil;
import com.smartteam.service.TeamMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private TeamMemberService teamMemberService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getPendingInvitations(
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        List<NotificationResponse> notifications = teamMemberService.getPendingInvitations(userId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getPendingInvitationsCount(
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        Long count = teamMemberService.getPendingInvitationsCount(userId);
        return ResponseEntity.ok(count);
    }

    private Long extractUserId(String token) {
        String jwt = token.substring(7);
        return jwtUtil.extractUserId(jwt);
    }
}