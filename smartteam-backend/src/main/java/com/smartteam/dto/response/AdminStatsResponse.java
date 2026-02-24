package com.smartteam.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminStatsResponse {
    // Пользователи
    private Long totalUsers;
    private Long activeUsers;
    private Long inactiveUsers;
    
    // ✅ НОВОЕ: Статистика по ролям
    private Long adminUsers;
    private Long memberUsers;
    
    // Команды
    private Long totalTeams;
    
    // Проекты
    private Long totalProjects;
    private Long activeProjects;
    private Long completedProjects;
    
    // Задачи
    private Long totalTasks;
    private Long todoTasks;
    private Long inProgressTasks;
    private Long doneTasks;
    
    // Встречи
    private Long totalMeetings;
}