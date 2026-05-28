package com.music.downloader.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StreamController {

    @Value("${ytdlp.path}")
    private String ytdlpPath;

    @GetMapping("/stream/{videoId}")
    public ResponseEntity<Map<String, String>> getStreamUrl(
            @PathVariable String videoId) {
        try {
            String videoUrl = "https://www.youtube.com/watch?v=" + videoId;

            String[] cmd = {
                    ytdlpPath,
                    "-f", "bestaudio",
                    "--get-url",
                    "--no-playlist",
                    videoUrl
            };

            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));
            String streamUrl = reader.readLine();
            process.waitFor();
            reader.close();

            if (streamUrl != null && !streamUrl.isEmpty()
                    && streamUrl.startsWith("http")) {
                return ResponseEntity.ok(Map.of("url", streamUrl));
            }
            return ResponseEntity.internalServerError().build();

        } catch (Exception e) {
            System.out.println("Error stream: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}