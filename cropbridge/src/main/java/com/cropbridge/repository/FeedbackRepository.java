package com.cropbridge.repository;

import com.cropbridge.entity.Feedback;
import com.cropbridge.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findAllByOrderByCreatedAtDesc();
    List<Feedback> findByUserOrderByCreatedAtDesc(User user);
    long countByResolvedFalse();
}
