package com.smartteam.service;

import com.smartteam.dto.request.CreateMeetingRequest;
import com.smartteam.dto.response.MeetingResponse;
import com.smartteam.dto.response.UserResponse;
import com.smartteam.entity.Meeting;
import com.smartteam.entity.Team;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.MeetingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MeetingService {

    @Autowired
    private MeetingRepository meetingRepository;

    @Autowired
    private TeamService teamService;

    @Autowired
    private UserService userService;

    @Transactional
    public MeetingResponse createMeeting(CreateMeetingRequest request, Long currentUserId) {
        Team team = teamService.getTeamEntityById(request.getTeamId());

        if (!teamService.isUserInTeam(team.getId(), currentUserId)) {
            throw new CustomExceptions.ForbiddenException("You must be team member");
        }

        if (request.getRoomNumber() != null && !request.getRoomNumber().isEmpty()) {
            checkRoomConflict(request.getRoomNumber(), request.getStartTime(), request.getEndTime());
        }

        Meeting meeting = new Meeting();
        meeting.setTeam(team);
        meeting.setTopic(request.getTopic());
        meeting.setDescription(request.getDescription());
        meeting.setRoomNumber(request.getRoomNumber());
        meeting.setMeetingLink(request.getMeetingLink());
        meeting.setStartTime(request.getStartTime());
        meeting.setEndTime(request.getEndTime());
        meeting.setCreatedBy(userService.getUserEntityById(currentUserId));
        meeting.setStatus(Meeting.MeetingStatus.SCHEDULED);

        Meeting saved = meetingRepository.save(meeting);
        return mapToResponse(saved);
    }

    public MeetingResponse getMeetingById(Long meetingId, Long currentUserId) {
        Meeting meeting = getMeetingEntityById(meetingId);

        if (!teamService.isUserInTeam(meeting.getTeam().getId(), currentUserId)) {
            throw new CustomExceptions.ForbiddenException("No access");
        }

        return mapToResponse(meeting);
    }

    @Transactional
    public MeetingResponse updateMeeting(Long meetingId, CreateMeetingRequest request, Long currentUserId) {
        Meeting meeting = getMeetingEntityById(meetingId);

        if (!meeting.getCreatedBy().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("Only creator can update");
        }

        if (request.getRoomNumber() != null && !request.getRoomNumber().isEmpty()) {
            checkRoomConflict(request.getRoomNumber(), request.getStartTime(), request.getEndTime(), meetingId);
        }

        meeting.setTopic(request.getTopic());
        meeting.setDescription(request.getDescription());
        meeting.setRoomNumber(request.getRoomNumber());
        meeting.setMeetingLink(request.getMeetingLink());
        meeting.setStartTime(request.getStartTime());
        meeting.setEndTime(request.getEndTime());

        Meeting updated = meetingRepository.save(meeting);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteMeeting(Long meetingId, Long currentUserId) {
        Meeting meeting = getMeetingEntityById(meetingId);

        if (!meeting.getCreatedBy().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("Only creator can delete");
        }

        meetingRepository.delete(meeting);
    }

    public List<MeetingResponse> getTeamMeetings(Long teamId) {
        return meetingRepository.findByTeamId(teamId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<MeetingResponse> getUpcomingMeetings(Long teamId) {
        return meetingRepository.findUpcomingMeetingsByTeam(teamId, LocalDateTime.now())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private void checkRoomConflict(String roomNumber, LocalDateTime start, LocalDateTime end) {
        checkRoomConflict(roomNumber, start, end, null);
    }

    private void checkRoomConflict(String roomNumber, LocalDateTime start, LocalDateTime end, Long excludeMeetingId) {
        List<Meeting> conflicts = meetingRepository.findConflictingMeetings(roomNumber, start, end);
        
        if (excludeMeetingId != null) {
            conflicts = conflicts.stream()
                    .filter(m -> !m.getId().equals(excludeMeetingId))
                    .collect(Collectors.toList());
        }

        if (!conflicts.isEmpty()) {
            throw new CustomExceptions.BadRequestException("Room is already booked");
        }
    }

    private Meeting getMeetingEntityById(Long meetingId) {
        return meetingRepository.findById(meetingId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Meeting not found"));
    }

    private MeetingResponse mapToResponse(Meeting meeting) {
        return MeetingResponse.builder()
                .id(meeting.getId())
                .teamId(meeting.getTeam().getId())
                .teamName(meeting.getTeam().getName())
                .topic(meeting.getTopic())
                .description(meeting.getDescription())
                .roomNumber(meeting.getRoomNumber())
                .meetingLink(meeting.getMeetingLink())
                .startTime(meeting.getStartTime())
                .endTime(meeting.getEndTime())
                .createdBy(mapUserToResponse(meeting.getCreatedBy()))
                .status(meeting.getStatus().name())
                .createdAt(meeting.getCreatedAt())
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