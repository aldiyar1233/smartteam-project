package com.smartteam.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {
    private Long id;
    private Long teamId;
    private UserResponse sender;
    private String text;
    private String type;
    private LocalDateTime sentAt;
    private Boolean isEdited;
    private LocalDateTime editedAt;
    private List<FileResponse> files;
}