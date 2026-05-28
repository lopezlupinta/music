package com.music.downloader.controller;

import com.music.downloader.model.SearchResult;
import com.music.downloader.service.YouTubeSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")   // la app Android puede conectarse
public class SearchController {

    private final YouTubeSearchService searchService;

    public SearchController(YouTubeSearchService searchService) {
        this.searchService = searchService;
    }

    // GET /api/search?q=nombre+cancion
    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String q) {
        try {
            List<SearchResult> results = searchService.search(q);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error en búsqueda: " + e.getMessage());
        }
    }
}