package com.smartteam.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingResponse {
    private Long id;
    private Long teamId;
    private String teamName;
    private String topic;
    private String description;
    private String roomNumber;
    private String meetingLink;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private UserResponse createdBy;
    private String status;
    private LocalDateTime createdAt;
}