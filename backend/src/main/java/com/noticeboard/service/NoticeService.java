package com.noticeboard.service;

import com.noticeboard.entity.*;
import com.noticeboard.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoticeService {

    private final NoticeRepository noticeRepository;
    private final CommentRepository commentRepository;

    public NoticeService(NoticeRepository noticeRepository, CommentRepository commentRepository) {
        this.noticeRepository = noticeRepository;
        this.commentRepository = commentRepository;
    }

    public List<Notice> getAllActiveNotices() {
        return noticeRepository.findAllActiveNotices();
    }

    public List<Notice> getNoticesByCategory(String category) {
        return noticeRepository.findActiveByCategory(category);
    }

    public List<Notice> searchNotices(String query) {
        return noticeRepository.searchNotices(query);
    }

    @Transactional
    public Notice createNotice(Notice notice, User author) {
        notice.setAuthor(author);
        notice.setCreatedAt(LocalDateTime.now());
        if (notice.getPublishAt() != null && notice.getPublishAt().isAfter(LocalDateTime.now())) {
            notice.setScheduled(true);
        }
        return noticeRepository.save(notice);
    }

    @Transactional
    public Notice incrementViews(Long id) {
        Notice notice = noticeRepository.findById(id).orElseThrow();
        notice.setViews(notice.getViews() + 1);
        return noticeRepository.save(notice);
    }

    @Transactional
    public void toggleLike(Long noticeId, User user) {
        Notice notice = noticeRepository.findById(noticeId).orElseThrow();
        if (notice.getLikedBy().contains(user)) {
            notice.getLikedBy().remove(user);
            notice.setLikesCount(Math.max(0, notice.getLikesCount() - 1));
        } else {
            notice.getLikedBy().add(user);
            notice.setLikesCount(notice.getLikesCount() + 1);
        }
        noticeRepository.save(notice);
    }

    @Transactional
    public Comment addComment(Long noticeId, User user, String text) {
        Notice notice = noticeRepository.findById(noticeId).orElseThrow();
        Comment comment = Comment.builder().notice(notice).user(user).text(text).build();
        return commentRepository.save(comment);
    }

    @Transactional
    public Notice togglePin(Long id) {
        Notice notice = noticeRepository.findById(id).orElseThrow();
        notice.setPinned(!notice.isPinned());
        return noticeRepository.save(notice);
    }

    @Transactional
    public void deleteNotice(Long id) {
        noticeRepository.deleteById(id);
    }

    // Auto-Expire Scheduled task handled in a separate service ideally, or here:
    @Transactional
    public void processScheduledAndExpired() {
        List<Notice> scheduled = noticeRepository.findAllScheduled();
        LocalDateTime now = LocalDateTime.now();
        for (Notice n : scheduled) {
            if (n.getPublishAt().isBefore(now) || n.getPublishAt().isEqual(now)) {
                n.setScheduled(false);
                noticeRepository.save(n);
            }
        }
        
        // Similarly handle expiry
        // For brevity, assuming a custom query or iterating active notices with expiryAt < now
    }
}
