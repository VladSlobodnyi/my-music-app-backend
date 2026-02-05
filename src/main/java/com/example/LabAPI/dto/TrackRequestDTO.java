package com.example.LabAPI.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TrackRequestDTO {
    @NotBlank(message = "Title cannot be empty")
    @Size(min = 2, max = 100)
    private String title;
    
    private String url;

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}