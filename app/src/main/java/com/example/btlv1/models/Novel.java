package com.example.btlv1.models;

import java.util.List;

public class Novel {
    private String id;
    private String title;
    private String author;
    private String description;
    private String coverUrl;
    private String type;
    private String status;
    private float rating;
    private List<String> genres;
    private boolean isFeatured;

    public Novel(String id, String title, String author, String description, String coverUrl, String type, String status, float rating) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.description = description;
        this.coverUrl = coverUrl;
        this.type = type;
        this.status = status;
        this.rating = rating;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getDescription() { return description; }
    public String getCoverUrl() { return coverUrl; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public float getRating() { return rating; }
    
    public List<String> getGenres() { return genres; }
    public void setGenres(List<String> genres) { this.genres = genres; }

    public boolean isFeatured() { return isFeatured; }
    public void setFeatured(boolean featured) { isFeatured = featured; }

    public String getGenresString() {
        if (genres == null || genres.isEmpty()) return "Chưa có thể loại";
        return String.join(", ", genres);
    }
}
