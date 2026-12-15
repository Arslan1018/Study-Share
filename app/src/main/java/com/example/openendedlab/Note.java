package com.example.openendedlab;

public class Note {
    private String id;
    private String title;
    private String subject;
    private int semester;
    private String description;
    private String fileUri;
    private String fileName;
    private String fileSize;
    private String uploadedById;
    private String uploaderName;
    private float ratingSum;
    private int ratingCount;
    private String createdAt;
    private boolean isBookmarked;

    public Note() {
        // Default constructor required for Firebase Firestore deserialization
    }

    public Note(String id, String title, String subject, int semester, String description,
                String fileUri, String fileName, String fileSize, String uploadedById,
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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFileUri() {
        return fileUri;
    }

    public void setFileUri(String fileUri) {
        this.fileUri = fileUri;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileSize() {
        return fileSize;
    }

    public void setFileSize(String fileSize) {
        this.fileSize = fileSize;
    }

    public String getUploadedById() {
        return uploadedById;
    }

    public void setUploadedById(String uploadedById) {
        this.uploadedById = uploadedById;
    }

    public String getUploaderName() {
        return uploaderName;
    }

    public void setUploaderName(String uploaderName) {
        this.uploaderName = uploaderName;
    }

    public float getRatingSum() {
        return ratingSum;
    }

    public void setRatingSum(float ratingSum) {
        this.ratingSum = ratingSum;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(int ratingCount) {
        this.ratingCount = ratingCount;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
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
