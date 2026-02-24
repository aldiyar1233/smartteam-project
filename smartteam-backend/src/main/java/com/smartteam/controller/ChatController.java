package com.smartteam.controller;

import com.smartteam.dto.request.SendMessageRequest;
import com.smartteam.dto.response.MessageResponse;
import com.smartteam.security.JwtUtil;
import com.smartteam.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private JwtUtil jwtUtil;

    // ИСПРАВЛЕНО: Добавлен POST эндпоинт для отправки сообщений
    @PostMapping("/send")
    public ResponseEntity<MessageResponse> sendMessage(
            @RequestBody SendMessageRequest request,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        MessageResponse message = messageService.sendMessage(request, userId);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/messages/{teamId}")
    public ResponseEntity<List<MessageResponse>> getTeamMessages(
            @PathVariable Long teamId,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        List<MessageResponse> messages = messageService.getTeamMessages(teamId, userId);
        return ResponseEntity.ok(messages);
    }

    @PatchMapping("/messages/{messageId}")
    public ResponseEntity<MessageResponse> editMessage(
            @PathVariable Long messageId,
            @RequestParam String text,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        MessageResponse updated = messageService.editMessage(messageId, text, userId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<String> deleteMessage(
            @PathVariable Long messageId,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        messageService.deleteMessage(messageId, userId);
        return ResponseEntity.ok("Message deleted");
    }

    private Long extractUserId(String token) {
        String jwt = token.substring(7);
        return jwtUtil.extractUserId(jwt);
    }
}