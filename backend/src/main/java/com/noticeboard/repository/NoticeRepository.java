package com.noticeboard.repository;

import com.noticeboard.entity.Notice;
import com.noticeboard.entity.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import java.util.HashSet;
import java.util.ArrayList;

@Repository
public class NoticeRepository {

    private final JdbcTemplate jdbcTemplate;

    public NoticeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Notice> noticeRowMapper = (rs, rowNum) -> {
        User author = User.builder()
                .id(rs.getLong("author_id"))
                .name(rs.getString("author_name"))
                .build();
        
        return Notice.builder()
                .id(rs.getLong("id"))
                .title(rs.getString("title"))
                .content(rs.getString("content"))
                .category(rs.getString("category"))
                .priority(Notice.Priority.valueOf(rs.getString("priority")))
                .author(author)
                .pinned(rs.getBoolean("pinned"))
                .views(rs.getInt("views"))
                .likesCount(rs.getInt("likes_count"))
                .mediaUrl(rs.getString("media_url"))
                .mediaType(rs.getString("media_type"))
                .scheduled(rs.getBoolean("scheduled"))
                .publishAt(rs.getTimestamp("publish_at") != null ? rs.getTimestamp("publish_at").toLocalDateTime() : null)
                .expiryAt(rs.getTimestamp("expiry_at") != null ? rs.getTimestamp("expiry_at").toLocalDateTime() : null)
                .expired(rs.getBoolean("expired"))
                .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null)
                .updatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null)
                .likedBy(new HashSet<>())
                .comments(new ArrayList<>())
                .build();
    };

    private final String BASE_SELECT = 
            "SELECT n.*, u.name as author_name FROM notices n " +
            "JOIN users u ON n.author_id = u.id ";

    public List<Notice> findAllActiveNotices() {
        String sql = BASE_SELECT + "WHERE n.expired = false AND n.scheduled = false ORDER BY n.pinned DESC, n.created_at DESC";
        return jdbcTemplate.query(sql, noticeRowMapper);
    }

    public List<Notice> findActiveByCategory(String category) {
        String sql = BASE_SELECT + "WHERE n.expired = false AND n.scheduled = false AND n.category = ? ORDER BY n.pinned DESC, n.created_at DESC";
        return jdbcTemplate.query(sql, noticeRowMapper, category);
    }

    public List<Notice> findAllScheduled() {
        String sql = BASE_SELECT + "WHERE n.scheduled = true ORDER BY n.publish_at ASC";
        return jdbcTemplate.query(sql, noticeRowMapper);
    }
    
    public List<Notice> searchNotices(String query) {
        String sql = BASE_SELECT + "WHERE n.expired = false AND n.scheduled = false AND (LOWER(n.title) LIKE LOWER(?) OR LOWER(n.content) LIKE LOWER(?))";
        String likeQuery = "%" + query + "%";
        return jdbcTemplate.query(sql, noticeRowMapper, likeQuery, likeQuery);
    }

    public Optional<Notice> findById(Long id) {
        String sql = BASE_SELECT + "WHERE n.id = ?";
        List<Notice> notices = jdbcTemplate.query(sql, noticeRowMapper, id);
        if (notices.isEmpty()) return Optional.empty();
        
        Notice notice = notices.get(0);
        
        String likesSql = "SELECT u.id, u.name FROM users u JOIN notice_likes nl ON u.id = nl.user_id WHERE nl.notice_id = ?";
        List<User> likedBy = jdbcTemplate.query(likesSql, (rs, rowNum) -> User.builder().id(rs.getLong("id")).name(rs.getString("name")).build(), id);
        notice.getLikedBy().addAll(likedBy);
        
        return Optional.of(notice);
    }

    public Notice save(Notice notice) {
        if (notice.getId() == null) {
            String sql = "INSERT INTO notices (title, content, category, priority, author_id, pinned, views, likes_count, " +
                         "media_url, media_type, scheduled, publish_at, expiry_at, expired, created_at) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, notice.getTitle());
                ps.setString(2, notice.getContent());
                ps.setString(3, notice.getCategory());
                ps.setString(4, notice.getPriority().name());
                ps.setLong(5, notice.getAuthor().getId());
                ps.setBoolean(6, notice.isPinned());
                ps.setInt(7, notice.getViews());
                ps.setInt(8, notice.getLikesCount());
                ps.setString(9, notice.getMediaUrl());
                ps.setString(10, notice.getMediaType());
                ps.setBoolean(11, notice.isScheduled());
                ps.setObject(12, notice.getPublishAt());
                ps.setObject(13, notice.getExpiryAt());
                ps.setBoolean(14, notice.isExpired());
                ps.setObject(15, notice.getCreatedAt());
                return ps;
            }, keyHolder);
            if (keyHolder.getKey() != null) {
                notice.setId(keyHolder.getKey().longValue());
            }
        } else {
            String sql = "UPDATE notices SET title=?, content=?, category=?, priority=?, author_id=?, pinned=?, views=?, " +
                         "likes_count=?, media_url=?, media_type=?, scheduled=?, publish_at=?, expiry_at=?, expired=?, updated_at=CURRENT_TIMESTAMP " +
                         "WHERE id=?";
            jdbcTemplate.update(sql, notice.getTitle(), notice.getContent(), notice.getCategory(), notice.getPriority().name(),
                notice.getAuthor().getId(), notice.isPinned(), notice.getViews(), notice.getLikesCount(), notice.getMediaUrl(),
                notice.getMediaType(), notice.isScheduled(), notice.getPublishAt(), notice.getExpiryAt(), notice.isExpired(), notice.getId());
            
            jdbcTemplate.update("DELETE FROM notice_likes WHERE notice_id = ?", notice.getId());
            for (User u : notice.getLikedBy()) {
                jdbcTemplate.update("INSERT INTO notice_likes (notice_id, user_id) VALUES (?, ?)", notice.getId(), u.getId());
            }
        }
        return notice;
    }

    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM notices WHERE id = ?", id);
    }
}
