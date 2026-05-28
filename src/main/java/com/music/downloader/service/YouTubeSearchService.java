package com.music.downloader.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.music.downloader.model.SearchResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class YouTubeSearchService {

    @Value("${ytdlp.path}")
    private String ytdlpPath;

    private final ObjectMapper mapper = new ObjectMapper();

    public List<SearchResult> search(String query) throws Exception {
        // yt-dlp busca en YouTube y devuelve JSON con los resultados
        String[] cmd = {
                ytdlpPath,
                "ytsearch5:" + query,   // top 5 resultados
                "--dump-json",
                "--no-download",
                "--flat-playlist"
        };

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process process = pb.start();

        List<SearchResult> results = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("{")) {
                    JsonNode json = mapper.readTree(line);

                    String videoId  = json.path("id").asText("");
                    String title    = json.path("title").asText("Desconocido");
                    String uploader = json.path("uploader").asText("");
                    String duration = formatDuration(json.path("duration").asLong(0));
                    String thumb = "";
                    JsonNode thumbs = json.path("thumbnails");
                    if (thumbs.isArray() && thumbs.size() > 0) {
                        thumb = thumbs.get(thumbs.size() - 1).path("url").asText("");
                    }
                    if (thumb.isEmpty()) {
                        thumb = "https://img.youtube.com/vi/" + videoId + "/hqdefault.jpg";
                    }

                    if (!videoId.isEmpty()) {
                        results.add(new SearchResult(videoId, title, uploader, duration, thumb));
                    }
                }
            }
        }

        process.waitFor();
        return results;
    }

    private String formatDuration(long seconds) {
        long min = seconds / 60;
        long sec = seconds % 60;
        return String.format("%d:%02d", min, sec);
    }
}