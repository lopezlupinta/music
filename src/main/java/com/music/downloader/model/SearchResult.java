package com.music.downloader.model;

public class SearchResult {
    private String videoId;
    private String title;
    private String artist;
    private String duration;
    private String thumbnail;

    public SearchResult(String videoId, String title,
                        String artist, String duration, String thumbnail) {
        this.videoId   = videoId;
        this.title     = title;
        this.artist    = artist;
        this.duration  = duration;
        this.thumbnail = thumbnail;
    }

    // Getters
    public String getVideoId()   { return videoId; }
    public String getTitle()     { return title; }
    public String getArtist()    { return artist; }
    public String getDuration()  { return duration; }
    public String getThumbnail() { return thumbnail; }
}