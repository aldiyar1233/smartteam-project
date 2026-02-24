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
public class NotificationResponse {
    private Long id;
    private Long teamId;
    private String teamName;
    private String invitedBy;
    private String status;
    private LocalDateTime invitedAt;
    private String message;
}