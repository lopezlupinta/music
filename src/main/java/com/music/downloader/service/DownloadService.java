package com.music.downloader.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.*;
import java.util.Arrays;
import java.util.Comparator;

@Service
public class DownloadService {

    @Value("${ytdlp.path}")
    private String ytdlpPath;

    @Value("${download.dir}")
    private String downloadDir;

    @Value("${ffmpeg.path}")
    private String ffmpegPath;

    public File downloadAudio(String videoId, String quality) throws Exception {
        Files.createDirectories(Paths.get(downloadDir));

        String videoUrl = "https://www.youtube.com/watch?v=" + videoId;
        String outputTemplate = downloadDir + "%(title)s_%(id)s.%(ext)s";

        String[] cmd = {
                ytdlpPath,
                "-x",
                "--audio-format", "mp3",
                "--audio-quality", quality,
                "--no-playlist",
                "--ffmpeg-location", ffmpegPath,
                "-o", outputTemplate,
                videoUrl
        };

        System.out.println("Ejecutando con ffmpeg: " + ffmpegPath);

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process process = pb.start();

        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                System.out.println("[yt-dlp] " + line);
            }
        }

        int exitCode = process.waitFor();
        System.out.println("Exit code: " + exitCode);

        if (exitCode != 0) {
            throw new RuntimeException("yt-dlp falló: " + output);
        }

        // Buscar el mp3 descargado
        File dir = new File(downloadDir);
        File[] mp3Files = dir.listFiles((d, name) ->
                name.endsWith(".mp3") && name.contains(videoId));

        if (mp3Files == null || mp3Files.length == 0) {
            File[] allMp3 = dir.listFiles((d, name) -> name.endsWith(".mp3"));
            if (allMp3 == null || allMp3.length == 0)
                throw new RuntimeException("No se encontró el archivo. Output: " + output);
            Arrays.sort(allMp3, Comparator.comparingLong(File::lastModified).reversed());
            return allMp3[0];
        }
        return mp3Files[0];
    }

    public void cleanOldFiles() {
        File dir = new File(downloadDir);
        File[] files = dir.listFiles();
        if (files == null) return;
        long cutoff = System.currentTimeMillis() - (24 * 60 * 60 * 1000L);
        for (File f : files) {
            if (f.lastModified() < cutoff) f.delete();
        }
    }
}