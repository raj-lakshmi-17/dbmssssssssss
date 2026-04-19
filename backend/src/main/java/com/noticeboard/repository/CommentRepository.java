package com.noticeboard.repository;

import com.noticeboard.entity.Comment;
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

@Repository
public class CommentRepository {

    private final JdbcTemplate jdbcTemplate;

    public CommentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Comment> commentRowMapper = (rs, rowNum) -> {
        User user = User.builder()
                .id(rs.getLong("user_id"))
                .name(rs.getString("user_name"))
                .build();
        Notice notice = Notice.builder()
                .id(rs.getLong("notice_id"))
                .build();
        return Comment.builder()
                .id(rs.getLong("id"))
                .text(rs.getString("text"))
                .likesCount(rs.getInt("likes_count"))
                .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null)
                .user(user)
                .notice(notice)
                .build();
    };

    public List<Comment> findByNoticeIdOrderByCreatedAtDesc(Long noticeId) {
        String sql = "SELECT c.*, u.name as user_name FROM comments c " +
                     "JOIN users u ON c.user_id = u.id " +
                     "WHERE c.notice_id = ? ORDER BY c.created_at DESC";
        return jdbcTemplate.query(sql, commentRowMapper, noticeId);
    }

    public Comment save(Comment comment) {
        if (comment.getId() == null) {
            String sql = "INSERT INTO comments (notice_id, user_id, text, likes_count, created_at) " +
                         "VALUES (?, ?, ?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setLong(1, comment.getNotice().getId());
                ps.setLong(2, comment.getUser().getId());
                ps.setString(3, comment.getText());
                ps.setInt(4, comment.getLikesCount());
                ps.setObject(5, comment.getCreatedAt());
                return ps;
            }, keyHolder);
            if (keyHolder.getKey() != null) {
                comment.setId(keyHolder.getKey().longValue());
            }
        } else {
            String sql = "UPDATE comments SET notice_id=?, user_id=?, text=?, likes_count=? WHERE id=?";
            jdbcTemplate.update(sql, comment.getNotice().getId(), comment.getUser().getId(), 
                comment.getText(), comment.getLikesCount(), comment.getId());
        }
        return comment;
    }

    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM comments WHERE id = ?", id);
    }
}
