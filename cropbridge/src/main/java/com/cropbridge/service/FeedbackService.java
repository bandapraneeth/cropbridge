package com.cropbridge.service;

import com.cropbridge.entity.Feedback;
import com.cropbridge.entity.User;
import com.cropbridge.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    public FeedbackService(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    @Transactional
    public Feedback submit(User user, String subject, String message, Integer rating) {
        Feedback f = new Feedback();
        f.setUser(user);
        f.setSubject(subject.trim());
        f.setMessage(message.trim());
        f.setRating(rating);
        return feedbackRepository.save(f);
    }

    public List<Feedback> forUser(User user) { return feedbackRepository.findByUserOrderByCreatedAtDesc(user); }

    public List<Feedback> all() { return feedbackRepository.findAllByOrderByCreatedAtDesc(); }

    public long pendingCount() { return feedbackRepository.countByResolvedFalse(); }

    @Transactional
    public void toggleResolved(Long id) {
        feedbackRepository.findById(id).ifPresent(f -> {
            f.setResolved(!f.isResolved());
            feedbackRepository.save(f);
        });
    }
}
