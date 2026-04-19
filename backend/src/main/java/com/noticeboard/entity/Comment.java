package com.noticeboard.entity;

import java.time.LocalDateTime;

public class Comment {
    private Long id;
    private Notice notice;
    private User user;
    private String text;
    private int likesCount = 0;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Comment() {}

    public Comment(Long id, Notice notice, User user, String text, int likesCount, LocalDateTime createdAt) {
        this.id = id;
        this.notice = notice;
        this.user = user;
        this.text = text;
        this.likesCount = likesCount;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Notice getNotice() { return notice; } public void setNotice(Notice notice) { this.notice = notice; }
    public User getUser() { return user; } public void setUser(User user) { this.user = user; }
    public String getText() { return text; } public void setText(String text) { this.text = text; }
    public int getLikesCount() { return likesCount; } public void setLikesCount(int likesCount) { this.likesCount = likesCount; }
    public LocalDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static CommentBuilder builder() { return new CommentBuilder(); }
    public static class CommentBuilder {
        private Long id; private Notice notice; private User user; private String text;
        private int likesCount; private LocalDateTime createdAt = LocalDateTime.now();

        public CommentBuilder id(Long id) { this.id = id; return this; }
        public CommentBuilder notice(Notice notice) { this.notice = notice; return this; }
        public CommentBuilder user(User user) { this.user = user; return this; }
        public CommentBuilder text(String text) { this.text = text; return this; }
        public CommentBuilder likesCount(int likesCount) { this.likesCount = likesCount; return this; }
        public CommentBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Comment build() { return new Comment(id, notice, user, text, likesCount, createdAt); }
    }
}
