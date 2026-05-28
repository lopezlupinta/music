package com.music.downloader.model;

public class DownloadRequest {
    private String videoId;
    private String quality; // "0"=mejor, "5"=media, "9"=baja

    public String getVideoId()  { return videoId; }
    public String getQuality()  { return quality != null ? quality : "2"; }
    public void setVideoId(String videoId) { this.videoId = videoId; }
    public void setQuality(String quality) { this.quality = quality; }
}