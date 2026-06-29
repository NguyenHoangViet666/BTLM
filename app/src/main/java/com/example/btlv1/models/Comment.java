package com.example.btlv1.models;

public class Comment {
    private String id;
    private String username;
    private String content;
    private String createdAt;

    public Comment(String id, String username, String content, String createdAt) {
        this.id = id;
        this.username = username;
        this.content = content;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getContent() { return content; }
    public String getCreatedAt() { return createdAt; }
}
