package com.smartteam.dto.request;

import com.smartteam.entity.Task;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTaskRequest {
    private String title;
    private String description;
    private Long assignedToId;
    private Task.TaskStatus status;
    private Task.TaskPriority priority;
    private LocalDateTime deadline;
}