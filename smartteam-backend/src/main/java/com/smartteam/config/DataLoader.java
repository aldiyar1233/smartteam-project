package com.smartteam.config;

import com.smartteam.entity.*;
import com.smartteam.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Configuration
public class DataLoader {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner loadData(
            UserRepository userRepository,
            TeamRepository teamRepository,
            TeamMemberRepository teamMemberRepository,
            ProjectRepository projectRepository,
            TaskRepository taskRepository) {

        return args -> {
            // Проверяем, есть ли уже данные
            if (userRepository.count() > 0) {
                log.info("Database already contains data. Skipping data loading.");
                return;
            }

            log.info("Loading test data into database...");

            // Создаем пользователей
            User admin = new User();
            admin.setName("Admin User");
            admin.setUsername("admin");
            admin.setEmail("admin@smartteam.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            admin.setIsActive(true);
            userRepository.save(admin);
            log.info("Created admin user: admin / admin123");

            User user1 = new User();
            user1.setName("John Doe");
            user1.setUsername("john");
            user1.setEmail("john@smartteam.com");
            user1.setPassword(passwordEncoder.encode("password123"));
            user1.setRole(User.Role.MEMBER);
            user1.setIsActive(true);
            userRepository.save(user1);

            User user2 = new User();
            user2.setName("Jane Smith");
            user2.setUsername("jane");
            user2.setEmail("jane@smartteam.com");
            user2.setPassword(passwordEncoder.encode("password123"));
            user2.setRole(User.Role.MEMBER);
            user2.setIsActive(true);
            userRepository.save(user2);

            User user3 = new User();
            user3.setName("Bob Johnson");
            user3.setUsername("bob");
            user3.setEmail("bob@smartteam.com");
            user3.setPassword(passwordEncoder.encode("password123"));
            user3.setRole(User.Role.MEMBER);
            user3.setIsActive(true);
            userRepository.save(user3);

            log.info("Created 3 regular users: john, jane, bob (all with password: password123)");

            // Создаем команды
            Team devTeam = new Team();
            devTeam.setName("Development Team");
            devTeam.setDescription("Main development team for building awesome products");
            devTeam.setCreatedBy(admin);
            teamRepository.save(devTeam);

            Team designTeam = new Team();
            designTeam.setName("Design Team");
            designTeam.setDescription("Creative team responsible for UI/UX design");
            designTeam.setCreatedBy(user1);
            teamRepository.save(designTeam);

            log.info("Created 2 teams");

            // Добавляем участников в команды
            TeamMember devMember1 = new TeamMember();
            devMember1.setTeam(devTeam);
            devMember1.setUser(admin);
            devMember1.setStatus(TeamMember.InvitationStatus.ACCEPTED);
            devMember1.setAcceptedAt(LocalDateTime.now());
            teamMemberRepository.save(devMember1);

            TeamMember devMember2 = new TeamMember();
            devMember2.setTeam(devTeam);
            devMember2.setUser(user1);
            devMember2.setStatus(TeamMember.InvitationStatus.ACCEPTED);
            devMember2.setAcceptedAt(LocalDateTime.now());
            teamMemberRepository.save(devMember2);

            TeamMember devMember3 = new TeamMember();
            devMember3.setTeam(devTeam);
            devMember3.setUser(user2);
            devMember3.setStatus(TeamMember.InvitationStatus.ACCEPTED);
            devMember3.setAcceptedAt(LocalDateTime.now());
            teamMemberRepository.save(devMember3);

            TeamMember designMember1 = new TeamMember();
            designMember1.setTeam(designTeam);
            designMember1.setUser(user1);
            designMember1.setStatus(TeamMember.InvitationStatus.ACCEPTED);
            designMember1.setAcceptedAt(LocalDateTime.now());
            teamMemberRepository.save(designMember1);

            TeamMember designMember2 = new TeamMember();
            designMember2.setTeam(designTeam);
            designMember2.setUser(user3);
            designMember2.setStatus(TeamMember.InvitationStatus.ACCEPTED);
            designMember2.setAcceptedAt(LocalDateTime.now());
            teamMemberRepository.save(designMember2);

            log.info("Added team members");

            // Создаем проекты
            Project webApp = new Project();
            webApp.setTeam(devTeam);
            webApp.setName("Web Application Redesign");
            webApp.setDescription("Complete redesign of the company web application with modern UI/UX");
            webApp.setTeamLead(admin);
            webApp.setStartDate(LocalDate.now().minusMonths(2));
            webApp.setEndDate(LocalDate.now().plusMonths(4));
            webApp.setStatus(Project.ProjectStatus.ACTIVE);
            projectRepository.save(webApp);

            Project mobileApp = new Project();
            mobileApp.setTeam(devTeam);
            mobileApp.setName("Mobile App Development");
            mobileApp.setDescription("Native mobile application for iOS and Android");
            mobileApp.setTeamLead(user1);
            mobileApp.setStartDate(LocalDate.now().minusMonths(1));
            mobileApp.setEndDate(LocalDate.now().plusMonths(6));
            mobileApp.setStatus(Project.ProjectStatus.ACTIVE);
            projectRepository.save(mobileApp);

            Project designSystem = new Project();
            designSystem.setTeam(designTeam);
            designSystem.setName("Design System");
            designSystem.setDescription("Create a comprehensive design system for all products");
            designSystem.setTeamLead(user1);
            designSystem.setStartDate(LocalDate.now().minusWeeks(3));
            designSystem.setEndDate(LocalDate.now().plusMonths(2));
            designSystem.setStatus(Project.ProjectStatus.ACTIVE);
            projectRepository.save(designSystem);

            log.info("Created 3 projects");

            // Создаем задачи для Web App
            Task task1 = new Task();
            task1.setProject(webApp);
            task1.setTitle("Setup project infrastructure");
            task1.setDescription("Setup development environment, CI/CD pipeline, and deployment");
            task1.setAssignedTo(user1);
            task1.setCreatedBy(admin);
            task1.setStatus(Task.TaskStatus.DONE);
            task1.setPriority(Task.TaskPriority.HIGH);
            task1.setDeadline(LocalDateTime.now().minusDays(5));
            taskRepository.save(task1);

            Task task2 = new Task();
            task2.setProject(webApp);
            task2.setTitle("Design new homepage");
            task2.setDescription("Create mockups and prototypes for the new homepage");
            task2.setAssignedTo(user2);
            task2.setCreatedBy(admin);
            task2.setStatus(Task.TaskStatus.IN_PROGRESS);
            task2.setPriority(Task.TaskPriority.HIGH);
            task2.setDeadline(LocalDateTime.now().plusDays(7));
            taskRepository.save(task2);

            Task task3 = new Task();
            task3.setProject(webApp);
            task3.setTitle("Implement user authentication");
            task3.setDescription("Add JWT-based authentication with login, register, and password reset");
            task3.setAssignedTo(user1);
            task3.setCreatedBy(admin);
            task3.setStatus(Task.TaskStatus.IN_PROGRESS);
            task3.setPriority(Task.TaskPriority.URGENT);
            task3.setDeadline(LocalDateTime.now().plusDays(3));
            taskRepository.save(task3);

            Task task4 = new Task();
            task4.setProject(webApp);
            task4.setTitle("Write API documentation");
            task4.setDescription("Document all REST API endpoints using Swagger/OpenAPI");
            task4.setAssignedTo(user1);
            task4.setCreatedBy(admin);
            task4.setStatus(Task.TaskStatus.TODO);
            task4.setPriority(Task.TaskPriority.MEDIUM);
            task4.setDeadline(LocalDateTime.now().plusDays(14));
            taskRepository.save(task4);

            // Создаем задачи для Mobile App
            Task task5 = new Task();
            task5.setProject(mobileApp);
            task5.setTitle("Design app screens");
            task5.setDescription("Create UI designs for all mobile app screens");
            task5.setAssignedTo(user3);
            task5.setCreatedBy(user1);
            task5.setStatus(Task.TaskStatus.IN_PROGRESS);
            task5.setPriority(Task.TaskPriority.HIGH);
            task5.setDeadline(LocalDateTime.now().plusDays(10));
            taskRepository.save(task5);

            Task task6 = new Task();
            task6.setProject(mobileApp);
            task6.setTitle("Setup React Native project");
            task6.setDescription("Initialize React Native project with navigation and state management");
            task6.setAssignedTo(user1);
            task6.setCreatedBy(user1);
            task6.setStatus(Task.TaskStatus.DONE);
            task6.setPriority(Task.TaskPriority.HIGH);
            task6.setDeadline(LocalDateTime.now().minusDays(2));
            taskRepository.save(task6);

            // Создаем задачи для Design System
            Task task7 = new Task();
            task7.setProject(designSystem);
            task7.setTitle("Define color palette");
            task7.setDescription("Create primary, secondary, and accent color schemes");
            task7.setAssignedTo(user3);
            task7.setCreatedBy(user1);
            task7.setStatus(Task.TaskStatus.DONE);
            task7.setPriority(Task.TaskPriority.MEDIUM);
            task7.setDeadline(LocalDateTime.now().minusDays(10));
            taskRepository.save(task7);

            Task task8 = new Task();
            task8.setProject(designSystem);
            task8.setTitle("Create component library");
            task8.setDescription("Build reusable UI components (buttons, inputs, cards, etc.)");
            task8.setAssignedTo(user3);
            task8.setCreatedBy(user1);
            task8.setStatus(Task.TaskStatus.IN_PROGRESS);
            task8.setPriority(Task.TaskPriority.HIGH);
            task8.setDeadline(LocalDateTime.now().plusDays(20));
            taskRepository.save(task8);

            log.info("Created 8 tasks");

            log.info("=".repeat(60));
            log.info("Test data loaded successfully!");
            log.info("=".repeat(60));
            log.info("Login credentials:");
            log.info("  Admin: admin / admin123");
            log.info("  Users: john, jane, bob / password123");
            log.info("=".repeat(60));
        };
    }
}
