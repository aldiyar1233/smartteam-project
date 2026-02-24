package com.smartteam.service;

import com.smartteam.dto.response.FileResponse;
import com.smartteam.entity.ChatFile;
import com.smartteam.entity.Message;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.ChatFileRepository;
import com.smartteam.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Autowired
    private ChatFileRepository chatFileRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private TeamService teamService;

    @Transactional
    public FileResponse uploadFile(MultipartFile file, Long teamId, Long messageId, Long currentUserId) {
        if (file.isEmpty()) {
            throw new CustomExceptions.BadRequestException("File is empty");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new CustomExceptions.BadRequestException("File size exceeds 10 MB");
        }

        if (!teamService.isUserInTeam(teamId, currentUserId)) {
            throw new CustomExceptions.ForbiddenException("No access to team");
        }

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Message not found"));

        try {
            String filePath = storeFile(file, teamId);

            ChatFile chatFile = new ChatFile();
            chatFile.setMessage(message);
            chatFile.setFileName(file.getOriginalFilename());
            chatFile.setFilePath(filePath);
            chatFile.setFileType(file.getContentType());
            chatFile.setFileSize(file.getSize());

            ChatFile saved = chatFileRepository.save(chatFile);
            return mapToResponse(saved);

        } catch (IOException e) {
            throw new CustomExceptions.BadRequestException("Failed to store file: " + e.getMessage());
        }
    }

    public Resource downloadFile(Long fileId, Long currentUserId) {
        ChatFile chatFile = chatFileRepository.findById(fileId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("File not found"));

        Long teamId = chatFile.getMessage().getTeam().getId();
        if (!teamService.isUserInTeam(teamId, currentUserId)) {
            throw new CustomExceptions.ForbiddenException("No access");
        }

        try {
            Path filePath = Paths.get(chatFile.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new CustomExceptions.ResourceNotFoundException("File not found on server");
            }
        } catch (MalformedURLException e) {
            throw new CustomExceptions.BadRequestException("File path error");
        }
    }

    @Transactional
    public void deleteFile(Long fileId, Long currentUserId) {
        ChatFile chatFile = chatFileRepository.findById(fileId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("File not found"));

        if (!chatFile.getMessage().getSender().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("Only sender can delete");
        }

        try {
            Path filePath = Paths.get(chatFile.getFilePath());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log error but continue with DB deletion
        }

        chatFileRepository.delete(chatFile);
    }

    public String storeFile(MultipartFile file, Long teamId) throws IOException {
        String teamDir = uploadDir + "/team_" + teamId;
        Path uploadPath = Paths.get(teamDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String timestamp = String.valueOf(System.currentTimeMillis());
        String fileName = timestamp + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return teamDir + "/" + fileName;
    }

    private FileResponse mapToResponse(ChatFile file) {
        return FileResponse.builder()
                .id(file.getId())
                .fileName(file.getFileName())
                .filePath(file.getFilePath())
                .fileType(file.getFileType())
                .fileSize(file.getFileSize())
                .downloadUrl("/api/files/" + file.getId() + "/download")
                .uploadedAt(file.getUploadedAt())
                .build();
    }
}