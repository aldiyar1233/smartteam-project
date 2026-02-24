package com.smartteam.controller;

import com.smartteam.dto.response.FileResponse;
import com.smartteam.security.JwtUtil;
import com.smartteam.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/upload")
    public ResponseEntity<FileResponse> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("teamId") Long teamId,
            @RequestParam("messageId") Long messageId,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        FileResponse response = fileStorageService.uploadFile(file, teamId, messageId, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long fileId,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        Resource resource = fileStorageService.downloadFile(fileId, userId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<String> deleteFile(
            @PathVariable Long fileId,
            @RequestHeader("Authorization") String token) {
        Long userId = extractUserId(token);
        fileStorageService.deleteFile(fileId, userId);
        return ResponseEntity.ok("File deleted");
    }

    private Long extractUserId(String token) {
        String jwt = token.substring(7);
        return jwtUtil.extractUserId(jwt);
    }
}