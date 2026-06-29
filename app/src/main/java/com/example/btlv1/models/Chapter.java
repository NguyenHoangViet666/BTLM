package com.example.btlv1.models;

public class Chapter {
    private String id;
    private String novelId;
    private String title;
    private String content;
    private int wordCount;

    public Chapter(String id, String novelId, String title, String content, int wordCount) {
        this.id = id;
        this.novelId = novelId;
        this.title = title;
        this.content = content;
        this.wordCount = wordCount;
    }

    public String getId() { return id; }
    public String getNovelId() { return novelId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public int getWordCount() { return wordCount; }
}
