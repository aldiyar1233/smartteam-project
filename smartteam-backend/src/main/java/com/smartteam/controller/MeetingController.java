package com.smartteam.controller;

import com.smartteam.dto.request.CreateMeetingRequest;
import com.smartteam.dto.response.MeetingResponse;
import com.smartteam.security.JwtUtil;
import com.smartteam.service.MeetingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meetings")
public class MeetingController {

    @Autowired
    private MeetingService meetingService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public ResponseEntity<MeetingResponse> createMeeting(
            @Valid @RequestBody CreateMeetingRequest request,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        MeetingResponse meeting = meetingService.createMeeting(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(meeting);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MeetingResponse> getMeetingById(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        MeetingResponse meeting = meetingService.getMeetingById(id, userId);
        return ResponseEntity.ok(meeting);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MeetingResponse> updateMeeting(
            @PathVariable Long id,
            @Valid @RequestBody CreateMeetingRequest request,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        MeetingResponse updated = meetingService.updateMeeting(id, request, userId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMeeting(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        meetingService.deleteMeeting(id, userId);
        return ResponseEntity.ok("Meeting deleted");
    }

    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<MeetingResponse>> getTeamMeetings(
            @PathVariable Long teamId) {
        List<MeetingResponse> meetings = meetingService.getTeamMeetings(teamId);
        return ResponseEntity.ok(meetings);
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<MeetingResponse>> getUpcomingMeetings(
            @RequestParam Long teamId) {
        List<MeetingResponse> meetings = meetingService.getUpcomingMeetings(teamId);
        return ResponseEntity.ok(meetings);
    }

    private Long extractUserId(String token) {
        String jwt = token.substring(7);
        return jwtUtil.extractUserId(jwt);
    }
}