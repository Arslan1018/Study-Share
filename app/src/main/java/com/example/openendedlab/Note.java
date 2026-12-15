package com.example.openendedlab;

public class Note {
    private int id;
    private String title;
    private String subject;
    private int semester;
    private String description;
    private String fileUri;
    private String fileName;
    private String fileSize;
    private int uploadedById;
    private String uploaderName;
    private float ratingSum;
    private int ratingCount;
    private String createdAt;
    private boolean isBookmarked;

    public Note(int id, String title, String subject, int semester, String description,
                String fileUri, String fileName, String fileSize, int uploadedById,
                String uploaderName, float ratingSum, int ratingCount, String createdAt) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.semester = semester;
        this.description = description;
        this.fileUri = fileUri;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.uploadedById = uploadedById;
        this.uploaderName = uploaderName;
        this.ratingSum = ratingSum;
        this.ratingCount = ratingCount;
        this.createdAt = createdAt;
        this.isBookmarked = false;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public int getSemester() {
        return semester;
    }

    public String getDescription() {
        return description;
    }

    public String getFileUri() {
        return fileUri;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFileSize() {
        return fileSize;
    }

    public int getUploadedById() {
        return uploadedById;
    }

    public String getUploaderName() {
        return uploaderName;
    }

    public float getRatingSum() {
        return ratingSum;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public boolean isBookmarked() {
        return isBookmarked;
    }

    public void setBookmarked(boolean bookmarked) {
        isBookmarked = bookmarked;
    }

    public float getAverageRating() {
        if (ratingCount == 0) return 0.0f;
        return ratingSum / ratingCount;
    }
}