package com.noticeboard.entity;

import java.time.LocalDateTime;
import java.util.*;

public class Notice {
    private Long id;
    private String title;
    private String content;
    private String category = "general";
    private Priority priority = Priority.NORMAL;
    private User author;
    private boolean pinned = false;
    private int views = 0;
    private int likesCount = 0;
    private String mediaUrl;
    private String mediaType;
    private boolean scheduled = false;
    private LocalDateTime publishAt;
    private LocalDateTime expiryAt;
    private boolean expired = false;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;
    private List<Comment> comments = new ArrayList<>();
    private Set<User> likedBy = new HashSet<>();

    public enum Priority { NORMAL, HIGH, CRITICAL }

    public Notice() {}

    public Notice(Long id, String title, String content, String category, Priority priority, User author, boolean pinned, int views, int likesCount, String mediaUrl, String mediaType, boolean scheduled, LocalDateTime publishAt, LocalDateTime expiryAt, boolean expired, LocalDateTime createdAt, LocalDateTime updatedAt, List<Comment> comments, Set<User> likedBy) {
        this.id = id; this.title = title; this.content = content; this.category = category; this.priority = priority;
        this.author = author; this.pinned = pinned; this.views = views; this.likesCount = likesCount;
        this.mediaUrl = mediaUrl; this.mediaType = mediaType; this.scheduled = scheduled; this.publishAt = publishAt;
        this.expiryAt = expiryAt; this.expired = expired; this.createdAt = createdAt; this.updatedAt = updatedAt;
        this.comments = comments == null ? new ArrayList<>() : comments;
        this.likedBy = likedBy == null ? new HashSet<>() : likedBy;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; } public void setContent(String content) { this.content = content; }
    public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
    public Priority getPriority() { return priority; } public void setPriority(Priority priority) { this.priority = priority; }
    public User getAuthor() { return author; } public void setAuthor(User author) { this.author = author; }
    public boolean isPinned() { return pinned; } public void setPinned(boolean pinned) { this.pinned = pinned; }
    public int getViews() { return views; } public void setViews(int views) { this.views = views; }
    public int getLikesCount() { return likesCount; } public void setLikesCount(int likesCount) { this.likesCount = likesCount; }
    public String getMediaUrl() { return mediaUrl; } public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
    public String getMediaType() { return mediaType; } public void setMediaType(String mediaType) { this.mediaType = mediaType; }
    public boolean isScheduled() { return scheduled; } public void setScheduled(boolean scheduled) { this.scheduled = scheduled; }
    public LocalDateTime getPublishAt() { return publishAt; } public void setPublishAt(LocalDateTime publishAt) { this.publishAt = publishAt; }
    public LocalDateTime getExpiryAt() { return expiryAt; } public void setExpiryAt(LocalDateTime expiryAt) { this.expiryAt = expiryAt; }
    public boolean isExpired() { return expired; } public void setExpired(boolean expired) { this.expired = expired; }
    public LocalDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<Comment> getComments() { return comments; } public void setComments(List<Comment> comments) { this.comments = comments; }
    public Set<User> getLikedBy() { return likedBy; } public void setLikedBy(Set<User> likedBy) { this.likedBy = likedBy; }

    public static NoticeBuilder builder() { return new NoticeBuilder(); }
    public static class NoticeBuilder {
        private Long id; private String title; private String content; private String category = "general";
        private Priority priority = Priority.NORMAL; private User author; private boolean pinned; private int views;
        private int likesCount; private String mediaUrl; private String mediaType; private boolean scheduled;
        private LocalDateTime publishAt; private LocalDateTime expiryAt; private boolean expired;
        private LocalDateTime createdAt = LocalDateTime.now(); private LocalDateTime updatedAt;
        private List<Comment> comments = new ArrayList<>(); private Set<User> likedBy = new HashSet<>();

        public NoticeBuilder id(Long id) { this.id = id; return this; }
        public NoticeBuilder title(String title) { this.title = title; return this; }
        public NoticeBuilder content(String content) { this.content = content; return this; }
        public NoticeBuilder category(String category) { this.category = category; return this; }
        public NoticeBuilder priority(Priority priority) { this.priority = priority; return this; }
        public NoticeBuilder author(User author) { this.author = author; return this; }
        public NoticeBuilder pinned(boolean pinned) { this.pinned = pinned; return this; }
        public NoticeBuilder views(int views) { this.views = views; return this; }
        public NoticeBuilder likesCount(int likesCount) { this.likesCount = likesCount; return this; }
        public NoticeBuilder mediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; return this; }
        public NoticeBuilder mediaType(String mediaType) { this.mediaType = mediaType; return this; }
        public NoticeBuilder scheduled(boolean scheduled) { this.scheduled = scheduled; return this; }
        public NoticeBuilder publishAt(LocalDateTime publishAt) { this.publishAt = publishAt; return this; }
        public NoticeBuilder expiryAt(LocalDateTime expiryAt) { this.expiryAt = expiryAt; return this; }
        public NoticeBuilder expired(boolean expired) { this.expired = expired; return this; }
        public NoticeBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public NoticeBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public NoticeBuilder comments(List<Comment> comments) { this.comments = comments; return this; }
        public NoticeBuilder likedBy(Set<User> likedBy) { this.likedBy = likedBy; return this; }
        public Notice build() { return new Notice(id, title, content, category, priority, author, pinned, views, likesCount, mediaUrl, mediaType, scheduled, publishAt, expiryAt, expired, createdAt, updatedAt, comments, likedBy); }
    }
}
