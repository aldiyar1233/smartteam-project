package com.smartteam.service;

import com.smartteam.dto.request.SendMessageRequest;
import com.smartteam.dto.response.FileResponse;
import com.smartteam.dto.response.MessageResponse;
import com.smartteam.dto.response.UserResponse;
import com.smartteam.entity.ChatFile;
import com.smartteam.entity.Message;
import com.smartteam.entity.Team;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.ChatFileRepository;
import com.smartteam.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ChatFileRepository chatFileRepository;

    @Autowired
    private TeamService teamService;

    @Autowired
    private UserService userService;

    @Transactional
    public MessageResponse sendMessage(SendMessageRequest request, Long currentUserId) {
        Team team = teamService.getTeamEntityById(request.getTeamId());
        User sender = userService.getUserEntityById(currentUserId);

        if (!teamService.isUserInTeam(team.getId(), currentUserId)) {
            throw new CustomExceptions.ForbiddenException("Not a team member");
        }

        Message message = new Message();
        message.setTeam(team);
        message.setSender(sender);
        message.setText(request.getText());
        message.setType(request.getFileName() != null ? Message.MessageType.FILE : Message.MessageType.TEXT);

        Message saved = messageRepository.save(message);
        return mapToResponse(saved);
    }

    public List<MessageResponse> getTeamMessages(Long teamId, Long currentUserId) {
        if (!teamService.isUserInTeam(teamId, currentUserId)) {
            throw new CustomExceptions.ForbiddenException("No access");
        }

        return messageRepository.findByTeamIdOrderBySentAtAsc(teamId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<MessageResponse> getRecentMessages(Long teamId, int limit) {
        List<Message> messages = messageRepository.findLatestMessagesByTeam(teamId);
        return messages.stream()
                .limit(limit)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public MessageResponse editMessage(Long messageId, String newText, Long currentUserId) {
        Message message = getMessageEntityById(messageId);

        if (!message.getSender().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("Only sender can edit");
        }

        message.setText(newText);
        message.setIsEdited(true);
        message.setEditedAt(LocalDateTime.now());

        Message updated = messageRepository.save(message);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteMessage(Long messageId, Long currentUserId) {
        Message message = getMessageEntityById(messageId);

        if (!message.getSender().getId().equals(currentUserId)) {
            throw new CustomExceptions.ForbiddenException("Only sender can delete");
        }

        messageRepository.delete(message);
    }

    private Message getMessageEntityById(Long messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("Message not found"));
    }

    private MessageResponse mapToResponse(Message message) {
        List<FileResponse> files = chatFileRepository.findByMessageId(message.getId())
                .stream()
                .map(this::mapFileToResponse)
                .collect(Collectors.toList());

        return MessageResponse.builder()
                .id(message.getId())
                .teamId(message.getTeam().getId())
                .sender(mapUserToResponse(message.getSender()))
                .text(message.getText())
                .type(message.getType().name())
                .sentAt(message.getSentAt())
                .isEdited(message.getIsEdited())
                .editedAt(message.getEditedAt())
                .files(files)
                .build();
    }

    private FileResponse mapFileToResponse(ChatFile file) {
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