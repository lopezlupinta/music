package com.music.downloader.controller;

import com.music.downloader.model.DownloadRequest;
import com.music.downloader.service.DownloadService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class DownloadController {

    private final DownloadService downloadService;

    public DownloadController(DownloadService downloadService) {
        this.downloadService = downloadService;
    }

    // POST /api/download
    // Body: { "videoId": "dQw4w9WgXcQ", "quality": "2" }
    @PostMapping("/download")
    public ResponseEntity<Resource> download(@RequestBody DownloadRequest request) {
        try {
            File audioFile = downloadService.downloadAudio(
                    request.getVideoId(),
                    request.getQuality()
            );

            String encodedName = URLEncoder.encode(
                            audioFile.getName(), StandardCharsets.UTF_8)
                    .replace("+", "%20");

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename*=UTF-8''" + encodedName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(audioFile.length())
                    .body(new FileSystemResource(audioFile));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}