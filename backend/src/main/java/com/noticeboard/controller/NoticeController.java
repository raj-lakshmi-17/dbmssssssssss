package com.noticeboard.controller;

import com.noticeboard.entity.*;
import com.noticeboard.repository.UserRepository;
import com.noticeboard.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/notices")
public class NoticeController {

    private final NoticeService noticeService;
    private final UserRepository userRepository;
    
    // Simple SSE emitter list for real-time updates
    private final CopyOnWriteArrayList<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public NoticeController(NoticeService noticeService, UserRepository userRepository) {
        this.noticeService = noticeService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Notice>> getAllNotices(@RequestParam(required = false) String category) {
        if (category != null && !category.equalsIgnoreCase("all")) {
            return ResponseEntity.ok(noticeService.getNoticesByCategory(category));
        }
        return ResponseEntity.ok(noticeService.getAllActiveNotices());
    }

    @PostMapping
    public ResponseEntity<Notice> createNotice(@RequestBody Notice notice) {
        User user = getCurrentUser();
        Notice saved = noticeService.createNotice(notice, user);
        notifyClients("NOTICE_CREATED", saved);
        return ResponseEntity.ok(saved);
    }
    
    @PutMapping("/{id}/views")
    public ResponseEntity<?> incrementViews(@PathVariable Long id) {
        return ResponseEntity.ok(noticeService.incrementViews(id));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<?> toggleLike(@PathVariable Long id) {
        noticeService.toggleLike(id, getCurrentUser());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/pin")
    public ResponseEntity<?> togglePin(@PathVariable Long id) {
        Notice n = noticeService.togglePin(id);
        notifyClients("NOTICE_PINNED", n);
        return ResponseEntity.ok(n);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNotice(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        notifyClients("NOTICE_DELETED", id);
        return ResponseEntity.ok().build();
    }
    
    // --- Comments ---
    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addComment(@PathVariable Long id, @RequestBody java.util.Map<String, String> payload) {
        return ResponseEntity.ok(noticeService.addComment(id, getCurrentUser(), payload.get("text")));
    }

    // --- Real-Time SSE ---
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamUpdates() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        return emitter;
    }

    private void notifyClients(String type, Object payload) {
        String json = String.format("{\"type\":\"%s\", \"payload\": %s}", type, 
            payload instanceof Long ? "{\"id\":" + payload + "}" : "\"{}\""); // Simplification for demo
            
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(json);
            } catch (Exception e) {
                emitters.remove(emitter);
            }
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow();
    }
}
