package com.noticeboard.dto;

import java.time.LocalDateTime;

public class NoticeDto {
    private Long id; private String title; private String content; private String category;
    private String priority; private String author; private Long authorId; private boolean pinned;
    private int views; private int likes; private String mediaUrl; private boolean scheduled;
    private LocalDateTime publishAt; private LocalDateTime expiry; private boolean expired;
    private LocalDateTime createdAt;
    
    public NoticeDto() {}

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; } public void setContent(String content) { this.content = content; }
    public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
    public String getPriority() { return priority; } public void setPriority(String priority) { this.priority = priority; }
    public String getAuthor() { return author; } public void setAuthor(String author) { this.author = author; }
    public Long getAuthorId() { return authorId; } public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public boolean isPinned() { return pinned; } public void setPinned(boolean pinned) { this.pinned = pinned; }
    public int getViews() { return views; } public void setViews(int views) { this.views = views; }
    public int getLikes() { return likes; } public void setLikes(int likes) { this.likes = likes; }
    public String getMediaUrl() { return mediaUrl; } public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
    public boolean isScheduled() { return scheduled; } public void setScheduled(boolean scheduled) { this.scheduled = scheduled; }
    public LocalDateTime getPublishAt() { return publishAt; } public void setPublishAt(LocalDateTime publishAt) { this.publishAt = publishAt; }
    public LocalDateTime getExpiry() { return expiry; } public void setExpiry(LocalDateTime expiry) { this.expiry = expiry; }
    public boolean isExpired() { return expired; } public void setExpired(boolean expired) { this.expired = expired; }
    public LocalDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
